package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** A primeira vez no mar: escolher o que se sabe fazer e acordar na praia. */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class FbArrival {
    /** Duracao da cena inteira, em ticks: descida, escuro e levantar. */
    static final int SCENE = 420;

    /** O teste automatico entra direto, sem escolher funcao. */
    static final boolean QA = System.getenv().keySet().stream().anyMatch(k -> k.startsWith("PIRATES_QA"));

    private FbArrival() {}

    static void init() { FbNet.onServer("acordei", (p, t) -> finish(p)); }

    /** Lugar livre na areia, longe de quem ja esta la. Calculado antes de a pessoa aparecer. */
    static BlockPos free(ServerLevel level, BlockPos beach, int order) {
        for (int k = order; k < order + 90; k++) {
            double a = k * 2.39996, r = 1.9 * Math.sqrt(k);
            int x = beach.getX() + (int) Math.round(r * Math.cos(a)), z = beach.getZ() + (int) Math.round(r * Math.sin(a));
            level.getChunk(x >> 4, z >> 4);
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            var at = new BlockPos(x, y, z);
            if (y <= level.getSeaLevel() || Math.abs(y - beach.getY()) > 4 || !level.getBlockState(at.below()).isFaceSturdy(level, at.below(), Direction.UP)) continue;
            if (!level.isEmptyBlock(at) || !level.isEmptyBlock(at.above()) || !level.getEntitiesOfClass(ServerPlayer.class, new AABB(at).inflate(1.6)).isEmpty()) continue;
            return at;
        }
        return beach;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST) static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !SmpNpcs.smp(p.level())) return;
        var me = FbPerson.of(p);
        if (me.d.getLong("acordando") != 0) finish(p);
        if (!FbLogin.waiting(p)) greet(p);
    }

    static void greet(ServerPlayer p) { if (!FbPerson.of(p).chosen() && !QA && SmpNpcs.smp(p.level())) FbNet.send(p, "escolher", new CompoundTag()); }

    /** Depois da escolha. Quem ja jogava so fecha a tela. */
    static void wake(ServerPlayer p) {
        var me = FbPerson.of(p);
        if (me.d.getBoolean("acordou")) return;
        me.d.putBoolean("acordou", true);
        if (!p.onGround() || p.isInWater() || p.isPassenger() || FbShips.on(p) != null) { me.touch(false); return; }
        me.d.putLong("acordando", p.level().getGameTime() + SCENE + 60);
        me.touch(false);
        FbHorizon.modify(p, Attributes.MOVEMENT_SPEED, "acordando", -1, Operation.ADD_MULTIPLIED_TOTAL);
        FbHorizon.modify(p, Attributes.JUMP_STRENGTH, "acordando", -1, Operation.ADD_MULTIPLIED_TOTAL);
        FbNet.send(p, "acordar", FbNet.tag("t", SCENE));
        FbNet.near(p, "gesto", FbNet.tag("id", p.getUUID(), "g", "deitado", "t", SCENE - 60));
        FbHorizon.note(p, FbPerson.Path.EXPLORADOR, "Acordei com areia na boca. Não lembro do nome do navio.");
    }

    private static void finish(ServerPlayer p) {
        var me = FbPerson.of(p);
        if (!me.d.contains("acordando")) return;
        me.d.remove("acordando");
        me.touch(false);
        FbHorizon.modify(p, Attributes.MOVEMENT_SPEED, "acordando", 0, Operation.ADD_MULTIPLIED_TOTAL);
        FbHorizon.modify(p, Attributes.JUMP_STRENGTH, "acordando", 0, Operation.ADD_MULTIPLIED_TOTAL);
        FbNet.send(p, "historia", FbNet.tag("n", FbCrew.STORY.get(0).nome(), "h", FbCrew.STORY.get(0).historia()));
    }

    private static boolean busy(ServerPlayer p) { var me = FbPerson.of(p); return me.d.contains("acordando") || !QA && !me.chosen() && SmpNpcs.smp(p.level()) && !p.isCreative(); }

    @SubscribeEvent static void tick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer p && p.tickCount % 20 == 0 && FbPerson.of(p).d.contains("acordando") && p.level().getGameTime() > FbPerson.of(p).d.getLong("acordando")) finish(p);
    }

    /** Ninguem morre escolhendo a funcao nem desacordado na praia. */
    @SubscribeEvent static void safe(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && busy(p) && !event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) event.setCanceled(true);
    }
}
