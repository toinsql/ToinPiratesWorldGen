package com.com.toin.tpirateswg.tpirateswg;

import com.com.toin.tpirateswg.tpirateswg.FbPerson.Role;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

/** A cozinha de quem e cozinheiro: tempero que fica no item, fogo mais rapido e a Caca Gourmet. */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class FbCook {
    private static final int GATHERED = 50, COOKED = 80;
    private static final Map<UUID, Map<Item, Integer>> MADE = new HashMap<>();
    /** Monstro temperado -> ate quando e por quem. */
    private static final Map<UUID, Long> SEASONED = new HashMap<>();

    private FbCook() {}

    private static boolean food(ItemStack s) { return !s.isEmpty() && s.has(DataComponents.FOOD); }
    private static void mark(ItemStack s, int v) { if (food(s) && s.getOrDefault(FbItems.SEASON.get(), 0) < v) s.set(FbItems.SEASON.get(), v); }

    @SubscribeEvent static void eaten(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        var s = event.getItem();
        int season = s.getOrDefault(FbItems.SEASON.get(), 0);
        var f = s.get(DataComponents.FOOD);
        if (season == 0 || f == null) return;
        var data = p.getFoodData();
        data.setSaturation(Math.min(data.getFoodLevel(), data.getSaturationLevel() + f.saturation() * season / 100f));
    }

    @SubscribeEvent static void crafted(PlayerEvent.ItemCraftedEvent e) { made(e.getEntity(), e.getCrafting()); }
    @SubscribeEvent static void smelted(PlayerEvent.ItemSmeltedEvent e) { made(e.getEntity(), e.getSmelting()); }
    private static void made(net.minecraft.world.entity.player.Player who, ItemStack s) {
        if (who instanceof ServerPlayer p && food(s) && FbPerson.is(p, Role.COZINHEIRO)) MADE.computeIfAbsent(p.getUUID(), k -> new HashMap<>()).merge(s.getItem(), Math.max(1, s.getCount()), Integer::sum);
    }

    static void tick(ServerPlayer p) {
        var made = MADE.remove(p.getUUID());
        if (made != null) {
            // O jogo entrega copias: o tempero entra no que chegou agora na mao ou na mochila.
            var carried = p.containerMenu.getCarried();
            season(carried, made);
            for (var s : p.getInventory().items) season(s, made);
        }
        if (p.containerMenu != p.inventoryMenu) for (var slot : p.containerMenu.slots)
            if (!(slot.container instanceof Inventory) && slot.hasItem() && food(slot.getItem()) && !slot.mayPlace(slot.getItem())) mark(slot.getItem(), COOKED);
        if (p.tickCount % 2 == 0) hurry(p);
    }

    private static void season(ItemStack s, Map<Item, Integer> made) {
        int left = made.getOrDefault(s.getItem(), 0);
        if (left <= 0 || !food(s) || s.getOrDefault(FbItems.SEASON.get(), 0) >= COOKED || s.getCount() > left) return;
        mark(s, COOKED);
        made.put(s.getItem(), left - s.getCount());
    }

    /** Fogao perto de quem cozinha anda uma vez e meia mais rapido. */
    @SuppressWarnings({"unchecked", "rawtypes"}) private static void hurry(ServerPlayer p) {
        var level = p.serverLevel();
        int x = p.getBlockX(), z = p.getBlockZ();
        for (int cx = x - 6 >> 4; cx <= x + 6 >> 4; cx++) for (int cz = z - 6 >> 4; cz <= z + 6 >> 4; cz++) {
            var chunk = level.getChunkSource().getChunkNow(cx, cz);
            if (chunk == null) continue;
            for (var be : List.copyOf(chunk.getBlockEntities().values())) {
                if (!be.getBlockPos().closerThan(p.blockPosition(), 6) || !stove(be)) continue;
                BlockEntityTicker t = be.getBlockState().getTicker(level, (net.minecraft.world.level.block.entity.BlockEntityType) be.getType());
                if (t != null) t.tick(level, be.getBlockPos(), be.getBlockState(), be);
            }
        }
    }

    private static boolean stove(BlockEntity be) {
        if (be instanceof AbstractFurnaceBlockEntity || be instanceof CampfireBlockEntity) return true;
        var id = BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(be.getType());
        return id != null && id.toString().matches("(farmersdelight|croptopia|lendersdelight|cinematic).*(cooking_pot|stove|skillet).*");
    }

    private static int half(ServerLevel level, int n) { int v = n / 2; return v + (n % 2 == 1 && level.random.nextBoolean() ? 1 : 0); }

    @SubscribeEvent(priority = EventPriority.LOW) static void drops(LivingDropsEvent event) {
        var dead = event.getEntity();
        if (!(dead.level() instanceof ServerLevel level)) return;
        boolean chef = event.getSource().getEntity() instanceof ServerPlayer p && FbPerson.is(p, Role.COZINHEIRO);
        if (chef) for (var i : event.getDrops()) {
            var s = i.getItem();
            if (!food(s)) continue;
            if (s.is(ItemTags.MEAT) || s.is(ItemTags.FISHES) || s.is(ItemTags.create(net.minecraft.resources.ResourceLocation.parse("c:foods/raw_meat")))) s.grow(half(level, s.getCount()));
            mark(s, GATHERED);
        }
        if (SEASONED.getOrDefault(dead.getUUID(), 0L) > level.getGameTime()) {
            SEASONED.remove(dead.getUUID());
            event.getDrops().add(new ItemEntity(level, dead.getX(), dead.getY() + .5, dead.getZ(), delicacy(dead)));
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, dead.getX(), dead.getY() + 1, dead.getZ(), 12, .4, .4, .4, 0);
        }
    }

    @SubscribeEvent static void harvest(BlockDropsEvent event) {
        if (!(event.getBreaker() instanceof ServerPlayer p) || !FbPerson.is(p, Role.COZINHEIRO)) return;
        boolean crop = event.getState().getBlock() instanceof CropBlock || event.getState().is(net.minecraft.tags.BlockTags.CROPS) || event.getState().is(net.minecraft.world.level.block.Blocks.MELON);
        if (event.getState().getBlock() instanceof CropBlock c && !c.isMaxAge(event.getState())) return;
        for (var i : event.getDrops()) {
            var s = i.getItem();
            if (crop && !s.is(net.neoforged.neoforge.common.Tags.Items.SEEDS)) s.grow(half(event.getLevel(), s.getCount()));
            mark(s, GATHERED);
        }
    }

    // ---- Caca Gourmet ----------------------------------------------------------

    static void season(ServerPlayer p, int left) {
        var level = p.serverLevel();
        for (var m : level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(16, 8, 16), m -> m instanceof Enemy)) {
            SEASONED.put(m.getUUID(), level.getGameTime() + left + 200);
            m.addEffect(new MobEffectInstance(MobEffects.GLOWING, 30, 0, false, false));
            level.sendParticles(ParticleTypes.WAX_ON, m.getX(), m.getY() + m.getBbHeight() * .7, m.getZ(), 5, .3, .3, .3, 0);
        }
        if (SEASONED.size() > 400) SEASONED.values().removeIf(t -> t < level.getGameTime());
    }

    /** O poder vem de quem o monstro era. */
    private static ItemStack delicacy(LivingEntity dead) {
        String id = BuiltInRegistries.ENTITY_TYPE.getKey(dead.getType()).getPath();
        boolean boss = FbBounty.boss(dead);
        var effect = id.contains("creeper") ? MobEffects.DAMAGE_RESISTANCE : id.contains("spider") ? MobEffects.NIGHT_VISION : id.contains("skelet") || id.contains("stray") || id.contains("bogged") ? MobEffects.MOVEMENT_SPEED
                : id.contains("ender") ? MobEffects.SLOW_FALLING : id.contains("blaze") || id.contains("magma") || id.contains("ignit") || id.contains("strider") ? MobEffects.FIRE_RESISTANCE
                : id.contains("slime") || id.contains("frog") || id.contains("rabbit") ? MobEffects.JUMP : id.contains("phantom") || id.contains("ghost") || id.contains("vex") ? MobEffects.INVISIBILITY
                : id.contains("witch") ? MobEffects.REGENERATION : dead.canBreatheUnderwater() && dead.isInWater() || id.contains("drowned") || id.contains("guardian") ? MobEffects.CONDUIT_POWER
                : dead.getAttributes().hasAttribute(Attributes.ARMOR) && dead.getArmorValue() > 8 ? MobEffects.ABSORPTION : dead.getAttributes().hasAttribute(Attributes.MOVEMENT_SPEED) && dead.getAttributeValue(Attributes.MOVEMENT_SPEED) > .3 ? MobEffects.MOVEMENT_SPEED : MobEffects.DAMAGE_BOOST;
        var s = new ItemStack(FbItems.DELICACY.get());
        s.set(DataComponents.FOOD, new FoodProperties(8, 9.6f, true, 1.2f, Optional.empty(), List.of(new FoodProperties.PossibleEffect(() -> new MobEffectInstance(effect, boss ? 3600 : 1200, boss ? 1 : 0), 1))));
        s.set(DataComponents.CUSTOM_NAME, Component.translatable("item.tpirateswg.iguaria.de", dead.getType().getDescription()).withStyle(st -> st.withItalic(false).withColor(0xF2B84B)));
        s.set(DataComponents.CUSTOM_MODEL_DATA, new net.minecraft.world.item.component.CustomModelData(1 + Math.floorMod(id.hashCode(), 4)));
        return s;
    }

    static final class Delicacy extends Item {
        Delicacy(Properties p) { super(p); }
        @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, net.minecraft.world.item.TooltipFlag f) {
            var food = s.get(DataComponents.FOOD);
            if (food != null) for (var e : food.effects()) out.add(Component.translatable(e.effect().getDescriptionId()).append(" · " + e.effect().getDuration() / 20 + " s").withStyle(net.minecraft.ChatFormatting.BLUE));
        }
    }
}
