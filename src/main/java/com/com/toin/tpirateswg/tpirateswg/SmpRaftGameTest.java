package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.authlib.GameProfile;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.SubLevelHelper;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.storage.SubLevelRemovalReason;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInfo;
import net.minecraft.gametest.framework.GameTestListener;
import net.minecraft.gametest.framework.GameTestRunner;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.network.connection.ConnectionType;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import org.joml.Quaterniond;
import org.joml.Vector3d;

final class SmpRaftGameTest {
    // All batches share one disposable level. Release even if a later callback times out.
    private static void onFinish(GameTestHelper test, Runnable release) {
        test.testInfo.addListener(new GameTestListener() {
            public void testStructureLoaded(GameTestInfo info) {}
            public void testAddedForRerun(GameTestInfo oldTest, GameTestInfo newTest, GameTestRunner runner) {}
            public void testPassed(GameTestInfo info, GameTestRunner runner) { release.run(); }
            public void testFailed(GameTestInfo info, GameTestRunner runner) { release.run(); }
        });
    }

    private static void removeAfterTest(GameTestHelper test, ServerSubLevel ship) {
        var container = SubLevelContainer.getContainer(test.getLevel());
        onFinish(test, () -> {
            if (!ship.isRemoved() && container.getSubLevel(ship.getUniqueId()) == ship)
                container.removeSubLevel(ship, SubLevelRemovalReason.REMOVED);
        });
    }

    private static BlockPos pool(GameTestHelper test) {
        var level = test.getLevel();
        var container = SubLevelContainer.getContainer(level);
        test.assertTrue(container != null, "Missing Sable container");
        var origin = test.absolutePos(new BlockPos(6, 0, 7));
        var center = origin.atY(level.getSeaLevel());
        test.assertTrue(center.getY() - origin.getY() >= 8 && center.getY() - origin.getY() <= 126,
                "Naval test must run near sea level " + center + " origin " + origin);
        return fillPool(test, center);
    }

    private static BlockPos fillPool(GameTestHelper test, BlockPos center) {
        var level = test.getLevel();
        for (var pos : BlockPos.betweenClosed(center.offset(-6, -7, -7), center.offset(17, -1, 7))) {
            int dx = pos.getX() - center.getX();
            boolean wall = dx == -6 || dx == 17 || Math.abs(pos.getZ() - center.getZ()) == 7
                    || pos.getY() == center.getY() - 7;
            level.setBlock(pos, (wall ? Blocks.GLASS : Blocks.WATER).defaultBlockState(), 2);
        }
        return center;
    }

    // The GameTest structure can spawn millions of blocks away. Exercise all nine real SMP
    // coordinates separately, on sand fixtures in the isolated flat GameTest world.
    static void flotilla(GameTestHelper test) {
        var tickets = new SmpTransit.Destination[13];
        onFinish(test, () -> {
            for (var ticket : tickets) if (ticket != null) ticket.close();
        });
        waitForBeaches(test, tickets);
    }

    private static void waitForBeaches(GameTestHelper test, SmpTransit.Destination[] tickets) {
        var level = test.getLevel();
        boolean ready = true;
        for (int i = 0; i < tickets.length; i++) {
            var old = tickets[i];
            if (old == null || old.timedOut()) {
                var target = i < 4 ? SmpArrival.berth(i, 0) : SmpArrival.launchPoint(i - 4, 0);
                tickets[i] = new SmpTransit.Destination(level, target, 2000);
                if (old != null) old.close();
            }
            ready &= tickets[i].ready();
        }
        if (!ready) {
            test.runAfterDelay(5, () -> waitForBeaches(test, tickets));
            return;
        }
        var container = SubLevelContainer.getContainer(level);
        var state = new SmpArrival();
        var positions = new java.util.HashMap<UUID, Vector3d>();
        var profiles = new GameProfile[9];
        var players = level.getServer().getPlayerList();
        var hulls = new UUID[9];
        for (int side = 0; side < 4; side++) {
            var floor = SmpArrival.beach(side).below();
            for (var p : BlockPos.betweenClosed(floor.offset(-2,0,-2), floor.offset(2,0,2))) {
                level.setBlock(p, Blocks.SANDSTONE.defaultBlockState(), 2);
            }
        }
        var oar = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse("create_high_seas:oar_of_boat")).orElseThrow();
        for (int i = 0; i < 9; i++) {
            var id = UUID.randomUUID();
            profiles[i] = new GameProfile(id, "SmpDry" + i);
            var player = join(test, profiles[i], new Fault());
            if (i % 2 == 1) state.assign(id); // Login interrupted before teleport.
            SmpArrival.arrive(player, state);
            acknowledge(player);
            int slot = state.pendingSlot(id);
            test.assertTrue(slot == i && player.blockPosition().equals(SmpArrival.beach(i)), "Wrong beach " + i);
            var center = SmpArrival.berth(slot, 0);
            for (var p : BlockPos.betweenClosed(center.offset(-1,-1,-2),center.offset(1,-1,2))) {
                level.setBlock(p.below(), Blocks.SANDSTONE.defaultBlockState(), 2);
                level.setBlock(p, Blocks.SAND.defaultBlockState(), 2);
            }
            SmpRaft.deliver(player, state, attempt -> SmpArrival.berth(slot, attempt));
            var uuid = state.raft(id);
            hulls[i] = uuid;
            test.assertTrue(uuid != null && !positions.containsKey(uuid) && player.getInventory().countItem(oar) == 1
                    && Integer.valueOf(slot).equals(state.launchSlot(id)), "Invalid delivery for slot " + slot);
            var ship = (ServerSubLevel) container.getSubLevel(uuid);
            removeAfterTest(test, ship);
            var pose = new Vector3d(ship.logicalPose().position());
            test.assertTrue(pose.distance(center.getX()+.5, center.getY()+.5, center.getZ()+.5) < .4,
                    "Raft not at assigned berth " + slot);
            positions.put(uuid, pose);
        }
        var saved = state.save(new net.minecraft.nbt.CompoundTag(), level.registryAccess());
        for (var profile : profiles) players.remove(players.getPlayer(profile.getId()));
        var restored = SmpArrival.load(saved, level.registryAccess());
        for (int i = 8; i >= 0; i--) {
            var player = join(test, profiles[i], new Fault());
            var id = player.getUUID();
            var previous = player.position();
            SmpArrival.arrive(player, restored);
            SmpRaft.deliver(player, restored, attempt -> { throw new AssertionError("Duplicate delivery"); });
            test.assertTrue(player.position().equals(previous) && hulls[i].equals(restored.raft(id))
                    && Integer.valueOf(i).equals(restored.launchSlot(id))
                    && player.getInventory().countItem(oar) == 1, "Reconnect changed owner or inventory " + i);
        }
        System.out.println("SMP nine simulated logins reconnected with original hulls and one oar each");
        test.runAfterDelay(100, () -> {
            double max = 0;
            for (var entry : positions.entrySet()) {
                var ship = container.getSubLevel(entry.getKey());
                test.assertTrue(ship != null && !ship.isRemoved(), "Lost raft " + entry.getKey());
                max = Math.max(max, entry.getValue().distance(ship.logicalPose().position()));
            }
            test.assertTrue(max < .1, "Drift in actual launch area " + max);
            System.out.println("SMP nine rafts stable at assigned beaches after 100 ticks, max drift " + max);
            // A continuous basin across all lanes on each side, with no walls between hulls.
            for (int side = 0; side < 4; side++) {
                var at = SmpArrival.launchPoint(side, 0);
                for (var p : BlockPos.betweenClosed(at.offset(-12,-4,-12), at.offset(12,-1,12))) {
                    boolean wall = Math.abs(p.getX()-at.getX()) == 12 || Math.abs(p.getZ()-at.getZ()) == 12
                            || p.getY() == at.getY()-4;
                    level.setBlock(p, (wall ? Blocks.GLASS : Blocks.WATER).defaultBlockState(), 2);
                }
            }
            for (int i = 0; i < profiles.length; i++) {
                var player = players.getPlayer(profiles[i].getId());
                var ship = (ServerSubLevel)container.getSubLevel(hulls[i]);
                var deck = BlockPos.containing(ship.logicalPose().transformPositionInverse(
                        Vec3.atCenterOf(SmpArrival.berth(i,0))));
                board(test, ship, player, deck);
                player.setShiftKeyDown(true);
                SmpRaft.tryLaunch(player, restored, (i+1)%9);
                test.assertTrue(restored.launchSlot(player.getUUID()) != null, "Wrong slot accepted");
                SmpRaft.tryLaunch(player, restored, i);
                var target = SmpArrival.launchPoint(i,0);
                test.assertTrue(restored.launchSlot(player.getUUID()) == null
                        && ship.logicalPose().position().distance(target.getX()+.5,target.getY()+.5,target.getZ()+.5)<1,
                        "Launch failed for slot " + i + " holding=" + player.isHolding(oar)
                                + " channel=" + NetworkRegistry.hasChannel(player.connection, SmpHullSync.TYPE.id()));
                acknowledge(player);
            }
            System.out.println("SMP nine owners launched from four beaches after reconnect");
            test.succeed();
        });
    }

    static void run(GameTestHelper test) {
        var level = test.getLevel();
        var container = SubLevelContainer.getContainer(level);
        var center = pool(test);
        var player = FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(
                new java.util.UUID(42, 1), "SmpRaftTest"));
        var state = new SmpArrival();
        state.assign(player.getUUID());
        var oar = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse("create_high_seas:oar_of_boat"))
                .orElseThrow(() -> new IllegalStateException("Missing High Seas oar"));
        int beforeOars = player.getInventory().countItem(oar);
        for (var pos : BlockPos.betweenClosed(center.offset(-1,-1,-2),center.offset(1,-1,2))) {
            level.setBlock(pos.below(), Blocks.SANDSTONE.defaultBlockState(), 2);
            level.setBlock(pos, Blocks.SAND.defaultBlockState(), 2);
        }
        var blocked = center.offset(11, 0, 0);
        level.setBlock(blocked, Blocks.STONE.defaultBlockState(), 2);
        SmpRaft.deliver(player, state, i -> blocked);
        test.assertTrue(state.raft(player.getUUID()) == null && level.getBlockState(blocked).is(Blocks.STONE)
                && player.getInventory().countItem(oar) == beforeOars, "Blocked delivery was consumed");
        SmpRaft.deliver(player, state, i -> i == 0 ? blocked : center);
        level.setBlock(blocked, Blocks.AIR.defaultBlockState(), 2);
        var id = state.raft(player.getUUID());
        test.assertTrue(id != null, "No delivery at alternate berth");
        var ship = (ServerSubLevel) container.getSubLevel(id);
        test.assertTrue(ship != null, "Sable did not assemble the raft");
        removeAfterTest(test, ship);
        SmpRaft.deliver(player, state, i -> { throw new AssertionError("Second assembly attempted"); });
        test.assertTrue(player.getInventory().countItem(oar) == beforeOars + 1, "Expected exactly one oar");
        // Broken mast shifts the center of mass away from the middle deck block.
        var assembled = new Vector3d(ship.logicalPose().position());
        // At |x| or |z| above 2^23 Rapier cannot represent half-block centers in float.
        // Check that first rounding separately from motion over the following 100 ticks.
        test.runAfterDelay(2, () -> {
            var first = new Vector3d(ship.logicalPose().position());
            double initial = assembled.distance(first);
            double rounding = Math.hypot((float)assembled.x - assembled.x, (float)assembled.z - assembled.z);
            System.out.println("SMP initial alignment " + initial + " float rounding " + rounding + " at " + center);
            test.assertTrue(initial < .1 || initial <= rounding + .001
                    && first.distance((float)assembled.x, assembled.y, (float)assembled.z) < .01,
                    "Unexpected initial motion " + initial);
            test.runAfterDelay(100, () -> {
                var dryCenter = ship.logicalPose().position();
                double drift = dryCenter.distance(first);
                test.assertTrue(drift < .1 && level.getBlockState(center.below()).is(Blocks.SAND),
                        "Raft moved on dry sand by " + drift + " blocks at " + center);
                System.out.println("SMP raft stayed on sand for 100 ticks, drift " + drift);
                for (var sand : BlockPos.betweenClosed(center.offset(-1,-2,-2),center.offset(1,-1,2)))
                    level.setBlock(sand, Blocks.WATER.defaultBlockState(),2);
                test.runAfterDelay(40, () -> {
                    try {
                        test.assertTrue(container.getSubLevel(id) == ship && !ship.isRemoved(), "Lost raft " + id);
                        for (var pos : BlockPos.betweenClosed(center.offset(-1, 0, -2), center.offset(1, 0, 2))) {
                            test.assertTrue(!level.getBlockState(pos).is(Blocks.STRIPPED_JUNGLE_LOG), "Duplicated deck");
                        }
                        double height = ship.logicalPose().position().y() - center.getY();
                        System.out.println("SMP raft " + id + " after 40 ticks, height relative to water " + height);
                        test.assertTrue(Math.abs(height) < 1.5, "Raft sank or flew away " + height);
                        test.assertTrue(SmpRaft.assemble(level, center) == null, "Second raft overlapped");
                        // Keep this negative control outside both crew destinations, even after a failed batch.
                        test.assertTrue(!SmpTransit.tryMoveEmptyRaft(ship, SmpAtlas.OFFSET, 0, 4096), "Entered an unloaded region");
                        test.assertTrue(!SmpTransit.tryMoveEmptyRaft(ship, 0, -6, 0), "Entered a solid floor");
                        var body = RigidBodyHandle.of(ship);
                        body.addLinearAndAngularVelocity(new Vector3d(0.2, 0, 0), new Vector3d(0, 0.1, 0));
                        cross(test, ship, 0);
                    } catch (RuntimeException failure) {
                        if (container.getSubLevel(id) == ship && !ship.isRemoved())
                            container.removeSubLevel(ship, SubLevelRemovalReason.REMOVED);
                        throw failure;
                    }
                });
            });
        });
    }

    // Fail after the second normal teleport, when the hull and both passengers already moved.
    private static final class Fault {
        int remaining;
        boolean fired;
    }

    // Vanilla's helper skips the NeoForge channels needed by Simulated on player login.
    private static ServerPlayer join(GameTestHelper test, String name, Fault fault) {
        return join(test, new GameProfile(UUID.randomUUID(), name), fault);
    }

    private static ServerPlayer join(GameTestHelper test, GameProfile profile, Fault fault) {
        var level = test.getLevel();
        var info = ClientInformation.createDefault();
        var player = new ServerPlayer(level.getServer(), level, profile, info) {
            @Override
            public void teleportTo(double x, double y, double z) {
                super.teleportTo(x, y, z);
                if (fault.remaining > 0 && --fault.remaining == 0) {
                    fault.fired = true;
                    throw new IllegalStateException("Expected GameTest failure after second teleport");
                }
            }
        };
        var connection = new Connection(PacketFlow.SERVERBOUND);
        var channel = new EmbeddedChannel(connection);
        var players = level.getServer().getPlayerList();
        // The headless GameTestServer does not read dedicated server.properties.
        if (players.getViewDistance() != 4) players.setViewDistance(4);
        if (players.getSimulationDistance() != 4) players.setSimulationDistance(4);
        onFinish(test, () -> {
            if (players.getPlayer(profile.getId()) == player) players.remove(player);
            channel.finishAndReleaseAll();
        });
        NetworkRegistry.configureMockConnection(connection);
        level.getServer().getPlayerList().placeNewPlayer(connection, player,
                new CommonListenerCookie(profile, 0, info, false, ConnectionType.NEOFORGE));
        return player;
    }

    private static void acknowledge(ServerPlayer player) {
        var channel = (EmbeddedChannel) player.connection.getConnection().channel();
        channel.flushOutbound();
        channel.runPendingTasks();
        ClientboundPlayerPositionPacket last = null;
        Object outbound;
        while ((outbound = channel.readOutbound()) != null) {
            if (outbound instanceof ClientboundPlayerPositionPacket packet) last = packet;
            io.netty.util.ReferenceCountUtil.release(outbound);
        }
        if (last == null) throw new IllegalStateException("No position packet");
        player.connection.handleAcceptTeleportPacket(new ServerboundAcceptTeleportationPacket(last.getId()));
        player.connection.resetPosition();
    }

    private static void board(GameTestHelper test, ServerSubLevel ship, ServerPlayer player, BlockPos deck) {
        var local = Vec3.atBottomCenterOf(deck.above());
        var feet = ship.logicalPose().transformPosition(local);
        player.teleportTo(feet.x, feet.y, feet.z);
        acknowledge(player);
        // Sable resolves player collision on the client and accepts plot coordinates on the server.
        player.connection.handleMovePlayer(new ServerboundMovePlayerPacket.Pos(local.x, local.y, local.z, true));
        var landed = ship.logicalPose().transformPositionInverse(player.position());
        test.assertTrue(Sable.HELPER.getTrackingSubLevel(player) == ship && landed.distanceTo(local) < .15,
                "Player did not make deck contact " + landed + " deck " + deck + " from " + local);
    }

    static void crew(GameTestHelper test) {
        crew(test, pool(test), false);
    }

    static void crewEdge(GameTestHelper test) {
        // Fixed regression for the first local cancellation at a chunk edge, independent of GameTest spawn.
        var center = new BlockPos(-7066912 + 6, test.getLevel().getSeaLevel(), -9758417 + 7);
        var poolTicket = new SmpTransit.Destination(test.getLevel(), center, 2000);
        onFinish(test, poolTicket::close);
        edgeReady(test, center, poolTicket, System.nanoTime());
    }

    private static void edgeReady(GameTestHelper test, BlockPos center, SmpTransit.Destination ticket, long start) {
        if (!ticket.ready()) {
            // Only the unoccupied test fixture can renew while waiting for the previous region to save.
            test.assertTrue(System.nanoTime() - start < 60_000_000_000L, "Regression pool not ready in 60 s");
            var next = ticket.timedOut() ? new SmpTransit.Destination(test.getLevel(), center, 2000) : ticket;
            if (next != ticket) {
                onFinish(test, next::close);
                ticket.close();
            }
            test.runAfterDelay(5, () -> edgeReady(test, center, next, start));
            return;
        }
        crew(test, fillPool(test, center), true);
    }

    private static void crew(GameTestHelper test, BlockPos center, boolean localOnly) {
        var level = test.getLevel();
        var ship = SmpRaft.assemble(level, center);
        test.assertTrue(ship != null, "No crew raft");
        removeAfterTest(test, ship);
        var deck = BlockPos.containing(ship.logicalPose().transformPositionInverse(Vec3.atCenterOf(center)));
        test.assertTrue(level.getBlockState(deck).is(Blocks.STRIPPED_JUNGLE_LOG), "Missing plot deck " + deck);
        var cargo = deck.above().south(2);
        test.assertTrue(level.setBlock(cargo, Blocks.CHEST.defaultBlockState(), 3), "Cannot place chest");
        var chest = (ChestBlockEntity) level.getBlockEntity(cargo);
        chest.setItem(8, new ItemStack(Items.COPPER_INGOT, 23));
        chest.setItem(22, new ItemStack(Items.EMERALD, 7));
        test.runAfterDelay(40, () -> {
            var fault = new Fault();
            var player = join(test, "SmpDeckTest", fault);
            var mate = join(test, "SmpMateTest", fault);
            player.getInventory().setItem(4, new ItemStack(Items.BREAD, 13));
            mate.getInventory().setItem(9, new ItemStack(Items.APPLE, 17));
            board(test, ship, player, deck);
            board(test, ship, mate, deck.north());
            var voyage = new Voyage(test, ship, player, mate, chest, ship.getUniqueId(),
                    SubLevelContainer.getContainer(level).getLoadedCount());
            voyage.verify();
            voyage.cross(11, 0, () -> voyage.cross(-11, 0, () -> {
                if (localOnly) {
                    System.out.println("SMP crew regression returned at " + center);
                    test.succeed();
                } else voyage.rollback(fault);
            }));
        });
    }

    private record Voyage(GameTestHelper test, ServerSubLevel ship, ServerPlayer player, ServerPlayer mate,
                          ChestBlockEntity chest, UUID shipId, int bodies) {
        void verify() {
            var level = test.getLevel();
            var container = SubLevelContainer.getContainer(level);
            test.assertTrue(container.getSubLevel(shipId) == ship && !ship.isRemoved()
                    && container.getLoadedCount() == bodies, "Lost or duplicated crew hull");
            test.assertTrue(mate.getInventory().getItem(9).is(Items.APPLE)
                    && mate.getInventory().countItem(Items.APPLE) == 17, "Mate inventory mismatch");
            test.assertTrue(level.getBlockEntity(chest.getBlockPos()) == chest && !chest.isRemoved(), "Replaced chest");
            test.assertTrue(chest.getItem(8).is(Items.COPPER_INGOT) && chest.countItem(Items.COPPER_INGOT) == 23
                    && chest.getItem(22).is(Items.EMERALD) && chest.countItem(Items.EMERALD) == 7, "Cargo mismatch");
            test.assertTrue(player.getInventory().getItem(4).is(Items.BREAD)
                    && player.getInventory().countItem(Items.BREAD) == 13, "Lost or duplicated inventory");
        }

        Vec3 local() {
            return ship.logicalPose().transformPositionInverse(player.getBoundingBox().getCenter());
        }

        void cross(int dx, int dy, Runnable next) {
            var offset = new BlockPos(dx, dy, 0);
            for (var p : java.util.List.of(player, mate)) {
                var tracked = Sable.HELPER.getTrackingSubLevel(p);
                var nearby = test.getLevel().getEntitiesOfClass(ServerPlayer.class, ship.boundingBox().toMojang().inflate(1, 3, 1));
                test.assertTrue(tracked == ship && nearby.contains(p) && p.isAlive() && !p.hasDisconnected(),
                        "Lost contact before " + offset + " pos " + p.position() + " hull " + ship.boundingBox().toMojang()
                                + " tracked " + (tracked == ship) + " found " + nearby.size()
                                + " alive " + p.isAlive() + " disconnected " + p.hasDisconnected());
            }
            var crossing = new SmpTransit.Crossing(ship, offset, 2000);
            var before = local();
            var step = ship.logicalPose().transformPositionInverse(player.position()).add(Math.copySign(.15, dx), 0, 0);
            player.connection.handleMovePlayer(new ServerboundMovePlayerPacket.Pos(step.x, step.y, step.z, true));
            test.assertTrue(local().distanceTo(before) > .08, "Player could not walk on deck");
            poll(crossing, offset, next);
        }

        void poll(SmpTransit.Crossing crossing, BlockPos offset, Runnable next) {
            var relative = local();
            var expected = player.position().add(Vec3.atLowerCornerOf(offset));
            var other = mate.position().add(Vec3.atLowerCornerOf(offset));
            var otherLocal = ship.logicalPose().transformPositionInverse(mate.getBoundingBox().getCenter());
            var result = crossing.poll();
            if (result == SmpTransit.Result.WAITING) {
                test.runAfterDelay(1, () -> poll(crossing, offset, next));
                return;
            }
            test.assertTrue(result == SmpTransit.Result.ARRIVED, "Crew transfer refused " + offset
                    + " tick " + test.getTick() + " hull " + ship.boundingBox().toMojang());
            acknowledge(player);
            acknowledge(mate);
            test.assertTrue(mate.position().distanceTo(other) < 1e-5, "Lost second passenger");
            test.assertTrue(crossing.poll() == result && player.position().distanceTo(expected) < 1e-5,
                    "Passenger not transferred exactly once");
            verify();
            test.runAfterDelay(2, () -> {
                verify();
                double drift = local().distanceTo(relative);
                drift = Math.max(drift, ship.logicalPose().transformPositionInverse(mate.getBoundingBox().getCenter())
                        .distanceTo(otherLocal));
                test.assertTrue(drift < .25, "Passenger drift after physics " + drift);
                if (offset.getY() == 0) System.out.println("SMP crew " + ship.getUniqueId() + " offset " + offset
                        + " drift " + drift + " cargo 23 copper, 7 emeralds, 13 bread, 17 apples");
                next.run();
            });
        }

        void rollback(Fault fault) {
            var crossing = new SmpTransit.Crossing(ship, new BlockPos(11, 0, 0), 2000);
            onFinish(test, crossing::close);
            rollback(fault, crossing);
        }

        void rollback(Fault fault, SmpTransit.Crossing crossing) {
            var origin = new Vector3d(ship.logicalPose().position());
            var first = player.position();
            var second = mate.position();
            var body = RigidBodyHandle.of(ship);
            var linear = body.getLinearVelocity(new Vector3d());
            var angular = body.getAngularVelocity(new Vector3d());
            fault.remaining = 2;
            var result = crossing.poll();
            fault.remaining = 0;
            if (result == SmpTransit.Result.WAITING) {
                test.runAfterDelay(1, () -> rollback(fault, crossing));
                return;
            }
            try (crossing) {
                test.assertTrue(result == SmpTransit.Result.CANCELLED && fault.fired, "Rollback not exercised " + result);
                acknowledge(player);
                acknowledge(mate);
                test.assertTrue(origin.distance(ship.logicalPose().position()) < 1e-6
                        && first.distanceTo(player.position()) < 1e-6 && second.distanceTo(mate.position()) < 1e-6,
                        "Rollback missed original position");
                test.assertTrue(body.isValid() && linear.distance(body.getLinearVelocity()) < 1e-4
                        && angular.distance(body.getAngularVelocity()) < 1e-4, "Rollback altered velocity");
                verify();
            }
            System.out.println("SMP crew recovered both passengers and cargo after second teleport failure");
            var target = BlockPos.containing(origin.x, origin.y + 32, origin.z);
            preparePair(test, target, (east, west) -> remote(east, west, 0));
        }

        void remote(SmpTransit.Destination east, SmpTransit.Destination west, int round) {
            if (round == 200) {
                east.close();
                west.close();
                System.out.println("SMP crew completed 100 loaded round trips at each offset +/-" + SmpAtlas.OFFSET);
                awaitRelease(east, west, 0);
                return;
            }
            int dx = round % 2 == 0 ? SmpAtlas.OFFSET : -SmpAtlas.OFFSET;
            var home = new Vector3d(ship.logicalPose().position());
            cross(dx, 32, () -> cross(-dx, -32, () -> {
                test.assertTrue(ship.logicalPose().position().distance(home) < 1, "Crew missed berth " + round);
                test.runAfterDelay(1, () -> remote(east, west, round + 1));
            }));
        }

        void awaitRelease(SmpTransit.Destination east, SmpTransit.Destination west, int ticks) {
            if (!east.unloaded() || !west.unloaded()) {
                test.assertTrue(ticks < 300, "Crew destinations remained loaded");
                test.runAfterDelay(5, () -> awaitRelease(east, west, ticks + 5));
                return;
            }
            System.out.println("SMP crew destinations unloaded after " + ticks + " ticks");
            disconnect();
        }

        void disconnect() {
            var departure = new Vector3d(ship.logicalPose().position());
            try (var crossing = new SmpTransit.Crossing(ship, new BlockPos(SmpAtlas.OFFSET, 32, 1024), 2000)) {
                test.assertTrue(crossing.poll() == SmpTransit.Result.WAITING, "Expected remote preparation");
                player.disconnect();
                test.assertTrue(crossing.poll() == SmpTransit.Result.CANCELLED, "Departed after disconnect");
                test.assertTrue(ship.logicalPose().position().distance(departure) < 1e-6, "Moved without crew");
                verify();
            }
            System.out.println("SMP crew cancelled disconnected departure at origin");
            test.succeed();
        }
    }

    static void traffic(GameTestHelper test) {
        var level = test.getLevel();
        var center = pool(test);
        var berth = center.east(11);
        var first = SmpRaft.assemble(level, center);
        var second = SmpRaft.assemble(level, berth);
        test.assertTrue(first != null && second != null, "Missing simultaneous departures");
        removeAfterTest(test, first);
        removeAfterTest(test, second);
        var deckA = BlockPos.containing(first.logicalPose().transformPositionInverse(Vec3.atCenterOf(center)));
        var deckB = BlockPos.containing(second.logicalPose().transformPositionInverse(Vec3.atCenterOf(berth)));
        test.runAfterDelay(40, () -> {
            var captain = join(test, "SmpTrafficA", new Fault());
            var other = join(test, "SmpTrafficB", new Fault());
            board(test, first, captain, deckA);
            board(test, second, other, deckB);
            var a = new SmpTransit.Crossing(first, new BlockPos(SmpAtlas.OFFSET, 32, 2048), 2000);
            onFinish(test, a::close);
            var b = new SmpTransit.Crossing(second, new BlockPos(SmpAtlas.OFFSET - 11, 32, 2048), 2000);
            onFinish(test, b::close);
            test.assertTrue(a.poll() == SmpTransit.Result.WAITING && b.poll() == SmpTransit.Result.WAITING,
                    "Expected parallel requests for a fresh region");
            test.runAfterDelay(1, () -> race(test, second, captain, other, a, b));
        });
    }

    private static void race(GameTestHelper test, ServerSubLevel second, ServerPlayer captain,
                             ServerPlayer other, SmpTransit.Crossing a, SmpTransit.Crossing b) {
        var home = new Vector3d(second.logicalPose().position());
        var waiting = other.position();
        var result = a.poll();
        if (result == SmpTransit.Result.WAITING) {
            test.runAfterDelay(1, () -> race(test, second, captain, other, a, b));
            return;
        }
        test.assertTrue(result == SmpTransit.Result.ARRIVED, "First departure failed");
        acknowledge(captain);
        test.assertTrue(b.poll() == SmpTransit.Result.CANCELLED && b.poll() == SmpTransit.Result.CANCELLED,
                "Second boat entered occupied destination");
        test.assertTrue(home.distance(second.logicalPose().position()) < 1e-6 && waiting.equals(other.position()),
                "Second crew left origin");
        System.out.println("SMP traffic refused occupied arrival with two simultaneous crews");
        test.succeed();
    }

    static void bearing(GameTestHelper test) {
        var level = test.getLevel();
        var center = pool(test);
        var ship = SmpRaft.assemble(level, center);
        test.assertTrue(ship != null, "No bearing raft");
        removeAfterTest(test, ship);
        var base = BlockPos.containing(ship.logicalPose().transformPositionInverse(Vec3.atCenterOf(center))).above();
        var bearing = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse("simulated:swivel_bearing")).orElseThrow();
        level.setBlock(base, bearing.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP), 3);
        level.setBlock(base.above(), Blocks.OAK_PLANKS.defaultBlockState(), 3);
        test.runAfterDelay(10, () -> {
            var block = level.getBlockEntity(base);
            try {
                // Use Simulated's own assembly operation without linking the optional mod in the light build.
                block.getClass().getMethod("assemble").invoke(block);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Cannot assemble swivel", e);
            }
            test.runAfterDelay(30, () -> {
                var chain = SubLevelHelper.getConnectedChain(ship);
                test.assertTrue(chain.size() == 2, "Expected two connected bodies " + chain.size());
                var part = (ServerSubLevel) chain.stream().filter(s -> s != ship).findFirst().orElseThrow();
                removeAfterTest(test, part);
                var origin = new Vector3d(ship.logicalPose().position());
                var attached = new Vector3d(part.logicalPose().position());
                var rotation = new Quaterniond(part.logicalPose().orientation());
                var body = RigidBodyHandle.of(part);
                var v = body.getLinearVelocity(new Vector3d());
                var w = body.getAngularVelocity(new Vector3d());
                test.assertTrue(SmpTransit.tryMoveEmptyRaft(ship, 11, 0, 0), "Bearing transfer refused");
                test.assertTrue(new Vector3d(attached).add(11, 0, 0).distance(part.logicalPose().position()) < 1e-5
                        && Math.abs(rotation.dot(part.logicalPose().orientation())) > .99999
                        && v.distance(body.getLinearVelocity()) < 1e-4 && w.distance(body.getAngularVelocity()) < 1e-4,
                        "Changed connected body during move");
                test.runAfterDelay(4, () -> {
                    test.assertTrue(SubLevelHelper.getConnectedChain(ship).contains(part) && body.isValid()
                            && new Vector3d(attached).add(11, 0, 0).distance(part.logicalPose().position()) < 1,
                            "Bearing broke after physics");
                    test.assertTrue(SmpTransit.tryMoveEmptyRaft(ship, -11, 0, 0), "Bearing return refused");
                    test.runAfterDelay(4, () -> {
                        test.assertTrue(origin.distance(ship.logicalPose().position()) < 1 && body.isValid()
                                && attached.distance(part.logicalPose().position()) < 1
                                && SubLevelHelper.getConnectedChain(ship).contains(part), "Bearing lost on return");
                        var anchor = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse("sableseas:anchor")).orElseThrow();
                        var pos = base.south(2);
                        level.setBlock(pos, anchor.defaultBlockState(), 3);
                        test.runAfterDelay(3, () -> anchor(test, ship, part, pos, center.south(2).below(6)));
                    });
                });
            });
        });
    }

    private static void anchor(GameTestHelper test, ServerSubLevel ship, ServerSubLevel part, BlockPos pos, BlockPos headPos) {
        var level = test.getLevel();
        var winch = level.getBlockEntity(pos);
        test.assertTrue(winch != null, "No anchor winch");
        var idle = winch.saveWithoutMetadata(level.registryAccess());
        test.assertTrue(SmpTransit.tryMoveEmptyRaft(ship, 11, 0, 0) && SmpTransit.tryMoveEmptyRaft(ship, -11, 0, 0),
                "Detached anchor winch refused " + idle);
        var head = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse("sableseas:anchor_head")).orElseThrow();
        level.setBlock(headPos, head.defaultBlockState(), 3);
        var end = level.getBlockEntity(headPos);
        test.assertTrue(end != null, "Missing anchor head");
        try {
            var behavior = winch.getClass().getMethod("getBehavior");
            var from = behavior.invoke(winch);
            var to = end.getClass().getMethod("getBehavior").invoke(end);
            var type = behavior.getReturnType();
            var connect = type.getMethod("createRope", type, boolean.class);
            test.assertTrue(Boolean.TRUE.equals(connect.invoke(from, to, false)), "Cannot attach steel rope");
            winch.getClass().getMethod("onRopeConnected").invoke(winch);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot connect Sable Seas anchor", e);
        }
        var linked = winch.saveWithoutMetadata(level.registryAccess());
        test.assertTrue(linked.hasUUID("HasRopeAttached"), "Anchor without strand " + linked);
        var home = new Vector3d(ship.logicalPose().position());
        var other = new Vector3d(part.logicalPose().position());
        test.assertTrue(!SmpTransit.tryMoveEmptyRaft(ship, 11, 0, 0)
                && home.distance(ship.logicalPose().position()) < 1e-6
                && other.distance(part.logicalPose().position()) < 1e-6
                && linked.equals(winch.saveWithoutMetadata(level.registryAccess())), "Anchor connection altered");
        System.out.println("SMP swivel kept two bodies and refused attached steel rope");
        test.succeed();
    }

    static void mill(GameTestHelper test) {
        var level = test.getLevel();
        var center = pool(test);
        var ship = SmpRaft.assemble(level, center);
        test.assertTrue(ship != null, "No mill raft");
        removeAfterTest(test, ship);
        var motor = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse("create:creative_motor")).orElseThrow();
        var mill = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse("create:millstone")).orElseThrow();
        var base = BlockPos.containing(ship.logicalPose().transformPositionInverse(Vec3.atCenterOf(center))).above();
        var pos = base.above();
        level.setBlock(base, motor.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP), 3);
        level.setBlock(pos, mill.defaultBlockState(), 3);
        var machine = level.getBlockEntity(pos);
        var drive = level.getBlockEntity(base);
        var handler = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, Direction.UP);
        test.assertTrue(handler != null && ItemHandlerHelper.insertItem(handler, new ItemStack(Items.WHEAT, 1), false)
                .isEmpty(), "Create did not accept wheat");
        test.runAfterDelay(40, () -> {
            var before = machine.saveWithoutMetadata(level.registryAccess());
            int remaining = before.getInt("Timer");
            float speed = before.getFloat("Speed");
            test.assertTrue(remaining > 0 && speed != 0, "Mill not running " + before);
            test.assertTrue(SmpTransit.tryMoveEmptyRaft(ship, 11, 0, 0), "Cannot move working mill");
            test.assertTrue(before.equals(machine.saveWithoutMetadata(level.registryAccess())),
                    "Machine state changed during jump");
            test.runAfterDelay(4, () -> {
                var after = machine.saveWithoutMetadata(level.registryAccess());
                test.assertTrue(after.getFloat("Speed") == speed && after.getInt("Timer") < remaining
                        && after.getInt("Timer") > 0, "Mill did not advance after transfer " + after);
                test.assertTrue(SmpTransit.tryMoveEmptyRaft(ship, -11, 0, 0), "Cannot return working mill");
                test.assertTrue(after.equals(machine.saveWithoutMetadata(level.registryAccess())),
                        "Machine state changed on return");
                test.runAfterDelay(160, () -> {
                    test.assertTrue(level.getBlockEntity(pos) == machine && level.getBlockEntity(base) == drive,
                            "Replaced mill or motor");
                    var flour = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse("create:wheat_flour")).orElseThrow();
                    int made = 0;
                    for (int i = 0; i < handler.getSlots(); i++) {
                        var stack = handler.getStackInSlot(i);
                        if (stack.is(flour)) made += stack.getCount();
                        test.assertTrue(!stack.is(Items.WHEAT), "Wheat not consumed");
                    }
                    // ProcessingOutput rolls each of the two bonus items independently.
                    test.assertTrue(made >= 1 && made <= 3, "Unexpected flour output " + made);
                    System.out.println("SMP Create mill kept speed " + speed + " timer " + remaining
                            + " to " + after.getInt("Timer") + " flour " + made);
                    test.succeed();
                });
            });
        });
    }

    private static void cross(GameTestHelper test, ServerSubLevel ship, int step) {
        var container = SubLevelContainer.getContainer(test.getLevel());
        if (step == 200) {
            System.out.println("SMP raft " + ship.getUniqueId() + " completed 100 round trips");
            prepare(test, ship);
            return;
        }
        int dx = step % 2 == 0 ? 11 : -11;
        var destination = new Vector3d(ship.logicalPose().position()).add(dx, 0, 0);
        var rotation = new Quaterniond(ship.logicalPose().orientation());
        var body = RigidBodyHandle.of(ship);
        var v = body.getLinearVelocity(new Vector3d());
        var w = body.getAngularVelocity(new Vector3d());
        test.assertTrue(SmpTransit.tryMoveEmptyRaft(ship, dx, 0, 0), "Transfer refused at " + step);
        test.assertTrue(v.distance(body.getLinearVelocity()) < 1e-4 && w.distance(body.getAngularVelocity()) < 1e-4,
                "Velocity changed at " + step);
        test.runAfterDelay(3, () -> {
            test.assertTrue(ship.logicalPose().position().distance(destination) < 1, "Missed destination at " + step);
            test.assertTrue(Math.abs(rotation.dot(ship.logicalPose().orientation())) > 0.98, "Rotation jumped at " + step);
            test.assertTrue(container.getSubLevel(ship.getUniqueId()) == ship, "Body replaced at " + step);
            cross(test, ship, step + 1);
        });
    }

    private static void prepare(GameTestHelper test, ServerSubLevel ship) {
        var pos = ship.logicalPose().position();
        var origin = BlockPos.containing(pos.x(), pos.y() + 32, pos.z());
        preparePair(test, origin, (east, west) -> roundTrip(test, ship, east, west, 0));
    }

    // GameTest advances much faster than the disk worker. Stage both empty regions before
    // starting the timed voyage. An actual Crossing must never renew its own deadline.
    private static void preparePair(GameTestHelper test, BlockPos origin,
            java.util.function.BiConsumer<SmpTransit.Destination, SmpTransit.Destination> ready) {
        var east = origin.offset(SmpAtlas.OFFSET, 0, 0);
        var west = origin.offset(-SmpAtlas.OFFSET, 0, 0);
        new Staging(test, east, west, ready).poll();
    }

    private static final class Staging {
        private final GameTestHelper test;
        private final BlockPos east, west;
        private final java.util.function.BiConsumer<SmpTransit.Destination, SmpTransit.Destination> ready;
        private final long start = System.nanoTime();
        private final long tick;
        private SmpTransit.Destination a, b;

        Staging(GameTestHelper test, BlockPos east, BlockPos west,
                java.util.function.BiConsumer<SmpTransit.Destination, SmpTransit.Destination> ready) {
            this.test = test;
            this.east = east;
            this.west = west;
            this.ready = ready;
            tick = test.getTick();
            onFinish(test, () -> {
                if (a != null) a.close();
                if (b != null) b.close();
            });
            renew();
        }

        private void renew() {
            var oldA = a;
            var oldB = b;
            a = new SmpTransit.Destination(test.getLevel(), east, 2000);
            b = new SmpTransit.Destination(test.getLevel(), west, 2000);
            if (oldA != null) oldA.close();
            if (oldB != null) oldB.close();
        }

        void poll() {
            long elapsed = test.getTick() - tick;
            long millis = (System.nanoTime() - start) / 1_000_000;
            test.assertTrue(elapsed < 18000 && millis < 60000,
                    "Remote staging timeout " + elapsed + " ticks / " + millis + " ms");
            if (a.timedOut() || b.timedOut()) renew();
            if (!a.ready() || !b.ready()) {
                test.runAfterDelay(5, this::poll);
                return;
            }
            // Start the 3,200-tick expiry window here so that it covers all 200 cycles.
            renew();
            System.out.println("SMP both destinations ready after " + elapsed + " ticks / " + millis + " ms");
            ready.accept(a, b);
        }
    }

    private static void roundTrip(GameTestHelper test, ServerSubLevel ship,
                                  SmpTransit.Destination east, SmpTransit.Destination west, int index) {
        int dx = index % 2 == 0 ? SmpAtlas.OFFSET : -SmpAtlas.OFFSET;
        var home = new Vector3d(ship.logicalPose().position());
        var id = ship.getUniqueId();
        var container = SubLevelContainer.getContainer(test.getLevel());
        if (!SmpTransit.tryMoveEmptyRaft(ship, dx, 32, 0)) {
            east.close();
            west.close();
            test.fail("Prepared destination refused at " + dx + " trip " + index);
            return;
        }
        test.runAfterDelay(2, () -> {
            try {
                var expected = new Vector3d(home).add(dx, 32, 0);
                test.assertTrue(ship.logicalPose().position().distance(expected) < 1, "Missed remote destination");
                test.assertTrue(SmpTransit.tryMoveEmptyRaft(ship, -dx, -32, 0), "Return refused at " + index);
            } catch (RuntimeException failure) {
                east.close();
                west.close();
                throw failure;
            }
            test.runAfterDelay(3, () -> {
                test.assertTrue(container.getSubLevel(id) == ship, "Lost body on return");
                test.assertTrue(ship.logicalPose().position().distance(home) < 1, "Missed original berth");
                if (index < 199) roundTrip(test, ship, east, west, index + 1);
                else {
                    east.close();
                    west.close();
                    System.out.println("SMP raft " + id + " completed 100 round trips at each offset +/-" + SmpAtlas.OFFSET);
                    awaitUnload(test, ship, east, west, 0);
                }
            });
        });
    }

    private static void awaitUnload(GameTestHelper test, ServerSubLevel ship,
                                    SmpTransit.Destination east, SmpTransit.Destination west, int elapsed) {
        if (!east.unloaded() || !west.unloaded()) {
            test.assertTrue(elapsed < 300, "Remote chunks remain loaded");
            test.runAfterDelay(5, () -> awaitUnload(test, ship, east, west, elapsed + 5));
            return;
        }
        System.out.println("SMP both destinations unloaded after " + elapsed + " ticks");
        var pos = ship.logicalPose().position();
        var next = BlockPos.containing(pos.x() - SmpAtlas.OFFSET, pos.y() + 32, pos.z() + 1024);
        // Request a fresh area while the server is still saving the two previous regions.
        var ticket = new SmpTransit.Destination(test.getLevel(), next, 2000);
        onFinish(test, ticket::close);
        afterSave(test, ship, next, ticket, 0, System.nanoTime());
    }

    private static void afterSave(GameTestHelper test, ServerSubLevel ship, BlockPos target,
                                  SmpTransit.Destination ticket, int elapsed, long start) {
        if (!ticket.ready()) {
            long millis = (System.nanoTime() - start) / 1_000_000;
            if (elapsed >= 18000 || millis > 15000) {
                ticket.close();
                test.fail("Sequential request timed out after " + elapsed + " ticks / " + millis + " ms");
                return;
            }
            // GameTestServer advances thousands of ticks per second. Renew the test lease only
            // while the wall-clock budget remains, without dropping the in-flight request.
            var lease = ticket.timedOut() ? new SmpTransit.Destination(test.getLevel(), target, 2000) : ticket;
            if (lease != ticket) {
                onFinish(test, lease::close);
                ticket.close();
            }
            test.runAfterDelay(5, () -> afterSave(test, ship, target, lease, elapsed + 5, start));
            return;
        }
        ticket.close();
        System.out.println("SMP sequential preparation took " + elapsed + " ticks / "
                + (System.nanoTime() - start) / 1_000_000 + " ms");
        test.runAfterDelay(100, () -> finish(test, ship, ticket));
    }

    private static void finish(GameTestHelper test, ServerSubLevel ship, SmpTransit.Destination ticket) {
        test.assertTrue(ticket.unloaded(), "Sequential request left chunks loaded");
        SubLevelContainer.getContainer(test.getLevel()).removeSubLevel(ship, SubLevelRemovalReason.REMOVED);
        test.succeed();
    }
}
