package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Porta para o Zenith. Com ele instalado, a batalha final e a dele (FbDeluge); sem ele, segue a nossa (FbDivinity).
 * Esta classe nunca cita uma classe do Zenith, para carregar nos dois casos.
 */
final class FbZenith {
    static final boolean ON = ModList.get().isLoaded("zenith");

    /** Em que tique da abertura ela surge dentro do nucleo da esfera, e quando a abertura acaba: o gesto de despertar do Zenith leva 200. */
    static final int ENTER = 60, OPEN_END = ENTER + 202;

    private FbZenith() {}

    static void init() { if (ON) FbDeluge.init(NeoForge.EVENT_BUS); }

    /** Um dos dois ceus em que a luta termina. */
    static boolean sky(Level l) { return ON && l.dimension().location().getNamespace().equals("zenith"); }
    /** Qualquer criatura do Zenith. */
    static boolean ours(Entity e) { return ON && BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getNamespace().equals("zenith"); }
    /** A Divindade, em qualquer das quatro formas. */
    static boolean goddess(Entity e) { return ON && FbDeluge.goddess(e); }
    /** Ela, os Ecos e os reforcos: a forca deles e a da luta, nao a da distancia no mapa. */
    static boolean hers(Entity e) { return ON && (goddess(e) || e.getTags().contains("zenith_host") || e.getTags().contains("zenith_echo") || ours(e) && !(e instanceof net.minecraft.world.entity.Mob m && m.getMaxHealth() >= 150)); }

    /** Ha uma luta em andamento? */
    static boolean busy(ServerLevel l, BlockPos at) { return ON && FbDeluge.busy(l, at); }
    static void open(FbDivinity stage) { FbDeluge.open(stage); }
    static boolean trying(MinecraftServer s) { return ON && FbDeluge.trying(s); }
    static void stop(MinecraftServer s) { FbDeluge.stop(s); }
    static void skip(ServerPlayer p, String to) { FbDeluge.skip(p, to); }
    static boolean expel(ServerPlayer p) { return ON && FbDeluge.expel(p); }
}
