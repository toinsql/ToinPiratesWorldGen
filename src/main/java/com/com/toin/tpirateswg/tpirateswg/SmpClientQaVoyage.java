package com.com.toin.tpirateswg.tpirateswg;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Disposable client. Position the test subject separately at each station. All item
 * interactions use the survival game mode. Never report these fixtures as a walking tour. */
final class SmpClientQaVoyage {
    private static CompletableFuture<String> job;
    private static int index, waiting, elapsed;
    private static boolean capture;
    private static Scenario scene;

    static boolean tick(Minecraft mc, IntegratedServer server,String ids) {
        var list=ids.split(",");
        if(job!=null) {
            if(!job.isDone())return false;
            String result;
            try { result=job.join(); }
            catch(RuntimeException e) {
                com.mojang.logging.LogUtils.getLogger().error("SMP survival failed "+list[index],e);
                result="failed";
            }
            job=null;
            if(result.startsWith("photo ")) {
                capture=true;
                Screenshot.grab(mc.gameDirectory,"sobrevivencia-"+result.substring(6)+".png",mc.getMainRenderTarget(),
                        done->mc.execute(()->capture=false));
            }
            mc.options.keyUp.setDown(result.equals("row"));
            if(result.equals("done") || result.equals("failed")) {
                index++; scene=null; elapsed=0; waiting=5;
            }
        }
        if(capture || waiting-->0)return false;
        if(index==list.length)return true;
        var id=mc.player.getUUID();
        String island=list[index];
        int ticks=++elapsed;
        job=server.submit(()->{
            var p=Objects.requireNonNull(server.getPlayerList().getPlayer(id));
            if(scene==null)scene=new Scenario(p,island);
            if(ticks>2400)throw new IllegalStateException("Timeout "+island+" phase "+scene.phase);
            return scene.step(p);
        });
        return false;
    }

    private static final class Scenario {
        final String id;
        final NaturalIslands.Island island;
        final List<SmpRoutes.Site> lots;
        final int x,z;
        int phase,delay,tries,before;
        Boat boat;
        BlockPos field,mill,crank,counter;
        final List<BlockPos> postal=new ArrayList<>();

        Scenario(ServerPlayer p,String id) {
            this.id=id;
            var level=p.serverLevel();
            var gen=(NaturalChunkGenerator)level.getChunkSource().getGenerator();
            island=gen.naturalBiomes().chart().sites().filter(s->s.definition().id().equals(id)).findFirst().orElseThrow().island();
            var district=SmpPorts.get(island.biomeIndex());
            lots=district.routes()?gen.routes.plan(gen,island,level,level.getChunkSource().randomState()):List.of();
            x=lots.isEmpty()?district.centerX(island):lots.getFirst().x();
            z=lots.isEmpty()?district.centerZ(island):lots.getFirst().z();
            p.stopRiding();
            p.closeContainer();
            p.setGameMode(GameType.SPECTATOR);
            level.setDayTime(2000);
            level.setWeatherParameters(6000,0,false,false);
            if(id.equals("ilha_dos_correios")) {
                var start=find("mail_tower","minecraft:lectern");
                var upper=find("mail_tower","minecraft:cartography_table");
                var cart=find("mail_cart","minecraft:cartography_table");
                var end=find("mail_quills","minecraft:fletching_table");
                postal.addAll(List.of(start,upper,end,start,upper,cart,end,end));
            } else if(id.equals("ilha_dos_moinhos")) {
                counter=find("grain_wheat","minecraft:composter");
                mill=find("grain_workshop","create:millstone");
                crank=find("grain_workshop","create:hand_crank");
                field=find("grain_wheat","minecraft:wheat");
            }
            p.teleportTo(level,lots.isEmpty()?x-112:x,130,lots.isEmpty()?z+55:z,180,35);
            delay=45;
            System.out.println("SMP survival start "+id+" isolated station setups");
        }

        BlockPos find(String name,String block) {
            var lot=lots.stream().filter(s->s.name().equals(name)).findFirst().orElseThrow();
            for(var cell:lot.model().cells())if(BuiltInRegistries.BLOCK.getKey(cell.state().getBlock()).toString().equals(block))
                return lot.at(cell);
            throw new IllegalStateException(name+" missing "+block);
        }
        static void require(boolean ok,String message) {
            if(!ok)throw new IllegalStateException(message);
        }
        static Item flour() {
            return BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse("create:wheat_flour")).orElseThrow();
        }
        void aim(ServerPlayer p,BlockPos pos) {
            var delta=Vec3.atCenterOf(pos).subtract(p.getEyePosition());
            p.setYRot((float)Math.toDegrees(Math.atan2(-delta.x,delta.z)));
            p.setXRot((float)-Math.toDegrees(Math.atan2(delta.y,delta.horizontalDistance())));
        }
        void stand(ServerPlayer p,BlockPos target) {
            var level=p.serverLevel();
            for(int r=1;r<=3;r++)for(int dy:new int[]{0,1,-1,2})
                for(int dx=-r;dx<=r;dx++)for(int dz=-r;dz<=r;dz++) {
                    if(Math.abs(dx)+Math.abs(dz)!=r)continue;
                    var feet=target.offset(dx,dy,dz);
                    if(!level.hasChunkAt(feet) || !level.getBlockState(feet).getCollisionShape(level,feet).isEmpty()
                            || !level.getBlockState(feet.above()).getCollisionShape(level,feet.above()).isEmpty()
                            || !level.getFluidState(feet).isEmpty())continue;
                    var floor=level.getBlockState(feet.below()).getCollisionShape(level,feet.below());
                    if(floor.isEmpty() || floor.max(Direction.Axis.Y)>1)continue;
                    var at=Vec3.atBottomCenterOf(feet);
                    var delta=Vec3.atCenterOf(target).subtract(at.add(0,1.62,0));
                    p.teleportTo(level,at.x,at.y+.01,at.z,(float)Math.toDegrees(Math.atan2(-delta.x,delta.z)),
                            (float)-Math.toDegrees(Math.atan2(delta.y,delta.horizontalDistance())));
                    p.setGameMode(GameType.SURVIVAL);
                    p.fallDistance=0;
                    delay=12;
                    return;
                }
            throw new IllegalStateException("No stance at "+target);
        }
        void use(ServerPlayer p,BlockPos target) {
            require(p.gameMode.isSurvival() && p.isAlive() && p.canInteractWithBlock(target,0),"Out of reach "+target+" from "+p.position());
            aim(p,target);
            var delta=p.getEyePosition().subtract(Vec3.atCenterOf(target));
            var face=Direction.getNearest(delta.x,delta.y,delta.z);
            var hit=new BlockHitResult(Vec3.atCenterOf(target).relative(face,.49),face,target,false);
            p.gameMode.useItemOn(p,p.serverLevel(),p.getMainHandItem(),InteractionHand.MAIN_HAND,hit);
        }
        void select(ServerPlayer p,Item item) {
            var inv=p.getInventory();
            for(int i=0;i<inv.items.size();i++) {
                var stack=inv.getItem(i);
                if(item==Items.AIR?!stack.isEmpty():!stack.is(item))continue;
                var old=inv.getItem(inv.selected);
                inv.setItem(inv.selected,stack);
                inv.setItem(i,old);
                return;
            }
            throw new IllegalStateException("Missing "+item);
        }
        String done(ServerPlayer p,String evidence) {
            require(p.isAlive() && p.gameMode.isSurvival(),"Invalid player state");
            System.out.println("SMP survival success "+id+" "+evidence);
            return "done";
        }
        String step(ServerPlayer p) {
            if(delay-->0)return "";
            if(phase==0) {
                if(!p.serverLevel().hasChunkAt(new BlockPos(x,80,z)) || !lots.isEmpty()
                        && lots.stream().anyMatch(l->!p.serverLevel().hasChunkAt(new BlockPos(l.x(),l.y(),l.z()))))return "";
                before=p.getInventory().countItem(Items.EMERALD);
                phase=1;
            }
            if(!postal.isEmpty())return post(p);
            if(mill!=null)return grind(p);
            return sail(p);
        }
        String post(ServerPlayer p) {
            int n=(phase-1)/2;
            if(n==postal.size())return done(p,"two stamps, repeated seal refused, emeralds=4");
            if(phase%2==1) {
                if(n==0)p.addItem(new ItemStack(Items.PAPER));
                stand(p,postal.get(n));
                phase++;
                return "";
            }
            select(p,Items.PAPER);
            use(p,postal.get(n));
            int stage=p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getInt("tpirateswg.mail.stage");
            int paid=p.getInventory().countItem(Items.EMERALD)-before;
            System.out.println("SMP post step="+n+" stage="+stage+" paid="+paid);
            require(stage==new int[]{1,2,0,1,1,2,3,3}[n] && paid==(n<2?0:n<6?2:4),"Postal stage "+n+" at "+postal.get(n));
            phase++; delay=5;
            return n==1 || n==5 || n==6?"photo correios-"+n:"";
        }
        String sail(ServerPlayer p) {
            var level=p.serverLevel();
            if(phase==1) {
                if(!level.hasChunkAt(new BlockPos(x-112,62,z+55)))return "";
                before=p.getInventory().countItem(Items.SPYGLASS);
                p.teleportTo(level,x-111.5,63.2,z+55.5,180,0);
                p.setGameMode(GameType.SURVIVAL);
                boat=new Boat(level,x-111.5,63.1,z+55.5);
                boat.setYRot(180);
                require(level.addFreshEntity(boat) && p.startRiding(boat,true),"Boat launch failed");
                delay=22; phase++;
                return "";
            }
            require(p.getVehicle()==boat,"Boat lost");
            if(phase==2) {phase++;return "photo mares-entrada";}
            if(++tries%35==0)System.out.println("SMP arch crossing "+boat.position());
            if(boat.getZ()>z+12) {
                require(tries<550,"Boat stalled "+boat.position());
                return "row";
            }
            if(phase==3) {
                phase++;delay=12;
                return "photo mares-saida";
            }
            require(p.getInventory().countItem(Items.SPYGLASS)==before+1,"Spyglass missing");
            return done(p,"boat="+boat.getId()+" spyglass=1 exit="+boat.position());
        }
        String grind(ServerPlayer p) {
            var inv=p.getInventory();
            var level=p.serverLevel();
            switch(phase) {
                case 1 -> {
                    var wheat=lots.stream().filter(s->s.name().equals("grain_wheat")).findFirst().orElseThrow();
                    field=Arrays.stream(wheat.model().cells()).filter(c->c.state().is(Blocks.WHEAT)).map(wheat::at)
                        .filter(at->level.getBlockState(at).is(Blocks.WHEAT) && level.getBlockState(at).getValue(CropBlock.AGE)==7)
                        .min(Comparator.comparingDouble(at->at.distSqr(counter))).orElseThrow();
                    stand(p,field);phase++;
                }
                case 2 -> {
                    int harvest=0;
                    for(var at:BlockPos.betweenClosed(field.offset(-3,0,-3),field.offset(3,0,3))) {
                        var state=level.getBlockState(at);
                        if(state.is(Blocks.WHEAT) && state.getValue(CropBlock.AGE)==7 && p.canInteractWithBlock(at,0)
                                && p.gameMode.destroyBlock(at.immutable()) && ++harvest==8)break;
                    }
                    require(harvest>=4,"Insufficient harvest "+harvest);
                    phase++; delay=20;
                    return "photo moinhos-colheita";
                }
                case 3 -> {
                    // Collect the drops actually produced by the harvested plants.
                    for(var drop:level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,p.getBoundingBox().inflate(5)))
                        if(drop.getItem().is(Items.WHEAT))drop.playerTouch(p);
                    require(inv.countItem(Items.WHEAT)>=4,"Missing drops "+inv.countItem(Items.WHEAT));
                    stand(p,counter);
                    p.addItem(new ItemStack(flour(),4));phase++;
                }
                case 4 -> {
                    select(p,flour());use(p,counter);
                    require(inv.countItem(Items.EMERALD)==before && inv.countItem(flour())==4,"Outside flour was accepted");
                    p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
                    stand(p,mill);phase++;
                }
                case 5 -> {
                    select(p,Items.WHEAT);int wheat=inv.countItem(Items.WHEAT);
                    use(p,mill);
                    require(wheat-inv.countItem(Items.WHEAT)>=4,"Wheat not inserted "+wheat);
                    select(p,Items.AIR);
                    phase++;
                    return "photo moinhos-mo";
                }
                case 6 -> {
                    var entity=Objects.requireNonNull(level.getBlockEntity(mill));
                    try {
                        var output=(net.neoforged.neoforge.items.IItemHandler)entity.getClass().getField("outputInv").get(entity);
                        int count=0;
                        for(int n=0;n<output.getSlots();n++)if(output.getStackInSlot(n).is(flour()))count+=output.getStackInSlot(n).getCount();
                        if(tries%24==0)System.out.println("SMP mill crank="+tries+" speed="+entity.getClass().getMethod("getSpeed").invoke(entity)+" flour="+count);
                        if(count>=4) {delay=8;phase++;return "";}
                    } catch(ReflectiveOperationException ex) {throw new IllegalStateException(ex);}
                    require(++tries<280,"Mill did not produce four flour");
                    use(p,crank);delay=3;
                }
                case 7 -> {
                    use(p,mill);
                    require(inv.countItem(flour())>=4,"Could not collect milled flour, count="+inv.countItem(flour())+" hand="+p.getMainHandItem());
                    stand(p,counter);phase++;
                }
                case 8 -> {
                    select(p,flour());use(p,counter);
                    require(inv.countItem(Items.EMERALD)==before+2,"No mill reward");
                    phase++;delay=12;
                    return "photo moinhos-entrega";
                }
                default -> {return done(p,"harvest, outside flour refused, production=4 emeralds=2");}
            }
            return "";
        }
    }
}
