package com.com.toin.tpirateswg.tpirateswg;

import com.com.toin.tpirateswg.tpirateswg.FbPerson.Role;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;

/** Cadeados. Bau de lugar habitado fica trancado; abre com a chave certa ou com gazua e bom ouvido, pino por pino. */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class FbLocks {
    /** teeth 0 = sem cadeado. placed = alguem colocou este bloco; nunca tranca sozinho. */
    static final class Lock implements INBTSerializable<CompoundTag> {
        int teeth, pins; boolean placed, open; long day; UUID owner;
        @Override public CompoundTag serializeNBT(HolderLookup.Provider r) {
            var t = FbNet.tag("c", teeth, "p", pins, "x", placed, "a", open, "d", day);
            if (owner != null) t.putUUID("o", owner);
            return t;
        }
        @Override public void deserializeNBT(HolderLookup.Provider r, CompoundTag t) { teeth = t.getInt("c"); pins = t.getInt("p"); placed = t.getBoolean("x"); open = t.getBoolean("a"); day = t.getLong("d"); owner = t.hasUUID("o") ? t.getUUID("o") : null; }
    }

    static final Supplier<AttachmentType<Lock>> TYPE = FbPerson.TYPES.register("cadeado", () -> AttachmentType.serializable(Lock::new).build());

    private static final class Job { BlockPos pos; int[] order; int at, slips; long until; }
    private static final Map<UUID, Job> JOBS = new HashMap<>();

    private FbLocks() {}

    static void init() { FbNet.onServer("pino", FbLocks::pin); FbNet.onServer("pino_sair", (p, t) -> JOBS.remove(p.getUUID())); }

    private static BlockEntity box(Level level, BlockPos pos) {
        var be = level.getBlockEntity(pos);
        if (!(be instanceof BaseContainerBlockEntity) || be instanceof HopperBlockEntity || be instanceof net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity || be instanceof net.minecraft.world.level.block.entity.BrewingStandBlockEntity || be instanceof net.minecraft.world.level.block.entity.DispenserBlockEntity) return null;
        // Bau duplo: o cadeado mora sempre na mesma metade.
        var s = be.getBlockState();
        if (s.getBlock() instanceof ChestBlock && s.getValue(ChestBlock.TYPE) == net.minecraft.world.level.block.state.properties.ChestType.RIGHT) {
            var other = level.getBlockEntity(pos.relative(ChestBlock.getConnectedDirection(s)));
            if (other instanceof BaseContainerBlockEntity) return other;
        }
        return be;
    }

    /** Lugar onde mora gente. */
    static boolean lived(ServerLevel level, BlockPos pos) {
        return level.isVillage(pos) || !level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, new net.minecraft.world.phys.AABB(pos).inflate(40, 16, 40), e -> e instanceof net.minecraft.world.entity.npc.AbstractVillager || e instanceof FbGuard || e instanceof SmpNpcEntity).isEmpty();
    }

    /** O cadeado deste bau, trancando agora o que deveria estar trancado. */
    private static Lock lock(ServerLevel level, BlockEntity be) {
        var l = be.getData(TYPE);
        long day = level.getDayTime() / 24000;
        if (l.teeth != 0) { if (l.owner == null && l.open && day > l.day) { l.open = false; be.setChanged(); } return l; }
        if (l.placed || !SmpNpcs.smp(level) || !lived(level, be.getBlockPos())) return l;
        var rng = new java.util.SplittableRandom(be.getBlockPos().asLong());
        l.teeth = 1 + rng.nextInt(0xFFFE);
        double grade = level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator g && g.naturalBiomes().chart() != null ? g.naturalBiomes().chart().grade(be.getBlockPos().getX(), be.getBlockPos().getZ()) : 0;
        l.pins = (int) Math.clamp(3 + grade * .45 + rng.nextInt(2), 3, 7);
        be.setData(TYPE, l);
        be.setChanged();
        return l;
    }

    /** Bau do patio de testes, ja trancado. */
    static void trial(ServerLevel level, BlockPos at) {
        var be = level.getBlockEntity(at);
        if (be == null) return;
        var l = be.getData(TYPE);
        l.teeth = 1 + level.random.nextInt(0xFFFE); l.pins = 4;
        be.setData(TYPE, l); be.setChanged();
    }

    @SubscribeEvent static void placed(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof ServerPlayer)) return;
        var be = level.getBlockEntity(event.getPos());
        if (be instanceof BaseContainerBlockEntity) { var l = be.getData(TYPE); l.placed = true; be.setData(TYPE, l); be.setChanged(); }
    }

    private static int pins(ItemStack s) { return s.is(FbItems.LOCK_COPPER.get()) ? 4 : s.is(FbItems.LOCK_IRON.get()) ? 5 : s.is(FbItems.LOCK_DIAMOND.get()) ? 7 : 0; }

    @SubscribeEvent(priority = EventPriority.HIGH) static void use(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        var level = p.serverLevel();
        var be = box(level, event.getPos());
        if (be == null || p.isSpectator()) return;
        var l = lock(level, be);
        var hand = p.getMainHandItem();
        if (l.teeth == 0) {
            int n = pins(hand);
            if (n == 0) return;
            // Cadeado novo: nasce com um corte e devolve a chave dele.
            int teeth = hand.getOrDefault(FbItems.TEETH.get(), 1 + p.getRandom().nextInt(0xFFFE));
            l.teeth = teeth; l.pins = n; l.owner = p.getUUID(); l.placed = true; l.open = false;
            be.setData(TYPE, l);
            be.setChanged();
            if (!p.isCreative()) hand.shrink(1);
            var key = new ItemStack(FbItems.KEY.get());
            key.set(FbItems.TEETH.get(), teeth);
            FbTheft.give(p, key);
            sound(level, event.getPos(), SoundEvents.IRON_DOOR_CLOSE, 1.6f);
            FbRoles.tell(p, "Trancado. A chave está com você.");
            done(event);
            return;
        }
        if (key(p, l.teeth)) {
            if (p.isShiftKeyDown() && l.owner != null) {
                // Agachado com a chave: tira o cadeado.
                var back = new ItemStack(l.pins >= 7 ? FbItems.LOCK_DIAMOND.get() : l.pins == 5 ? FbItems.LOCK_IRON.get() : FbItems.LOCK_COPPER.get());
                back.set(FbItems.TEETH.get(), l.teeth);
                l.teeth = 0; l.pins = 0; l.owner = null;
                be.setData(TYPE, l);
                be.setChanged();
                FbTheft.give(p, back);
                sound(level, event.getPos(), SoundEvents.IRON_DOOR_OPEN, 1.6f);
                done(event);
            } else if (hand.is(FbItems.KEY.get()) && !hand.has(FbItems.TEETH.get())) { hand.set(FbItems.TEETH.get(), l.teeth); sound(level, event.getPos(), SoundEvents.GRINDSTONE_USE, 1.4f); done(event); }
            return;
        }
        if (l.open || p.isCreative()) return;
        done(event);
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        if (hand.is(FbItems.PICK.get())) { start(p, be, l); return; }
        sound(level, event.getPos(), SoundEvents.CHEST_LOCKED, 1);
        FbNet.send(p, "trancado", FbNet.tag("p", event.getPos().asLong(), "n", l.pins));
    }

    private static boolean key(ServerPlayer p, int teeth) {
        for (var s : p.getInventory().items) if (s.is(FbItems.KEY.get()) && s.getOrDefault(FbItems.TEETH.get(), 0) == teeth) return true;
        return p.getOffhandItem().is(FbItems.KEY.get()) && p.getOffhandItem().getOrDefault(FbItems.TEETH.get(), 0) == teeth;
    }

    private static void done(PlayerInteractEvent.RightClickBlock e) { e.setCanceled(true); e.setCancellationResult(InteractionResult.SUCCESS); }
    private static void sound(ServerLevel level, BlockPos at, net.minecraft.sounds.SoundEvent s, float pitch) { level.playSound(null, at, s, SoundSource.BLOCKS, .8f, pitch); }

    // ---- Gazua -----------------------------------------------------------------------------------------

    private static void start(ServerPlayer p, BlockEntity be, Lock l) {
        var job = new Job();
        job.pos = be.getBlockPos();
        job.order = new int[l.pins];
        for (int i = 0; i < l.pins; i++) job.order[i] = i;
        // A ordem dos pinos e do cadeado, nao da tentativa: quem erra aprende.
        var rng = new java.util.SplittableRandom(l.teeth * 0x9E3779B9L);
        for (int n = l.pins; n > 1; n--) { int j = rng.nextInt(n), k = job.order[n - 1]; job.order[n - 1] = job.order[j]; job.order[j] = k; }
        job.until = p.level().getGameTime() + 1200;
        JOBS.put(p.getUUID(), job);
        FbNet.send(p, "gazua", FbNet.tag("n", l.pins, "p", job.pos.asLong(), "k", (float) FbTheft.skill(p)));
        FbNet.near(p, "gesto", FbNet.tag("id", p.getUUID(), "g", "gazua", "t", 1200));
        FbTheft.witness(p, p, .5);
    }

    private static void pin(ServerPlayer p, CompoundTag t) {
        var job = JOBS.get(p.getUUID());
        var level = p.serverLevel();
        if (job == null) return;
        var be = level.getBlockEntity(job.pos);
        if (be == null || p.distanceToSqr(job.pos.getCenter()) > 36 || level.getGameTime() > job.until || !p.getMainHandItem().is(FbItems.PICK.get())) { stop(p); return; }
        int n = t.getInt("n");
        if (n == job.order[job.at]) {
            job.at++;
            sound(level, job.pos, SoundEvents.TRIPWIRE_CLICK_ON, 1 + .12f * job.at);
            FbStealth.noise(p, 3);
            if (job.at < job.order.length) { FbNet.send(p, "pino", FbNet.tag("ok", true, "n", n, "a", job.at)); return; }
            var l = be.getData(TYPE);
            l.open = true;
            l.day = level.getDayTime() / 24000;
            be.setData(TYPE, l);
            be.setChanged();
            FbNet.send(p, "pino", FbNet.tag("ok", true, "n", n, "a", job.at, "fim", true));
            sound(level, job.pos, SoundEvents.IRON_DOOR_OPEN, 1.7f);
            stop(p);
            FbHorizon.deed(p, FbPerson.Path.CACADOR, "cadeado/" + job.pos.asLong(), 2 + l.pins * .6, null);
            if (l.owner == null) { FbBounty.add(p, 80 + 40L * l.pins, "arrombamento"); FbTheft.witness(p, p, .6 - .4 * FbTheft.skill(p)); }
            return;
        }
        // Errou: os pinos caem e a gazua pode quebrar.
        job.slips++;
        boolean snap = p.getRandom().nextDouble() < (FbPerson.is(p, Role.LADRAO) ? .5 : 1);
        FbStealth.noise(p, 9);
        sound(level, job.pos, SoundEvents.ITEM_BREAK, 1.4f);
        if (snap && !p.isCreative()) p.getMainHandItem().shrink(1);
        // Quem tem mao boa perde so o ultimo pino.
        job.at = FbTheft.skill(p) > .6 && job.at > 0 ? job.at - 1 : 0;
        FbNet.send(p, "pino", FbNet.tag("ok", false, "n", n, "a", job.at, "q", snap, "o", new net.minecraft.nbt.IntArrayTag(java.util.Arrays.copyOf(job.order, job.at))));
        FbTheft.witness(p, p, .35);
        if (p.getMainHandItem().isEmpty()) stop(p);
    }

    private static void stop(ServerPlayer p) { JOBS.remove(p.getUUID()); FbNet.send(p, "gazua_fim", new CompoundTag()); FbNet.near(p, "gesto", FbNet.tag("id", p.getUUID(), "g", "", "t", 0)); }

    // ---- Nao se quebra um bau trancado ------------------------------------------------------------------------

    private static boolean sealed(Level level, BlockPos pos) { var be = box(level, pos); if (be == null || !(level instanceof ServerLevel s)) return false; var l = lock(s, be); return l.teeth != 0 && !l.open; }

    @SubscribeEvent(priority = EventPriority.HIGH) static void broke(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer p) || p.isCreative() || !sealed(p.level(), event.getPos())) return;
        var l = box(p.level(), event.getPos()).getData(TYPE);
        if (key(p, l.teeth)) return;
        event.setCanceled(true);
        sound(p.serverLevel(), event.getPos(), SoundEvents.CHEST_LOCKED, .7f);
        FbRoles.tell(p, "O cadeado segura. Ache a chave ou use uma gazua.");
    }

    @SubscribeEvent static void boom(ExplosionEvent.Detonate event) { event.getAffectedBlocks().removeIf(pos -> sealed(event.getLevel(), pos)); }

    static boolean state(BlockState s) { return s.hasBlockEntity(); }
    static boolean loot(BlockEntity be) { return be instanceof RandomizableContainerBlockEntity r && r.getLootTable() != null; }
}
