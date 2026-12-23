package com.com.toin.tpirateswg.tpirateswg;

import java.util.EnumSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;

/**
 * Longe do reino o inimigo pensa melhor, sem ganhar vida: chama quem esta perto, cerca pelos lados
 * e recua para junto dos outros quando esta quase caindo. O grau do mar decide o que ele ja sabe.
 */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class FbPack {
    static final double CALL = 1.5, FLANK = 3, RETREAT = 5;

    private FbPack() {}

    static double grade(ServerLevel level, int x, int z) {
        return level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator g && g.naturalBiomes().chart() != null ? g.naturalBiomes().chart().grade(x, z) : 0;
    }

    @SubscribeEvent static void join(EntityJoinLevelEvent e) {
        if (!(e.getLevel() instanceof ServerLevel level) || !(e.getEntity() instanceof PathfinderMob m) || !(m instanceof Enemy) || m instanceof Creeper || FbBounty.boss(m)) return;
        // So quem luta corpo a corpo pelas regras do jogo; quem tem cerebro proprio fica como o mod fez.
        if (m.goalSelector.getAvailableGoals().stream().noneMatch(g -> g.getGoal() instanceof MeleeAttackGoal)) return;
        double grade = grade(level, m.getBlockX(), m.getBlockZ());
        if (grade >= FLANK) m.goalSelector.addGoal(0, new Circle(m));
        if (grade >= RETREAT) m.goalSelector.addGoal(0, new Regroup(m));
    }

    /** Quem ve primeiro avisa os da mesma especie. Quem foi avisado nao repassa, para a ilha inteira nao acordar. */
    private static boolean calling;
    @SubscribeEvent static void spotted(LivingChangeTargetEvent e) {
        if (calling || !(e.getEntity() instanceof PathfinderMob m) || !(m instanceof Enemy) || !(m.level() instanceof ServerLevel level) || !(e.getNewAboutToBeSetTarget() instanceof Player p) || m.getTarget() == p || FbBounty.boss(m)) return;
        double grade = grade(level, m.getBlockX(), m.getBlockZ());
        if (grade < CALL) return;
        calling = true;
        try {
            int n = 0;
            for (var o : level.getEntitiesOfClass(PathfinderMob.class, m.getBoundingBox().inflate(7 + grade * 1.5, 5, 7 + grade * 1.5), o -> o != m && o.getType() == m.getType() && o.getTarget() == null)) {
                if (!o.canAttack(p)) continue;
                o.setTarget(p);
                if (++n >= 2 + grade / 2) break;
            }
        } finally { calling = false; }
    }

    /** Vai para o lado do alvo enquanto um companheiro segura a frente. */
    private static final class Circle extends Goal {
        private final PathfinderMob m;
        private int left, rest;
        Circle(PathfinderMob m) { this.m = m; setFlags(EnumSet.of(Flag.MOVE)); }

        private boolean far(LivingEntity t) { double d = m.distanceToSqr(t); return d > 20 && d < 400; }

        @Override public boolean canUse() {
            var t = m.getTarget();
            if (t == null || !t.isAlive() || m.tickCount < rest || !far(t) || !m.onGround()) return false;
            rest = m.tickCount + 20;
            double mine = m.distanceToSqr(t);
            return m.level().getEntitiesOfClass(PathfinderMob.class, t.getBoundingBox().inflate(12, 5, 12), o -> o != m && o.getTarget() == t && o.distanceToSqr(t) < mine).size() > 0;
        }
        @Override public boolean canContinueToUse() { var t = m.getTarget(); return t != null && t.isAlive() && left > 0 && far(t); }
        @Override public void start() { left = 70; go(); }
        @Override public void stop() { rest = m.tickCount + 60; m.getNavigation().stop(); }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void tick() {
            left--;
            var t = m.getTarget();
            if (t == null) return;
            m.getLookControl().setLookAt(t, 30, 30);
            if (left % 10 == 0) go();
        }
        private void go() {
            var t = m.getTarget();
            if (t == null) return;
            var look = Vec3.directionFromRotation(0, t.getYRot());
            float side = (float) Math.toRadians((m.getId() & 1) == 0 ? 105 : -105);
            var to = t.position().add(look.yRot(side).scale(4));
            if (!m.getNavigation().moveTo(to.x, to.y, to.z, 1.12)) left = 0;
        }
    }

    /** Uma vez por luta: machucado, volta ate os companheiros e retorna com eles. */
    private static final class Regroup extends Goal {
        private final PathfinderMob m;
        private int left;
        private boolean used;
        private PathfinderMob mate;
        Regroup(PathfinderMob m) { this.m = m; setFlags(EnumSet.of(Flag.MOVE)); }

        @Override public boolean canUse() {
            var t = m.getTarget();
            if (used || t == null || m.getHealth() > m.getMaxHealth() * .35f || m.distanceToSqr(t) > 100) return false;
            used = true;
            double best = 9;
            for (var o : m.level().getEntitiesOfClass(PathfinderMob.class, m.getBoundingBox().inflate(16, 6, 16), o -> o != m && o.getType() == m.getType())) {
                double d = o.distanceToSqr(t);
                if (d > best) { best = d; mate = o; }
            }
            return mate != null;
        }
        @Override public boolean canContinueToUse() { return left > 0 && mate != null && mate.isAlive() && m.distanceToSqr(mate) > 4; }
        @Override public void start() { left = 80; m.getNavigation().moveTo(mate, 1.25); }
        @Override public void stop() { mate = null; m.getNavigation().stop(); }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void tick() { if (--left % 15 == 0) m.getNavigation().moveTo(mate, 1.25); }
    }
}
