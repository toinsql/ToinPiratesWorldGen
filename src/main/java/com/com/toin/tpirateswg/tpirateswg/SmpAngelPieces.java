package com.com.toin.tpirateswg.tpirateswg;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.item.ItemExpireEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Real Angel Piece items, world-level uniqueness tracking, Boss drops, and cooperative Celestial Blessing. */
@EventBusSubscriber(modid = tpirateswg.MODID)
public final class SmpAngelPieces {
    static final String TAG_BOSS_SILENCIO = "tpirateswg_boss_silencio";
    static final String TAG_BOSS_RUINA = "tpirateswg_boss_ruina";
    static final String TAG_BOSS_IGNIS = "tpirateswg_boss_ignis";
    static final String TAG_BOSS_AFRODITE = "tpirateswg_boss_afrodite";

    public enum Piece {
        SILENCIO("asa_do_silencio", "Asa do Silêncio", "Polo Américio · Santuário da Asa Norte", "santuario_da_asa_norte"),
        RUINA("asa_da_ruina", "Asa da Ruína", "Polo Selênio · fim das Far Islands", "far_islands"),
        ASCENSAO("asa_da_ascensao", "Asa da Ascensão", "Afrodite · Ilha do Deus de Afrodite", "ilha_do_deus_de_afrodite"),
        CINZAS("asa_das_cinzas", "Asa das Cinzas", "Núcleo do Inferno · Arena de Ignis", "trono_do_nucleo");

        public final String id, label, origin, siteId;
        Piece(String id, String label, String origin, String siteId) {
            this.id = id; this.label = label; this.origin = origin; this.siteId = siteId;
        }

        public Item item() {
            return switch (this) {
                case SILENCIO -> ModRegistries.ASA_DO_SILENCIO.get();
                case RUINA -> ModRegistries.ASA_DA_RUINA.get();
                case ASCENSAO -> ModRegistries.ASA_DA_ASCENSAO.get();
                case CINZAS -> ModRegistries.ASA_DAS_CINZAS.get();
            };
        }

        public static Piece byId(String s) {
            for (var p : values()) if (p.id.equalsIgnoreCase(s) || p.name().equalsIgnoreCase(s)) return p;
            return null;
        }

        public static Piece byItem(Item item) {
            for (var p : values()) if (p.item() == item) return p;
            return null;
        }
    }

    public static final class AngelPieceItem extends Item {
        private final Piece piece;
        public AngelPieceItem(Piece piece) {
            super(new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC));
            this.piece = piece;
        }

        @Override
        public boolean isFoil(ItemStack stack) {
            return true;
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> lines, TooltipFlag flag) {
            lines.add(Component.literal("Angel Piece · Relíquia Única do SMP").withStyle(ChatFormatting.GOLD));
            lines.add(Component.literal("Origem: " + piece.origin).withStyle(ChatFormatting.AQUA));
            lines.add(Component.literal("Imune ao fogo e à lava. Encaixe nos pedestais da Prisão da Divindade.").withStyle(ChatFormatting.GRAY));
        }
    }

    public static final class Data extends SavedData {
        private static final String NAME = "tpirateswg_angel_pieces";
        private final Map<String, String> holders = new HashMap<>(); // piece.id -> status
        private final Set<String> socketed = new HashSet<>();
        private boolean celestialBlessing;

        public static Data get(ServerLevel level) {
            var overworld = level.getServer().overworld();
            return overworld.getDataStorage().computeIfAbsent(
                    new Factory<>(Data::new, Data::load), NAME);
        }

        private static Data load(CompoundTag tag, HolderLookup.Provider provider) {
            var d = new Data();
            var map = tag.getCompound("holders");
            for (var k : map.getAllKeys()) d.holders.put(k, map.getString(k));
            var list = tag.getList("socketed", Tag.TAG_STRING);
            for (int i = 0; i < list.size(); i++) d.socketed.add(list.getString(i));
            d.celestialBlessing = tag.getBoolean("celestialBlessing");
            return d;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
            var map = new CompoundTag();
            holders.forEach(map::putString);
            tag.put("holders", map);
            var list = new ListTag();
            for (var s : socketed) list.add(StringTag.valueOf(s));
            tag.put("socketed", list);
            tag.putBoolean("celestialBlessing", celestialBlessing);
            return tag;
        }

        public String status(Piece p) {
            if (socketed.contains(p.id)) return "encaixada na Prisão da Divindade";
            return holders.getOrDefault(p.id, "no santuário");
        }

        public boolean isSocketed(Piece p) {
            return socketed.contains(p.id);
        }

        public int socketedCount() {
            return socketed.size();
        }

        public boolean isCelestialBlessingActive() {
            return celestialBlessing;
        }

        public void markClaimed(Piece p, String who) {
            holders.put(p.id, who);
            setDirty();
        }

        public void markReturned(Piece p) {
            socketed.remove(p.id);
            holders.put(p.id, "no santuário");
            setDirty();
        }

        public boolean socket(Piece p, String who) {
            if (!socketed.add(p.id)) return false;
            holders.put(p.id, "encaixada por " + who);
            if (socketed.size() >= Piece.values().length) celestialBlessing = true;
            setDirty();
            return true;
        }

        public void resetAll() {
            holders.clear();
            socketed.clear();
            celestialBlessing = false;
            setDirty();
        }
    }

    @SubscribeEvent
    static void onBossDeath(LivingDeathEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level)) return;
        var entity = event.getEntity();
        var key = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        Piece drop = null;

        boolean isCoreIgnis = entity.getTags().contains(TAG_BOSS_IGNIS)
                || (key != null && key.equals(ResourceLocation.parse("cataclysm:ignis"))
                && level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator gen
                && gen.naturalBiomes().chart() != null
                && gen.naturalBiomes().chart().regionAt(entity.getBlockX(), entity.getBlockZ()) == 12);

        if (isCoreIgnis) {
            drop = Piece.CINZAS;
        } else if (entity.getTags().contains(TAG_BOSS_AFRODITE)) {
            drop = Piece.ASCENSAO;
        } else if (entity.getTags().contains(TAG_BOSS_SILENCIO)) {
            drop = Piece.SILENCIO;
        } else if (entity.getTags().contains(TAG_BOSS_RUINA)) {
            drop = Piece.RUINA;
        }
        if (drop == null) return;

        var data = Data.get(level);
        var stack = new ItemStack(drop.item());
        var pos = entity.position();
        var dropped = new ItemEntity(level, pos.x, pos.y + 1.0, pos.z, stack);
        dropped.setGlowingTag(true);
        dropped.setInvulnerable(true);
        dropped.setUnlimitedLifetime();
        level.addFreshEntity(dropped);

        String killer = event.getSource().getEntity() instanceof ServerPlayer sp ? sp.getGameProfile().getName() : "um aventureiro";
        data.markClaimed(drop, "conquistada por " + killer);
        level.playSound(null, entity.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.MASTER, 1.5f, 1.0f);
        level.getServer().getPlayerList().broadcastSystemMessage(
                Component.literal("§6✦ [ANGEL PIECE] §e" + drop.label + " §ffoi liberada por §b" + killer + "§f!"), false);
        if (event.getSource().getEntity() instanceof ServerPlayer sp) {
            sp.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 600, 0));
        }
    }

    @SubscribeEvent
    static void onPedestalInteract(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof ServerPlayer player)) return;
        if (!(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator gen)) return;
        var chart = gen.naturalBiomes().chart();
        if (chart == null) return;
        var prison = chart.findSite("prisao_da_divindade");
        if (prison == null) return;

        var pos = event.getPos();
        if (Math.hypot(pos.getX() - prison.island().x(), pos.getZ() - prison.island().z()) > 26.0) return;
        var st = level.getBlockState(pos);
        boolean isPedestal = st.is(Blocks.BLUE_ICE) || st.is(Blocks.EMERALD_BLOCK) || st.is(Blocks.AMETHYST_BLOCK)
                || st.is(Blocks.MAGMA_BLOCK) || st.is(Blocks.END_ROD) || st.is(Blocks.GOLD_BLOCK)
                || st.is(Blocks.QUARTZ_PILLAR) || st.is(Blocks.BEACON);
        if (!isPedestal) return;

        var data = Data.get(level);
        var held = player.getMainHandItem();
        var piece = Piece.byItem(held.getItem());
        if (piece == null) {
            // Quatro asas no lugar e maos vazias: chama a Divindade de novo.
            if (data.isCelestialBlessingActive() && held.isEmpty()) { event.setCanceled(true); String why = FbDivinity.wake(level, pos, prison.island().x(), prison.island().z()); if (why != null) FbRoles.tell(player, why); return; }
            player.sendSystemMessage(Component.literal(data.isCelestialBlessingActive()
                    ? "§6✦ A Bênção Celestial já foi desperta na Prisão da Divindade (4/4)!"
                    : "§e✦ Prisão da Divindade: §b" + data.socketedCount() + "/4 §eAngel Pieces encaixadas. Segure uma Angel Piece e clique no pedestal."));
            return;
        }

        if (data.isSocketed(piece)) {
            player.sendSystemMessage(Component.literal("§e" + piece.label + " já está encaixada em seu pedestal!"));
            return;
        }

        if (!player.isCreative()) held.shrink(1);
        data.socket(piece, player.getGameProfile().getName());
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);

        var beaconPos = st.is(Blocks.END_ROD) ? pos : pos.above();
        level.setBlockAndUpdate(beaconPos, Blocks.BEACON.defaultBlockState());
        level.sendParticles(ParticleTypes.END_ROD, beaconPos.getX() + 0.5, beaconPos.getY() + 1.2, beaconPos.getZ() + 0.5,
                40, 0.8, 1.5, 0.8, 0.06);
        level.playSound(null, beaconPos, SoundEvents.BEACON_ACTIVATE, SoundSource.MASTER, 1.4f, 1.15f);
        spawnVisualBolt(level, beaconPos);

        int count = data.socketedCount();
        level.getServer().getPlayerList().broadcastSystemMessage(
                Component.literal("§6✦ [PRISÃO DA DIVINDADE] §b" + player.getGameProfile().getName()
                        + " §fencaixou §e" + piece.label + " §7(" + count + "/4)§f!"), false);

        if (data.isCelestialBlessingActive()) {
            triggerCelestialBlessing(level, prison.island().x(), pos.getY(), prison.island().z());
            FbCrew.mark(player, "pedestais", 4);
            FbDivinity.wake(level, pos, prison.island().x(), prison.island().z());
        } else FbCrew.mark(player, "pedestais", data.socketedCount());
    }

    private static void triggerCelestialBlessing(ServerLevel level, int cx, int baseY, int cz) {
        // Unseal the floating obsidian prison cage into radiant gold & sea lanterns
        var m = new BlockPos.MutableBlockPos();
        for (int dx = -8; dx <= 8; dx++) {
            for (int dy = 2; dy <= 22; dy++) {
                for (int dz = -8; dz <= 8; dz++) {
                    var s = level.getBlockState(m.set(cx + dx, baseY + dy, cz + dz));
                    if (s.is(Blocks.OBSIDIAN) || s.is(Blocks.CRYING_OBSIDIAN)) {
                        level.setBlockAndUpdate(m, ((dx + dy + dz) & 3) == 0
                                ? Blocks.SEA_LANTERN.defaultBlockState()
                                : Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
        for (int[] off : new int[][]{{0, -8}, {0, 8}, {8, 0}, {-8, 0}}) {
            spawnVisualBolt(level, new BlockPos(cx + off[0], baseY + 2, cz + off[1]));
        }
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, cx + 0.5, baseY + 10, cz + 0.5,
                160, 5.0, 5.0, 5.0, 0.2);
        level.playSound(null, new BlockPos(cx, baseY + 6, cz), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.MASTER, 2.0f, 1.0f);
        level.playSound(null, new BlockPos(cx, baseY + 6, cz), SoundEvents.BEACON_POWER_SELECT, SoundSource.MASTER, 2.0f, 1.0f);
        level.getServer().getPlayerList().broadcastSystemMessage(Component.literal(
                "§6✦✦✦ [BÊNÇÃO CELESTIAL ATIVADA!] §eAs 4 Angel Pieces libertaram a Prisão da Divindade! "
                        + "Todos os navegadores receberam a Bênção Celestial! ✦✦✦"), false);
        for (var p : level.getServer().getPlayerList().getPlayers()) {
            grantBlessingAura(p, true);
        }
    }

    @SubscribeEvent
    static void onBlessingTick(ServerTickEvent.Post event) {
        var overworld = event.getServer().getLevel(Level.OVERWORLD);
        if (overworld == null || (overworld.getGameTime() % 200L) != 0L) return;
        var data = Data.get(overworld);
        if (!data.isCelestialBlessingActive()) return;
        for (var p : event.getServer().getPlayerList().getPlayers()) {
            if (!p.isSpectator() && p.isAlive()) grantBlessingAura(p, false);
        }
    }

    private static void grantBlessingAura(ServerPlayer player, boolean burst) {
        int dur = burst ? 2400 : 260;
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, dur, 0, true, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.HERO_OF_THE_VILLAGE, dur, 0, true, false, true));
        if (player.isInWater()) {
            player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, dur, 0, true, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.CONDUIT_POWER, dur, 0, true, false, true));
        }
        if (burst) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 2400, 0, true, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 2400, 1, true, false, true));
        }
    }

    private static void spawnVisualBolt(ServerLevel level, BlockPos pos) {
        var bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            bolt.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
        }
    }

    @SubscribeEvent
    static void onItemExpire(ItemExpireEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level)) return;
        var piece = Piece.byItem(event.getEntity().getItem().getItem());
        if (piece == null) return;
        Data.get(level).markReturned(piece);
        level.getServer().getPlayerList().broadcastSystemMessage(
                Component.literal("§6✦ [ANGEL PIECE] §e" + piece.label + " §fretornou ao seu santuário (" + piece.origin + ")."), false);
    }

    static BlockPos locate(ServerLevel level, Piece p) {
        if (!(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator gen)) return null;
        var chart = gen.naturalBiomes().chart();
        if (chart == null) return null;
        if (p == Piece.CINZAS) return new BlockPos(chart.hellCoreX, 74, chart.hellCoreZ);
        var site = chart.findSite(p.siteId);
        return site == null ? null : new BlockPos(site.island().x(), p == Piece.ASCENSAO ? 146 : 75, site.island().z());
    }
}
