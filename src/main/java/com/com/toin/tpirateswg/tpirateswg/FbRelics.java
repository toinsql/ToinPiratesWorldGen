package com.com.toin.tpirateswg.tpirateswg;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/** O que so existe depois da Divindade: a coroa, o fragmento e o que se faz com ele. */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class FbRelics {
    private static final DeferredRegister<ArmorMaterial> MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, tpirateswg.MODID);
    private static final Holder<ArmorMaterial> SILENCE = MATERIALS.register("silencio", () -> new ArmorMaterial(
            new EnumMap<>(Map.of(ArmorItem.Type.HELMET, 5, ArmorItem.Type.CHESTPLATE, 10, ArmorItem.Type.LEGGINGS, 8, ArmorItem.Type.BOOTS, 5, ArmorItem.Type.BODY, 14)), 28, SoundEvents.ARMOR_EQUIP_NETHERITE, () -> Ingredient.of(FbRelics.SHARD.get()),
            List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "silencio"))), 5, .15f));

    static final Supplier<Item> SHARD = told("fragmento_da_divindade", 64, "Um pedaço do silêncio dela.", "Faz as relíquias que só os Reis dos Mares têm.");
    static final Supplier<Item> CROWN = ModRegistries.ITEMS.register("coroa_dos_mares", () -> new Crown(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));
    static final Supplier<Item> TRIDENT = ModRegistries.ITEMS.register("tridente_do_silencio", () -> new Tide(new Item.Properties().rarity(Rarity.EPIC).fireResistant().durability(6000).attributes(SwordItem.createAttributes(Tiers.NETHERITE, 14, -2.5f))));
    static final Supplier<Item> HEART = ModRegistries.ITEMS.register("coracao_do_navio", () -> new Heart(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));
    static final Supplier<Item> HELM = armor("elmo_do_silencio", ArmorItem.Type.HELMET), CHEST = armor("peitoral_do_silencio", ArmorItem.Type.CHESTPLATE), LEGS = armor("calca_do_silencio", ArmorItem.Type.LEGGINGS), BOOTS = armor("botas_do_silencio", ArmorItem.Type.BOOTS);

    private FbRelics() {}

    static void register(IEventBus bus) { MATERIALS.register(bus); }
    static List<Supplier<Item>> all() { return List.of(SHARD, CROWN, TRIDENT, HEART, HELM, CHEST, LEGS, BOOTS); }

    private static Supplier<Item> told(String id, int stack, String... lines) { return ModRegistries.ITEMS.register(id, () -> new FbItems.Told(new Item.Properties().stacksTo(stack).rarity(Rarity.EPIC).fireResistant(), lines)); }
    private static Supplier<Item> armor(String id, ArmorItem.Type type) {
        return ModRegistries.ITEMS.register(id, () -> new ArmorItem(SILENCE, type, new Item.Properties().rarity(Rarity.EPIC).fireResistant().durability(type.getDurability(60))) {
            @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, TooltipFlag f) {
                line(out, "Com as quatro peças: o mar e o abismo não ferem você,"); line(out, "e um golpe mortal vira só um susto a cada 3 minutos.");
            }
        });
    }
    private static void line(List<Component> out, String s) { out.add(Component.literal(s).withStyle(ChatFormatting.GRAY)); }

    static final class Crown extends Item implements net.minecraft.world.item.Equipable {
        Crown(Properties p) { super(p); }
        @Override public EquipmentSlot getEquipmentSlot() { return EquipmentSlot.HEAD; }
        @Override public EquipmentSlot getEquipmentSlot(ItemStack s) { return EquipmentSlot.HEAD; }
        @Override public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) { return swapWithEquipmentSlot(this, level, p, hand); }
        @Override public boolean isFoil(ItemStack s) { return true; }
        @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, TooltipFlag f) { line(out, "De quem calou a Divindade."); line(out, "Moradores e guardas abaixam a cabeça para ela."); }
    }

    /** Cada golpe solta uma onda; com o botao direito a pessoa corre dentro dela. */
    static final class Tide extends SwordItem {
        Tide(Properties p) { super(Tiers.NETHERITE, p); }
        @Override public boolean hurtEnemy(ItemStack s, LivingEntity to, LivingEntity by) {
            if (by.level() instanceof ServerLevel l && !(by instanceof Player p && p.getAttackStrengthScale(.5f) < .5f)) {
                l.sendParticles(ParticleTypes.SPLASH, to.getX(), to.getY() + 1, to.getZ(), 120, 1.6, .5, 1.6, .4);
                l.playSound(null, to.blockPosition(), SoundEvents.TRIDENT_RIPTIDE_1.value(), SoundSource.PLAYERS, .8f, 1.3f);
                for (var e : l.getEntitiesOfClass(LivingEntity.class, to.getBoundingBox().inflate(4, 2, 4), e -> e != by && e != to && e instanceof net.minecraft.world.entity.monster.Enemy)) { e.hurt(l.damageSources().indirectMagic(by, by), 8); e.push(e.getX() - by.getX() > 0 ? .5 : -.5, .3, e.getZ() - by.getZ() > 0 ? .5 : -.5); }
            }
            return super.hurtEnemy(s, to, by);
        }
        @Override public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
            var s = p.getItemInHand(hand);
            var way = p.getLookAngle();
            p.setDeltaMovement(way.scale(2.1).add(0, .25, 0)); p.hurtMarked = true; p.fallDistance = 0;
            p.startAutoSpinAttack(16, 12, s);
            p.getCooldowns().addCooldown(this, 70);
            if (level instanceof ServerLevel l) { l.sendParticles(ParticleTypes.SPLASH, p.getX(), p.getY() + .5, p.getZ(), 200, 1, .5, 1, .5); l.playSound(null, p.blockPosition(), SoundEvents.TRIDENT_RIPTIDE_3.value(), SoundSource.PLAYERS, 1, .8f); s.hurtAndBreak(1, p, EquipmentSlot.MAINHAND); p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 30, 0, false, false)); }
            return InteractionResultHolder.sidedSuccess(s, level.isClientSide);
        }
        @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, TooltipFlag f) { line(out, "Cada golpe solta uma onda em volta do alvo."); line(out, "Botão direito: atravesse o campo dentro da maré."); }
    }

    // ---- Coracao do navio --------------------------------------------------------------------------------------------------

    private static final class Ships extends SavedData {
        final Set<UUID> all = new HashSet<>();
        static Ships get(net.minecraft.server.MinecraftServer s) { return s.overworld().getDataStorage().computeIfAbsent(new Factory<>(Ships::new, (t, r) -> { var d = new Ships(); for (var x : t.getList("n", 11)) d.all.add(net.minecraft.nbt.NbtUtils.loadUUID(x)); return d; }), "tpirateswg_navios_divinos"); }
        @Override public CompoundTag save(CompoundTag t, net.minecraft.core.HolderLookup.Provider r) { var l = new ListTag(); all.forEach(u -> l.add(net.minecraft.nbt.NbtUtils.createUUID(u))); t.put("n", l); return t; }
    }
    static boolean divine(ServerLevel l, UUID ship) { return Ships.get(l.getServer()).all.contains(ship); }

    static final class Heart extends Item {
        Heart(Properties p) { super(p); }
        @Override public boolean isFoil(ItemStack s) { return true; }
        @Override public InteractionResultHolder<ItemStack> use(Level level, Player who, InteractionHand hand) {
            var s = who.getItemInHand(hand);
            if (!(who instanceof ServerPlayer p)) return InteractionResultHolder.sidedSuccess(s, true);
            var id = FbTrust.ship(p);
            if (id == null) { FbRoles.tell(p, "Suba no navio que vai receber o coração."); return InteractionResultHolder.fail(s); }
            var d = Ships.get(p.server);
            if (!d.all.add(id)) { FbRoles.tell(p, "Este navio já tem um coração."); return InteractionResultHolder.fail(s); }
            d.setDirty(); s.shrink(1);
            FbRoles.tell(p, "O casco pulsou. Nada mais vai furá-lo, e ele corre como nunca.");
            var at = FbShips.world(p);
            p.serverLevel().playSound(null, at.x, at.y, at.z, SoundEvents.CONDUIT_ACTIVATE, SoundSource.PLAYERS, 2, .7f);
            p.serverLevel().sendParticles(ParticleTypes.NAUTILUS, at.x, at.y + 1, at.z, 200, 3, 2, 3, .6);
            return InteractionResultHolder.consume(s);
        }
        @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, TooltipFlag f) { line(out, "Use a bordo: aquele navio nunca mais fura,"); line(out, "se remenda sozinho e corre 60% mais, com qualquer um no leme."); }
    }

    // ---- Armadura ------------------------------------------------------------------------------------------------------------

    private static final Map<UUID, Long> SAVED = new HashMap<>();
    private static boolean full(LivingEntity e) { for (var s : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) if (!(e.getItemBySlot(s).getItem() instanceof ArmorItem a) || !a.getMaterial().equals(SILENCE)) return false; return true; }

    @SubscribeEvent static void wear(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || (p.tickCount + p.getId()) % 20 != 7 || !full(p)) return;
        p.setAirSupply(p.getMaxAirSupply());
        p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 60, 0, true, false, false));
        if (p.isInWater()) p.addEffect(new MobEffectInstance(MobEffects.CONDUIT_POWER, 60, 0, true, false, false));
    }
    /** Quem esta por perto abaixa a cabeca para a coroa. */
    @SubscribeEvent static void bow(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || (p.tickCount + p.getId()) % 5 != 2 || !p.getItemBySlot(EquipmentSlot.HEAD).is(CROWN.get())) return;
        for (var v : p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, p.getBoundingBox().inflate(7, 3, 7), v -> (v instanceof net.minecraft.world.entity.npc.Villager || v instanceof FbGuard) && v.getTarget() == null && !v.isSleeping())) {
            var d = p.position().subtract(v.position()).normalize();
            v.getNavigation().stop();
            v.getLookControl().setLookAt(v.getX() + d.x * 1.2, v.getY() + .2, v.getZ() + d.z * 1.2, 30, 60);
        }
    }
    @SubscribeEvent static void guard(LivingIncomingDamageEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !full(p) || e.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        if (e.getSource().is(net.minecraft.tags.DamageTypeTags.IS_FALL) || e.getSource().is(net.minecraft.tags.DamageTypeTags.IS_DROWNING)) { e.setCanceled(true); return; }
        long now = p.server.overworld().getGameTime();
        if (e.getAmount() < p.getHealth() || SAVED.getOrDefault(p.getUUID(), -99999L) + 3600 > now) return;
        SAVED.put(p.getUUID(), now);
        e.setCanceled(true);
        p.setHealth(Math.max(p.getHealth(), p.getMaxHealth() * .5f)); p.invulnerableTime = 40;
        p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1, 1.4f);
        p.serverLevel().sendParticles(ParticleTypes.NAUTILUS, p.getX(), p.getY() + 1, p.getZ(), 80, .6, .8, .6, .5);
        FbRoles.tell(p, "O silêncio engoliu o golpe.");
    }
}
