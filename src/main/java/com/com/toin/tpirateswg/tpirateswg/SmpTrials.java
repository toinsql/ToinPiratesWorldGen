package com.com.toin.tpirateswg.tpirateswg;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import static net.minecraft.world.level.block.Blocks.*;

/** Short, per-visitor trials. No tickets, forced loading or shared reset state. */
@EventBusSubscriber(modid=tpirateswg.MODID)
final class SmpTrials {
    record Gate(int x,int h,int z) {}
    record Course(String name,List<Gate> gates) {}
    private record Run(Course course,long start,int next) {}
    private static final Map<ServerPlayer,Run> runs=new WeakHashMap<>();
    // A reconnect replaces ServerPlayer. Remember that the runner must leave the line first.
    private static final String AT_FINISH="tpirateswg.arenaAtFinish";
    static boolean running(ServerPlayer player) {return runs.containsKey(player);}
    private static final String ARENA_BEST="tpirateswg.arenaLapTicks";

    static long recordLap(net.minecraft.nbt.CompoundTag data,long ticks) {
        long best=data.getLong(ARENA_BEST);
        if(ticks>0 && (best<=0 || ticks<best)) {
            data.putLong(ARENA_BEST,ticks);
            return ticks;
        }
        return best;
    }
    private static final Map<String,Course> courses=new HashMap<>();
    static {
        register("arena",0,0,24, -17,0,12, -17,0,-12, 0,0,-24, 17,0,-12, 17,0,12);
        register("naval",0,-3,87, -12,-3,108, 12,-3,135, -12,-3,162, 12,-3,191);
        register("park-legacy",12,0,-7, 0,9,-7, -16,27,-11, 0,16,-15, 16,3,-11);
        courses.put("park-legacy",new Course("park",courses.get("park-legacy").gates()));
        register("park",12+SmpParkRides.TRACK_X,0,-7+SmpParkRides.TRACK_Z,
                SmpParkRides.TRACK_X,9,-7+SmpParkRides.TRACK_Z,
                -16+SmpParkRides.TRACK_X,27,-11+SmpParkRides.TRACK_Z,
                SmpParkRides.TRACK_X,16,-15+SmpParkRides.TRACK_Z,
                16+SmpParkRides.TRACK_X,3,-11+SmpParkRides.TRACK_Z);
        for(String name:List.of("circus","clown")) {
            var gates=new ArrayList<Gate>();
            // Intermediate lit steps keep jump spans below three blocks.
            for(int n=0;n<16;n++) {
                double a=n*Math.PI/8;
                gates.add(new Gate((int)Math.round(6*Math.cos(a)),1+Math.min(n%8,8-n%8),
                        (int)Math.round(6*Math.sin(a))));
            }
            if(name.equals("clown"))Collections.reverse(gates);
            courses.put(name,new Course(name,List.copyOf(gates)));
        }
    }
    private static void register(String name,int... xyz) {
        var gates=new ArrayList<Gate>();
        for(int n=0;n<xyz.length;n+=3)gates.add(new Gate(xyz[n],xyz[n+1],xyz[n+2]));
        courses.put(name,new Course(name,List.copyOf(gates)));
    }
    static Course course(String theme){return courses.get(theme);}
    static Block marker(int index){return index==0?LIME_CONCRETE:SEA_LANTERN;}
    static final int CASINO_TARGETS=5;
    private record Round(long deadline,int step,int tokens,int targets) {}
    private static final Map<ServerPlayer,Round> tables=new WeakHashMap<>();

    static int target(long deadline,int step) {
        // Change sides between rounds. Consecutive taps always move to a new target.
        return target(deadline,step,CASINO_TARGETS);
    }

    private static int target(long deadline,int step,int targets) {
        return Math.floorMod(deadline+step*(1+Math.floorMod(deadline/targets,targets-1)),targets);
    }

    @SubscribeEvent
    static void play(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock event) {
        if(!(event.getEntity() instanceof ServerPlayer player) || player.isSpectator()
                || event.getHand()!=net.minecraft.world.InteractionHand.MAIN_HAND || !event.getItemStack().isEmpty()
                || !player.canInteractWithBlock(event.getPos(),0)
                || !player.serverLevel().getBlockState(event.getPos()).is(TARGET)
                || !(player.serverLevel().getChunkSource().getGenerator() instanceof NaturalChunkGenerator g)
                || g.naturalBiomes().chart()==null)return;
        var pos=event.getPos();
        var i=g.naturalBiomes().layout().cellAt(pos.getX(),pos.getZ());
        var district=SmpPorts.get(i.biomeIndex());
        if(district==null || !district.theme().equals("casino") || pos.getZ()!=district.centerZ(i)-24
                || pos.getY()!=district.floor()+2)return;
        int x=pos.getX()-district.centerX(i)-7;
        if(x<0 || x>=3*CASINO_TARGETS || x%3!=0)return;
        event.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
        event.setCanceled(true);
        long now=player.serverLevel().getGameTime();
        var round=tables.getOrDefault(player,new Round(-1,0,0,0));
        int tokens=round.tokens;
        if(now>round.deadline) {
            int targets=3;
            // Existing chunks can still contain the original three targets.
            for(int n=3;n<CASINO_TARGETS;n++) {
                var extra=pos.offset(3*n-x,0,0);
                if(!player.serverLevel().hasChunkAt(extra) || !player.serverLevel().getBlockState(extra).is(TARGET)) {
                    targets=3;
                    break;
                }
                targets++;
            }
            round=new Round(now+200,0,tokens,targets);
        } else if(x/3!=target(round.deadline,round.step,round.targets) || round.step==4) {
            boolean win=x/3==target(round.deadline,round.step,round.targets);
            if(win) {
                tokens++;
                // The glint leads back to the exchange inside the hall, never to a second cash payout.
                var booth=SmpMarket.localCounter(i);
                var toward=net.minecraft.world.phys.Vec3.atCenterOf(booth).subtract(player.position()).normalize();
                for(int n=1;n<=8;n++) {
                    var spark=player.position().add(toward.scale(n));
                    player.serverLevel().sendParticles(player,net.minecraft.core.particles.ParticleTypes.END_ROD,
                            false,spark.x,spark.y+1,spark.z,2,.08,.08,.08,.01);
                }
            }
            tables.put(player,new Round(-1,0,tokens,0));
            player.displayClientMessage(Component.translatable(win?"trial.tpirateswg.win":"trial.tpirateswg.miss",tokens),true);
            return;
        } else round=new Round(round.deadline,round.step+1,tokens,round.targets);
        tables.put(player,round);
        int next=district.centerX(i)+7+3*target(round.deadline,round.step,round.targets);
        player.serverLevel().sendParticles(player,net.minecraft.core.particles.ParticleTypes.WAX_ON,
                false,next+.5,pos.getY()+.5,pos.getZ()+1.12,12,.23,.23,.01,.02);
        player.displayClientMessage(Component.translatable("trial.tpirateswg.tap",
                target(round.deadline,round.step,round.targets)+1,round.step+1),true);
    }
    static boolean lowTide(long dayTime,boolean storm) {
        return !storm && Math.floorMod(dayTime,12000L)<6000;
    }
    static BlockPos tideDoor(NaturalIslands.Island island) {
        var region=SmpPorts.get(island.biomeIndex());
        return new BlockPos(region.centerX(island)-19,region.floor()-region.depth()+2,region.centerZ(island)+SmpTideCoast.grottoZ()+12);
    }

    @SubscribeEvent
    static void tideButton(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player))return;
        var level=player.serverLevel();
        var pos=event.getPos();
        if(!level.getBlockState(pos).is(STONE_BUTTON) || lowTide(level.getDayTime(),level.isThundering())
                || !(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator g)
                || g.naturalBiomes().chart()==null)return;
        var island=g.naturalBiomes().layout().cellAt(pos.getX(),pos.getZ());
        var region=SmpPorts.get(island.biomeIndex());
        if(region==null || !region.layout().equals("grotto"))return;
        var door=tideDoor(island);
        if(pos.equals(door.west().above()) && level.hasChunkAt(door)
                && level.getBlockState(door).is(IRON_DOOR) && level.getBlockState(door.below()).is(MOSSY_COBBLESTONE)
                && player.getZ()<door.getZ()+1) {
            event.setCancellationResult(net.minecraft.world.InteractionResult.FAIL);
            event.setCanceled(true);
        }
    }

    private record Passage(long salt, int boat, int entered) {}
    private static final Map<ServerPlayer, Passage> passages=new WeakHashMap<>();

    // Follow the arch, the beacon and the submerged gallery in either order.
    private static void secrets(ServerPlayer player,NaturalIslands.Island island,SmpPorts p) {
        int x=player.getBlockX()-p.centerX(island), z=player.getBlockZ()-p.centerZ(island);
        int y=player.getBlockY();
        var root=player.getPersistentData();
        String persisted=net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG;
        if(!root.contains(persisted))root.put(persisted,new net.minecraft.nbt.CompoundTag());
        var data=root.getCompound(persisted);
        var key="tpirateswg.tides."+Long.toHexString(island.salt())+".";
        for(String milestone:java.util.List.of("arch","beacon","pool"))
            if(root.getBoolean(key+milestone)) {
                data.putBoolean(key+milestone,true);
                root.remove(key+milestone);
            }
        String hint=null;
        if(Math.abs(x+112)<=17 && z>=21 && z<=54 && y>=61 && y<=65
                && player.getVehicle() instanceof Boat boat && !data.getBoolean(key+"arch")
                && (boat.isInWater() || player.serverLevel().getFluidState(boat.blockPosition().below())
                        .is(net.minecraft.tags.FluidTags.WATER))) {
            var attempt=passages.get(player);
            if(z>=47 && attempt==null)player.displayClientMessage(Component.translatable("tide.tpirateswg.hold"),true);
            if(z>=47)passages.put(player,new Passage(island.salt(),boat.getId(),player.tickCount));
            else if(z<=24 && attempt!=null && attempt.salt==island.salt() && attempt.boat==boat.getId()
                    && player.tickCount-attempt.entered<400 && player.tickCount>attempt.entered) {
                passages.remove(player);
                secret(player,key+"arch",new ItemStack(Items.SPYGLASS),"beacon");
                return;
            }
        } else passages.remove(player);
        if(Math.abs(x+44)<=8 && Math.abs(z+31)<=8 && y>=145 && y<=172 && !data.getBoolean(key+"beacon")) {
            var direction=net.minecraft.world.phys.Vec3.atCenterOf(
                    new BlockPos(p.centerX(island)+108,62,p.centerZ(island)+34)).subtract(player.getEyePosition());
            if(player.serverLevel().isNight() && player.getUseItem().is(Items.SPYGLASS)
                    && player.getLookAngle().dot(direction.normalize())>.985) {
                secret(player,key+"beacon",new ItemStack(Items.NAUTILUS_SHELL),"pool");
                return;
            }
            hint="beacon";
        } else if(Math.abs(x-108)<14 && z>=12 && z<=56 && !data.getBoolean(key+"pool")) {
            if(y>=52 && y<=58 && z<=30 && player.isUnderWater()) {
                secret(player,key+"pool",new ItemStack(Items.PRISMARINE_SHARD,4),"trade");
                return;
            }
            hint="pool";
        } else if(Math.abs(x-SmpTideCoast.harbor(island))<15 && z>=26 && z<=49 && y>=62 && y<=70
                && !data.getBoolean(key+"arch"))hint="arch";
        if(hint!=null && player.tickCount%200==0)
            player.displayClientMessage(Component.translatable("tide.tpirateswg."+hint),true);
    }

    private static void secret(ServerPlayer player,String key,ItemStack reward,String next) {
        player.getPersistentData().getCompound(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG).putBoolean(key,true);
        player.sendSystemMessage(Component.translatable("trip.tpirateswg.found",reward.getHoverName(),reward.getCount()));
        player.sendSystemMessage(Component.translatable("tide.tpirateswg."+next));
        if(!player.addItem(reward))player.drop(reward,false);
    }

    private static void tide(ServerPlayer player,NaturalIslands.Island island) {
        var level=player.serverLevel();
        boolean open=lowTide(level.getDayTime(),level.isThundering());
        var door=tideDoor(island);
        if(door.closerToCenterThan(player.position(),16) && level.hasChunkAt(door)) {
            var lower=level.getBlockState(door);
            var upper=level.getBlockState(door.above());
            if(lower.is(IRON_DOOR) && upper.is(IRON_DOOR) && level.getBlockState(door.below()).is(MOSSY_COBBLESTONE)
                    && lower.getValue(net.minecraft.world.level.block.DoorBlock.FACING)==net.minecraft.core.Direction.NORTH
                    && !lower.getValue(net.minecraft.world.level.block.DoorBlock.POWERED)) {
                var property=net.minecraft.world.level.block.DoorBlock.OPEN;
                // The original button faces the flooded room. The two cells south
                // of the door are the enclosed passage, including at high tide.
                var inside=new net.minecraft.world.phys.AABB(door.south()).expandTowards(0,1,1);
                open |= !level.getEntitiesOfClass(ServerPlayer.class,inside,
                        p->p.isAlive() && !p.isSpectator() && p.getZ()>=door.getZ()+1).isEmpty();
                if(lower.getValue(property)!=open && (open || level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,
                        new net.minecraft.world.phys.AABB(door).expandTowards(0,1,0),
                        e->e.isAlive() && !e.isSpectator()).isEmpty())) {
                    level.setBlock(door,lower.setValue(property,open),Block.UPDATE_CLIENTS);
                    level.setBlock(door.above(),upper.setValue(property,open),Block.UPDATE_CLIENTS);
                }
                return;
            }
        }
        // Old chunks may still contain the submerged grate.
        var gate=new BlockPos(island.x(),60,island.z()+28);
        if(!gate.closerToCenterThan(player.position(),30))return;
        // Replace only the original waterlogged grates or their own water sources.
        // An intact frame is required. Leave player builds and unloaded chunks alone.
        for(int x=-1;x<=1;x++) {
            var lintel=gate.offset(x,2,0);
            if(!level.hasChunkAt(lintel) || !level.getBlockState(lintel).is(MOSSY_COBBLESTONE))return;
        }
        if(!open && !level.getEntities(null,new net.minecraft.world.phys.AABB(gate).inflate(2)).isEmpty())return;
        for(int x=-1;x<=1;x++)for(int h=-1;h<=1;h++) {
            var pos=gate.offset(x,h,0);
            var state=level.getBlockState(pos);
            if(open && state.is(WAXED_COPPER_GRATE) && state.getFluidState().isSource())
                level.setBlock(pos,WATER.defaultBlockState(),Block.UPDATE_CLIENTS);
            if(!open && state.is(WATER) && state.getFluidState().isSource())
                level.setBlock(pos,WAXED_COPPER_GRATE.defaultBlockState().setValue(
                        net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED,true),Block.UPDATE_CLIENTS);
        }
    }
    // Sweep outward from the two original, glazed glowstone lamps of the ATi tower.
    private static void signal(ServerPlayer player,NaturalIslands.Island island,SmpPorts region) {
        var level=player.serverLevel();
        var lamp=SmpLighthouseTower.part(level,island,GLOWSTONE);
        if(lamp==null || level.hasChunkAt(lamp) && !level.getBlockState(lamp).is(GLOWSTONE))
            lamp=new BlockPos(region.centerX(island)-3,region.floor()+27,region.centerZ(island)+2);
        if(!lamp.closerToCenterThan(player.position(),232) || !level.hasChunkAt(lamp)
                || !level.getBlockState(lamp).is(GLOWSTONE))return;
        if(player.tickCount%100==0 && player.getMainHandItem().is(Items.PAPER)
                && lamp.closerToCenterThan(player.position(),45))
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "Use papel na bancada do faroleiro para mapear os destroços."),true);
        long phase=level.getGameTime()+island.salt();
        double angle=Math.floorMod(phase,160)*Math.PI/80;
        for(int r=2;r<=68;r+=3)
            level.sendParticles(player,net.minecraft.core.particles.ParticleTypes.END_ROD,true,
                    lamp.getX()+.5+r*Math.cos(angle),lamp.getY()+.5-r*.09,lamp.getZ()+.5+r*Math.sin(angle),
                    3,.22,.16,.22,0);
        if(Math.floorMod(phase,1200)<300 && player.getY()<74)
            level.sendParticles(player,net.minecraft.core.particles.ParticleTypes.CLOUD,false,
                    player.getX(),player.getY()+1,player.getZ(),14,7,.7,7,.005);
    }

    private static final String SAMPLES="tpirateswg.seasonSamples";
    @SubscribeEvent
    static void survey(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock event) {
        if(!(event.getEntity() instanceof ServerPlayer player) || player.isSpectator() || player.isCreative()
                || event.getHand()!=net.minecraft.world.InteractionHand.MAIN_HAND
                || !event.getItemStack().is(net.minecraft.world.item.Items.SHEARS)
                || !player.canInteractWithBlock(event.getPos(),0)
                || !(player.serverLevel().getChunkSource().getGenerator() instanceof NaturalChunkGenerator g)
                || g.naturalBiomes().chart()==null)return;
        var pos=event.getPos();
        var island=g.naturalBiomes().layout().cellAt(pos.getX(),pos.getZ());
        if(island.biomeIndex()!=SmpPorts.kind("ilha_das_estacoes") || island.interior(pos.getX(),pos.getZ())<15)return;
        var level=player.serverLevel();
        var state=level.getBlockState(pos);
        if(!state.is(net.minecraft.tags.BlockTags.LEAVES) && !state.is(SHORT_GRASS) && !state.is(TALL_GRASS)
                && !state.is(FERN) && !state.is(LARGE_FERN))return;
        int bit=switch(level.getBiome(pos).unwrapKey().orElseThrow().location().toString()) {
            case "biomeswevegone:sakura_grove" -> 1;
            case "regions_unexplored:grassland" -> 2;
            case "biomesoplenty:seasonal_forest" -> 4;
            case "biomesoplenty:snowy_coniferous_forest" -> 8;
            default -> 0;
        };
        if(bit==0)return;
        var data=player.getPersistentData();
        int previous=data.getInt(SAMPLES)&15;
        int mask=previous|bit;
        data.putInt(SAMPLES,mask);
        if((previous&bit)==0) {
            var mote=switch(bit) {
                case 1 -> net.minecraft.core.particles.ParticleTypes.CHERRY_LEAVES;
                case 2 -> net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER;
                case 4 -> net.minecraft.core.particles.ParticleTypes.FALLING_HONEY;
                default -> net.minecraft.core.particles.ParticleTypes.SNOWFLAKE;
            };
            level.sendParticles(player,mote,false,pos.getX()+.5,pos.getY()+1.2,pos.getZ()+.5,8,.3,.15,.3,.01);
        }
        var message=Component.translatable("market.tpirateswg.samples",Integer.bitCount(mask));
        if(mask!=15) {
            String[] biomes={"biomeswevegone.sakura_grove","regions_unexplored.grassland",
                    "biomesoplenty.seasonal_forest","biomesoplenty.snowy_coniferous_forest"};
            String[] labels={"Sakuras","Campina","Mata outonal","Coníferas nevadas"};
            for(int i=0;i<4;i++)if((mask&(1<<i))==0)
                message.append(" · ").append(Component.translatableWithFallback("biome."+biomes[i],labels[i]));
        }
        player.displayClientMessage(message,true);
        event.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    static void redeemSamples(ServerPlayer player) {
        var data=player.getPersistentData();
        if(!player.isCreative() && data.getInt(SAMPLES)==15) {
            data.remove(SAMPLES);
            var reward=new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.GOLDEN_CARROT,6);
            if(!player.addItem(reward))player.drop(reward,false);
            player.sendSystemMessage(Component.translatable("market.tpirateswg.harvest_reward"));
        }
    }

    @SubscribeEvent
    static void tick(PlayerTickEvent.Post event) {
        if(!(event.getEntity() instanceof ServerPlayer player) || player.tickCount%2!=0)return;
        if(!player.isAlive()
                || !(player.serverLevel().getChunkSource().getGenerator() instanceof NaturalChunkGenerator g)
                || g.naturalBiomes().chart()==null) {runs.remove(player);return;}
        var pos=player.blockPosition();
        var island=g.naturalBiomes().layout().cellAt(pos.getX(),pos.getZ());
        var p=SmpPorts.get(island.biomeIndex());
        if(p!=null && p.theme().equals("light") && player.tickCount%4==0)signal(player,island,p);
        if(player.isSpectator() || player.getAbilities().flying) {runs.remove(player);return;}
        if(player.tickCount%20==0) {
            if(g.naturalBiomes().chart().atlas.version()==2)SmpShoreTrips.visit(player,island,p);
            if(p!=null && p.repeat())SmpFieldTrips.visit(player,island,p);
            else SmpMarket.showCounter(player,island,p);
        }
        if(p!=null && p.theme().equals("tide") && player.tickCount%20==0)tide(player,island);
        if(player.tickCount%4==0 && p!=null && p.theme().equals("tide") && !player.isCreative()
                && g.naturalBiomes().chart().atlas.version()==2 && SmpTideCoast.near(island,p,pos.getX(),pos.getZ(),0))
            secrets(player,island,p);
        if(SmpClownPlacement.active(g.naturalBiomes(),island)) {
            runs.remove(player);
            SmpClownRun.visit(player,g,island);
            return;
        }
        var c=p==null?null:course(p.theme());
        if(c!=null && c.name.equals("park") && player.getVehicle() instanceof AbstractMinecart) {
            var level=player.serverLevel();
            var old=new BlockPos(p.centerX(island)+12,p.floor(),p.centerZ(island)-7);
            var moved=old.offset(SmpParkRides.TRACK_X,0,SmpParkRides.TRACK_Z);
            if(level.hasChunkAt(old) && level.hasChunkAt(moved)
                    && level.getBlockState(old).is(REDSTONE_BLOCK)
                    && !level.getBlockState(moved).is(REDSTONE_BLOCK))
                c=course("park-legacy");
        }
        if(p!=null && p.amphitheatre() && player.isCreative()) {
            runs.remove(player);
            return;
        }
        if(player.getPersistentData().getBoolean(AT_FINISH)) {
            if(p!=null && p.amphitheatre() && c!=null) {
                var start=c.gates.getFirst();
                if(player.position().distanceToSqr(p.centerX(island)+start.x+.5,
                        p.floor()+start.h+.5,p.centerZ(island)+start.z+.5)<9)return;
            }
            player.getPersistentData().remove(AT_FINISH);
        }
        int courseX = p == null ? 0 : p.centerX(island);
        int courseZ = p == null ? 0 : p.centerZ(island);
        int courseY = p == null ? 0 : p.floor();
        if (c != null && p.id().equals("ilha_do_circo") && p.routes()) {
            var site = SmpRoutes.nearby(p, island, new net.minecraft.world.level.ChunkPos(pos))
                    ? SmpCircusPavilion.site(g, island, player.serverLevel()) : null;
            if (site == null) { runs.remove(player); return; }
            courseX = site.x();
            courseY = site.y();
            courseZ = site.z();
        }
        boolean coastalRace=p!=null && p.routes() && p.theme().equals("naval");
        if(c==null || Math.abs(pos.getX()-courseX)>(coastalRace?78:32) || Math.abs(pos.getZ()-courseZ)>220) {
            runs.remove(player);return;
        }
        boolean sail=c.name.equals("naval"),rail=c.name.equals("park");
        if(sail?!(player.getVehicle() instanceof Boat):rail?!(player.getVehicle() instanceof AbstractMinecart)
                :!player.onGround() || player.isPassenger())return;
        long now=player.serverLevel().getGameTime();
        var r=runs.get(player);
        if(r!=null && (r.course!=c || now-r.start>2400)){runs.remove(player);r=null;}
        int index=r==null?0:r.next%c.gates.size();
        var gate=c.gates.get(index);
        BlockPos center;
        if(sail && p.routes()) {
            var level=player.serverLevel();
            var planned=SmpNavalWorkshop.gates(g,island,p,level,level.getChunkSource().randomState());
            if(planned.size()!=c.gates.size())return;
            center=planned.get(index);
        } else center=new BlockPos(courseX+gate.x,courseY+gate.h,courseZ+gate.z);
        if(p.amphitheatre()) {
            if(player.tickCount%10==0 && center.closerToCenterThan(player.position(),62))
                player.serverLevel().sendParticles(player,net.minecraft.core.particles.ParticleTypes.END_ROD,
                        false,center.getX()+.5,center.getY()+1.4,center.getZ()+.5,9,.42,.48,.42,.01);
            if(!center.closerToCenterThan(player.position(),2.6) || player.getOnPos().getY()!=center.getY())return;
        } else {
            if(!center.closerToCenterThan(player.position(),sail?4.5:rail?1.9:1.4))return;
            if(!sail && !rail && !player.getOnPos().equals(center))return;
            var check=sail?center.offset(5,2,0):center;
            if(!player.serverLevel().hasChunkAt(check) || !player.serverLevel().getBlockState(check)
                    .is(rail?REDSTONE_BLOCK:marker(index)))return;
        }
        if(r==null) {
            runs.put(player,new Run(c,now,1));
            player.displayClientMessage(Component.translatable("trial.tpirateswg."+c.name),true);
        } else if(index==0) {
            runs.remove(player);
            if(p.amphitheatre()) {
                player.getPersistentData().putBoolean(AT_FINISH,true);
                long lap=now-r.start;
                long best=recordLap(player.getPersistentData(),lap);
                player.displayClientMessage(Component.translatable("trial.tpirateswg.arena_time",
                        lap/20.0,best/20.0),false);
                return;
            }
            player.displayClientMessage(Component.translatable("trial.tpirateswg.finish",(now-r.start)/20.0),false);
            if(sail && g.naturalBiomes().chart().atlas.version()==2)
                SmpNavalWorkshop.finish(player,island,now-r.start);
            if(rail && !player.isCreative() && g.naturalBiomes().chart().atlas.version()==2) {
                var cache=new BlockPos(p.centerX(island),p.floor()-1,p.centerZ(island)-3);
                if(player.serverLevel().hasChunkAt(cache)) {
                    boolean buried=player.serverLevel().getBlockState(cache).is(GOLD_BLOCK);
                    player.sendSystemMessage(Component.translatable("shore.tpirateswg."+(buried?"gondola":"spent")));
                    if(buried)player.serverLevel().sendParticles(player,net.minecraft.core.particles.ParticleTypes.END_ROD,
                            false,cache.getX()+.5,cache.getY()+6.5,cache.getZ()+.5,18,.8,.6,.35,.02);
                }
            }
        } else {
            runs.put(player,new Run(c,r.start,r.next+1));
            player.displayClientMessage(Component.translatable("trial.tpirateswg.gate",r.next+1,c.gates.size()),true);
        }
    }
}
