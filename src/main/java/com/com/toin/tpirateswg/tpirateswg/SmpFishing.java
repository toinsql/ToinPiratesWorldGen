package com.com.toin.tpirateswg.tpirateswg;

import java.util.SplittableRandom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.levelgen.Heightmap;

/** O Reel and Ripple dentro do arquipelago: cada mar com seus peixes, cardumes raros longe do comeco, e a tenda do peixeiro so em praia plana de ilha habitada. */
public final class SmpFishing {
    private SmpFishing() {}

    private static final ThreadLocal<String> SEA = new ThreadLocal<>();

    /** Nome da regiao do Reel and Ripple, ou null quando a leitura dele ja serve. */
    public static String region(ResourceLocation biome) {
        String sea = SEA.get();
        SEA.remove();
        if (biome == null) return null;
        String p = biome.getPath();
        if (sea != null && (p.contains("ocean") || p.contains("mar_") || p.contains("larimar") || p.contains("polo_") || p.contains("reef"))) return sea;
        if (biome.getNamespace().equals(tpirateswg.MODID)) return switch (p) {
            case "mar_salmoura", "cat_island" -> "OCEAN";
            case "larimar", "mar_radioativo" -> "ABYSS";
            case "mar_heliotropio" -> "SWAMP";
            case "polo_americio", "polo_selenio", "smp/cemiterio", "snowytaiganew" -> "FROZEN";
            case "smp/claro", "candy_land" -> "FRESHWATER";
            case "smp/branco", "smp/afrodite" -> "END";
            default -> p.startsWith("smp/") ? "NETHER" : null;
        };
        // "lavender" tem "end" e "mangrove" tem "grove" no meio do nome.
        if (p.contains("mangrove")) return "SWAMP";
        if (p.contains("lavender") || p.contains("orchard")) return "FRESHWATER";
        if (p.contains("infernal") || p.contains("inferno") || p.contains("withered_abyss") || p.contains("crystalline_chasm") || p.contains("ash_forest")) return "NETHER";
        return null;
    }

    /** Perto do comeco o mar e manso; longe, sob tempestade ou ceu raro, sobem os cardumes que valem a viagem. */
    public static float roll(ServerLevel level, BlockPos pos, float roll) {
        if (!SmpNpcs.smp(level) || !(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator g)) return roll;
        double grade = Math.clamp(g.naturalBiomes().chart().grade(pos.getX(), pos.getZ()) / 4, 0, 1);
        long now = level.getGameTime(), day = level.getDayTime();
        var sky = SmpClimate.of(level);
        double odd = Math.max(sky.thunder(pos.getX(), pos.getZ(), now), Math.max(sky.aurora(pos.getX(), pos.getZ(), now, day), sky.eclipse(pos.getX(), pos.getZ(), now, day)));
        // O mar tem manchas de biomas de outros mods; quem manda na regiao e o mar onde se esta.
        double z = Math.abs(pos.getZ());
        var r = sky.rules;
        boolean deep = level.random.nextBoolean();
        SEA.set(Math.abs(pos.getX()) > 47000 ? null : z > r.polar() ? "FROZEN" : z > r.barrier() ? deep ? pos.getZ() < 0 ? "ABYSS" : "SWAMP" : "OCEAN" : "OCEAN");
        return (float) (Math.pow(roll, .45 + 1.05 * grade) * (1 - .55 * odd));
    }

    private static java.lang.reflect.Method build;
    private static boolean missing;

    /** Procura uma praia plana e vazia perto da vila; so ergue a tenda onde nada precisa ser removido. */
    static boolean stall(ServerPlayer player, SplittableRandom rng) {
        if (missing) return true;
        var level = player.serverLevel();
        for (int n = 0; n < 60; n++) {
            double a = rng.nextDouble(Math.TAU), d = 10 + 62 * Math.sqrt(rng.nextDouble());
            int x = player.getBlockX() + (int) (d * Math.cos(a)), z = player.getBlockZ() + (int) (d * Math.sin(a));
            if (!near(level, x, z)) continue;
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
            if (y < level.getSeaLevel() || y > level.getSeaLevel() + 4) continue;
            for (var front : Direction.Plane.HORIZONTAL) {
                if (!shore(level, new BlockPos(x, y, z), front)) continue;
                try {
                    if (build == null) build = Class.forName("br.com.toin.reelandripple.world.CoastalStallSpawner").getMethod("buildDocksideTent", ServerLevel.class, BlockPos.class, Direction.class);
                    build.invoke(null, level, new BlockPos(x, y, z), front);
                    tpirateswg.LOGGER.info("SMP_PEIXEIRO tenda em {} {} {} de frente para {}", x, y, z, front);
                } catch (ReflectiveOperationException | LinkageError e) {
                    missing = true;
                    tpirateswg.LOGGER.warn("SMP_PEIXEIRO indisponivel: {}", e.toString());
                }
                return true;
            }
        }
        return false;
    }

    private static boolean near(ServerLevel level, int x, int z) {
        for (int i = -8; i <= 8; i += 8) for (int k = -8; k <= 8; k += 8) if (level.getChunkSource().getChunkNow(x + i >> 4, z + k >> 4) == null) return false;
        return true;
    }

    private static boolean shore(ServerLevel level, BlockPos at, Direction front) {
        var right = front.getClockWise();
        var back = front.getOpposite();
        boolean sea = false;
        for (int d = 3; d <= 7 && !sea; d++) sea = level.getFluidState(at.relative(front, d).below()).is(FluidTags.WATER);
        if (!sea) return false;
        for (int i = -3; i <= 3; i++) for (int k = -2; k <= 3; k++) {
            var p = at.relative(right, i).relative(back, k);
            var ground = level.getBlockState(p.below());
            // Areia, terra ou pedra naturais, no mesmo nivel e com o ar livre em cima.
            if (!(ground.is(BlockTags.SAND) || ground.is(BlockTags.DIRT) || ground.is(BlockTags.BASE_STONE_OVERWORLD) || ground.is(net.minecraft.world.level.block.Blocks.GRAVEL)) || !ground.isSolidRender(level, p.below())) return false;
            for (int h = 0; h < 4; h++) if (!level.getBlockState(p.above(h)).isAir()) return false;
        }
        return true;
    }
}
