package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Conduz localmente o barco, a montaria ou o jogador pelo trilho que o servidor envia a cada tick. */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
public final class SmpVolcanoPathClient {
    private static SmpVolcanoPath target;
    private static int age;
    private static Entity held;

    private SmpVolcanoPathClient() {}

    static void set(SmpVolcanoPath p) {
        target = p;
        age = 0;
    }

    private static Entity mover() {
        var player = Minecraft.getInstance().player;
        return player == null ? null : player.getVehicle() != null ? player.getRootVehicle() : player;
    }

    @SubscribeEvent
    static void pre(ClientTickEvent.Pre event) { apply(); }

    @SubscribeEvent
    static void post(ClientTickEvent.Post event) { apply(); age++; }

    private static void apply() {
        Entity e = mover();
        boolean active = target != null && target.active() && age < 10 && e != null;
        if (!active) {
            if (held != null) {
                held.setNoGravity(false);
                if (target != null) held.setDeltaMovement(target.vx(), target.vy(), target.vz());
                held = null;
            }
            return;
        }
        held = e;
        e.setNoGravity(true);
        e.fallDistance = 0;
        e.setPos(target.x(), target.y(), target.z());
        e.setDeltaMovement(new Vec3(target.vx(), target.vy(), target.vz()));
    }
}
