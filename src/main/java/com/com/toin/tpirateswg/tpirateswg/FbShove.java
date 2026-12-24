package com.com.toin.tpirateswg.tpirateswg;

import dev.ryanhcode.sable.Sable;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** O lado de quem empurra: andar contra o casco, olhando para ele, com as maos vazias. */
final class FbShove {
    private static final boolean SABLE = net.neoforged.fml.ModList.get().isLoaded("sable");
    /** 0 a 1, para os bracos se estenderem. */
    static float effort;

    private FbShove() {}

    static void tick(Minecraft mc) {
        boolean on = SABLE && against(mc);
        effort = net.minecraft.util.Mth.approach(effort, on ? 1 : 0, .15f);
    }

    private static boolean against(Minecraft mc) {
        var p = mc.player;
        if (mc.screen != null || p.isPassenger() || p.isShiftKeyDown() || !p.input.hasForwardImpulse() || !p.getMainHandItem().isEmpty()) return false;
        if (!(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return false;
        var ship = Sable.HELPER.getContaining(mc.level, hit.getBlockPos());
        if (ship == null || Sable.HELPER.getTrackingSubLevel(p) == ship) return false;
        var at = Sable.HELPER.projectOutOfSubLevel(mc.level, hit.getLocation());
        if (at.subtract(p.position()).multiply(1, 0, 1).length() > 1.7) return false;
        if (p.tickCount % 2 == 0) FbNet.up("empurra", FbNet.tag("p", hit.getBlockPos().asLong()));
        return true;
    }
}
