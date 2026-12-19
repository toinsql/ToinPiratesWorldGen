package com.com.toin.tpirateswg.tpirateswg;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/** Development-only check of the actual SMP join, Sable client tracking and local round trip. */
final class SmpClientQa {
    private static final boolean REMOTE = Boolean.getBoolean("tpirateswg.remoteQa");
    private static final boolean ROW = Boolean.getBoolean("tpirateswg.rowQa");
    static final boolean LAND = ROW && Boolean.getBoolean("tpirateswg.landQa");
    private static volatile BlockPos pier;
    private static int strokes;
    private static final String[] SHOTS = ROW
            ? new String[]{"praia", "conves", "lancamento", "chegada"}
            : REMOTE
            ? new String[]{"praia", "conves", "lancamento", "ida", "volta", "ceu", "retorno", "remo"}
            : new String[]{"praia", "conves", "lancamento", "ida", "volta", "remo"};
    private static SmpTransit.Destination remoteTicket;
    private static int phase;
    private static int ticks;
    private static int settled;
    private static boolean started;
    private static boolean saving;
    private static CompletableFuture<Frame> sample;
    // Server-thread state for the single disposable world.
    private static SmpTransit.Crossing crossing;
    private static final String EXPECTED = System.getProperty("tpirateswg.rejoinHull");
    private static UUID hull = EXPECTED == null ? null : UUID.fromString(EXPECTED);
    private static Vec3 home, rowStart;
    private static int action;
    private static int lost;

    private record Frame(UUID id, Vec3 center, Vec3 feet) {}

    static boolean readyForSurvey() {
        return phase == SHOTS.length && !saving;
    }

    static void tick(Minecraft client, IntegratedServer server) {
        if (saving) return;
        if (LAND && phase == SHOTS.length) {
            if (!started) tpirateswg.LOGGER.warn("SMP client completed continuous rowing");
            started = true;
            SmpClientQaWalk.tick(client,server);
            return;
        }
        // Starter books from other mods can occupy the first slots.
        if (phase == 2) {
            var inventory = client.player.getInventory();
            var oar = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse("create_high_seas:oar_of_boat")).orElseThrow();
            for (int slot = 0; slot < 9; slot++) {
                if (inventory.getItem(slot).is(oar)) {
                    if (inventory.selected != slot) tpirateswg.LOGGER.warn("SMP QA selecting oar in hotbar slot {}", slot);
                    inventory.selected = slot;
                    break;
                }
            }
        }
        client.options.keyShift.setDown(phase == 2);
        boolean rowing = phase == SHOTS.length - 1;
        if (rowing) {
            float yaw = 90;
            if (ROW && pier != null) {
                double dx = Math.max(5,client.player.getX() - pier.getX() - .5);
                yaw += (float)Math.toDegrees(Math.atan2(client.player.getZ() - .5,dx));
            }
            client.player.setYRot(yaw);
            client.player.setXRot(8);
            // Drive the ordinary High Seas use-key handler. No synthetic motor impulses.
            client.options.keyUse.setDown(!ROW || settled == 0);
        }
        if (phase == 1 && Boolean.getBoolean("tpirateswg.stopOnSand")) {
            tpirateswg.LOGGER.warn("SMP client stopping on sand " + hull);
            client.stop();
            saving = true;
            return;
        }
        if (phase == SHOTS.length) {
            tpirateswg.LOGGER.warn(ROW ? "SMP client completed continuous rowing" : "SMP client completed local return");
            client.stop();
            saving = true;
            return;
        }
        if (++ticks > (rowing ? (ROW ? 6200 : 400) : 1800)) {
            client.options.keyUse.setDown(false);
            System.err.println("SMP client timeout in " + SHOTS[phase]);
            client.stop();
            saving = true;
            return;
        }
        if (!started) {
            client.options.hideGui = true;
            client.options.setCameraType(CameraType.FIRST_PERSON);
            started = true;
        }
        if (sample == null) {
            var playerId = client.player.getUUID();
            int stage = phase;
            sample = server.submit(() -> observe(server, playerId, stage));
            return;
        }
        if (!sample.isDone()) return;
        Frame frame;
        try {
            frame = sample.join();
        } catch (RuntimeException error) {
            tpirateswg.LOGGER.error("SMP client QA failed", error);
            client.stop();
            saving = true;
            return;
        }
        sample = null;
        if (frame == null) return;
        var container = SubLevelContainer.getContainer(client.level);
        var ship = container == null ? null : container.getSubLevel(frame.id);
        if (ship == null || ship.logicalPose().position().distance(frame.center.x, frame.center.y, frame.center.z) > 1
                || client.player.position().distanceTo(frame.feet) > 1
                || (phase > 0 && Sable.HELPER.getTrackingSubLevel(client.player) != ship)) {
            settled = 0;
            return;
        }
        if (phase == 0) client.player.lookAt(Anchor.EYES, frame.center);
        else {
            client.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            if (!rowing) client.player.setYRot(-90);
            client.player.setXRot(rowing ? 8 : 24);
        }
        if (++settled < (phase == 0 ? 100 : ROW && rowing ? 3 : 35)) return;
        if (rowing) client.options.keyUse.setDown(false);
        String name = "smp-" + phase + "-" + SHOTS[phase] + ".png";
        tpirateswg.LOGGER.warn("SMP client synchronized " + name + " hull " + frame.id + " at " + frame.center
                + " feet " + frame.feet + " fps " + client.getFps());
        saving = true;
        Screenshot.grab(client.gameDirectory, name, client.getMainRenderTarget(), result -> client.execute(() -> {
            tpirateswg.LOGGER.warn("SMP screenshot " + result.getString());
            ticks = settled = 0;
            phase++;
            if (LAND && phase == SHOTS.length) started = false;
            saving = false;
        }));
    }

    // Post events without damaging anyone or changing terrain. Probe both directions of the boundary.
    private static void protections(net.minecraft.server.level.ServerPlayer player) {
        var level = player.serverLevel();
        var bus = net.neoforged.neoforge.common.NeoForge.EVENT_BUS;
        var other = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level,
                new com.mojang.authlib.GameProfile(new UUID(2235, 42), "SmpZoneProbe"));
        for (int x : new int[]{0, 390, 391, 650}) {
            var pos = new BlockPos(x,71,0);
            other.setPos(x+.5,71,.5);
            boolean expected = x<=390;
            var breaking = new net.neoforged.neoforge.event.level.BlockEvent.BreakEvent(
                    level, pos, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), player);
            var attack = new net.neoforged.neoforge.event.entity.player.AttackEntityEvent(player, other);
            var damage = new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(player,
                    new net.neoforged.neoforge.common.damagesource.DamageContainer(level.damageSources().playerAttack(other), 1f));
            if (bus.post(breaking).isCanceled()!=expected || bus.post(attack).isCanceled()!=expected
                    || bus.post(damage).isCanceled()!=expected)
                throw new IllegalStateException("Unexpected kingdom rule at " + pos);
        }
        tpirateswg.LOGGER.warn("SMP kingdom protected breaking and PvP at castle and pier only");
    }

    // Disposable client fixture only. The ship is not an airship, so give it a water
    // landing in empty sky. Never overwrite terrain and never enable a gameplay portal.
    private static boolean remotePool(IntegratedServer server, Vec3 center) {
        var level = server.overworld();
        var atlas=((NaturalChunkGenerator)level.getChunkSource().getGenerator()).naturalBiomes().chart().atlas;
        var target = BlockPos.containing(center.add(atlas.offset(), 0, 0)).atY(NaturalIslands.SEA_LEVEL);
        if (remoteTicket == null) {
            if (!server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).normalize()
                    .getFileName().toString().equals("qa-smp-naval") || atlas.realm(target.getX()) != SmpAtlas.SKY)
                throw new IllegalStateException("Expected isolated SMP sky");
            remoteTicket = new SmpTransit.Destination(level, target, 1200);
        }
        if (remoteTicket.timedOut()) {
            remoteTicket.close();
            throw new IllegalStateException("Remote pool preparation timed out");
        }
        if (!remoteTicket.ready()) return false;
        var from = target.offset(-9,-7,-9);
        var to = target.offset(9,4,9);
        for (var pos : BlockPos.betweenClosed(from,to)) {
            if (level.getChunkSource().getChunkNow(pos.getX() >> 4,pos.getZ() >> 4) == null
                    || !level.isEmptyBlock(pos)) {
                remoteTicket.close();
                throw new IllegalStateException("Expected empty sky at " + pos);
            }
        }
        for (var pos : BlockPos.betweenClosed(from,to.atY(target.getY()-1))) {
            boolean wall = Math.abs(pos.getX()-target.getX())==9 || Math.abs(pos.getZ()-target.getZ())==9
                    || pos.getY()==from.getY();
            level.setBlock(pos,(wall ? net.minecraft.world.level.block.Blocks.GLASS
                    : net.minecraft.world.level.block.Blocks.WATER).defaultBlockState(),2);
        }
        tpirateswg.LOGGER.warn("SMP isolated sky pool ready at " + target);
        return true;
    }

    private static Frame observe(IntegratedServer server, UUID playerId, int stage) {
        var level = server.overworld();
        if (!(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator g) || g.naturalBiomes().chart() == null)
            throw new IllegalStateException("Expected SMP terrain");
        var player = server.getPlayerList().getPlayer(playerId);
        var id = SmpArrival.data(level.getDataStorage()).raft(playerId);
        if (player == null || id == null) return null;
        if (hull == null) hull = id;
        if (!id.equals(hull)) throw new IllegalStateException("Replaced player raft");
        var ship = (ServerSubLevel) SubLevelContainer.getContainer(level).getSubLevel(id);
        if (ship == null || ship.isRemoved()) return null;
        var oar = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse("create_high_seas:oar_of_boat")).orElseThrow();
        if (player.getInventory().countItem(oar) != 1) throw new IllegalStateException("Missing or duplicated oar");
        var position = ship.logicalPose().position();
        var center = new Vec3(position.x(), position.y(), position.z());
        var state = SmpArrival.data(level.getDataStorage());
        if (stage < 2) {
            var sand = SmpArrival.berth(0,0);
            if (state.launchSlot(playerId) == null || center.distanceTo(Vec3.atCenterOf(sand)) > 1.0
                    || !level.getBlockState(sand.below()).is(net.minecraft.world.level.block.Blocks.SAND))
                throw new IllegalStateException("Raft drifted before boarding " + center);
        }
        if (stage == 1 && action == 0) {
            if (!SmpClientQaBorder.poll(level)) return null;
            protections(player);
            var area = new net.minecraft.world.phys.AABB(SmpArrival.beach(0)).inflate(45, 20, 45);
            tpirateswg.LOGGER.warn("SMP beach fauna, turtles " +
                    level.getEntitiesOfClass(net.minecraft.world.entity.animal.Turtle.class, area).size()
                    + " tropical fish " + level.getEntitiesOfClass(net.minecraft.world.entity.animal.TropicalFish.class, area).size());
            player.teleportTo(center.x, center.y + 1.1, center.z);
            action = 1;
            return null;
        }
        if (stage > 0 && Sable.HELPER.getTrackingSubLevel(player) != ship) {
            if (++lost > 60) throw new IllegalStateException("Deck contact lost at " + stage
                    + " hull " + center + " player " + player.position());
            return null;
        }
        lost = 0;
        if (stage == 2 && state.launchSlot(playerId) != null) return null;
        if (stage == 2 && center.distanceTo(Vec3.atCenterOf(SmpArrival.launchPoint(0,0))) > 4)
            throw new IllegalStateException("Launch missed water " + center);
        if (stage == SHOTS.length - 1) {
            if (rowStart == null) rowStart = center;
            double progress = rowStart.x - center.x;
            if (ROW) {
                if (pier == null) {
                    var deck = g.naturalBiomes().chart().town().sites().stream()
                            .filter(site -> site.name().equals("market")).findFirst().orElseThrow().building();
                    // Aim at the seaward edge of the actual deck, not the island radius.
                    pier = java.util.Arrays.stream(deck.model.cells()).filter(c -> c.y() == 0 && c.state().isSolid()
                                    && Math.abs(deck.z + c.z()) <= 2)
                            .map(c -> new BlockPos(deck.x+c.x(),deck.y,deck.z+c.z()))
                            .max(java.util.Comparator.comparingInt((BlockPos pos) -> pos.getX())).orElseThrow();
                }
                if (strokes++ % 100 == 0) tpirateswg.LOGGER.warn("SMP rowing " + center + " toward " + pier);
                if (center.distanceTo(Vec3.atCenterOf(pier)) > 5.0 || progress < 250) return null;
                if (!level.getBlockState(pier).isSolid()) throw new IllegalStateException("Missing market deck " + pier);
                if (action != stage) tpirateswg.LOGGER.warn("SMP reached market pier " + pier + " from " + rowStart + " at " + center);
            }
            if (progress < 5) return null;
            if (action != stage) {
                tpirateswg.LOGGER.warn("SMP oar moved raft " + progress + " blocks toward kingdom with player aboard");
                action = stage;
            }
            return new Frame(id, center, player.position());
        }
        if (stage >= 3 && action < stage) {
            if (crossing == null) {
                if (stage == 5 && !remotePool(server,center)) return null;
                if (stage == 3 || stage == 5) home = center;
                int jump = switch (stage) {
                    case 3 -> -11;
                    case 4 -> 11;
                    case 5 -> g.naturalBiomes().chart().atlas.offset();
                    case 6 -> -g.naturalBiomes().chart().atlas.offset();
                    default -> throw new IllegalStateException("Invalid test stage");
                };
                crossing = new SmpTransit.Crossing(ship, new BlockPos(jump, 0, 0), 2000);
            }
            var result = crossing.poll();
            if (result == SmpTransit.Result.WAITING) return null;
            if (stage == 5) remoteTicket.close();
            if (result != SmpTransit.Result.ARRIVED) throw new IllegalStateException("Refused " + SHOTS[stage]);
            crossing = null;
            action = stage;
            tpirateswg.LOGGER.warn("SMP jump " + stage + " at " + ship.logicalPose().position() + " player " + player.position());
            return null;
        }
        if (stage >= 3 && center.distanceTo(home.add(stage == 3 ? -11 : stage == 5 ? g.naturalBiomes().chart().atlas.offset() : 0, 0, 0)) > 3)
            throw new IllegalStateException("Raft missed " + SHOTS[stage]);
        return new Frame(id, center, player.position());
    }
}
