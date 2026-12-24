package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** Vida de quem mora na ilha: cada um tem um teto, volta para ele de noite e na chuva, para na beira do cais e sabe sair da agua. */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class SmpHomes {
    private static final String HOME = "fb_casa", WET = "fb_molhado", LOOKED = "fb_procura";

    private SmpHomes() {}

    private static boolean lives(Mob m) { return m instanceof AbstractVillager && !(m instanceof net.minecraft.world.entity.npc.WanderingTrader) || m instanceof FbGuard; }

    @SubscribeEvent static void join(EntityJoinLevelEvent e) {
        if (e.getLevel().isClientSide || !(e.getEntity() instanceof PathfinderMob m) || !lives(m)) return;
        m.setPathfindingMalus(PathType.WATER_BORDER, 24);
    }

    @SubscribeEvent static void live(EntityTickEvent.Post e) {
        if (!(e.getEntity() instanceof PathfinderMob m) || !(m.level() instanceof ServerLevel level) || !lives(m) || !m.isAlive() || m.isPassenger()) return;
        if (m.isInWater()) { swim(level, m); return; }
        if (m.onGround()) {
            m.getPersistentData().remove(WET);
            edge(level, m);
        }
        int beat = m.tickCount + m.getId() * 7;
        if (beat % 20 != 0 || !SmpNpcs.smp(level)) return;
        m.setPathfindingMalus(PathType.WATER, -1);
        if (beat % 200 == 0) dock(level, m.blockPosition());
        if (m instanceof FbGuard || m instanceof SmpNpcEntity who && (who.role().staff() || who.role() == SmpNpcEntity.Role.PEQUENINO) || m.getTags().contains("tpirateswg_baratie") || m.isSleeping() || m instanceof AbstractVillager v && v.isTrading()) return;
        var home = home(level, m, beat);
        if (home == null) return;
        long hour = level.getDayTime() % 24000;
        boolean night = hour > 12600 && hour < 23400, rain = rain(level, m.position());
        if (!night && !rain) { if (m instanceof SmpNpcEntity npc) npc.outside(); return; }
        // Quem tem cama usa a rotina do jogo de noite; na chuva todos correm para dentro.
        if (night && m instanceof Villager v && v.getBrain().hasMemoryValue(MemoryModuleType.HOME)) return;
        if (m instanceof SmpNpcEntity npc) npc.inside(home);
        double d = m.position().distanceTo(home.getBottomCenter());
        float pace = rain && !night ? .75f : .55f;
        if (m instanceof Villager v) {
            if (d > .9) v.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(home, pace, 0));
            else { v.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET); v.getNavigation().stop(); }
        } else if (d > .9) m.getNavigation().moveTo(home.getX() + .5, home.getY(), home.getZ() + .5, pace);
        // Longe demais para o caminho do jogo, e ninguem olhando: chega de uma vez.
        // Parado na soleira, com um movel ou degrau no caminho: da o ultimo passo para dentro.
        if (d > .9 && d < 8 && beat % 100 == 0 && !roofed(level, m.blockPosition()) && level.getNearestPlayer(m, 6) == null) m.teleportTo(home.getX() + .5, home.getY(), home.getZ() + .5);
        if (d > 48 && beat % 400 == 0 && level.getNearestPlayer(m, 40) == null) m.teleportTo(home.getX() + .5, home.getY(), home.getZ() + .5);
    }

    private static boolean rain(ServerLevel level, Vec3 at) {
        return SmpClimate.wet(level, BlockPos.containing(at));
    }

    /** Quantos moradores, quantos com casa, quantos debaixo de teto e quantos na agua. */
    static String census(ServerLevel level, Vec3 at) {
        int all = 0, housed = 0, in = 0, wet = 0, abed = 0;
        double far = 0;
        for (var m : level.getEntitiesOfClass(PathfinderMob.class, new AABB(at, at).inflate(140, 90, 140), x -> x instanceof AbstractVillager && lives(x))) {
            all++;
            boolean own = m.getPersistentData().contains(HOME);
            if (own) { housed++; far += m.position().distanceTo(BlockPos.of(m.getPersistentData().getLong(HOME)).getBottomCenter()); }
            if (roofed(level, m.blockPosition()) || m.isSleeping()) in++;
            if (m.isInWater()) wet++;
            if (m.isSleeping()) abed++;
        }
        return "moradores " + all + " com casa " + housed + " sob teto " + in + " dormindo " + abed + " na agua " + wet + " distancia media de casa " + (housed == 0 ? 0 : Math.round(far / housed));
    }

    // ---- Casa ----------------------------------------------------------------------------------------------

    private static BlockPos home(ServerLevel level, PathfinderMob m, int beat) {
        var data = m.getPersistentData();
        if (data.contains(HOME)) {
            var at = BlockPos.of(data.getLong(HOME));
            if (beat % 1200 != 0 || !level.isLoaded(at) || roofed(level, at)) return at;
            data.remove(HOME);
        }
        int tried = data.getInt(LOOKED);
        if (tried > 60 && beat % 1200 != 0) return null;
        data.putInt(LOOKED, tried + 1);
        var rng = m.getRandom();
        int reach = 8 + Math.min(26, tried);
        BlockPos best = null;
        double score = -1;
        for (int n = 0; n < 10; n++) {
            var at = BlockPos.containing(m.getX() + (rng.nextDouble() - .5) * 2 * reach, m.getY() + rng.nextInt(9) - 4, m.getZ() + (rng.nextDouble() - .5) * 2 * reach);
            for (int k = 0; k < 5 && level.isLoaded(at) && level.getBlockState(at.below()).getCollisionShape(level, at.below()).isEmpty(); k++) at = at.below();
            if (!level.isLoaded(at) || !roofed(level, at)) continue;
            var spot = at;
            if (level.getEntitiesOfClass(AbstractVillager.class, new AABB(at).inflate(20), v -> v != m && v.getPersistentData().contains(HOME) && BlockPos.of(v.getPersistentData().getLong(HOME)).distManhattan(spot) < 4).size() > 1) continue;
            double s = walls(level, at) * 2 - Math.sqrt(at.distSqr(m.blockPosition())) * .06;
            if (s > score) { score = s; best = at.immutable(); }
        }
        if (best == null || score < 3) return null;
        data.putLong(HOME, best.asLong());
        return best;
    }

    /** Chao firme, espaco para o corpo e telhado feito por gente. */
    private static boolean roofed(ServerLevel level, BlockPos at) {
        if (!level.getBlockState(at.below()).isFaceSturdy(level, at.below(), Direction.UP) || !level.getFluidState(at).isEmpty()) return false;
        if (!level.getBlockState(at).getCollisionShape(level, at).isEmpty() || !level.getBlockState(at.above()).getCollisionShape(level, at.above()).isEmpty()) return false;
        if (level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at.getX(), at.getZ()) <= at.getY() + 2) return false;
        for (int y = 2; y <= 9; y++) {
            var s = level.getBlockState(at.above(y));
            if (s.isAir()) continue;
            return !s.is(BlockTags.LEAVES) && !s.is(BlockTags.BASE_STONE_OVERWORLD) && !s.is(BlockTags.DIRT) && !s.is(BlockTags.SAND) && s.getFluidState().isEmpty();
        }
        return false;
    }

    private static int walls(ServerLevel level, BlockPos at) {
        int n = 0;
        for (var d : Direction.Plane.HORIZONTAL) for (int i = 1; i <= 7; i++) if (!level.getBlockState(at.relative(d, i).above()).getCollisionShape(level, at.relative(d, i).above()).isEmpty()) { n++; break; }
        return n;
    }

    // ---- Beira do cais --------------------------------------------------------------------------------------

    private static boolean floor(ServerLevel level, BlockPos p) { return !level.getBlockState(p).getCollisionShape(level, p).isEmpty(); }

    /** Agua logo abaixo, sem chao no caminho. */
    private static boolean overWater(ServerLevel level, double x, double y, double z) {
        var p = BlockPos.containing(x, y - .1, z);
        for (int i = 0; i < 6; i++, p = p.below()) {
            if (!level.isLoaded(p)) return false;
            if (!level.getFluidState(p).isEmpty()) return true;
            if (floor(level, p)) return false;
        }
        return false;
    }

    /** Como quem anda agachado: na beirada o passo para, em vez de cair. */
    private static void edge(ServerLevel level, PathfinderMob m) {
        var v = m.getDeltaMovement();
        if (v.horizontalDistanceSqr() < 1e-4) return;
        double side = m.getBbWidth() / 2 + .12, x = v.x, z = v.z;
        if (Math.abs(x) > 1e-3 && overWater(level, m.getX() + x * 2 + Math.signum(x) * side, m.getY(), m.getZ())) x = 0;
        if (Math.abs(z) > 1e-3 && overWater(level, m.getX(), m.getY(), m.getZ() + z * 2 + Math.signum(z) * side)) z = 0;
        if (x == v.x && z == v.z) return;
        m.setDeltaMovement(x, v.y, z);
        if (m.getNavigation().isInProgress() && m.tickCount % 10 == 0) m.getNavigation().recomputePath();
    }

    private static void swim(ServerLevel level, PathfinderMob m) {
        var data = m.getPersistentData();
        int wet = data.getInt(WET) + 1;
        data.putInt(WET, wet);
        if (wet == 1) m.setPathfindingMalus(PathType.WATER, 4);
        if (wet % 10 == 5) {
            var out = shore(level, m.blockPosition());
            if (out != null) data.putLong("fb_margem", out.asLong()); else data.remove("fb_margem");
        }
        if (data.contains("fb_margem")) {
            var to = BlockPos.of(data.getLong("fb_margem"));
            var way = to.getBottomCenter().subtract(m.position());
            var flat = new Vec3(way.x, 0, way.z);
            if (flat.lengthSqr() > .02) flat = flat.normalize().scale(.09);
            boolean up = m.onClimbable() || flat.lengthSqr() > 0 && m.horizontalCollision && way.y > 0;
            m.setDeltaMovement(m.getDeltaMovement().x * .6 + flat.x, up ? .22 : Math.max(m.getDeltaMovement().y, .03), m.getDeltaMovement().z * .6 + flat.z);
        }
        // Ninguem fica boiando para sempre.
        if (wet > 500) {
            var to = data.contains(HOME) ? BlockPos.of(data.getLong(HOME)) : shore(level, m.blockPosition());
            if (to != null && level.isLoaded(to)) m.teleportTo(to.getX() + .5, to.getY(), to.getZ() + .5);
            data.putInt(WET, 0);
        }
    }

    /** Margem seca mais perto; se for um cais alto, a escada dele, que e posta na hora se faltar. */
    private static BlockPos shore(ServerLevel level, BlockPos from) {
        BlockPos best = null, wall = null;
        double near = 1e9, close = 1e9;
        int top = from.getY();
        while (top < from.getY() + 5 && !level.getFluidState(new BlockPos(from.getX(), top, from.getZ())).isEmpty()) top++;
        for (int dx = -9; dx <= 9; dx++) for (int dz = -9; dz <= 9; dz++) {
            double d = dx * dx + dz * dz;
            for (int y = top - 1; y <= top + 5; y++) {
                var p = new BlockPos(from.getX() + dx, y, from.getZ() + dz);
                if (!level.isLoaded(p) || !floor(level, p.below()) || !level.getFluidState(p).isEmpty() || floor(level, p) || floor(level, p.above())) continue;
                if (y <= top) { if (d < near) { near = d; best = p; } }
                else if (d < close) { close = d; wall = p; }
                break;
            }
        }
        if (best != null && near <= Math.max(16, close)) return best;
        if (wall != null) { var step = ladder(level, wall); if (step != null) return step; }
        return best;
    }

    /** Cais por perto sem escada ganha uma, na estaca ou na parede que ja existe. */
    private static void dock(ServerLevel level, BlockPos from) {
        for (int n = 0; n < 12; n++) {
            var p = from.offset(level.random.nextInt(17) - 8, 0, level.random.nextInt(17) - 8);
            if (!level.isLoaded(p) || !floor(level, p.below()) || floor(level, p)) continue;
            if (ladder(level, p) != null) return;
        }
    }

    private static BlockPos ladder(ServerLevel level, BlockPos deck) {
        var under = deck.below();
        // So madeira e pedra trabalhada: barranco natural fica como e.
        var made = level.getBlockState(under);
        if (!made.is(BlockTags.PLANKS) && !made.is(BlockTags.WOODEN_SLABS) && !made.is(BlockTags.WOODEN_STAIRS) && !made.is(BlockTags.LOGS) && !made.is(BlockTags.STONE_BRICKS) && !made.is(Blocks.COBBLESTONE)) return null;
        for (int i = -12; i <= 12; i++) for (int k = -12; k <= 12; k++) for (int y = 0; y < 3; y++) if (level.isLoaded(under.offset(i, -y, k)) && level.getBlockState(under.offset(i, -y, k)).is(Blocks.LADDER)) return i * i + k * k < 81 ? foot(level, under.offset(i, -y, k)) : null;
        for (var d : Direction.Plane.HORIZONTAL) {
            var p = under.relative(d);
            int water = 0;
            while (water < 6 && level.isLoaded(p.below(water)) && level.getBlockState(p.below(water)).isAir()) water++;
            if (water == 0 || water >= 6 || !level.getFluidState(p.below(water)).is(net.minecraft.tags.FluidTags.WATER) || !level.getBlockState(p.above()).isAir()) continue;
            int hung = 0;
            var s = Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, d);
            // Precisa de apoio em toda a descida; estaca que falta e completada com o mesmo tronco.
            boolean ok = made.isFaceSturdy(level, under, d);
            for (int y = 1; y <= water && ok; y++) { var back = under.below(y); var b = level.getBlockState(back); ok = b.isFaceSturdy(level, back, d) || b.canBeReplaced(); }
            if (!ok) continue;
            var log = made.is(BlockTags.LOGS) || made.isCollisionShapeFullBlock(level, under) ? made : Blocks.OAK_LOG.defaultBlockState();
            for (int y = 0; y <= water; y++) {
                var back = under.below(y);
                if (level.getBlockState(back).canBeReplaced()) level.setBlock(back, log, 3);
                level.setBlock(p.below(y), s.setValue(LadderBlock.WATERLOGGED, !level.getFluidState(p.below(y)).isEmpty()), 3);
                hung++;
            }
            return hung > 0 ? p.below(water) : null;
        }
        return null;
    }

    private static BlockPos foot(ServerLevel level, BlockPos p) { while (level.getBlockState(p.below()).is(Blocks.LADDER)) p = p.below(); return p; }
}
