package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid=tpirateswg.MODID)
final class SmpNavalWorkshop {
    static final String SHIPYARD="ilha_dos_homens_estaleiro";
    private static final java.util.Map<NaturalChunkGenerator,
            java.util.concurrent.ConcurrentMap<NaturalIslands.Island,java.util.List<BlockPos>>> COURSES=
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());

    static java.util.List<BlockPos> gates(NaturalChunkGenerator gen,NaturalIslands.Island island,
                                          SmpPorts port,net.minecraft.world.level.LevelHeightAccessor level,
                                          net.minecraft.world.level.levelgen.RandomState random) {
        var plans=COURSES.computeIfAbsent(gen,ignored->new java.util.concurrent.ConcurrentHashMap<>());
        return plans.computeIfAbsent(island,key->{
            var seabed=new java.util.HashMap<SmpPathfinder.Point,Integer>();
            java.util.function.ToIntBiFunction<Integer,Integer> wet=(u,v)->seabed.computeIfAbsent(
                    new SmpPathfinder.Point(u,v),p->gen.getBaseHeight(p.x(),p.z(),
                            net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG,level,random)-1);
            int x=port.centerX(key),z=port.centerZ(key);
            // Keep all the gates within the same coastal sector. A short loop
            // fits in bays whose outer boundary cuts across the longer course.
            for(int south=60;south<=128;south+=4) {
                for(int east:new int[]{0,-12,12,-24,24,-36,36,-48,48}) {
                    for(int span:new int[]{22,16}) {
                        var course=loop(x+east,z+south,span);
                        if(navigable(gen,key,course,wet)) {
                            if(!System.getProperty("tpirateswg.islandsQa","").isBlank())
                                com.mojang.logging.LogUtils.getLogger().warn("SMP regatta {} gates={}",port.id(),course);
                            return course;
                        }
                    }
                }
            }
            com.mojang.logging.LogUtils.getLogger().error("No continuous regatta course {}",key.salt());
            return java.util.List.of();
        });
    }

    private static java.util.List<BlockPos> loop(int x,int z,int span) {
        return java.util.List.of(
                new BlockPos(x,62,z),new BlockPos(x-span,62,z+span),
                new BlockPos(x-span/2,62,z+2*span),new BlockPos(x+span/2,62,z+2*span),
                new BlockPos(x+span,62,z+span));
    }

    private static boolean water(NaturalChunkGenerator gen,NaturalIslands.Island island,
                                 java.util.function.ToIntBiFunction<Integer,Integer> wet,int x,int z) {
        return gen.naturalBiomes().layout().cellAt((x&~15)+8,(z&~15)+8).equals(island)
                && wet.applyAsInt(x,z)<=60;
    }

    private static boolean navigable(NaturalChunkGenerator gen,NaturalIslands.Island island,
                                     java.util.List<BlockPos> course,
                                     java.util.function.ToIntBiFunction<Integer,Integer> wet) {
        for(var gate:course) {
            for(int dx=-5;dx<=5;dx++)if(!water(gen,island,wet,gate.getX()+dx,gate.getZ()))return false;
        }
        for(int i=0;i<course.size();i++) {
            var from=course.get(i);
            var to=course.get((i+1)%course.size());
            int steps=Math.max(Math.abs(to.getX()-from.getX()),Math.abs(to.getZ()-from.getZ()));
            for(int n=1;n<steps;n++) {
                int x=from.getX()+(to.getX()-from.getX())*n/steps;
                int z=from.getZ()+(to.getZ()-from.getZ())*n/steps;
                for(int dx=-1;dx<=1;dx++)if(!water(gen,island,wet,x+dx,z))return false;
            }
        }
        return true;
    }

    static double workshopSlope(SmpRoutes.Site site,SmpPathfinder.Point entry,
                                NaturalIslands.Island island,SmpRouteHeights heights,int coastZ) {
        double penalty=Math.abs(site.y()-69)*5+Math.abs(island.interior(site.x(),site.z())-36);
        int land=heights.at(entry.x(),entry.z());
        for(int dz=4;dz<=32;dz+=4) {
            int ahead=heights.at(entry.x(),entry.z()+dz);
            penalty+=Math.max(0,ahead-land-2)*.6;
        }
        return penalty+.35*Math.abs(coastZ-site.z())+(entry.z()<site.z()?12:0);
    }

    static void drawGates(NaturalChunkGenerator gen,NaturalIslands.Island island,SmpPorts port,
                          net.minecraft.world.level.LevelHeightAccessor level,
                          net.minecraft.world.level.levelgen.RandomState random,
                          net.minecraft.world.level.chunk.ChunkAccess chunk) {
        var cp=chunk.getPos();
        if(Math.abs(cp.getMiddleBlockX()-port.centerX(island))>84
                || cp.getMiddleBlockZ()-port.centerZ(island)<52
                || cp.getMiddleBlockZ()-port.centerZ(island)>180)return;
        var gates=gates(gen,island,port,level,random);
        for(int i=0;i<gates.size();i++)for(int sign:new int[]{-1,1}) {
            var base=gates.get(i).offset(sign*5,0,0);
            if(!cp.equals(new net.minecraft.world.level.ChunkPos(base)))continue;
            if(!chunk.getBlockState(base).is(Blocks.WATER) || !chunk.getBlockState(base.above()).isAir()
                    || !chunk.getBlockState(base.above(2)).isAir())continue;
            chunk.setBlockState(base,Blocks.SPRUCE_PLANKS.defaultBlockState(),false);
            chunk.setBlockState(base.above(),(sign<0?Blocks.RED_WOOL:Blocks.BLUE_WOOL).defaultBlockState(),false);
            chunk.setBlockState(base.above(2),SmpTrials.marker(i).defaultBlockState(),false);
            if(chunk.getBlockState(base.above(3)).isAir() && chunk.getBlockState(base.above(4)).isAir()) {
                chunk.setBlockState(base.above(3),Blocks.SPRUCE_FENCE.defaultBlockState(),false);
                chunk.setBlockState(base.above(4),Blocks.LANTERN.defaultBlockState(),false);
            }
        }
    }

    static void growSlope(net.minecraft.world.level.WorldGenLevel level,NaturalChunkGenerator gen,
                          net.minecraft.world.level.chunk.ChunkAccess chunk,NaturalIslands.Island island,
                          SmpPorts port) {
        var cp=chunk.getPos();
        int x=cp.getMiddleBlockX(),z=cp.getMiddleBlockZ();
        if(Math.abs(x-port.centerX(island))>144 || z<port.centerZ(island)-150 || z>port.centerZ(island)+36
                || island.interior(x,z)<30 || NaturalIslands.noise(island.salt(),x/55.,z/55.)<.37)return;

        var plots=gen.routes.plan(gen,island,level,level.getLevel().getChunkSource().randomState());
        var rng=new net.minecraft.world.level.levelgen.XoroshiroRandomSource(cp.toLong()^island.salt());
        var features=level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.CONFIGURED_FEATURE);
        for(int attempt=0;attempt<3;attempt++) {
            int u=cp.getBlockX(4+rng.nextInt(8)),v=cp.getBlockZ(4+rng.nextInt(8));
            if(plots.stream().anyMatch(lot->Math.abs(u-lot.x())<=lot.model().width()/2+5
                    && Math.abs(v-lot.z())<=lot.model().length()/2+5))continue;
            int y=chunk.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE,u,v);
            var soil=new BlockPos(u,y,v);
            if(y<67 || y>112 || !chunk.getBlockState(soil).is(Blocks.GRASS_BLOCK))continue;
            var tree=attempt==0?net.minecraft.data.worldgen.features.TreeFeatures.SPRUCE:
                    net.minecraft.data.worldgen.features.TreeFeatures.OAK;
            features.getHolderOrThrow(tree).value().place(level,gen,rng,soil.above());
        }
    }

    static void launch(NaturalChunkGenerator gen,NaturalIslands.Island island,SmpPorts port,
                       net.minecraft.world.level.LevelHeightAccessor level,
                       net.minecraft.world.level.levelgen.RandomState random,
                       java.util.List<SmpRoutes.Site> lots,java.util.List<java.util.List<SmpPathfinder.Point>> paths,
                       java.util.Set<SmpPathfinder.Point> network,
                       java.util.function.ToIntFunction<SmpPathfinder.Point> ground,SmpRouteHeights heights) {
        if(lots.isEmpty())return;
        var model=SmpModels.coastal("longship",0);
        if(model==null)return;
        int cx=port.centerX(island),cz=port.centerZ(island);
        var randomSite=new java.util.SplittableRandom(island.salt());
        var floors=new java.util.HashMap<SmpPathfinder.Point,Integer>();
        java.util.function.ToIntFunction<SmpPathfinder.Point> bottom=p->floors.computeIfAbsent(p,q->gen.getBaseHeight(
                q.x(),q.z(),net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG,level,random)-1);
        java.util.function.ToIntFunction<SmpPathfinder.Point> shore=p->{
            int y=ground.applyAsInt(p);
            if(y!=SmpPathfinder.BLOCKED)return y;
            if(heights.at(p.x(),p.z())>63 || bottom.applyAsInt(p)!=63
                    || lots.stream().anyMatch(site->SmpLanes.inside(site,p))
                    || !gen.naturalBiomes().layout().cellAt((p.x()&~15)+8,(p.z()&~15)+8).equals(island))
                return SmpPathfinder.BLOCKED;
            return 63;
        };
        var beach=SmpMailCoast.landing(lots.getFirst(),cz+port.coastSetback(),network,shore,heights,
                p->Math.abs(p.x()-cx)<58 && bottom.applyAsInt(p.move(0,4))<=60);
        if(!beach.isEmpty())paths.add(beach);
        var approach=beach.isEmpty()?new SmpPathfinder.Point(cx,cz+port.coastSetback()):beach.getFirst();
        var course=gates(gen,island,port,level,random);
        var yard=shipyard(gen,island,approach,lots,course,bottom);
        if(yard!=null) {
            lots.add(yard);
            if(!System.getProperty("tpirateswg.islandsQa","").isBlank())
                com.mojang.logging.LogUtils.getLogger().warn("SMP naval shipyard {} {} {}",yard.x(),yard.y(),yard.z());
        }
        for(int n=0;n<160;n++) {
            int x=approach.x()+randomSite.nextInt(-28,29);
            int z=approach.z()+randomSite.nextInt(9,24)+n/12;
            if(course.stream().anyMatch(gate->Math.abs(gate.getX()-x)<17 && Math.abs(gate.getZ()-z)<15))continue;
            if(lots.stream().anyMatch(s->s.overlaps(x,z,model)))continue;
            if(yard!=null && Math.hypot(yard.x()-x,yard.z()-z)>80)continue;
            boolean clear=true;
            for(int dx:new int[]{-10,0,10})for(int dz:new int[]{-6,0,6})
                if(!gen.naturalBiomes().layout().cellAt(((x+dx)&~15)+8,((z+dz)&~15)+8).equals(island)
                        || bottom.applyAsInt(new SmpPathfinder.Point(x+dx,z+dz))>=59)clear=false;
            if(!clear)continue;
            lots.addFirst(new SmpRoutes.Site("longship",x,62,z,0,model));
            return;
        }
        com.mojang.logging.LogUtils.getLogger().error("Missing naval launch {}",island.salt());
    }

    private static SmpRoutes.Site shipyard(NaturalChunkGenerator gen,NaturalIslands.Island island,
                                           SmpPathfinder.Point approach,java.util.List<SmpRoutes.Site> lots,
                                           java.util.List<BlockPos> course,
                                           java.util.function.ToIntFunction<SmpPathfinder.Point> bottom) {
        var model=SmpModels.coastal(SHIPYARD,0);
        if(model==null)return null;
        SmpRoutes.Site best=null;
        int bestScore=Integer.MAX_VALUE;
        for(int dx=-12;dx<=12;dx+=2) for(int start=-3;start<=7;start++) {
            int x=approach.x()+dx,z=approach.z()+start+model.length()/2;
            if(lots.stream().anyMatch(site->site.overlaps(x,z,model))
                    || course.stream().anyMatch(gate->Math.abs(gate.getX()-x)<22 && Math.abs(gate.getZ()-z)<19))
                continue;
            int ground=bottom.applyAsInt(new SmpPathfinder.Point(x,z-model.length()/2-1));
            if(ground<61 || ground>65)continue;
            var site=new SmpRoutes.Site(SHIPYARD,x,Math.max(64,ground),z,0,model);
            boolean fits=true;
            for(var cell:model.cells()) {
                if(cell.y()!=0)continue;
                var pos=site.at(cell);
                int u=pos.getX(),v=pos.getZ();
                int depth=site.y()-bottom.applyAsInt(new SmpPathfinder.Point(u,v));
                if(depth<0 || depth>16 || !gen.naturalBiomes().layout().cellAt((u&~15)+8,(v&~15)+8).equals(island)) {
                    fits=false;
                    break;
                }
            }
            if(!fits || bottom.applyAsInt(new SmpPathfinder.Point(x-5,z+15))>61)continue;
            int score=Math.abs(dx)*3+Math.abs(start)*2;
            if(score<bestScore) {
                best=site;
                bestScore=score;
            }
        }
        if(best==null)com.mojang.logging.LogUtils.getLogger().warn("SMP naval shipyard misses shore {}",island.salt());
        return best;
    }

    static void supportShipyard(SmpRoutes.Site site,net.minecraft.world.level.chunk.ChunkAccess chunk) {
        var bounds=chunk.getPos();
        if(Math.abs(bounds.getMiddleBlockX()-site.x())>8+site.model().width()/2
                || Math.abs(bounds.getMiddleBlockZ()-site.z())>8+site.model().length()/2)return;
        for(var cell:site.model().cells()) {
            if(cell.y()!=0 || !cell.state().is(Blocks.STRIPPED_DARK_OAK_LOG))continue;
            var pos=site.at(cell);
            if(!bounds.equals(new net.minecraft.world.level.ChunkPos(pos)))continue;
            for(int depth=1;depth<=16;depth++) {
                var below=pos.below(depth);
                if(chunk.getBlockState(below).blocksMotion())break;
                chunk.setBlockState(below,cell.state(),false);
            }
        }
    }

    private static boolean workshop(NaturalChunkGenerator gen,net.minecraft.server.level.ServerLevel level,
                                    NaturalIslands.Island island,BlockPos pos) {
        for(var lot:gen.routes.plan(gen,island,level,level.getChunkSource().randomState()))
            if(lot.name().equals("ilha_dos_homens_oficina") || lot.name().equals(SHIPYARD))
                for(var c:lot.model().cells())if(c.state().is(Blocks.STONECUTTER) && pos.equals(lot.at(c)))return true;
        return false;
    }

    static void finish(ServerPlayer player,NaturalIslands.Island island,long ticks) {
        if(player.isCreative() || ticks<=0)return;
        var root=player.getPersistentData();
        var journal=root.getCompound(Player.PERSISTED_NBT_TAG);
        String key="tpirateswg.regatta."+Long.toHexString(island.salt());
        long best=journal.getLong(key);
        if(best==0 || ticks<best)journal.putLong(key,ticks);
        root.put(Player.PERSISTED_NBT_TAG,journal);
        player.sendSystemMessage(Component.literal("Melhor volta na enseada: "+journal.getLong(key)/20.0+
                " s. Leve uma tábua de carvalho ao cortador de pedras da oficina da enseada."));
    }

    @SubscribeEvent
    static void use(PlayerInteractEvent.RightClickBlock event) {
        if(!(event.getEntity() instanceof ServerPlayer player) || player.isSpectator() || player.isCreative()
                || event.getHand()!=InteractionHand.MAIN_HAND || player.isShiftKeyDown())return;
        if(!event.getItemStack().is(Items.OAK_PLANKS))return;
        var level=player.serverLevel();
        if(!(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator gen))return;
        var src=gen.naturalBiomes();
        if(src.chart()==null || src.chart().atlas.version()!=2)return;
        var pos=event.getPos();
        var island=src.layout().cellAt(pos.getX(),pos.getZ());
        if(!island.occupied() || !src.chart().definition(island).id().equals("ilha_dos_homens")
                || !player.canInteractWithBlock(pos,0))return;
        if(!workshop(gen,level,island,pos)
                || !level.getBlockState(pos).is(Blocks.STONECUTTER))return;
        String key="tpirateswg.regatta."+Long.toHexString(island.salt());
        var root=player.getPersistentData();
        var journal=root.getCompound(Player.PERSISTED_NBT_TAG);
        long best=journal.getLong(key), logged=journal.getLong(key+".workshop");
        if(best==0)player.sendSystemMessage(Component.literal(
                "Largue de barco no par verde, cruze as quatro passagens e volte ao verde."));
        else if(logged==0 || best<logged) {
            journal.putLong(key+".workshop",best);
            root.put(Player.PERSISTED_NBT_TAG,journal);
            player.sendSystemMessage(Component.literal("Registro naval atualizado para "+best/20.0+" s."));
            if(logged==0) {
                event.getItemStack().shrink(1);
                var sail=new ItemStack(Items.OAK_CHEST_BOAT);
                if(!player.addItem(sail))player.drop(sail,false);
            }
        } else player.sendSystemMessage(Component.literal("Supere "+logged/20.0+" s para atualizar a marca da oficina."));
        event.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
        event.setCanceled(true);
    }
}
