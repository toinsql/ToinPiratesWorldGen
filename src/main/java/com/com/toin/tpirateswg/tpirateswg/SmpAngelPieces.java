package com.com.toin.tpirateswg.tpirateswg;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.item.ItemExpireEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/** Real Angel Piece items, world-level uniqueness tracking, and Ignis/Afrodite Boss drops. */
@EventBusSubscriber(modid = tpirateswg.MODID)
public final class SmpAngelPieces {
    static final String TAG_BOSS_IGNIS = "tpirateswg_boss_ignis";
    static final String TAG_BOSS_AFRODITE = "tpirateswg_boss_afrodite";

    public enum Piece {
        SILENCIO("asa_do_silencio", "Asa do Silêncio", "Polo Américio · Santuário da Asa Norte", "santuario_da_asa_norte"),
        RUINA("asa_da_ruina", "Asa da Ruína", "Polo Selênio · Santuário da Asa Sul", "santuario_da_asa_sul"),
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
            lines.add(Component.literal("Imune ao fogo e à lava. Reúna as 4 na Prisão da Divindade.").withStyle(ChatFormatting.GRAY));
        }
    }

    public static final class Data extends SavedData {
        private static final String NAME = "tpirateswg_angel_pieces";
        private final Map<String, String> holders = new HashMap<>(); // piece.id -> "shrine" or player name

        public static Data get(ServerLevel level) {
            var overworld = level.getServer().overworld();
            return overworld.getDataStorage().computeIfAbsent(
                    new Factory<>(Data::new, Data::load), NAME);
        }

        private static Data load(CompoundTag tag, HolderLookup.Provider provider) {
            var d = new Data();
            var map = tag.getCompound("holders");
            for (var k : map.getAllKeys()) d.holders.put(k, map.getString(k));
            return d;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
            var map = new CompoundTag();
            holders.forEach(map::putString);
            tag.put("holders", map);
            return tag;
        }

        public String status(Piece p) {
            return holders.getOrDefault(p.id, "no santuário");
        }

        public void markClaimed(Piece p, String who) {
            holders.put(p.id, who);
            setDirty();
        }

        public void markReturned(Piece p) {
            holders.put(p.id, "no santuário");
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
