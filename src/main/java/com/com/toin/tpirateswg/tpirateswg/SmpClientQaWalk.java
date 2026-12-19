package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Disposable client only. One initial positioning, then ordinary walking and jumping. */
final class SmpClientQaWalk {
    private static final boolean LOFT=Boolean.getBoolean("tpirateswg.loftQa");
    private static final boolean LAND=SmpClientQa.LAND;
    private static final boolean INTERIORS=Boolean.getBoolean("tpirateswg.interiorsQa");
    private record Stop(BlockPos floor, String photo, float yaw) {}
    private static CompletableFuture<List<Stop>> route;
    private static CompletableFuture<Boolean> arrival;
    private static int step, waiting, still, photos, dark, jumps, darkStreet, street;
    private static SmpTown streets;
    private static boolean saving, done;

    private static SmpTown.Site nearestMason(SmpTown town, List<BlockPos> gates) {
        var market=town.sites().stream().filter(s->s.name().equals("market")).findFirst().orElseThrow();
        var shore=gates.get(market.entrance());
        return town.sites().stream().filter(s->s.name().equals("masons_house_1"))
                .min(java.util.Comparator.comparingDouble(s->shore.distSqr(gates.get(s.entrance())))).orElseThrow();
    }

    private static List<Stop> residences(IntegratedServer server,UUID id,SmpTown town) {
        var stops=new ArrayList<Stop>();
        var gates=town.entrances();
        BlockPos previous=null;
        var styles = Boolean.getBoolean("tpirateswg.workshopsQa")
                ? List.of("masons_house_1","butcher_shop_1") : List.of("ctov_beach","ctov_plains");
        for (String style:styles) {
            var site=style.equals("masons_house_1") ? nearestMason(town,gates)
                    : town.sites().stream().filter(s->s.name().equals(style)).findFirst().orElseThrow();
            var gate=gates.get(site.entrance());
            if (previous!=null) {
                int before=stops.size();
                road(stops,town,previous,gate);
                int length=stops.size()-before;
                System.out.println("SMP residential street steps="+length);
                for(int n=1;n<=3;n++) {
                    int index=before-1+length*n/4;
                    var here=stops.get(index).floor;
                    var ahead=stops.get(Math.min(stops.size()-1,index+7)).floor;
                    float facing=(float)Math.toDegrees(Math.atan2(here.getX()-ahead.getX(),ahead.getZ()-here.getZ()));
                    stops.set(index,new Stop(here,"rua-"+n,facing));
                }
                stops.removeLast(); // The door photo replaces the arrival, not another walking step.
            }
            var p=site.building();
            // Distance from the public street through the garden to the first door.
            int depth=switch(style) {
                case "masons_house_1" -> 3;
                case "butcher_shop_1" -> 6;
                default -> 2;
            };
            var inward=Direction.Plane.HORIZONTAL.stream().filter(face->{
                var at=gate.relative(face,depth);
                for (var c:p.model.cells())
                    if (c.x()+p.x==at.getX() && c.z()+p.z==at.getZ() && c.y()==1
                            && c.state().getBlock() instanceof DoorBlock) return true;
                return false;
            }).findFirst().orElseThrow();
            float yaw=inward.toYRot();
            stops.add(new Stop(gate,style+"-porta",yaw));
            for (int step=1;step<=depth+1;step++) stops.add(new Stop(gate.relative(inward,step).atY(p.y),
                    step==depth+1?style+"-dentro":null,yaw));
            for (int step=depth;step>=1;step--) stops.add(new Stop(gate.relative(inward,step).atY(p.y),null,yaw+180));
            stops.add(new Stop(gate,style+"-saida",yaw+180));
            previous=gate;
        }
        var start=stops.getFirst();
        server.overworld().setDayTime(6000);
        server.getPlayerList().getPlayer(id).teleportTo(server.overworld(),start.floor.getX()+.5,
                start.floor.getY()+1.1,start.floor.getZ()+.5,start.yaw,0);
        return List.copyOf(stops);
    }

    private static void road(List<Stop> stops, SmpTown town, BlockPos from, BlockPos to) {
        var pending = new ArrayDeque<BlockPos>();
        var parent = new HashMap<BlockPos,BlockPos>();
        pending.add(from);
        parent.put(from,from);
        while (!pending.isEmpty() && !parent.containsKey(to)) {
            var at = pending.remove();
            for (var face : Direction.Plane.HORIZONTAL) {
                var next = at.relative(face);
                int x = next.getX(), z = next.getZ();
                if (!town.pathAt(x,z)) continue;
                next = next.atY(town.at(x,z));
                if (Math.abs(next.getY()-at.getY()) <= 1 && parent.putIfAbsent(next,at)==null)
                    pending.add(next);
            }
        }
        if (!parent.containsKey(to)) throw new IllegalStateException("Disconnected street to "+to);
        var reverse = new ArrayDeque<Stop>();
        for (var at=to; !at.equals(from); at=parent.get(at)) reverse.push(new Stop(at,null,0));
        stops.addAll(reverse);
    }

    private static List<Stop> loft(IntegratedServer server,UUID id,SmpTown town) {
        var gates=town.entrances();
        var mason=nearestMason(town,gates);
        var gate=gates.get(mason.entrance());
        var p=mason.building();
        var inward=Direction.Plane.HORIZONTAL.stream().filter(face->{
            var door=gate.relative(face,3);
            return java.util.Arrays.stream(p.model.cells()).anyMatch(c->c.y()==1
                    && p.x+c.x()==door.getX() && p.z+c.z()==door.getZ()
                    && c.state().getBlock() instanceof DoorBlock);
        }).findFirst().orElseThrow();
        var up=inward.getCounterClockWise();
        var start=gate.relative(inward,4).atY(p.y);
        var foot=start.relative(inward,2);
        var top=foot.relative(up,4).above(4);
        var stops=new ArrayList<Stop>();
        stops.add(new Stop(start,"masons_house_1-dentro",inward.toYRot()));
        stops.add(new Stop(start.relative(inward),null,0));
        stops.add(new Stop(foot,"patamar",up.toYRot()));
        for(int i=1;i<=4;i++) stops.add(new Stop(foot.relative(up,i).above(i),null,0));
        stops.add(new Stop(top.relative(inward.getOpposite()),"andar",up.getOpposite().toYRot()));
        for(int i=4;i>=0;i--) stops.add(new Stop(foot.relative(up,i).above(i),null,0));
        stops.add(new Stop(foot.relative(inward),null,inward.toYRot()));
        stops.add(new Stop(foot.relative(inward,2),"fundos",inward.toYRot()));
        stops.add(new Stop(foot.relative(inward),null,inward.getOpposite().toYRot()));
        stops.add(new Stop(foot,null,0));
        stops.add(new Stop(start.relative(inward),null,0));
        stops.add(new Stop(start,"retorno",inward.getOpposite().toYRot()));
        server.overworld().setDayTime(14500);
        server.getPlayerList().getPlayer(id).teleportTo(server.overworld(),start.getX()+.5,
                start.getY()+1.1,start.getZ()+.5,inward.toYRot(),0);
        return List.copyOf(stops);
    }

    private static List<Stop> landing(SmpTown town) {
        var market=town.sites().stream().filter(s->s.name().equals("market")).findFirst().orElseThrow();
        var gates=town.entrances();
        var shore=gates.get(market.entrance());
        var mason=nearestMason(town,gates);
        var workshop=gates.get(mason.entrance());
        var stops=new ArrayList<Stop>();
        var deck=market.building();
        // The straight line at Z=0 ends over water. The gangway crosses at local Z=9.
        for(int z=6;z<=9;z++) stops.add(new Stop(new BlockPos(deck.x+21,deck.y+1,deck.z+z),
                z==6?"desembarque":null,90));
        for(int x=20;x>=0;x--) stops.add(new Stop(new BlockPos(deck.x+x,deck.y+1,deck.z+9),
                x==12?"passarela":null,90));
        for(int z=8;z>=6;z--) stops.add(new Stop(new BlockPos(deck.x,deck.y+1,deck.z+z),null,180));
        stops.add(new Stop(shore,null,90));
        road(stops,town,shore,workshop);
        var house=mason.building();
        var inward=Direction.Plane.HORIZONTAL.stream().filter(face->{
            var door=workshop.relative(face,3);
            return java.util.Arrays.stream(house.model.cells()).anyMatch(c->c.y()==1
                    && house.x+c.x()==door.getX() && house.z+c.z()==door.getZ()
                    && c.state().getBlock() instanceof DoorBlock);
        }).findFirst().orElseThrow();
        stops.set(stops.size()-1,new Stop(workshop,"oficina",inward.toYRot()));
        var bank=new BlockPos(-112,town.at(-112,-2),-2);
        road(stops,town,workshop,bank);
        for(int z=-3;z>=-26;z--) stops.add(new Stop(new BlockPos(-112,87,z),z==-26?"banco":null,180));
        System.out.println("SMP landing route "+stops.size()+" stops via "+workshop);
        return List.copyOf(stops);
    }

    private static List<Stop> prepare(IntegratedServer server, UUID id) {
        var level = server.overworld();
        var player = level.getPlayerByUUID(id);
        if (player == null || !server.getWorldData().getLevelName().equals("qa-smp-naval"))
            throw new IllegalStateException("Expected isolated SMP walk");
        var generator = (NaturalChunkGenerator)level.getChunkSource().getGenerator();
        var town = generator.naturalBiomes().chart().town();
        streets = town;
        if (LAND) return landing(town);
        if (LOFT) return loft(server,id,town);
        if (INTERIORS) return residences(server,id,town);
        var pier = new BlockPos(-173,town.at(-173,29),29);
        var bank = new BlockPos(-112,town.at(-112,-2),-2);
        var gate = new BlockPos(52,town.at(52,-40),-40);
        var stops = new ArrayList<Stop>();
        stops.add(new Stop(new BlockPos(-198,63,29),"cais",135));
        for (int x=-197;x<=-174;x++) stops.add(new Stop(new BlockPos(x,63,29),null,0));
        stops.add(new Stop(pier,null,0));
        road(stops,town,pier,bank);
        for (int z=-3;z>=-41;z--) stops.add(new Stop(new BlockPos(-112,87,z),
                z==-4?"ponte":z==-26?"banco":z==-41?"salao":null,180));
        for (int z=-40;z<-2;z++) stops.add(new Stop(new BlockPos(-112,87,z),null,0));
        stops.add(new Stop(bank,null,0));
        road(stops,town,bank,gate);
        for (int x=51;x>=24;x--) stops.add(new Stop(new BlockPos(x,x<=47?111:110,-40),
                x==51?"portao":x==24?"fortaleza":null,90));
        level.setDayTime(14500);
        server.getPlayerList().getPlayer(id).teleportTo(level,-197.5,64.1,29.5,135,0);
        System.out.println("SMP walk planned "+stops.size()+" stops");
        return List.copyOf(stops);
    }

    static void tick(Minecraft mc, IntegratedServer server) {
        if (done || saving) return;
        var id = mc.player.getUUID();
        if (route == null) {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.options.hideGui = false;
            if (!INTERIORS && !LAND) System.out.println("SMP client completed local return");
            route = server.submit(() -> prepare(server,id));
            return;
        }
        if (!route.isDone()) return;
        try {
            walk(mc,server,id);
        } catch (RuntimeException e) {
            tpirateswg.LOGGER.error("SMP walk failed",e);
            mc.options.keyUp.setDown(false);
            mc.options.keyJump.setDown(false);
            done = true;
            mc.stop();
        }
    }

    private static void walk(Minecraft mc, IntegratedServer server, UUID id) {
        var player = mc.player;
        var stops = route.join();
        if (step == stops.size()) {
            if (photos!=(LOFT?5:LAND?4:INTERIORS?9:6)) throw new IllegalStateException("Missing photos");
            System.out.println("SMP walk completed in survival steps="+(step-1)+" jumps="+jumps+" unlitSamples="+dark
                    +" unlitStreet="+darkStreet+"/"+street);
            done = true;
            mc.stop();
            return;
        }
        Stop stop = stops.get(step);
        BlockPos pos = stop.floor.above();
        Vec3 d = Vec3.atBottomCenterOf(pos).subtract(player.position());
        if (++waiting > (step==0?1800:260) || mc.gameMode.getPlayerMode()!=GameType.SURVIVAL || player.getAbilities().flying)
            throw new IllegalStateException("Stalled at "+player.position()+" step="+step+" target="+stop);
        if (!LAND && step==0 && (!mc.level.hasChunkAt(pos) || d.length()>1)) return;
        var keys = mc.options;
        keys.keyUp.setDown(false);
        keys.keyJump.setDown(false);
        if (INTERIORS && mc.level.getBlockState(pos).getBlock() instanceof DoorBlock) {
            var inward=Direction.fromYRot(stop.yaw);
            var door=pos;
            var state=mc.level.getBlockState(door);
            if (!state.getValue(DoorBlock.OPEN)) {
                player.setYRot(stop.yaw);
                player.setXRot(20);
                if (waiting%10==1) mc.gameMode.useItemOn(player,InteractionHand.MAIN_HAND,
                        new BlockHitResult(Vec3.atCenterOf(door),inward.getOpposite(),door,false));
                return;
            }
        }
        if (pos.equals(new BlockPos(-112,88,-33)) && stop.yaw==180) {
            BlockPos door = pos.north(2);
            var state = mc.level.getBlockState(door);
            if (!(state.getBlock() instanceof DoorBlock)) throw new IllegalStateException("Missing bank door");
            if (!state.getValue(DoorBlock.OPEN)) {
                player.setYRot(180);
                player.setXRot(20);
                mc.gameMode.useItemOn(player,InteractionHand.MAIN_HAND,
                        new BlockHitResult(Vec3.atCenterOf(door),Direction.SOUTH,door,false));
                return;
            }
        }
        if (LAND && step<28) {
            var shape=mc.level.getBlockState(stop.floor).getCollisionShape(mc.level,stop.floor);
            if (shape.isEmpty()) throw new IllegalStateException("Missing pier floor "+stop.floor);
            d=d.add(0,shape.max(Direction.Axis.Y)-1,0);
        }
        boolean stair = mc.level.getBlockState(stop.floor).getBlock() instanceof net.minecraft.world.level.block.StairBlock;
        if (d.horizontalDistance()>.29 || Math.abs(d.y)>(stair?.51:.48)) {
            if (d.horizontalDistance()>.12) {
                player.setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));
                player.setXRot(5);
                keys.keyUp.setDown(true);
            }
            if ((LAND && step==0 && (player.isInWater() || (player.onGround() && d.horizontalDistance()>1.1)))
                    || (player.onGround() && d.y>.55 && (!stair || waiting>15))) {
                keys.keyJump.setDown(true);
                jumps++;
            }
            return;
        }
        if (stop.photo!=null) {
            player.setYRot(stop.yaw);
            player.setXRot(INTERIORS && !stop.photo.startsWith("rua-")?9:-9);
            if (!player.onGround() || ++still<(step==0?180:35)) return;
            if (arrival==null) {
                arrival=server.submit(() -> {
                    var p=server.getPlayerList().getPlayer(id);
                    if (LAND && step==0 && p!=null) {
                        if (!p.onGround() || p.isInWater() || !p.getOnPos().equals(stop.floor)
                                || dev.ryanhcode.sable.Sable.HELPER.getTrackingSubLevel(p)!=null) return false;
                        System.out.println("SMP landing confirmed "+p.getOnPos());
                    }
                    if (INTERIORS && stop.photo.endsWith("-dentro") && p!=null) {
                        var site=streets.supportingSite(p.getOnPos());
                        if (site==null || !stop.photo.equals(site.name()+"-dentro")
                                || !SmpCartography.data(server.overworld().getDataStorage()).visited(id,site))
                            throw new IllegalStateException("Missing structure discovery at "+p.getOnPos());
                        System.out.println("SMP confirmed structure "+site.name()+" at "+p.getOnPos());
                    }
                    return p!=null && p.gameMode.getGameModeForPlayer()==GameType.SURVIVAL
                            && p.onGround() && p.position().distanceTo(Vec3.atBottomCenterOf(pos))<(LAND && step<28?.94:.75);
                });
                return;
            }
            if (!arrival.isDone()) return;
            if (!arrival.join()) throw new IllegalStateException("Server missed "+stop.photo);
            arrival=null;
            saving=true;
            System.out.println("SMP walk reached "+stop.photo+" feet="+player.position()+" step="+step);
            Screenshot.grab(mc.gameDirectory,"percurso-"+stop.photo+".png",mc.getMainRenderTarget(),
                    result -> mc.execute(() -> { photos++; saving=false; }));
        }
        boolean unlit = mc.level.getBrightness(LightLayer.BLOCK,pos)==0;
        if (unlit) {
            dark++;
            System.out.println("SMP walk unlit "+pos);
        }
        if (streets.pathAt(pos.getX(),pos.getZ())) {
            street++;
            if (unlit) {
                darkStreet++;
                System.out.println("SMP unlit street "+pos);
            }
        }
        still=waiting=0;
        step++;
    }
}
