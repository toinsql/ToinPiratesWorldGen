package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.logging.LogUtils;
import com.simibubi.create.api.contraption.BlockMovementChecks;
import com.simibubi.create.content.contraptions.bearing.MechanicalBearingBlockEntity;
import dev.ryanhcode.sable.api.SubLevelAssemblyHelper;
import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.companion.math.BoundingBox3d;
import dev.ryanhcode.sable.companion.math.BoundingBox3i;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.joml.Vector3d;

/** Parte do porto que mexe com fisica. So carrega quando Sable, Create e Sable Seas existem. */
final class FbYard {
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;
    private record Fit(ServerSubLevel ship, FbPort.Hull hull, long born) {}
    private static final List<Fit> FITTING = new ArrayList<>();

    private FbYard() {}

    /** As pas do leme se seguram umas nas outras, sem precisar de cola. */
    static void glue() {
        BlockMovementChecks.registerAttachedCheck((state, level, pos, side) -> {
            var rudder = BuiltInRegistries.BLOCK.get(ResourceLocation.parse("sableseas:rudder"));
            return state.is(rudder) && level.getBlockState(pos.relative(side)).is(rudder) ? BlockMovementChecks.CheckResult.SUCCESS : BlockMovementChecks.CheckResult.PASS;
        });
    }

    /** Para o teste: como esta cada navio por perto. */
    static String report(ServerPlayer p) {
        var out = new StringBuilder();
        for (var s : SubLevelContainer.getContainer(p.serverLevel()).getAllSubLevels()) {
            if (!(s instanceof ServerSubLevel ship) || ship.isRemoved()) continue;
            var at = ship.logicalPose().position();
            var up = ship.logicalPose().orientation().transform(new Vector3d(0, 1, 0));
            out.append(String.format(java.util.Locale.ROOT, "[%s %d blocos em %.0f %.1f %.0f prumo %.3f", ship.getUserDataTag() == null ? "" : ship.getUserDataTag().getString("fb_casco"), blocks(ship), at.x, at.y, at.z, up.y));
            each(ship, (b, be) -> {
                if (be instanceof MechanicalBearingBlockEntity m) out.append(" mancal ").append(m.isRunning());
                if (id(be).equals("sableseas:anchor")) {
                    var t = be.saveWithoutMetadata(p.registryAccess());
                    out.append(" ancora ").append(t.getAllKeys().size());
                }
            });
            try {
                var m = Class.forName("com.toin.piratesableseas.hull.NavalPhysics").getMethod("report", ServerLevel.class, ServerSubLevel.class, boolean.class);
                out.append(" | ").append(((String) m.invoke(null, p.serverLevel(), ship, false)).replace('\n', ' '));
            } catch (ReflectiveOperationException | RuntimeException e) { out.append(" | sem medida ").append(e); }
            out.append("] ");
        }
        return out.toString();
    }

    static boolean busy(ServerLevel level, AABB box) {
        var c = SubLevelContainer.getContainer(level);
        return c != null && c.queryIntersecting(new BoundingBox3d(box)).iterator().hasNext();
    }

    static boolean assemble(ServerPlayer p, FbPort.Hull h, List<BlockPos> cells, BlockPos sky, BlockPos sea) {
        var level = p.serverLevel();
        ServerSubLevel ship = null;
        try { ship = SubLevelAssemblyHelper.assembleBlocks(level, cells.getFirst(), cells, BoundingBox3i.from(cells)); }
        catch (RuntimeException e) { LogUtils.getLogger().error("Navio {} nao montou", h.id(), e); }
        // O que sobrou no ar some junto, tenha virado navio ou nao.
        for (var at : cells) if (!level.isEmptyBlock(at)) level.setBlock(at, Blocks.AIR.defaultBlockState(), FLAGS);
        if (ship == null) return false;
        var body = RigidBodyHandle.of(ship);
        var pos = new Vector3d(ship.logicalPose().position()).add(sea.getX() - sky.getX(), sea.getY() - sky.getY(), sea.getZ() - sky.getZ());
        if (body.isValid()) body.teleport(pos, ship.logicalPose().orientation());
        ship.logicalPose().position().set(pos);
        ship.updateLastPose();
        var tag = ship.getUserDataTag() == null ? new CompoundTag() : ship.getUserDataTag();
        tag.putUUID("fb_dono", p.getUUID());
        tag.putString("fb_casco", h.id());
        ship.setUserDataTag(tag);
        ship.setName(h.title() + " de " + p.getGameProfile().getName());
        FITTING.add(new Fit(ship, h, level.getGameTime()));
        return true;
    }

    private record Trial(ServerSubLevel ship, FbPort.Hull hull, UUID who, double y, long born, java.util.Set<UUID> before) {}
    private static final List<Trial> TRIALS = new ArrayList<>();

    /** Teste do menu de navios: some com o teste anterior da mesma pessoa e acompanha este ate assentar. */
    static void clearTrial(ServerPlayer p) {
        var c = SubLevelContainer.getContainer(p.serverLevel());
        if (c == null) return;
        for (var s : List.copyOf(c.getAllSubLevels())) {
            if (!(s instanceof ServerSubLevel ship) || ship.isRemoved() || ship.getUserDataTag() == null || !ship.getUserDataTag().hasUUID("fb_teste") || !ship.getUserDataTag().getUUID("fb_teste").equals(p.getUUID())) continue;
            for (var part : List.copyOf(FbShips.Hull.parts(ship))) if (!part.isRemoved()) c.removeSubLevel(part, dev.ryanhcode.sable.sublevel.storage.SubLevelRemovalReason.REMOVED);
            if (!ship.isRemoved()) c.removeSubLevel(ship, dev.ryanhcode.sable.sublevel.storage.SubLevelRemovalReason.REMOVED);
        }
        TRIALS.removeIf(t -> t.who.equals(p.getUUID()));
    }

    static java.util.Set<UUID> present(ServerLevel level) {
        var out = new java.util.HashSet<UUID>();
        for (var s : SubLevelContainer.getContainer(level).getAllSubLevels()) out.add(s.getUniqueId());
        return out;
    }

    static void watch(ServerPlayer p, FbPort.Hull h, java.util.Set<UUID> before) {
        if (FITTING.isEmpty()) return;
        var f = FITTING.getLast();
        var tag = f.ship.getUserDataTag();
        tag.putUUID("fb_teste", p.getUUID());
        f.ship.setUserDataTag(tag);
        TRIALS.add(new Trial(f.ship, h, p.getUUID(), f.ship.logicalPose().position().y, p.level().getGameTime(), before));
    }

    private static void trials(ServerLevel level) {
        for (var t : List.copyOf(TRIALS)) {
            if (t.ship.getLevel() != level || !t.ship.isRemoved() && level.getGameTime() - t.born < 240) continue;
            TRIALS.remove(t);
            var p = level.getServer().getPlayerList().getPlayer(t.who);
            if (p == null || t.ship.isRemoved()) continue;
            double up = t.ship.logicalPose().orientation().transform(new Vector3d(0, 1, 0)).y;
            String all;
            try { all = (String) Class.forName("com.toin.piratesableseas.hull.NavalPhysics").getMethod("report", ServerLevel.class, ServerSubLevel.class, boolean.class).invoke(null, level, t.ship, false); }
            catch (ReflectiveOperationException | RuntimeException e) { all = "Sem medida do casco"; }
            // Pedacos que nasceram depois do lancamento e nao estao presos a ele: blocos soltos no arquivo.
            var tied = FbShips.Hull.parts(t.ship);
            int loose = 0;
            for (var s : List.copyOf(SubLevelContainer.getContainer(level).getAllSubLevels())) {
                if (!(s instanceof ServerSubLevel x) || x == t.ship || x.isRemoved() || t.before.contains(x.getUniqueId()) || tied.contains(x) || new Vector3d(x.logicalPose().position()).distance(t.ship.logicalPose().position()) > 80) continue;
                var mark = x.getUserDataTag() == null ? new CompoundTag() : x.getUserDataTag();
                mark.putUUID("fb_teste", t.who);
                x.setUserDataTag(mark);
                loose++;
            }
            FbOwnShips.result(p, t.hull, loose, t.y - t.ship.logicalPose().position().y, up, all.replace('\n', ' '));
        }
    }

    /** Para o teste: velas abertas, a pessoa no timao. */
    static boolean anchored = true;
    static void crew(ServerPlayer p) {
        var ship = ship(p);
        if (ship == null) return;
        var level = p.serverLevel();
        each(ship, (at, be) -> {
            String id = id(be);
            if (id.equals("sableseas:rig") || BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(be.getType()).toString().equals("sableseas:rig")) {
                var t = be.saveWithoutMetadata(p.registryAccess());
                if (!t.getBoolean("Hung")) return;
                t.putInt("Opening", 60); t.putInt("Target", 60);
                be.loadWithComponents(t, p.registryAccess()); be.setChanged();
                level.sendBlockUpdated(at, be.getBlockState(), be.getBlockState(), 2);
            }
            if (id.equals("sableseas:deck_wheel")) {
                var face = be.getBlockState().getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING);
                var to = ship.logicalPose().transformPosition(new Vector3d(at.getX() + .5 + face.getStepX() * 1.12, at.getY(), at.getZ() + .5 + face.getStepZ() * 1.12));
                p.teleportTo(level, to.x, to.y + .05, to.z, p.getYRot(), 10);
                be.getBlockState().useWithoutItem(level, p, new BlockHitResult(at.getCenter(), face, at, false));
            }
        });
    }

    /** Para o teste: para onde a proa aponta, em graus do jogo. Virar para a direita aumenta o numero. */
    static String heading(ServerPlayer p) {
        var ship = ship(p);
        if (ship == null) return "sem navio";
        var out = new StringBuilder();
        each(ship, (at, be) -> {
            if (!id(be).equals("sableseas:deck_wheel")) return;
            var bow = be.getBlockState().getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING).getOpposite();
            var v = ship.logicalPose().orientation().transform(new Vector3d(bow.getStepX(), 0, bow.getStepZ()));
            var pos = ship.logicalPose().position();
            each(ship, (b, e) -> { if (e instanceof MechanicalBearingBlockEntity m) {
                var c = m.getMovedContraption();
                out.append(String.format(java.util.Locale.ROOT, "mancal %s giro %.1f pas %d em %.1f | ", m.isRunning(), m.getInterpolatedAngle(1), c == null ? -1 : c.getContraption().getBlocks().size(), ship.logicalPose().transformPosition(new Vector3d(b.getX() + .5, b.getY(), b.getZ() + .5)).y));
                try {
                    var h = Class.forName("com.toin.piratesableseas.compat.aeronautics.SableSubLevelHandler");
                    var pt = ship.logicalPose().transformPosition(new Vector3d(b.getX() + .5, b.getY() - 1.5, b.getZ() + .5));
                    var w = h.getMethod("floodWaterSurface", ServerLevel.class, double.class, double.class, double.class, long.class).invoke(null, level(ship), pt.x, pt.y, pt.z, level(ship).getGameTime());
                    var vel = h.getMethod("getVelocityAtWorldPoint", ServerLevel.class, BlockPos.class, Vector3d.class).invoke(null, level(ship), b, pt);
                    var spin = RigidBodyHandle.of(ship).getAngularVelocity(new Vector3d());
                    out.append(String.format(java.util.Locale.ROOT, "tick %d agua %.2f pa %.2f vel %s giro/s %.2f | ", level(ship).getGameTime(), (Double) w, pt.y, vel, Math.toDegrees(spin.y)));
                } catch (ReflectiveOperationException x) { out.append(x); }
            } });
            out.append(String.format(java.util.Locale.ROOT, "proa %.1f roda %.1f em %.1f %.1f %.1f", Math.toDegrees(Math.atan2(-v.x, v.z)), be.saveWithoutMetadata(p.registryAccess()).getFloat("Angle"), pos.x, pos.y, pos.z));
        });
        return out.toString();
    }

    private static ServerLevel level(ServerSubLevel ship) { return (ServerLevel) ship.getLevel(); }

    static void each(ServerSubLevel ship, BiConsumer<BlockPos, BlockEntity> run) {
        var plot = ship.getPlot();
        var a = plot.getChunkMin(); var b = plot.getChunkMax();
        for (int x = a.x; x <= b.x; x++) for (int z = a.z; z <= b.z; z++) {
            var holder = plot.getChunkHolder(plot.toLocal(new ChunkPos(x, z)));
            var chunk = holder == null ? null : holder.getChunk();
            if (chunk != null) for (var e : List.copyOf(chunk.getBlockEntities().entrySet())) run.accept(e.getKey(), e.getValue());
        }
    }

    /** Depois de o navio assentar: prende o leme ao mancal, liga a ancora ao cabrestante e solta. */
    static void fit(ServerLevel level) {
        FbStow.tick(level, false);
        if (!TRIALS.isEmpty()) trials(level);
        if (FITTING.isEmpty()) return;
        long now = level.getGameTime();
        for (var f : List.copyOf(FITTING)) {
            if (f.ship.getLevel() != level) continue;
            if (f.ship.isRemoved()) { FITTING.remove(f); continue; }
            long age = now - f.born;
            if (age == 20) each(f.ship, (at, be) -> { if (be instanceof MechanicalBearingBlockEntity m && !m.isRunning()) m.assemble(); });
            if (age == 40) each(f.ship, (at, be) -> { if (id(be).equals("sableseas:anchor")) anchor(level, at, f.hull); });
            if (age >= 60 && !anchored) { FITTING.remove(f); continue; }
            if (age >= 60) { each(f.ship, (at, be) -> { if (id(be).equals("sableseas:anchor")) use(level, at, ItemStack.EMPTY); }); FITTING.remove(f); }
        }
    }

    static String id(BlockEntity be) { return BuiltInRegistries.BLOCK.getKey(be.getBlockState().getBlock()).toString(); }
    static ItemStack item(String id) { return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id))); }

    private static void anchor(ServerLevel level, BlockPos at, FbPort.Hull h) {
        String head = h.blocks().size() < 600 ? "sableseas:anchor_head_small" : h.blocks().size() < 2500 ? "sableseas:anchor_head" : "sableseas:anchor_head_large";
        use(level, at, item(head));
    }

    static void use(ServerLevel level, BlockPos at, ItemStack stack) {
        var hand = FakePlayerFactory.getMinecraft(level);
        hand.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
        hand.getInventory().clearContent();
        hand.getInventory().setItem(9, item("sableseas:steel_rope"));
        hand.setPos(at.getX() + .5, at.getY() + 1, at.getZ() + .5);
        var hit = new BlockHitResult(at.getCenter(), Direction.UP, at, false);
        var state = level.getBlockState(at);
        if (stack.isEmpty()) state.useWithoutItem(level, hand, hit);
        else { hand.setItemInHand(InteractionHand.MAIN_HAND, stack); state.useItemOn(stack, level, hand, InteractionHand.MAIN_HAND, hit); }
        hand.getInventory().clearContent();
    }

    // ---- Doca -----------------------------------------------------------------------------------------------------------------

    static int blocks(ServerSubLevel ship) {
        int n = 0;
        var plot = ship.getPlot();
        var a = plot.getChunkMin(); var b = plot.getChunkMax();
        for (int x = a.x; x <= b.x; x++) for (int z = a.z; z <= b.z; z++) {
            var holder = plot.getChunkHolder(plot.toLocal(new ChunkPos(x, z)));
            if (holder == null || holder.getChunk() == null) continue;
            for (var s : holder.getChunk().getSections()) if (!s.hasOnlyAir()) for (int i = 0; i < 4096; i++) if (!s.getBlockState(i & 15, i >> 8, i >> 4 & 15).isAir()) n++;
        }
        return n;
    }

    /** O navio de quem pediu: primeiro o proprio, depois o do bando, depois o mais perto da doca. */
    static ServerSubLevel ship(ServerPlayer p) {
        var c = SubLevelContainer.getContainer(p.serverLevel());
        if (c == null) return null;
        ServerSubLevel best = null;
        double near = 1e9;
        for (var s : c.getAllSubLevels()) {
            if (!(s instanceof ServerSubLevel ship) || ship.isRemoved()) continue;
            var box = FbShips.Hull.box(ship);
            double d = Math.sqrt(box.distanceToSqr(p.position()));
            if (d > 80 || box.getXsize() * box.getZsize() < 40) continue;
            var tag = ship.getUserDataTag();
            if (tag == null || !tag.hasUUID("fb_dono") || !tag.getUUID("fb_dono").equals(p.getUUID())) d += 60;
            if (d < near) { near = d; best = ship; }
        }
        return best;
    }

    private static final int[] RAISE = {500, 2000, 6000}, MEND = {1500, 5000, 14000};
    private static int size(ServerSubLevel ship) { int n = blocks(ship); return n < 600 ? 0 : n < 2000 ? 1 : 2; }

    static String quote(ServerPlayer p) {
        var ship = ship(p);
        if (ship == null) return "";
        int k = size(ship);
        return FbShips.Hull.docked(ship) ? "desce" : RAISE[k] + ";" + MEND[k];
    }

    static String work(ServerPlayer p, String job) {
        var ship = ship(p);
        if (ship == null) return "Não vejo navio seu na doca. Encoste até uns oitenta passos daqui.";
        int k = size(ship);
        if (job.equals("doca_desce")) { FbShips.Hull.lower(ship); return "Afrouxem os cabos. Ele volta para a água devagar."; }
        int price = job.equals("doca_sobe") ? RAISE[k] : MEND[k];
        if (!p.isCreative() && FbMoney.count(p) < price) return "São " + FbMoney.text(price) + ". Volte quando tiver.";
        if (job.equals("doca_sobe")) {
            if (FbShips.Hull.docked(ship)) return "Ele já está no alto.";
            String fail = FbShips.Hull.raise(ship, p.getUUID(), 2);
            if (fail != null) return fail;
        } else mend(p.serverLevel(), ship);
        if (!p.isCreative()) FbMoney.take(p, price);
        FbHorizon.deed(p, FbPerson.Path.ARTIFICE, "estaleiro", 8, "Levei meu navio ao estaleiro da capital.");
        return job.equals("doca_sobe") ? "Subindo! Ele fica reto e parado até você mandar descer. Mexa no que quiser." : "Remendei velas, cabos e casco, e tirei a água do porão.";
    }

    /** Avaria do Sable Seas: velas e guinchos pelo NBT, rombos e agua pela classe do mod. */
    static void mend(ServerLevel level, ServerSubLevel ship) {
        for (var part : FbShips.Hull.parts(ship)) {
            each(part, (at, be) -> {
                var t = be.saveWithoutMetadata(level.registryAccess());
                if (t.getInt("Damage") <= 0 || !id(be).startsWith("sableseas:")) return;
                t.putInt("Damage", 0);
                be.loadWithComponents(t, level.registryAccess());
                be.setChanged();
                level.sendBlockUpdated(at, be.getBlockState(), be.getBlockState(), 2);
            });
            String id = part.getUniqueId().toString();
            try {
                var type = Class.forName("com.toin.piratesableseas.hull.HullDamageData");
                var get = type.getDeclaredMethod("get", ServerLevel.class); get.setAccessible(true);
                var data = get.invoke(null, level);
                var field = type.getDeclaredField("damage"); field.setAccessible(true);
                var remove = type.getDeclaredMethod("remove", long.class); remove.setAccessible(true);
                for (var e : List.copyOf(((Map<?, ?>) field.get(data)).entrySet())) {
                    var owner = e.getValue().getClass().getMethod("shipId"); owner.setAccessible(true);
                    if (id.equals(owner.invoke(e.getValue()))) remove.invoke(data, ((Number) e.getKey()).longValue());
                }
                Class.forName("com.toin.piratesableseas.flood.ShipFloodManager").getMethod("fill", ServerLevel.class, String.class, float.class).invoke(null, level, id, 0f);
            } catch (ReflectiveOperationException e) { LogUtils.getLogger().warn("Conserto do casco indisponivel: {}", e.toString()); }
        }
    }

    /** Fecha um furo so; devolve onde era, ou nulo se o casco esta inteiro. */
    static BlockPos patchOne(ServerLevel level, ServerSubLevel ship) {
        String id = ship.getUniqueId().toString();
        try {
            var type = Class.forName("com.toin.piratesableseas.hull.HullDamageData");
            var data = type.getMethod("get", ServerLevel.class).invoke(null, level);
            for (var e : List.copyOf(((Map<?, ?>) type.getField("damage").get(data)).entrySet())) if (id.equals(e.getValue().getClass().getMethod("shipId").invoke(e.getValue()))) {
                long at = ((Number) e.getKey()).longValue();
                type.getMethod("remove", long.class).invoke(data, at);
                return BlockPos.of(at);
            }
        } catch (ReflectiveOperationException | RuntimeException e) { LogUtils.getLogger().warn("Remendo do navio indisponivel: {}", e.toString()); }
        return null;
    }

    @EventBusSubscriber(modid = tpirateswg.MODID)
    static final class Clock {
        private Clock() {}
        @SubscribeEvent static void tick(LevelTickEvent.Post event) { if (LOADED && event.getLevel() instanceof ServerLevel level) fit(level); }
        private static final boolean LOADED = net.neoforged.fml.ModList.get().isLoaded("sable") && net.neoforged.fml.ModList.get().isLoaded("sableseas") && net.neoforged.fml.ModList.get().isLoaded("create");
    }
}
