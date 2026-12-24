package com.com.toin.tpirateswg.tpirateswg;

import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TradeWithPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;

/** Gente com papel proprio: capitao aposentado, cartografa, taverneira. Uns vendem, outros so contam coisas. */
public class SmpNpcEntity extends AbstractVillager {
    enum Role {
        CAPITAO(false), CARTOGRAFA(true), TAVERNEIRA(true), BARDO(false), VIGIA(false), MERCADOR(true), ARQUEOLOGA(false), NAUFRAGO(false), ARMADOR(true), CARPINTEIRO(true), COZINHEIRO(true), GARCOM(true), FREGUES(true), DONO(true), PEQUENINO(false);
        /** Gente do restaurante: quem manda nela e SmpRestaurant. */
        boolean staff() { return ordinal() >= COZINHEIRO.ordinal() && this != PEQUENINO; }
        /** Quem cuida de balcao fica no lugar. */
        final boolean counter;
        Role(boolean counter) { this.counter = counter; }
        String key() { return name().toLowerCase(Locale.ROOT); }
    }

    private static final EntityDataAccessor<Integer> ROLE = SynchedEntityData.defineId(SmpNpcEntity.class, EntityDataSerializers.INT);
    private BlockPos home;
    private long stocked;

    public SmpNpcEntity(EntityType<? extends SmpNpcEntity> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        if (getNavigation() instanceof GroundPathNavigation nav) nav.setCanOpenDoors(true);
    }

    static AttributeSupplier.Builder attributes() { return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, .5).add(Attributes.FOLLOW_RANGE, 24); }

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) { super.defineSynchedData(builder); builder.define(ROLE, 0); }

    Role role() { return Role.values()[Math.floorMod(entityData.get(ROLE), Role.values().length)]; }

    void settle(Role role, BlockPos at) {
        entityData.set(ROLE, role.ordinal());
        home = at.immutable();
        restrictTo(home, role.staff() ? 200 : role.counter ? 2 : 14);
        // Quem trabalha num salao grande precisa enxergar o caminho inteiro.
        if (role.staff()) { getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(72); getNavigation().setMaxVisitedNodesMultiplier(6); }
    }

    /** De noite e na chuva o posto e a casa; de dia volta ao trabalho. */
    void inside(BlockPos roof) { restrictTo(roof, 3); }
    void outside() { if (home != null && !getRestrictCenter().equals(home)) restrictTo(home, role().staff() ? 200 : role().counter ? 2 : 14); }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new TradeWithPlayerGoal(this));
        goalSelector.addGoal(3, new MoveTowardsRestrictionGoal(this, .5));
        goalSelector.addGoal(4, new OpenDoorGoal(this, true));
        goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8, .04f));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, .45, .004f) { @Override public boolean canUse() { return !role().counter && super.canUse(); } });
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("Role", role().key());
        tag.putLong("Stocked", stocked);
        if (home != null) tag.putLong("Home", home.asLong());
    }

    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        stocked = tag.getLong("Stocked");
        for (var r : Role.values()) if (r.key().equals(tag.getString("Role"))) settle(r, tag.contains("Home") ? BlockPos.of(tag.getLong("Home")) : blockPosition());
    }

    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public boolean isInvulnerableTo(DamageSource source) { return !source.isCreativePlayer() && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY); }
    @Override public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) { return null; }
    @Override public boolean showProgressBar() { return false; }
    @Override protected void rewardTradeXp(MerchantOffer offer) { }

    @Override public MerchantOffers getOffers() {
        var out = super.getOffers();
        // Quem entende de rota vende a bussola do mar dele, tambem nos mundos que ja existiam.
        if (!level().isClientSide && (role() == Role.CARTOGRAFA || role() == Role.ARMADOR || role() == Role.CAPITAO) && out.stream().noneMatch(o -> o.getResult().getItem() instanceof LoguePoseItem)) sell(25, new ItemStack(pose()), 2);
        long day = level().getDayTime() / 24000;
        if (!level().isClientSide && day != stocked) { stocked = day; out.forEach(MerchantOffer::resetUses); }
        return out;
    }

    /** So o balcao abre a troca. A conversa chama isto quando a pessoa escolhe negociar. */
    @Override public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!isAlive() || isTrading() || hand != InteractionHand.MAIN_HAND) return super.mobInteract(player, hand);
        if (!level().isClientSide && !getOffers().isEmpty()) { setTradingPlayer(player); openTradingScreen(player, getDisplayName(), 1); }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    private Item pose() {
        var sea = LogPoseSea.at(level(), blockPosition());
        return (sea == LogPoseSea.LARIMAR ? ModRegistries.LOGUE_POSE_LARIMAR : sea == LogPoseSea.HELIOTROPIO ? ModRegistries.LOGUE_POSE_HELIOTROPIO : ModRegistries.LOGUE_POSE).get();
    }

    private static ItemStack item(String id, int n) {
        return BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(id)).map(i -> new ItemStack(i, n)).orElse(ItemStack.EMPTY);
    }

    private void sell(int emeralds, ItemStack result, int uses) {
        if (!result.isEmpty()) offers.add(new MerchantOffer(new ItemCost(Items.EMERALD, Math.clamp(emeralds, 1, 64)), result, uses, 2, .05f));
    }

    private void buy(Item item, int n, int emeralds) { offers.add(new MerchantOffer(new ItemCost(item, n), new ItemStack(Items.EMERALD, emeralds), 12, 2, .05f)); }

    @Override protected void updateTrades() {
        if (!(level() instanceof ServerLevel level)) return;
        switch (role()) {
            case CARTOGRAFA -> {
                buy(Items.PAPER, 24, 1);
                sell(3, item("minecraft:compass", 1), 6);
                sell(2, item("minecraft:ink_sac", 4), 12);
                if (level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator g) for (int n = 0; n < 2; n++) {
                    var map = SmpLostMaps.find(g.naturalBiomes(), getBlockX(), getBlockZ(), new java.util.SplittableRandom(getUUID().getMostSignificantBits() + n), 0);
                    if (!map.isEmpty()) sell(18 + 10 * n, map, 1);
                }
                sell(9, item("minecraft:spyglass", 1), 3);
            }
            case TAVERNEIRA -> {
                buy(Items.WHEAT, 20, 1);
                sell(1, item("minecraft:bread", 5), 16);
                sell(2, item("minecraft:cooked_cod", 6), 16);
                sell(3, item("minecraft:mushroom_stew", 1), 8);
                sell(5, item("minecraft:golden_carrot", 6), 8);
                sell(4, item("minecraft:honey_bottle", 3), 8);
                sell(3, item("minecraft:cake", 1), 4);
            }
            case MERCADOR -> {
                buy(Items.GOLD_INGOT, 1, FbMoney.GOLD / FbMoney.EMERALD);
                sell(6, item("minecraft:nautilus_shell", 1), 4);
                sell(12, item("minecraft:saddle", 1), 2);
                sell(8, item("minecraft:name_tag", 1), 3);
                sell(5, item("minecraft:ender_pearl", 1), 8);
                sell(22, item("tpirateswg:fragmento_estelar", 1), 2);
                sell(30, EnchantedBookItem.createForEnchantment(new net.minecraft.world.item.enchantment.EnchantmentInstance(
                        level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(net.minecraft.world.item.enchantment.Enchantments.DEPTH_STRIDER), 2)), 1);
            }
            case CARPINTEIRO -> FbPort.parts(offers);
            default -> { }
        }
    }

    @Override protected SoundEvent getAmbientSound() { return null; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.VILLAGER_HURT; }
    @Override public SoundEvent getNotifyTradeSound() { return SoundEvents.VILLAGER_YES; }
}
