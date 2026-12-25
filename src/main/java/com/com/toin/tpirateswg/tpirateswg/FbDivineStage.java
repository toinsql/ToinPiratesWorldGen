package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Os dois palcos fora do mundo onde a Divindade termina: uma ilha no vazio do End e um rochedo entre as estrelas. So existem durante a luta. */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class FbDivineStage {
    /** O anel entre a ilha do dragao e as ilhas de fora nunca tem terra. */
    static final BlockPos END = new BlockPos(512, 90, 512), SPACE = new BlockPos(-512, 120, 512);
    static final int END_R = 40, SPACE_R = 27;
    private static final TicketType<ChunkPos> TICKET = TicketType.create("tpirateswg_divindade", Comparator.comparingLong(ChunkPos::toLong));
    static final String BACK = "divindade_volta";

    private static final class Job { final ArrayDeque<int[]> todo = new ArrayDeque<>(); boolean done; }
    private static final Map<BlockPos, Job> JOBS = new HashMap<>();
    private static final Map<UUID, Integer> ALONE = new HashMap<>();

    private FbDivineStage() {}

    static int radius(BlockPos stage) { return stage.equals(SPACE) ? SPACE_R : stage.equals(END) ? END_R : 46; }
    static boolean is(BlockPos at) { return at.equals(END) || at.equals(SPACE); }
    private static BlockPos near(Level l, double x, double z, double r) {
        if (l.dimension() != Level.END) return null;
        for (var s : new BlockPos[]{END, SPACE}) if ((x - s.getX()) * (x - s.getX()) + (z - s.getZ()) * (z - s.getZ()) < r * r) return s;
        return null;
    }
    static BlockPos of(ServerPlayer p) { return near(p.level(), p.getX(), p.getZ(), 130); }

    // ---- Construcao, aos poucos, enquanto a fase anterior acontece ----------------------------------------------------

    static void prepare(MinecraftServer server, BlockPos stage) {
        var l = server.getLevel(Level.END);
        if (l == null || JOBS.containsKey(stage)) return;
        l.getChunkSource().addRegionTicket(TICKET, new ChunkPos(stage), 7, new ChunkPos(stage));
        var j = new Job();
        int r = radius(stage) + 16;
        for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) if (x * x + z * z <= r * r) j.todo.add(new int[]{x, z});
        JOBS.put(stage, j);
    }
    private static final net.minecraft.server.level.TicketType<ChunkPos> RETURN = net.minecraft.server.level.TicketType.create("tpirateswg_volta", java.util.Comparator.comparingLong(ChunkPos::toLong), 900);
    /** Carrega o lugar da volta durante a cena final, para ninguem esperar parado. */
    static void wake(MinecraftServer server, BlockPos arena) { var at = new ChunkPos(arena); server.overworld().getChunkSource().addRegionTicket(RETURN, at, 6, at); }
    static boolean ready(BlockPos stage) { var j = JOBS.get(stage); return j != null && j.done; }
    static void release(MinecraftServer server) {
        var l = server.getLevel(Level.END);
        for (var s : JOBS.keySet()) if (l != null) l.getChunkSource().removeRegionTicket(TICKET, new ChunkPos(s), 7, new ChunkPos(s));
        JOBS.clear();
    }
    @SubscribeEvent static void stopped(ServerStoppedEvent e) { JOBS.clear(); ALONE.clear(); }

    @SubscribeEvent static void build(ServerTickEvent.Post e) {
        if (JOBS.isEmpty()) return;
        var l = e.getServer().getLevel(Level.END);
        if (l == null) return;
        for (var it : JOBS.entrySet()) {
            var j = it.getValue();
            var s = it.getKey();
            for (int i = 0; i < 260 && !j.todo.isEmpty(); i++) {
                var c = j.todo.peek();
                if (l.getChunkSource().getChunkNow(s.getX() + c[0] >> 4, s.getZ() + c[1] >> 4) == null) { j.todo.add(j.todo.poll()); continue; }
                j.todo.poll();
                if (s.equals(END)) end(l, s, c[0], c[1]); else space(l, s, c[0], c[1]);
            }
            if (j.todo.isEmpty()) j.done = true;
        }
    }

    private static double wave(int x, int z, double f, int salt) { return Math.sin(x * f + salt) * Math.cos(z * f * 1.13 - salt * 1.7) + .5 * Math.sin((x + z) * f * 1.9 + salt * 3); }
    private static int mix(int x, int z) { int h = x * 374761393 + z * 668265263; h = (h ^ h >> 13) * 1274126177; return (h ^ h >> 16) & 0xFFFF; }
    private static void put(ServerLevel l, BlockPos at, BlockState s) { if (l.getBlockState(at) != s) l.setBlock(at, s, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE); }
    private static void put(ServerLevel l, BlockPos s, int x, int y, int z, Block b) { put(l, s.offset(x, y, z), b.defaultBlockState()); }

    /** Uma coluna da ilha do End: piso gasto, aneis de obsidiana, seis agulhas e a barriga de pedra embaixo. */
    private static void end(ServerLevel l, BlockPos s, int x, int z) {
        double d = Math.hypot(x, z), edge = END_R + 1.6 * wave(x, z, .22, 4);
        int h = mix(x, z);
        boolean lamp = d < 44 && Math.floorMod(x, 9) == 4 && Math.floorMod(z, 9) == 4;
        for (int y = 0; y < 34; y++) { var was = l.getBlockState(s.offset(x, y, z)); if (!was.isAir() && !(lamp && was.is(Blocks.LIGHT))) put(l, s, x, y, z, Blocks.AIR); }
        if (d <= edge) {
            double a = Math.atan2(z, x) * 180 / Math.PI;
            boolean ring = Math.abs(d - 11) < .7 || Math.abs(d - 27) < .7, ray = d > 11 && d < 27 && Math.abs(((a + 390) % 60) - 30) < 40 / d;
            put(l, s, x, -1, z, ring ? h % 5 == 0 ? Blocks.CRYING_OBSIDIAN : Blocks.OBSIDIAN : ray ? Blocks.PURPUR_BLOCK : d < 4 ? Blocks.OBSIDIAN : d < 34 && h % 7 < 2 ? Blocks.END_STONE_BRICKS : Blocks.END_STONE);
            int deep = (int) (3 + (1 - d / edge) * 22 + 3 * wave(x, z, .35, 9));
            for (int y = 2; y <= deep; y++) put(l, s, x, -y, z, y > deep - 3 && h % 4 == 0 ? Blocks.OBSIDIAN : Blocks.END_STONE);
            if (d > 36 && h % 23 == 0) for (int y = 0; y < 1 + h % 3; y++) put(l, s, x, y, z, Blocks.END_STONE);
        }
        for (int i = 0; i < 6; i++) {
            double a = Math.PI / 6 + i * Math.PI / 3; int px = (int) Math.round(Math.cos(a) * 31), pz = (int) Math.round(Math.sin(a) * 31);
            double q = Math.hypot(x - px, z - pz); int tall = 13 + i * 7 % 11;
            if (q <= 3.2) for (int y = 0; y < tall - (q > 2.4 ? h % 4 : 0); y++) put(l, s, x, y, z, h % 17 == y % 17 ? Blocks.CRYING_OBSIDIAN : Blocks.OBSIDIAN);
            if (q < .8) put(l, s, x, tall, z, Blocks.BEDROCK);
        }
        // Claridade sem lampada a vista: a luta precisa ser lida.
        if (lamp) for (int y : new int[]{5, 17}) if (l.getBlockState(s.offset(x, y, z)).isAir()) put(l, s, x, y, z, Blocks.LIGHT);
        // Lascas soltas em volta.
        if (d > edge + 5 && wave(x, z, .3, 21) > 1.02) { int y = (int) (8 * wave(x, z, .05, 2)); put(l, s, x, y - 3, z, Blocks.END_STONE); if (h % 3 > 0) put(l, s, x, y - 4, z, Blocks.END_STONE); }
    }

    /** O rochedo: basalto e ametista rachados, um circulo gravado e tres pedras altas que dao sombra. */
    private static void space(ServerLevel l, BlockPos s, int x, int z) {
        double d = Math.hypot(x, z), edge = SPACE_R + 1.9 * wave(x, z, .27, 7);
        int h = mix(x, z);
        for (int y = 0; y < 16; y++) if (!l.getBlockState(s.offset(x, y, z)).isAir()) put(l, s, x, y, z, Blocks.AIR);
        if (d <= edge) {
            boolean ring = Math.abs(d - 9) < .6 || Math.abs(d - 20) < .6, vein = Math.abs(wave(x, z, .17, 3)) < .07;
            put(l, s, x, -1, z, ring ? h % 6 == 0 ? Blocks.SEA_LANTERN : Blocks.PRISMARINE_BRICKS : vein ? Blocks.AMETHYST_BLOCK : h % 9 == 0 ? Blocks.CRACKED_DEEPSLATE_TILES : h % 5 == 0 ? Blocks.POLISHED_BLACKSTONE : Blocks.DEEPSLATE_TILES);
            int deep = (int) (2 + Math.pow(1 - d / edge, .7) * 17 + 2.5 * wave(x, z, .4, 5));
            for (int y = 2; y <= deep; y++) put(l, s, x, -y, z, h % 11 == 0 ? Blocks.AMETHYST_BLOCK : y > deep - 2 ? Blocks.BLACKSTONE : Blocks.DEEPSLATE);
        }
        for (int i = 0; i < 3; i++) {
            double a = new double[]{.52, 2.62, 3.95}[i]; int px = (int) Math.round(Math.cos(a) * 17), pz = (int) Math.round(Math.sin(a) * 17);
            double q = Math.hypot(x - px, z - pz);
            if (q <= 2.3) for (int y = 0; y < 7 - (int) (q * 1.4) - h % 2; y++) put(l, s, x, y, z, h % 5 == 0 ? Blocks.AMETHYST_BLOCK : Blocks.SMOOTH_BASALT);
        }
        // Destrocos do mundo que ela ja levou.
        if (d > edge + 4 && wave(x, z, .42, 13) > 1.06) { int y = (int) (7 * wave(x, z, .07, 6)); put(l, s, x, y - 2, z, h % 3 == 0 ? Blocks.GRASS_BLOCK : h % 3 == 1 ? Blocks.DARK_OAK_PLANKS : Blocks.STONE); }
    }

    // ---- Ida e volta ------------------------------------------------------------------------------------------------------

    static void send(ServerPlayer p, BlockPos stage, BlockPos arena, int i, int n) {
        var l = p.server.getLevel(Level.END);
        if (l == null) return;
        var me = FbPerson.of(p);
        if (!me.d.contains(BACK)) me.d.putLong(BACK, arena.asLong());
        if (me.downed()) FbFall.rise(p, 10, false);
        p.stopRiding();
        double a = Math.PI / 2 + (i - (n - 1) / 2d) * .22, r = stage.equals(SPACE) ? 14 : 22;
        p.teleportTo(l, stage.getX() + .5 + Math.cos(a) * r, stage.getY() + .1, stage.getZ() + .5 + Math.sin(a) * r, 180, -8);
        light(p, stage.equals(SPACE));
        p.fallDistance = 0;
    }
    /** No espaco todo mundo pesa pouco. */
    private static void light(ServerPlayer p, boolean on) {
        FbHorizon.modify(p, Attributes.GRAVITY, "divindade", on ? -.55 : 0, Operation.ADD_MULTIPLIED_TOTAL);
        FbHorizon.modify(p, Attributes.SAFE_FALL_DISTANCE, "divindade_queda", on ? 12 : 0, Operation.ADD_VALUE);
    }

    /** Volta para a arena. Falso se a pessoa nao veio de la. */
    static boolean home(ServerPlayer p) {
        var me = FbPerson.of(p);
        light(p, false);
        if (!me.d.contains(BACK)) return false;
        var at = BlockPos.of(me.d.getLong(BACK));
        me.d.remove(BACK);
        if (me.downed()) FbFall.rise(p, 10, false);
        double a = p.getRandom().nextDouble() * Math.PI * 2;
        var over = p.server.overworld();
        double x = at.getX() + .5 + Math.cos(a) * 21, z = at.getZ() + .5 + Math.sin(a) * 21;
        over.getChunk(BlockPos.containing(x, at.getY(), z));
        java.util.function.IntPredicate free = h -> over.noCollision(p.getType().getDimensions().makeBoundingBox(x, h, z));
        // Do chao da arena para cima; so desce se ali houver um buraco. De baixo para cima a pessoa acabava no mar, sob o piso.
        int y = at.getY();
        if (free.test(y)) while (y > at.getY() - 3 && free.test(y - 1)) y--; else while (y < at.getY() + 8 && !free.test(y)) y++;
        p.teleportTo(over, x, y + .05, z, (float) Math.toDegrees(Math.atan2(at.getZ() - z, at.getX() - x)) - 90, 0);
        p.fallDistance = 0;
        p.clearFire();
        return true;
    }

    /** Cair de vez la nao mata nem deixa pertences no vazio: a pessoa e cuspida de volta e fica fora desta luta. */
    static boolean expel(ServerPlayer p) {
        if (of(p) == null || !FbPerson.of(p).d.contains(BACK)) return false;
        p.setHealth(Math.max(6, p.getMaxHealth() * .4f));
        home(p);
        FbRoles.tell(p, "Ela cuspiu você de volta. Os outros ainda lutam.");
        return true;
    }

    @SubscribeEvent static void guard(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.tickCount % 5 != 0 || p.level().dimension() != Level.END) return;
        var s = of(p);
        if (s == null || !FbPerson.of(p).d.contains(BACK)) return;
        var boss = p.serverLevel().getEntitiesOfClass(FbDivinity.class, new net.minecraft.world.phys.AABB(s).inflate(150)).stream().findFirst().orElse(null);
        if (boss == null) { if (ALONE.merge(p.getUUID(), 5, Integer::sum) > 160) { ALONE.remove(p.getUUID()); home(p); } return; }
        ALONE.remove(p.getUUID());
        if (p.getY() > s.getY() - 13 || p.isCreative() || p.isSpectator()) return;
        double a = p.getRandom().nextDouble() * Math.PI * 2;
        p.teleportTo(s.getX() + .5 + Math.cos(a) * 14, s.getY() + 3, s.getZ() + .5 + Math.sin(a) * 14);
        p.setDeltaMovement(0, 0, 0); p.fallDistance = 0; p.hurtMarked = true;
        if (!FbFall.helpless(p) && !boss.scene()) p.hurt(p.damageSources().magic(), 6);
        p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 1, .7f);
    }

    private static final Map<UUID, Long> SPARED = new HashMap<>();
    /** Durante uma cena ninguem se machuca. */
    static void spare(java.util.List<ServerPlayer> all) { for (var p : all) SPARED.put(p.getUUID(), p.server.overworld().getGameTime() + 40); }
    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.HIGHEST) static void safe(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent e) {
        if (SPARED.isEmpty() || !(e.getEntity() instanceof ServerPlayer p)) return;
        var until = SPARED.get(p.getUUID());
        if (until == null) return;
        if (until < p.server.overworld().getGameTime()) SPARED.remove(p.getUUID()); else if (!e.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) e.setCanceled(true);
    }

    /** O que ela chamou devolve um pouco de folego a quem o derruba. */
    @SubscribeEvent static void fell(net.neoforged.neoforge.event.entity.living.LivingDeathEvent e) {
        if (!(e.getEntity().level() instanceof ServerLevel l) || !e.getEntity().getTags().contains(FbDivinity.MINION)) return;
        for (var p : l.getEntitiesOfClass(ServerPlayer.class, e.getEntity().getBoundingBox().inflate(10), q -> !FbFall.helpless(q))) p.heal(3);
        FbShow.at(l, net.minecraft.core.particles.ParticleTypes.HEART, e.getEntity().getX(), e.getEntity().getY() + 1, e.getEntity().getZ(), 6, .4, .4, .4, .1);
    }

    /** Quem saiu no meio e voltou depois do fim. */
    @SubscribeEvent static void moved(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerRespawnEvent e) { if (e.getEntity() instanceof ServerPlayer p) { light(p, false); FbPerson.of(p).d.remove(BACK); } }

    @SubscribeEvent static void spawn(MobSpawnEvent.PositionCheck e) { if (e.getSpawnType() == net.minecraft.world.entity.MobSpawnType.NATURAL && (FbZenith.sky(e.getLevel().getLevel()) || near(e.getLevel().getLevel(), e.getX(), e.getZ(), 100) != null)) e.setResult(MobSpawnEvent.PositionCheck.Result.FAIL); }
    @SubscribeEvent static void dig(BlockEvent.BreakEvent e) { if (e.getLevel() instanceof Level l && !e.getPlayer().isCreative() && (FbZenith.sky(l) || near(l, e.getPos().getX(), e.getPos().getZ(), 80) != null)) e.setCanceled(true); }
    @SubscribeEvent static void place(BlockEvent.EntityPlaceEvent e) { if (e.getLevel() instanceof Level l && !(e.getEntity() instanceof ServerPlayer p && p.isCreative()) && (FbZenith.sky(l) || near(l, e.getPos().getX(), e.getPos().getZ(), 80) != null)) e.setCanceled(true); }
}
