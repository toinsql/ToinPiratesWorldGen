package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.createbigcannons.cannon_control.contraption.MountedBigCannonContraption;
import rbasamoyai.createbigcannons.cannon_control.contraption.PitchOrientedContraptionEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBehavior;
import rbasamoyai.createbigcannons.cannons.big_cannons.IBigCannonBlockEntity;
import rbasamoyai.createbigcannons.munitions.big_cannon.ProjectileBlock;
import rbasamoyai.createbigcannons.munitions.big_cannon.propellant.BigCannonPropellantBlock;

/** Le a carga do canhao montado. So e carregada com Create Big Cannons presente. */
final class FbCannon {
    private static final java.lang.reflect.Method BALLISTICS = method();

    private FbCannon() {}

    private static java.lang.reflect.Method method() {
        try { var m = Class.forName("rbasamoyai.createbigcannons.munitions.AbstractCannonProjectile").getDeclaredMethod("getBallisticProperties"); m.setAccessible(true); return m; }
        catch (ReflectiveOperationException | RuntimeException e) { return null; }
    }

    /** O canhao mais perto, dentro de 6 blocos e na direcao do olhar. */
    static void trace(ServerPlayer p) {
        PitchOrientedContraptionEntity best = null;
        double near = 36;
        for (var e : p.serverLevel().getAllEntities()) if (e instanceof PitchOrientedContraptionEntity c && c.getContraption() instanceof MountedBigCannonContraption) {
            double d = world(p, c.position()).distanceToSqr(p.position());
            if (d < near) { near = d; best = c; }
        }
        if (best == null) return;
        var cannon = (MountedBigCannonContraption) best.getContraption();
        Direction dir = cannon.initialOrientation();
        BlockPos at = cannon.getStartPos();
        if (dir == null || at == null) return;
        float power = 0;
        var shell = new ArrayList<StructureTemplate.StructureBlockInfo>();
        // Da culatra para a boca, como o disparo de verdade.
        for (int i = 0; i < 64 && cannon.presentBlockEntities.get(at) instanceof IBigCannonBlockEntity be; i++, at = at.relative(dir)) {
            var info = ((BigCannonBehavior) be.cannonBehavior()).block();
            if (info.state().getBlock() instanceof BigCannonPropellantBlock powder && shell.isEmpty()) power += powder.getChargePower(info);
            else if (info.state().getBlock() instanceof ProjectileBlock<?>) shell.add(0, info);
        }
        if (shell.isEmpty()) return;
        double gravity = -.05, drag = .01;
        boolean quadratic = false;
        var block = (ProjectileBlock<?>) shell.get(0).state().getBlock();
        try {
            var ball = block.getProjectile(p.serverLevel(), shell);
            power += ball.addedChargePower();
            if (BALLISTICS != null) { var b = (rbasamoyai.createbigcannons.munitions.config.components.BallisticPropertiesComponent) BALLISTICS.invoke(ball); gravity = b.gravity(); drag = b.drag(); quadratic = b.isQuadraticDrag(); }
        } catch (ReflectiveOperationException | RuntimeException e) { return; }
        if (power <= 0) return;
        var mouth = world(p, best.toGlobalVector(Vec3.atCenterOf(at), 1));
        var ahead = world(p, best.toGlobalVector(Vec3.atCenterOf(at.relative(dir)), 1));
        FbGunner.send(p, mouth, ahead.subtract(mouth).normalize().scale(power), gravity, drag, quadratic);
    }

    private static Vec3 world(ServerPlayer p, Vec3 v) { return dev.ryanhcode.sable.Sable.HELPER.projectOutOfSubLevel(p.level(), v); }
}
