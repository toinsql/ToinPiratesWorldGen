package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.IntBinaryOperator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;

/** Individual, seed-fitted discoveries in the four specified Salmoura profiles. */
final class SmpFlashDiscoveries {
    private enum Ground { LAND, TIDAL, FLOATING }

    private record Piece(String name, Ground ground, int waterline) {
        Piece(String name) {
            this(name,Ground.LAND,0);
        }
    }

    private record Lot(SmpRoutes.Site site, Ground ground, BlockPos approach) {}

    private static final Map<String,List<Piece>> PROFILES = Map.ofEntries(
            Map.entry("ilha_do_mangue", List.of(new Piece("pesca",Ground.TIDAL,0),
                    new Piece("mapas"),new Piece("ervas",Ground.TIDAL,0),
                    new Piece("defumador",Ground.TIDAL,0),new Piece("refugio",Ground.TIDAL,0))),
            Map.entry("ilha_do_circo", List.of(new Piece("carro_de_lona"),new Piece("carro_de_carga"),
                    new Piece("acampamento"),new Piece("estacao_dos_cavalos"),new Piece("barraca"))),
            Map.entry(SmpBaratie.ID, List.of(new Piece("escuna",Ground.FLOATING,2),
                    new Piece("balsa_de_suprimentos",Ground.FLOATING,1),new Piece("balsa_de_pesca",Ground.FLOATING,1))),
            Map.entry(SmpWomenOrchard.ID, List.of(new Piece("torre_do_santuario"),new Piece("jardim_da_encosta"),
                    new Piece("posto_de_flechas"),new Piece("posto_de_mapas"),new Piece("estabulo_da_trilha"))),
            Map.entry("ilha_da_musica", List.of(new Piece("tenda_de_coro"),new Piece("fogueira_de_versos"),
                    new Piece("sinos_da_encosta"),new Piece("pavilhao_dos_ouvintes"))),
            Map.entry("ilha_dos_homens", List.of(new Piece("vigia_da_baia"),new Piece("acampamento_dos_remadores"),
                    new Piece("deposito_de_mastros"),new Piece("abrigo_de_velas"))),
            Map.entry("ilha_do_farol", List.of(new Piece("marco_das_correntes"),new Piece("caravela_perdida",Ground.FLOATING,2),
                    new Piece("vigia_de_pedra"),new Piece("acampamento_de_salvamento"))),
            Map.entry("ilha_da_grecia", List.of(new Piece("colunas_caidas"),new Piece("estatua_da_encosta"),
                    new Piece("relogio_de_sol"),new Piece("casa_de_ceramica"))),
            Map.entry("ilha_dos_espadachins", List.of(new Piece("estabulo_dos_viajantes"),new Piece("jardim_da_concentracao"),
                    new Piece("forja_da_trilha"),new Piece("patio_de_pausa"))),
            Map.entry("ilha_dos_correios", List.of(new Piece("carro_das_malas"),new Piece("posto_de_cartas"),
                    new Piece("parada_da_trilha"),new Piece("vigia_dos_mensageiros"))),
            Map.entry("ilha_dos_peixes", List.of(new Piece("casa_das_redes"),new Piece("posto_dos_canais"),
                    new Piece("abrigo_do_remeiro"),new Piece("balsa_das_iscas",Ground.FLOATING,1))),
            Map.entry("ilha_dos_papagaios", List.of(new Piece("poco_sob_as_copas"),new Piece("restos_cobertos"),
                    new Piece("clareira_do_pomar"),new Piece("mirante_silvestre"))),
            Map.entry("ilha_do_ovo", List.of(new Piece("celeiro_de_feno"),new Piece("canteiro_das_aboboras"),
                    new Piece("poceiro_da_granja"),new Piece("posto_do_pastor"))));

    private final Map<NaturalIslands.Island,List<Lot>> plans = new ConcurrentHashMap<>();

    void beforeVegetation(NaturalChunkGenerator gen,NaturalIslands.Island island,SmpPorts district,
                          LevelHeightAccessor level,RandomState random,ChunkAccess chunk,
                          int anchorX,int anchorZ,List<SmpRoutes.Site> occupied) {
        beforeVegetation(gen,island,district.id(),level,random,chunk,anchorX,anchorZ,occupied);
    }

    void beforeVegetation(NaturalChunkGenerator gen,NaturalIslands.Island island,String id,
                          LevelHeightAccessor level,RandomState random,ChunkAccess chunk,
                          int anchorX,int anchorZ,List<SmpRoutes.Site> occupied) {
        var cp=chunk.getPos();
        if (Math.abs(cp.getMiddleBlockX()-anchorX)>480 || Math.abs(cp.getMiddleBlockZ()-anchorZ)>480) return;
        var pieces=PROFILES.get(id);
        if (pieces==null) return;
        for (var lot : plans.computeIfAbsent(island,key -> plan(gen,key,id,level,random,
                anchorX,anchorZ,occupied,pieces))) {
            var site=lot.site();
            if (Math.abs(site.x()-cp.getMiddleBlockX())>site.model().width()/2+8
                    || Math.abs(site.z()-cp.getMiddleBlockZ())>site.model().length()/2+8) continue;
            if (lot.ground()!=Ground.FLOATING) feet(chunk,site,lot.ground());
            site.draw(chunk);
            if (lot.ground()==Ground.TIDAL) tidalAccess(chunk,site);
            if (lot.ground()==Ground.FLOATING) moor(chunk,site);
            var approach=lot.approach();
            if (approach!=null) protectApproach(chunk,approach);
            stock(chunk,site,lot.ground(),island.salt());
            protectModel(chunk,site.model(),site.x()-site.model().width()/2,site.y(),
                    site.z()-site.model().length()/2,site.y()+1);
        }
    }

    private static List<Lot> plan(NaturalChunkGenerator gen,NaturalIslands.Island island,String id,
                                  LevelHeightAccessor level,RandomState random,int x0,int z0,
                                  List<SmpRoutes.Site> occupied,List<Piece> pieces) {
        var rng=new SplittableRandom(island.salt()^id.hashCode());
        var terrain=new SmpRouteHeights(gen,level,random);
        var depth=new HashMap<Long,Integer>();
        IntBinaryOperator bed=(x,z)->depth.computeIfAbsent(ChunkPos.asLong(x,z),key->
                gen.getBaseHeight(x,z,Heightmap.Types.OCEAN_FLOOR_WG,level,random)-1);
        var result=new ArrayList<Lot>();
        double origin=rng.nextDouble(Math.TAU);
        int minimum=id.equals(SmpWomenOrchard.ID)?142:92;
        for (int index=0;index<pieces.size();index++) {
            var piece=pieces.get(index);
            double sector=origin+Math.TAU*index/pieces.size();
            for (int retry=0;retry<370;retry++) {
                int turn=rng.nextInt(4);
                var model=SmpModels.flash(id,piece.name(),turn);
                if (model==null) break;
                double angle=sector+rng.nextDouble(-.52,.52);
                if (retry>=140) angle=rng.nextDouble(Math.TAU);
                int radius=piece.ground()==Ground.FLOATING ? rng.nextInt(89,133)
                        : piece.ground()==Ground.TIDAL ? rng.nextInt(24,158)
                        : id.equals("ilha_do_mangue") ? rng.nextInt(29,167) : rng.nextInt(minimum,342);
                int x=x0+(int)Math.round(radius*Math.cos(angle)), z=z0+(int)Math.round(radius*Math.sin(angle));
                if (!gen.naturalBiomes().layout().cellAt((x&~15)+8,(z&~15)+8).equals(island)
                        || piece.ground()==Ground.LAND && island.interior(x,z)<13) continue;
                if (occupied.stream().anyMatch(site->site.overlaps(x,z,model))
                        || result.stream().anyMatch(lot->lot.site().overlaps(x,z,model))) continue;
                int y=switch (piece.ground()) {
                    case LAND -> dryHeight(model,x,z,terrain);
                    case TIDAL -> wetGround(model,x,z,bed);
                    case FLOATING -> openWater(model,x,z,bed) ? 63-piece.waterline() : Integer.MIN_VALUE;
                };
                if (y==Integer.MIN_VALUE) continue;
                var site=new SmpRoutes.Site(piece.name(),x,y,z,turn,model);
                BlockPos approach=null;
                if (piece.ground()==Ground.LAND) {
                    approach=dryApproach(site,terrain);
                    if (approach==null) continue;
                }
                result.add(new Lot(site,piece.ground(),approach));
                LogUtils.getLogger().info("SMP Flash {} {} x={} y={} z={} turn={}",
                        id,piece.name(),x,y,z,turn);
                break;
            }
        }
        if (result.size()!=pieces.size())
            LogUtils.getLogger().warn("SMP Flash {} fitted {}/{} discoveries",id,result.size(),pieces.size());
        return List.copyOf(result);
    }

    private static int dryHeight(SmpModels.Model model,int x,int z,SmpRouteHeights terrain) {
        int min=320, max=-64;
        int limit=(model.width()>=24 || model.length()>=24)?5:3;
        for (var cell:model.cells()) {
            if (cell.y()>1) continue;
            int bed=terrain.at(x-model.width()/2+cell.x(),z-model.length()/2+cell.z());
            if (bed<64 || bed>240) return Integer.MIN_VALUE;
            min=Math.min(min,bed);
            max=Math.max(max,bed);
            if (max-min>limit) return Integer.MIN_VALUE;
        }
        return max+1;
    }

    private static BlockPos dryApproach(SmpRoutes.Site site,SmpRouteHeights terrain) {
        for (var approach:SmpLanes.entrances(site,java.util.Set.of())) {
            int y=terrain.at(approach.x(),approach.z());
            if (y>=64 && Math.abs(site.y()-y)<=2)
                return new BlockPos(approach.x(),y+1,approach.z());
        }
        return null;
    }

    private static void protectApproach(ChunkAccess chunk,BlockPos approach) {
        if (!chunk.getPos().equals(new ChunkPos(approach))) return;
        var cells=new HashMap<Long,BlockState>();
        reserveAir(chunk,cells,approach);
        reserveAir(chunk,cells,approach.above());
        protect(chunk,cells);
    }

    private static int wetGround(SmpModels.Model model,int x,int z,IntBinaryOperator bed) {
        if (bed.applyAsInt(x,z)>62) return Integer.MIN_VALUE;
        var placement=new SmpModels.Placement(model,x,63,z);
        boolean landing=false;
        for (var cell:model.cells()) {
            if (cell.y()>1) continue;
            var pos=new BlockPos(placement.x+cell.x(),placement.y+cell.y(),placement.z+cell.z());
            int y=bed.applyAsInt(pos.getX(),pos.getZ());
            if (y<49 || y>62) return Integer.MIN_VALUE;
            if (!(cell.state().getBlock() instanceof StairBlock)) continue;
            var front=cell.state().getValue(StairBlock.FACING).getOpposite();
            var edge=pos.relative(front).atY(placement.y);
            var afloat=edge.relative(front,2);
            if (bed.applyAsInt(edge.getX(),edge.getZ())<=61
                    && bed.applyAsInt(afloat.getX(),afloat.getZ())<=60
                    && Arrays.stream(model.cells()).noneMatch(other -> other.y()<=2
                        && placement.x+other.x()==edge.getX() && placement.z+other.z()==edge.getZ())) landing=true;
        }
        return landing?63:Integer.MIN_VALUE;
    }

    private static boolean openWater(SmpModels.Model model,int x,int z,IntBinaryOperator bed) {
        for (int dx=-1;dx<=1;dx++) for (int dz=-1;dz<=1;dz++)
            if (bed.applyAsInt(x+dx*(model.width()/2+4),z+dz*(model.length()/2+4))>54) return false;
        return true;
    }

    private static void feet(ChunkAccess chunk,SmpRoutes.Site site,Ground ground) {
        var guard=new HashMap<Long,BlockState>();
        for (var cell:site.model().cells()) {
            if (cell.y()!=0 || ground==Ground.TIDAL && !cell.state().is(BlockTags.LOGS)) continue;
            var foot=site.at(cell).below();
            if (!chunk.getPos().equals(new ChunkPos(foot))) continue;
            int min=ground==Ground.TIDAL ? 49 : foot.getY()-6;
            var material=ground==Ground.TIDAL ? Blocks.STRIPPED_MANGROVE_LOG : Blocks.COBBLESTONE;
            column(chunk,foot,min,material.defaultBlockState(),guard);
        }
        protect(chunk,guard);
    }

    private static void column(ChunkAccess chunk,BlockPos top,int minimum,BlockState material,
                               Map<Long,BlockState> guard) {
        var bed=top;
        while (bed.getY()>=minimum && passable(chunk,bed)) bed=bed.below();
        if (bed.getY()<minimum-1 || !chunk.getBlockState(bed).isFaceSturdy(
                chunk,bed,Direction.UP)) return;
        for (var pos=bed.above();pos.getY()<=top.getY();pos=pos.above()) {
            chunk.setBlockState(pos,material,false);
            guard.put(pos.asLong(),material);
        }
    }

    private static boolean passable(ChunkAccess chunk,BlockPos pos) {
        var state=chunk.getBlockState(pos);
        return state.isAir() || state.is(Blocks.WATER) || state.canBeReplaced();
    }

    private static void tidalAccess(ChunkAccess chunk,SmpRoutes.Site site) {
        // Templates have different orientations and store the stairs facing
        // inward. Use the lowest exposed step rather than a rectangular quay.
        for (var cell:site.model().cells()) {
            if (cell.y()>1 || !(cell.state().getBlock() instanceof StairBlock)) continue;
            var direction=cell.state().getValue(StairBlock.FACING).getOpposite();
            var edge=site.at(cell).relative(direction).atY(63);
            if (!chunk.getPos().equals(new ChunkPos(edge))
                    || Arrays.stream(site.model().cells()).anyMatch(other->other.y()<=2
                            && site.at(other).atY(63).equals(edge)) || !chunk.getBlockState(edge.below()).is(Blocks.WATER)
                    || !chunk.getBlockState(edge).isAir() || !chunk.getBlockState(edge.above()).isAir()) continue;
            var guard=new HashMap<Long,BlockState>();
            column(chunk,edge.below(),49,Blocks.STRIPPED_MANGROVE_LOG.defaultBlockState(),guard);
            if (guard.isEmpty()) continue;
            var deck=Blocks.MANGROVE_PLANKS.defaultBlockState();
            chunk.setBlockState(edge,deck,false);
            guard.put(edge.asLong(),deck);
            reserveAir(chunk,guard,edge.above());
            reserveAir(chunk,guard,edge.above(2));
            protect(chunk,guard);
        }
    }

    private static void moor(ChunkAccess chunk,SmpRoutes.Site site) {
        var anchor=Arrays.stream(site.model().cells()).filter(cell->cell.y()==0)
                .min(java.util.Comparator.comparingInt(cell->Math.abs(cell.x()-site.model().width()/2)
                        + Math.abs(cell.z()-site.model().length()/2))).orElseThrow();
        var top=site.at(anchor).below();
        if (!chunk.getPos().equals(new ChunkPos(top))) return;
        var chain=Blocks.CHAIN.defaultBlockState().setValue(ChainBlock.WATERLOGGED,true);
        var guard=new HashMap<Long,BlockState>();
        column(chunk,top,chunk.getMinBuildHeight()+1,chain,guard);
        protect(chunk,guard);
    }

    private static void stock(ChunkAccess chunk,SmpRoutes.Site site,Ground ground,long salt) {
        if (!(chunk instanceof ProtoChunk)) return;
        for (var cell:site.model().cells()) {
            boolean chest=cell.state().is(Blocks.CHEST);
            if (!chest && !cell.state().is(Blocks.BARREL)) continue;
            var pos=site.at(cell);
            if (chunk.getPos().equals(new ChunkPos(pos))) {
                var tag=new CompoundTag();
                tag.putString("id",chest?"minecraft:chest":"minecraft:barrel");
                tag.putInt("x",pos.getX());
                tag.putInt("y",pos.getY());
                tag.putInt("z",pos.getZ());
                tag.putString("LootTable",ground==Ground.FLOATING?"minecraft:chests/shipwreck_supply"
                        :ground==Ground.TIDAL?"minecraft:chests/village/village_fisher"
                        :"minecraft:chests/village/village_plains_house");
                tag.putLong("LootTableSeed",salt^pos.asLong());
                chunk.setBlockEntityNbt(tag);
            }
            return;
        }
    }

    static void protectModel(ChunkAccess chunk,SmpModels.Model model,int x,int y,int z,int walkingAir) {
        var cp=chunk.getPos();
        int left=Math.max(x,cp.getMinBlockX()), right=Math.min(x+model.width()-1,cp.getMaxBlockX());
        int back=Math.max(z,cp.getMinBlockZ()), front=Math.min(z+model.length()-1,cp.getMaxBlockZ());
        if (left>right || back>front) return;
        var cells=new HashMap<Long,BlockState>();
        var overhead=new int[256];
        Arrays.fill(overhead,Integer.MIN_VALUE);
        for (var cell:model.cells()) {
            if (cell.state().isAir()) continue;
            int u=x+cell.x(),v=z+cell.z(),h=y+cell.y();
            if (u<left || u>right || v<back || v>front) continue;
            var pos=new BlockPos(u,h,v);
            if (!chunk.getBlockState(pos).equals(cell.state())) continue;
            cells.put(pos.asLong(),cell.state());
            if (h==walkingAir-1 && cell.state().isFaceSturdy(chunk,pos,Direction.UP)) {
                reserveAir(chunk,cells,pos.above());
                reserveAir(chunk,cells,pos.above(2));
            }
            if (h>=walkingAir+2 && !cell.state().is(BlockTags.LEAVES)) {
                int col=(v&15)*16+(u&15);
                overhead[col]=Math.max(overhead[col],h);
            }
        }
        // The guard covers actual blocks and air directly under a built roof.
        // There is no footprint-wide mask and the soil remains native.
        for (int u=left;u<=right;u++) for (int v=back;v<=front;v++) {
            int roof=overhead[(v&15)*16+(u&15)];
            for (int h=walkingAir;h<roof;h++) reserveAir(chunk,cells,new BlockPos(u,h,v));
        }
        protect(chunk,cells);
    }

    static void reserveAir(ChunkAccess chunk,Map<Long,BlockState> cells,BlockPos pos) {
        if (chunk.getBlockState(pos).isAir()) cells.putIfAbsent(pos.asLong(),Blocks.AIR.defaultBlockState());
    }

    static void protect(ChunkAccess chunk,Map<Long,BlockState> cells) {
        if (!cells.isEmpty() && chunk instanceof SmpOutpostGuard.Access guard)
            guard.tpirateswg$protectOutpost(Map.copyOf(cells));
    }
}
