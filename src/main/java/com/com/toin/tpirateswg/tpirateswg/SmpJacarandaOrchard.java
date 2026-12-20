package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.placement.BlockPredicateFilter;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.material.Fluids;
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
final class SmpJacarandaOrchard {
    private static final java.util.Map<NaturalChunkGenerator,
            java.util.concurrent.ConcurrentMap<NaturalIslands.Island,java.util.Optional<SmpRoutes.Site>>> GROVES=
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());

    static Holder<PlacedFeature> coastalFeature(Holder<Biome> biome,Holder<PlacedFeature> feature) {
        if(!biome.unwrapKey().map(key->key.location().toString().equals("biomeswevegone:jacaranda_jungle")).orElse(false)
                || !feature.unwrapKey().map(key->key.location().toString().equals("biomeswevegone:huge_mushrooms")).orElse(false))
            return feature;

        var original=feature.value();
        var placement=new java.util.ArrayList<>(original.placement());
        // The source heightmap also returns the water surface. Giant mushrooms
        // still use their original random attempts on the island's dry ground.
        var wet=BlockPredicate.matchesFluids(new Vec3i(0,-1,0),Fluids.WATER,Fluids.FLOWING_WATER);
        placement.add(BlockPredicateFilter.forPredicate(BlockPredicate.not(wet)));
        return Holder.direct(new PlacedFeature(original.feature(),java.util.List.copyOf(placement)));
    }

    static SmpRoutes.Site grove(NaturalChunkGenerator gen,NaturalIslands.Island island,
                               net.minecraft.world.level.LevelHeightAccessor level,
                               net.minecraft.world.level.levelgen.RandomState random) {
        var byIsland=GROVES.computeIfAbsent(gen,ignored->new java.util.concurrent.ConcurrentHashMap<>());
        return byIsland.computeIfAbsent(island,key->java.util.Optional.ofNullable(
                chooseGrove(gen,key,level,random))).orElse(null);
    }

    private static SmpRoutes.Site chooseGrove(NaturalChunkGenerator gen,NaturalIslands.Island island,
                                             net.minecraft.world.level.LevelHeightAccessor level,
                                             net.minecraft.world.level.levelgen.RandomState random) {
        var rng=new java.util.SplittableRandom(island.salt() ^ 0x4f524348415244L);
        var land=new SmpRouteHeights(gen,level,random);
        SmpRoutes.Site choice=null;
        double best=Double.POSITIVE_INFINITY;
        for(int attempt=0;attempt<240;attempt++) {
            double angle=rng.nextDouble(-1.22,1.22);
            double radius=island.radius()*rng.nextDouble(.52,.89);
            int x=island.x()+(int)(Math.sin(angle)*radius);
            int z=island.z()+(int)(Math.cos(angle)*radius);
            double inland=island.interior(x,z);
            if(inland<23 || inland>island.radius()*.42)continue;
            int turn=rng.nextInt(4);
            var m=SmpModels.coastal("orchard",turn);
            if(m==null)return null;
            int low=320,high=-64;
            for(int u:new int[]{-m.width()/2,0,(m.width()-1)/2})
                for(int v:new int[]{-m.length()/2,0,(m.length()-1)/2}) {
                    int y=land.at(x+u,z+v);
                    low=Math.min(low,y);
                    high=Math.max(high,y);
                }
            if(low<65 || high-low>1)continue;
            double cost=Math.abs(inland-58)+.4*Math.abs(high-77)+10*(high-low);
            if(cost>=best)continue;
            var site=new SmpRoutes.Site("orchard",x,high,z,turn,m);
            boolean owns=true;
            for(var c:m.cells()) {
                var p=site.at(c);
                if(!gen.naturalBiomes().layout().cellAt((p.getX()&~15)+8,(p.getZ()&~15)+8).equals(island)) {
                    owns=false;
                    break;
                }
            }
            if(!owns)continue;
            choice=site;
            best=cost;
        }
        if(choice==null)com.mojang.logging.LogUtils.getLogger().warn("No natural orchard fit {}",island.salt());
        return choice;
    }

    @SubscribeEvent
    static void use(PlayerInteractEvent.RightClickBlock event) {
        if(!(event.getEntity() instanceof ServerPlayer player) || player.isSpectator() || player.isCreative()
                || event.getHand()!=InteractionHand.MAIN_HAND || player.isShiftKeyDown())return;
        if(!event.getItemStack().is(Items.WHEAT_SEEDS))return;
        var block=player.serverLevel().getBlockState(event.getPos());
        if(!block.is(Blocks.COMPOSTER) && !block.is(net.minecraft.tags.BlockTags.LEAVES))return;
        var level=player.serverLevel();
        if(!(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator gen))return;
        var src=gen.naturalBiomes();
        if(src.chart()==null || src.chart().atlas.version()!=2)return;
        var pos=event.getPos();
        var island=src.layout().cellAt(pos.getX(),pos.getZ());
        if(!island.occupied() || !src.chart().definition(island).id().equals("ilha_dos_papagaios")
                || !player.canInteractWithBlock(pos,0))return;
        var root=player.getPersistentData();
        var journal=root.getCompound(Player.PERSISTED_NBT_TAG);
        String key="tpirateswg.orchard."+Long.toHexString(island.salt());
        int flags=journal.getInt(key);
        if(flags==7)return;
        String hint;
        if(block.is(Blocks.COMPOSTER)) {
            var orchard=SmpModels.coastal("orchard",0);
            var planned=grove(gen,island,level,level.getChunkSource().randomState());
            boolean store=planned!=null && java.util.Arrays.stream(planned.model().cells())
                    .anyMatch(c->c.state().is(Blocks.COMPOSTER) && planned.at(c).equals(pos));
            if(!store && orchard!=null) {
                var grove=new SmpRoutes.Site("orchard",island.x(),SmpSalmoura.floor(SmpTerrain.BIRDS,0,-18),
                        island.z()-18,0,orchard);
                for(var cell:orchard.cells())
                    if(cell.state().is(Blocks.COMPOSTER) && grove.at(cell).equals(pos))store=true;
            }
            for(var d:net.minecraft.core.Direction.Plane.HORIZONTAL) {
                var p=pos.relative(d);
                if(level.hasChunkAt(p) && level.getBlockState(p).is(Blocks.CHEST)
                        && level.getBlockState(pos.below()).is(Blocks.JUNGLE_PLANKS))store=true;
            }
            if(!store)return;
            if(flags!=3)hint="Com sementes de trigo, toque as folhas do jacarandá perto de um papagaio e de um tucano.";
            else {
                flags=7;
                var fruit=new ItemStack(Items.GOLDEN_APPLE);
                if(!player.addItem(fruit))player.drop(fruit,false);
                hint="As duas aves revelaram a reserva de frutas junto à composteira.";
            }
        } else {
            var id=net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block.getBlock());
            if(!id.getPath().endsWith("jacaranda_leaves"))return;
            var birds=level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class,
                    new net.minecraft.world.phys.AABB(pos).inflate(14),b->b.isAlive() && player.hasLineOfSight(b));
            for(var bird:birds) {
                if(bird instanceof net.minecraft.world.entity.animal.Parrot)flags|=1;
                if(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(bird.getType())
                        .toString().equals("alexsmobs:toucan"))flags|=2;
            }
            hint=switch(flags) {
                case 0 -> "Procure um papagaio ou tucano visível entre as copas.";
                case 1 -> "O papagaio deixou uma pista. Observe o tucano entre os jacarandás.";
                case 2 -> "O tucano deixou uma pista. Procure o papagaio entre as copas.";
                default -> "Volte com as sementes à composteira do pomar.";
            };
        }
        journal.putInt(key,flags);
        root.put(Player.PERSISTED_NBT_TAG,journal);
        player.sendSystemMessage(Component.literal(hint));
        event.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
        event.setCanceled(true);
    }
}
