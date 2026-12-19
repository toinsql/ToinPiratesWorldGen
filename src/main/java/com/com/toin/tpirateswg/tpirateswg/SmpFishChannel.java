package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;

/** Two different working houses face each other across a navigable bayou. */
final class SmpFishChannel {
    private SmpFishChannel() {}

    static List<SmpRoutes.Site> plan(NaturalChunkGenerator gen, NaturalIslands.Island island,
                                     LevelHeightAccessor level, RandomState random, SmpPorts port) {
        int cx = port.centerX(island), cz = port.centerZ(island);
        var rng = new SplittableRandom(island.salt() ^ 0x46495348L);
        int sign = rng.nextBoolean() ? 1 : -1;
        var sites = new ArrayList<SmpRoutes.Site>();
        for (String name : List.of(port.landmark(), port.outposts().getFirst())) {
            boolean smokehouse = name.equals(port.landmark());
            // Original ladders face south. Rotate each landing toward the channel.
            int turn = sign == 1 ? 1 : 3;
            var model = SmpModels.coastal(name, turn);
            if (model == null) {
                com.mojang.logging.LogUtils.getLogger().error("Missing private fish palette {}", name);
                return List.of();
            }
            for (int n = 0; n < 40; n++) {
                int x = cx + sign * (model.width()/2 + rng.nextInt(6, 13));
                int z = cz + port.coastSetback() + model.length()/2 + rng.nextInt(1, 9) + n;
                if (!ownsChunks(gen,island,x,z,model)) continue;
                if (!afloat(gen,level,random,x,z,model)) continue;
                // The lowest rung lands at Y62 or Y63. Never import the source seabed.
                sites.add(new SmpRoutes.Site(name,x,smokehouse ? 58 : 62,z,turn,model));
                break;
            }
            sign = -sign;
        }
        if (sites.size() != 2) {
            com.mojang.logging.LogUtils.getLogger().error("Incomplete fish channel {}", island.salt());
            return List.of();
        }
        return List.copyOf(sites);
    }

    private static boolean ownsChunks(NaturalChunkGenerator gen, NaturalIslands.Island island,
                                      int x, int z, SmpModels.Model model) {
        int left = x-model.width()/2, back = z-model.length()/2;
        for (int u = left >> 4; u <= (left+model.width()-1) >> 4; u++)
            for (int v = back >> 4; v <= (back+model.length()-1) >> 4; v++)
                if (!gen.naturalBiomes().layout().cellAt(u*16+8,v*16+8).equals(island)) return false;
        return true;
    }

    private static boolean afloat(NaturalChunkGenerator gen, LevelHeightAccessor level, RandomState random,
                                  int x, int z, SmpModels.Model model) {
        for (int u : new int[]{0, -model.width()/2, (model.width()-1)/2})
            for (int v : new int[]{-model.length()/2, 0, (model.length()-1)/2}) {
                int floor = gen.getBaseHeight(x+u,z+v,Heightmap.Types.OCEAN_FLOOR_WG,level,random)-1;
                if (floor > 60 || floor < 36) return false;
            }
        return true;
    }

    static void support(SmpRoutes.Site lot, ChunkAccess chunk) {
        var cp = chunk.getPos();
        if (Math.abs(cp.getMiddleBlockX()-lot.x()) > 8 + lot.model().width()/2 ||
                Math.abs(cp.getMiddleBlockZ()-lot.z()) > 8 + lot.model().length()/2) return;
        for (var cell : lot.model().cells()) {
            if (cell.y() > 2) continue;
            var state = cell.state();
            boolean timber = state.is(Blocks.DARK_OAK_LOG) || state.is(Blocks.OAK_WOOD);
            if (!timber && !state.is(Blocks.DEEPSLATE_BRICK_WALL)) continue;
            var foot = lot.at(cell);
            if (!cp.equals(new net.minecraft.world.level.ChunkPos(foot))) continue;
            if (state.hasProperty(BlockStateProperties.WATERLOGGED))
                state = state.setValue(BlockStateProperties.WATERLOGGED,true);
            for (BlockPos p = foot.below(); p.getY() >= 36; p = p.below()) {
                var old = chunk.getBlockState(p);
                if (!old.is(Blocks.WATER) && !(p.getY() > 62 && old.isAir())) break;
                if (p.getY() > 62 && state.hasProperty(BlockStateProperties.WATERLOGGED))
                    chunk.setBlockState(p,cell.state(),false);
                else chunk.setBlockState(p,state,false);
            }
        }
    }

    static BlockPos landing(SmpRoutes.Site site) {
        for (var c : site.model().cells())
            if (c.state().is(Blocks.LADDER) && c.y() == 4) return site.at(c);
        return new BlockPos(site.x(),63,site.z());
    }
}
