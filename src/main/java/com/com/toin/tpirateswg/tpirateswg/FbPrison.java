package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.JigsawReplacementProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** O cativeiro de cada ilha: uma jaula e a torre de guarda, pecas prontas dos mods, com um carcereiro que leva a chave. */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class FbPrison {
    static final TagKey<EntityType<?>> CAPTORS = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "captores"));
    private static final ResourceLocation CAGE = ResourceLocation.withDefaultNamespace("pillager_outpost/feature_cage2"), TOWER = ResourceLocation.parse("irons_spellbooks:evoker_fort/decorations/villager_cage_half_guard_tower");
    private static final long GAME_LIMIT = 14 * 24000L, REAL_LIMIT = 7L * 24 * 3600 * 1000;

    /** Um por ilha. Guarda origem da jaula, carcereiro e quem esta dentro. */
    static final class Log extends SavedData {
        private static final Factory<Log> FACTORY = new Factory<>(Log::new, (t, r) -> { var s = new Log(); s.data.merge(t); return s; });
        final CompoundTag data = new CompoundTag();
        static Log get(ServerLevel level) { return level.getServer().overworld().getDataStorage().computeIfAbsent(FACTORY, "tpirateswg_prisoes"); }
        @Override public CompoundTag save(CompoundTag t, HolderLookup.Provider r) { return t.merge(data); }
    }

    private static final class Chase {
        final ServerPlayer prey; final Mob mob; final String key;
        int phase, time, stare;
        final List<Mob> pals = new ArrayList<>();
        Chase(ServerPlayer prey, Mob mob, String key) { this.prey = prey; this.mob = mob; this.key = key; }
    }
    private static final List<Chase> CHASES = new ArrayList<>();
    /** Plateia que ainda olha o preso. */
    private record Crowd(Mob mob, UUID who, long until) {}
    private static final List<Crowd> CROWDS = new ArrayList<>();

    private FbPrison() {}

    static boolean captor(Mob m) { return m.getType().is(CAPTORS) || m instanceof FbGuard; }

    static String key(ServerLevel level, BlockPos at) {
        if (!(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator g) || g.naturalBiomes().chart() == null) return null;
        var i = g.naturalBiomes().layout().cellAt(at.getX(), at.getZ());
        return i.occupied() ? i.cellX() + "," + i.cellZ() : null;
    }

    // ---- Onde fica -------------------------------------------------------------------------

    /** Enquanto a pessoa anda pela ilha, procura um lugar plano perto de construcao, longe dos olhos dela. */
    @SubscribeEvent static void scout(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p.isSpectator()) return;
        var me = FbPerson.of(p);
        if (me.jailed()) { if (p.tickCount % 20 == 0) serve(p); return; }
        if (p.tickCount % 200 != 77 || !SmpNpcs.smp(p.level())) return;
        String key = key(p.serverLevel(), p.blockPosition());
        if (key == null || Log.get(p.serverLevel()).data.contains(key)) return;
        var def = FbHorizon.island(p);
        if (def == null || def.islet()) return;
        // So existe cativeiro onde existe quem prenda.
        if (kind(p.serverLevel(), def) == null && p.serverLevel().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(72, 40, 72), FbPrison::captor).isEmpty()) return;
        site(p.serverLevel(), p, key, false);
    }

    /** Que tipo de captor vive nesta ilha. */
    private static EntityType<?> kind(ServerLevel level, SmpAtlas.Definition def) {
        var all = new ArrayList<EntityType<?>>();
        for (var list : List.of(def.surfaceMobs(), def.caveMobs())) for (var id : list) BuiltInRegistries.ENTITY_TYPE.getOptional(id).filter(t -> t.is(CAPTORS)).ifPresent(all::add);
        return all.isEmpty() ? null : all.get(Math.floorMod(def.id().hashCode(), all.size()));
    }

    /** O miolo da cidade: a pessoa com mais vizinhos por perto. Sem cidade, a construcao mais proxima. */
    private static BlockPos town(ServerLevel level, ServerPlayer p, String key) {
        var folk = level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(120, 60, 120), m -> SmpNpcs.person(m) && !(m instanceof net.minecraft.world.entity.npc.WanderingTrader));
        Mob best = null;
        int most = 2;
        for (int i = 0; i < folk.size() && i < 60; i++) {
            var a = folk.get(i);
            int n = 0;
            for (var b : folk) if (a.distanceToSqr(b) < 32 * 32) n++;
            if (n > most && key.equals(key(level, a.blockPosition()))) { most = n; best = a; }
        }
        return best == null ? null : best.blockPosition();
    }

    /** Na cidade da ilha, encostada nas casas; sem cidade, perto de uma construcao. force aceita quase qualquer chao. */
    private static boolean site(ServerLevel level, ServerPlayer p, String key, boolean force) {
        var town = town(level, p, key);
        var rng = RandomSource.create(p.getUUID().getLeastSignificantBits() ^ level.getGameTime() ^ System.nanoTime());
        BlockPos best = null, from = town == null ? p.blockPosition() : town;
        double score = -1e9;
        var look = p.getLookAngle();
        for (int n = 0; n < 170; n++) {
            double a = rng.nextDouble() * Math.TAU, d = town == null ? 26 + rng.nextDouble() * 55 : 12 + rng.nextDouble() * (force ? 70 : 48);
            int x = from.getX() + (int) (Math.cos(a) * d) - 7, z = from.getZ() + (int) (Math.sin(a) * d) - 3;
            double away = Math.hypot(x + 7 - p.getX(), z + 3 - p.getZ());
            if (away < (force ? 14 : 30)) continue;
            int low = 999, high = -999;
            boolean ok = true;
            double s = 0;
            for (int i = -1; i <= 15 && ok; i += 2) for (int j = -1; j <= 7 && ok; j += 2) {
                var chunk = level.getChunkSource().getChunkNow(x + i >> 4, z + j >> 4);
                if (chunk == null) { ok = false; break; }
                int y = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x + i & 15, z + j & 15) + 1;
                int top = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING, x + i & 15, z + j & 15) + 1;
                low = Math.min(low, y); high = Math.max(high, y);
                var pos = new BlockPos.MutableBlockPos(x + i, y - 1, z + j);
                var ground = chunk.getBlockState(pos);
                if (!ground.getFluidState().isEmpty() || !ground.isSolid() || high - low > (force ? 5 : 3) || top > y + 1 && !force) { ok = false; break; }
                boolean soil = ground.is(net.minecraft.tags.BlockTags.DIRT) || ground.is(net.minecraft.tags.BlockTags.SAND) || ground.is(net.minecraft.tags.BlockTags.BASE_STONE_OVERWORLD) || ground.is(net.minecraft.tags.BlockTags.BASE_STONE_NETHER) || ground.is(net.minecraft.tags.BlockTags.TERRACOTTA) || ground.is(net.minecraft.tags.BlockTags.SNOW);
                if (!soil) {
                    // Calcada serve; telhado e piso de casa, nao: por baixo deles ha um vao.
                    s -= ground.is(Blocks.DIRT_PATH) ? 1.2 : .5;
                    for (int k = 2; k <= 5 && ok; k++) if (!chunk.getBlockState(pos.setY(y - k)).isSolid()) ok = false;
                }
            }
            if (!ok || !key.equals(key(level, new BlockPos(x + 7, 0, z + 3)))) continue;
            if (town != null && Math.abs(low - town.getY()) > (force ? 24 : 12)) continue;
            // Ninguem fica preso debaixo da peca.
            if (!level.getEntitiesOfClass(LivingEntity.class, new AABB(x - 1, low - 1, z - 1, x + 16, low + 8, z + 8), e -> !(e instanceof net.minecraft.world.entity.animal.Animal)).isEmpty()) continue;
            s -= (high - low) * 2.5 + d * .05;
            // Nada de cela brotando na frente dos olhos.
            double seen = ((x + 7 - p.getX()) * look.x + (z + 3 - p.getZ()) * look.z) / Math.max(1, away);
            if (seen > .4 && away < 90) s -= 14;
            if (town == null) for (var c = 0; c < 1; c++) { var chunk = level.getChunkSource().getChunkNow(x + 7 >> 4, z + 3 >> 4); if (chunk != null && !chunk.getAllReferences().isEmpty()) s += 5; }
            if (s > score) { score = s; best = new BlockPos(x, low, z); }
        }
        if (best == null || !force && score < -13) return false;
        build(level, best, key);
        return true;
    }

    private static void build(ServerLevel level, BlockPos at, String key) {
        var rng = RandomSource.create(at.asLong());
        piece(level, CAGE, at, rng);
        // A torre fica ao lado; sem o mod dela, so a jaula com um bau.
        boolean tower = piece(level, TOWER, at.offset(8, 0, 0), rng);
        for (var c : new int[][]{{2, 2}, {5, 2}, {2, 5}, {5, 5}, {3, 2}, {4, 2}, {3, 5}, {4, 5}, {2, 3}, {2, 4}, {5, 3}, {5, 4}}) foot(level, at.offset(c[0], -1, c[1]), Blocks.DARK_OAK_LOG);
        if (tower) for (int x = 1; x <= 5; x++) for (int z = 1; z <= 5; z++) if (!level.getBlockState(at.offset(8 + x, 0, z)).isAir()) foot(level, at.offset(8 + x, -1, z), Blocks.COBBLESTONE);
        for (int y = 0; y < 3; y++) level.setBlock(at.offset(3, y, 2), Blocks.DARK_OAK_FENCE_GATE.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH), 3);
        for (int x = 3; x <= 4; x++) for (int z = 3; z <= 4; z++) for (int y = 0; y < 3; y++) if (!level.getBlockState(at.offset(x, y, z)).isAir()) level.setBlock(at.offset(x, y, z), Blocks.AIR.defaultBlockState(), 3);
        peep(level, at);
        level.setBlock(at.offset(4, 2, 4), Blocks.CHAIN.defaultBlockState(), 3);
        level.setBlock(at.offset(6, 0, 1), Blocks.CAMPFIRE.defaultBlockState().setValue(net.minecraft.world.level.block.CampfireBlock.LIT, false), 3);
        var chests = new ListTag();
        for (var c : tower ? new int[][]{{10, 8, 2}, {12, 8, 2}, {12, 8, 4}} : new int[][]{{6, 0, 3}, {6, 0, 4}, {6, 0, 5}}) {
            var pos = at.offset(c[0], c[1], c[2]);
            if (!(level.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity)) level.setBlock(pos, Blocks.BARREL.defaultBlockState().setValue(net.minecraft.world.level.block.BarrelBlock.FACING, Direction.UP), 3);
            if (level.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity r) { r.setLootTable(null); r.getPersistentData().putBoolean(SmpStock.SEEN, true); }
            chests.add(net.minecraft.nbt.LongTag.valueOf(pos.asLong()));
        }
        var log = Log.get(level);
        log.data.put(key, FbNet.tag("pos", at.asLong(), "baus", chests, "dente", 1 + rng.nextInt(0xFFFE)));
        log.setDirty();
        tpirateswg.LOGGER.info("[floodborn] cativeiro da ilha {} em {} {} {}", key, at.getX(), at.getY(), at.getZ());
    }

    /** Abertura na altura dos olhos, ao lado do portao: o carcereiro fica de costas para ela, com a chave ao alcance da mao. */
    private static void peep(ServerLevel level, BlockPos at) {
        var hole = at.offset(4, 1, 2);
        if (!level.getBlockState(hole).isAir()) level.setBlock(hole, Blocks.AIR.defaultBlockState(), 3);
        // Mato entre a mao do preso e o cinto do carcereiro atrapalha o furto.
        for (var q : BlockPos.betweenClosed(at.offset(2, 0, -2), at.offset(6, 2, 4))) if (plant(level.getBlockState(q))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 18);
    }

    static boolean plant(net.minecraft.world.level.block.state.BlockState s) {
        return !s.isAir() && s.getFluidState().isEmpty() && (s.canBeReplaced() || s.getBlock() instanceof net.minecraft.world.level.block.BushBlock || s.getBlock() instanceof net.minecraft.world.level.block.LeavesBlock || s.is(net.minecraft.tags.BlockTags.FLOWERS));
    }

    private static void foot(ServerLevel level, BlockPos at, net.minecraft.world.level.block.Block block) {
        for (int n = 0; n < 4 && level.getBlockState(at).canBeReplaced(); n++, at = at.below()) level.setBlock(at, block.defaultBlockState(), 3);
    }

    private static boolean piece(ServerLevel level, ResourceLocation id, BlockPos at, RandomSource rng) {
        var t = level.getStructureManager().get(id).orElse(null);
        if (t == null) return false;
        var set = new StructurePlaceSettings().setIgnoreEntities(true).addProcessor(BlockIgnoreProcessor.STRUCTURE_AND_AIR).addProcessor(JigsawReplacementProcessor.INSTANCE);
        return t.placeInWorld(level, at, at, set, rng, 3);
    }

    // ---- Vir buscar ------------------------------------------------------------------------------

    static void hunt(ServerPlayer p, Mob killer) {
        var level = p.serverLevel();
        if (!captor(killer) || FbBounty.boss(killer)) return;
        String key = key(level, p.blockPosition());
        if (key == null) return;
        var log = Log.get(level);
        if (!log.data.contains(key) && !site(level, p, key, false) && !site(level, p, key, true)) return;
        var c = new Chase(p, killer, key);
        CHASES.add(c);
        FbFall.captor(p, killer.getUUID());
        killer.setPersistenceRequired();
        killer.setTarget(null);
        for (var pal : level.getEntitiesOfClass(Mob.class, killer.getBoundingBox().inflate(14), m -> m != killer && captor(m) && !FbFall.guard(m))) if (c.pals.size() < 2) c.pals.add(pal);
    }

    private static Vec3 cell(CompoundTag site) { return BlockPos.of(site.getLong("pos")).offset(4, 0, 4).getBottomCenter().add(-.5, 0, -.5); }

    @SubscribeEvent static void tick(ServerTickEvent.Post event) {
        for (var it = CHASES.iterator(); it.hasNext(); ) if (!step(it.next())) it.remove();
        for (var it = CROWDS.iterator(); it.hasNext(); ) {
            var c = it.next();
            var who = event.getServer().getPlayerList().getPlayer(c.who);
            if (!c.mob.isAlive() || who == null || c.mob.getTarget() != null) { it.remove(); continue; }
            if (c.mob.level().getGameTime() < c.until) { c.mob.getNavigation().stop(); c.mob.getLookControl().setLookAt(who, 30, 30); if (c.mob.tickCount % 60 == c.mob.getId() % 60) c.mob.playAmbientSound(); }
            else { var away = c.mob.position().add((c.mob.getRandom().nextDouble() - .5) * 50, 0, -26); c.mob.getNavigation().moveTo(away.x, away.y, away.z, .9); it.remove(); }
        }
    }

    private static boolean step(Chase c) {
        var p = c.prey;
        var m = c.mob;
        var level = p.serverLevel();
        if (!FbPerson.of(p).downed() || p.hasDisconnected() || !m.isAlive() || m.level() != level || m.distanceToSqr(p) > 60 * 60) {
            if (p.getVehicle() == m) FbFall.free(p);
            FbFall.captor(p, null);
            return false;
        }
        c.time++;
        m.setTarget(null);
        var site = Log.get(level).data.getCompound(c.key);
        var goal = cell(site);
        switch (c.phase) {
            case 0 -> {
                if (c.time % 8 == 1) m.getNavigation().moveTo(p, 1.15);
                m.getLookControl().setLookAt(p, 30, 30);
                if (m.distanceToSqr(p) < 5 || c.time > 240) {
                    if (p.getVehicle() != null) return true;
                    m.swing(InteractionHand.MAIN_HAND);
                    p.startRiding(m, true);
                    level.playSound(null, m.blockPosition(), SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.HOSTILE, 1, .6f);
                    m.playAmbientSound();
                    c.phase = 1; c.time = 0;
                }
            }
            case 1 -> {
                if (p.getVehicle() != m) { c.phase = 0; c.time = 0; return true; }
                if (c.time % 12 == 1) { m.getNavigation().moveTo(goal.x, goal.y, goal.z - 4, 1); for (var pal : c.pals) if (pal.isAlive()) pal.getNavigation().moveTo(m, 1.1); }
                if (c.time > 240 || m.position().distanceTo(goal) < 7) { FbNet.send(p, "escuro", FbNet.tag("a", 24, "h", 46, "b", 40)); c.phase = 2; c.time = 0; }
            }
            case 2 -> { if (c.time > 28) { jail(p, c, site); return false; } }
        }
        return true;
    }

    /** Pelo patio de testes: direto para a cela desta ilha. null se deu certo. */
    static String arrest(ServerPlayer p) {
        var level = p.serverLevel();
        String key = key(level, p.blockPosition());
        if (key == null) return "Vá para uma ilha primeiro.";
        var log = Log.get(level);
        if (!log.data.contains(key) && !site(level, p, key, false) && !site(level, p, key, true)) return "Não achei lugar plano para a cela aqui. Ande um pouco e tente de novo.";
        var g = FbEntities.GUARD.get().create(level);
        if (g == null) return "Sem guarda.";
        g.moveTo(p.position());
        level.addFreshEntity(g);
        jail(p, new Chase(p, g, key), log.data.getCompound(key));
        return null;
    }

    private static void jail(ServerPlayer p, Chase c, CompoundTag site) {
        var level = p.serverLevel();
        FbFall.free(p);
        level.getChunk(BlockPos.of(site.getLong("pos")));
        shut(level, site, true);
        peep(level, BlockPos.of(site.getLong("pos")));
        store(p, level, site);
        FbFall.rise(p, p.getMaxHealth(), false);
        var me = FbPerson.of(p);
        me.d.putString("cela", c.key);
        me.d.putLong("cela_ticks", 0);
        me.d.putLong("cela_desde", System.currentTimeMillis());
        me.state("preso");
        var at = cell(site);
        p.teleportTo(level, at.x, at.y, at.z, 180, 5);
        guard(level, site, c.mob.getType(), c.mob instanceof FbGuard);
        var pos = BlockPos.of(site.getLong("pos"));
        int n = 0;
        c.pals.add(0, c.mob);
        for (var m : c.pals) if (m.isAlive()) {
            m.teleportTo(pos.getX() + 1.5 + n * 2, pos.getY() + .1, pos.getZ() - .6 - n % 2);
            CROWDS.add(new Crowd(m, p.getUUID(), level.getGameTime() + 320));
            n++;
        }
        FbHorizon.note(p, FbPerson.Path.EXPLORADOR, "Acordei numa jaula. Levaram tudo o que eu tinha.");
        for (var q : p.server.getPlayerList().getPlayers()) if (q != p && FbCrew.allies(p, q)) q.sendSystemMessage(Component.literal(p.getGameProfile().getName() + " foi levado preso. O cativeiro fica perto de " + pos.getX() + ", " + pos.getZ() + ".").withColor(0xE08A5A));
        FbRoles.tell(p, "O carcereiro fica de costas para a abertura da grade. Mãos vazias, agachado: a chave está no cinto dele.");
        FbNet.send(p, "preso", FbNet.tag("x", pos.getX(), "z", pos.getZ()));
    }

    private static void store(ServerPlayer p, ServerLevel level, CompoundTag site) {
        var left = new ArrayList<ItemStack>();
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) { var s = inv.getItem(i); if (!s.isEmpty()) { left.add(s.copy()); inv.setItem(i, ItemStack.EMPTY); } }
        FbReset.strip(p, left);
        for (var t : site.getList("baus", Tag.TAG_LONG)) {
            if (!(level.getBlockEntity(BlockPos.of(((net.minecraft.nbt.LongTag) t).getAsLong())) instanceof RandomizableContainerBlockEntity box)) continue;
            for (int i = 0; i < box.getContainerSize() && !left.isEmpty(); i++) if (box.getItem(i).isEmpty()) box.setItem(i, left.remove(0));
        }
        var at = BlockPos.of(((net.minecraft.nbt.LongTag) site.getList("baus", Tag.TAG_LONG).get(0)).getAsLong()).above().getCenter();
        for (var s : left) { var e = new net.minecraft.world.entity.item.ItemEntity(level, at.x, at.y, at.z, s, 0, 0, 0); e.setUnlimitedLifetime(); level.addFreshEntity(e); }
    }

    // ---- Carcereiro ------------------------------------------------------------------------------------

    private static void guard(ServerLevel level, CompoundTag site, EntityType<?> type, boolean law) {
        if (site.hasUUID("guarda") && level.getEntity(site.getUUID("guarda")) instanceof Mob m && m.isAlive()) return;
        var post = BlockPos.of(site.getLong("pos")).offset(4, 0, 1);
        if (!(type.create(level) instanceof Mob m)) return;
        m.moveTo(post.getX() + .5, post.getY(), post.getZ() + .5, 180, 0);
        m.finalizeSpawn(level, level.getCurrentDifficultyAt(post), MobSpawnType.MOB_SUMMONED, null);
        m.setPersistenceRequired();
        m.getPersistentData().putBoolean("fb_carcereiro", true);
        m.getPersistentData().putInt("fb_dente", site.getInt("dente"));
        m.getPersistentData().putLong("fb_posto", post.asLong());
        FbHorizon.modify(m, Attributes.MAX_HEALTH, "carcereiro", 0, Operation.ADD_VALUE);
        var hp = m.getAttribute(Attributes.MAX_HEALTH);
        if (hp != null) hp.setBaseValue(Math.max(60, hp.getBaseValue() * 2.6));
        var dmg = m.getAttribute(Attributes.ATTACK_DAMAGE);
        if (dmg != null) dmg.setBaseValue(dmg.getBaseValue() * 1.6 + 2);
        var kb = m.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (kb != null) kb.setBaseValue(.7);
        m.setHealth(m.getMaxHealth());
        m.setCustomName(Component.literal("Carcereiro").withColor(0xE3A44A));
        if (m.getItemBySlot(EquipmentSlot.CHEST).isEmpty()) m.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
        level.addFreshEntity(m);
        site.putUUID("guarda", m.getUUID());
        Log.get(level).setDirty();
    }

    @SubscribeEvent static void post(net.neoforged.neoforge.event.tick.EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Mob m) || m.level().isClientSide || m.tickCount % 20 != 0 || !m.getPersistentData().contains("fb_posto")) return;
        if (m.getTarget() != null && m.getTarget().isAlive() && m.distanceToSqr(m.getTarget()) < 30 * 30) return;
        var post = BlockPos.of(m.getPersistentData().getLong("fb_posto")).getBottomCenter();
        if (rest(m, post)) return;
        if (m.position().distanceToSqr(post) > 2.5) m.getNavigation().moveTo(post.x, post.y, post.z, 1);
        else { m.getNavigation().stop(); m.setYRot(180); m.yBodyRot = 180; m.setYHeadRot(180 + 40 * (float) Math.sin(m.tickCount * .011)); if (m.getHealth() < m.getMaxHealth()) m.heal(1); }
    }

    /** De tempos em tempos o carcereiro larga o posto: vai olhar um barulho, comer alguma coisa, e volta. E a melhor hora para forcar a grade. */
    private static boolean rest(Mob m, Vec3 post) {
        var d = m.getPersistentData();
        long now = m.level().getGameTime(), back = d.getLong("fb_volta");
        if (back == 0 || now > back + 9000) { d.putLong("fb_volta", now); return false; }
        if (now < back) {
            var spot = BlockPos.of(d.getLong("fb_passeio")).getBottomCenter();
            if (m.position().distanceToSqr(spot) > 4 && m.tickCount % 40 == 0) m.getNavigation().moveTo(spot.x, spot.y, spot.z, .75);
            else if (m.position().distanceToSqr(spot) <= 4 && m.tickCount % 100 == 0) { m.swing(InteractionHand.MAIN_HAND); m.playSound(SoundEvents.GENERIC_EAT, .6f, .9f); }
            return true;
        }
        if (now - back < 3600 + Math.floorMod(m.getUUID().getLeastSignificantBits() + back, 3000)) return false;
        var level = (ServerLevel) m.level();
        for (int n = 0; n < 12; n++) {
            var to = net.minecraft.world.entity.ai.util.DefaultRandomPos.getPosAway((net.minecraft.world.entity.PathfinderMob) m, 22, 6, post.add(0, 0, 3));
            if (to == null || to.distanceTo(post) < 13) continue;
            d.putLong("fb_passeio", BlockPos.containing(to).asLong());
            d.putLong("fb_volta", now + 1100 + m.getRandom().nextInt(500));
            m.getNavigation().moveTo(to.x, to.y, to.z, .75);
            m.playAmbientSound();
            for (var p : level.getEntitiesOfClass(ServerPlayer.class, new AABB(BlockPos.containing(post)).inflate(9), q -> FbPerson.of(q).jailed())) FbRoles.tell(p, "O carcereiro saiu. Segure usar no portão, de mãos vazias, para forçar a grade.");
            return true;
        }
        d.putLong("fb_volta", now);
        return false;
    }

    /** Forcar a grade leva doze segundos e faz barulho. Com o carcereiro por perto, nem adianta comecar. */
    private static final java.util.Map<UUID, long[]> PRY = new java.util.HashMap<>();
    private static void pry(ServerPlayer p, CompoundTag site, BlockPos gate) {
        var level = p.serverLevel();
        long now = level.getGameTime();
        var k = PRY.computeIfAbsent(p.getUUID(), x -> new long[2]);
        if (now - k[0] > 12) k[1] = Math.max(0, k[1] - (now - k[0]));
        long gone = Math.min(5, now - k[0]);
        k[0] = now;
        var near = level.getEntitiesOfClass(Mob.class, new AABB(gate).inflate(9), FbFall::guard);
        if (!near.isEmpty()) {
            k[1] = 0;
            if (p.tickCount % 3 == 0) { level.playSound(null, gate, SoundEvents.CHEST_LOCKED, SoundSource.BLOCKS, 1, .8f); FbRoles.tell(p, "Trancada. O carcereiro leva a chave."); }
            near.get(0).getLookControl().setLookAt(p, 60, 40);
            return;
        }
        k[1] += gone;
        if (now % 16 < gone) { level.playSound(null, gate, SoundEvents.CHAIN_HIT, SoundSource.BLOCKS, .8f, .7f + .5f * k[1] / 240f); p.swing(InteractionHand.MAIN_HAND, true); }
        FbNet.send(p, "socorrendo", FbNet.tag("v", k[1] / 240f, "l", "Forçando a grade"));
        if (k[1] < 240) return;
        PRY.remove(p.getUUID());
        shut(level, site, false);
        level.playSound(null, gate, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1, .7f);
        FbRoles.tell(p, "Cedeu. Corra antes que ele volte.");
    }

    static ItemStack keyFor(int teeth) { var s = new ItemStack(FbItems.CELL_KEY.get()); s.set(FbItems.TEETH.get(), teeth); return s; }

    @SubscribeEvent static void drops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof Mob m) || !FbFall.guard(m) || m.getPersistentData().getBoolean("fb_sem_chave")) return;
        event.getDrops().add(new net.minecraft.world.entity.item.ItemEntity(m.level(), m.getX(), m.getY() + .5, m.getZ(), keyFor(m.getPersistentData().getInt("fb_dente"))));
    }

    // ---- Portao ----------------------------------------------------------------------------------------------

    private static void shut(ServerLevel level, CompoundTag site, boolean closed) {
        var at = BlockPos.of(site.getLong("pos"));
        for (int y = 0; y < 3; y++) {
            var s = level.getBlockState(at.offset(3, y, 2));
            if (s.getBlock() instanceof FenceGateBlock) level.setBlock(at.offset(3, y, 2), s.setValue(FenceGateBlock.OPEN, !closed), 10);
        }
    }

    private static CompoundTag around(ServerLevel level, BlockPos pos) {
        String key = key(level, pos);
        if (key == null) return null;
        var data = Log.get(level).data;
        if (!data.contains(key)) return null;
        var site = data.getCompound(key);
        var at = BlockPos.of(site.getLong("pos"));
        return pos.getX() >= at.getX() + 2 && pos.getX() <= at.getX() + 5 && pos.getZ() >= at.getZ() + 2 && pos.getZ() <= at.getZ() + 5 && pos.getY() >= at.getY() - 1 && pos.getY() <= at.getY() + 4 ? site : null;
    }

    @SubscribeEvent(priority = EventPriority.HIGH) static void open(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel().getBlockState(event.getPos()).getBlock() instanceof FenceGateBlock) || !(event.getEntity() instanceof ServerPlayer p)) return;
        var site = around(p.serverLevel(), event.getPos());
        if (site == null) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        ItemStack key = ItemStack.EMPTY;
        for (var s : List.of(p.getMainHandItem(), p.getOffhandItem())) if (s.is(FbItems.CELL_KEY.get()) && s.getOrDefault(FbItems.TEETH.get(), 0) == site.getInt("dente")) key = s;
        if (key.isEmpty() && FbPerson.of(p).jailed() && p.getMainHandItem().isEmpty()) { pry(p, site, event.getPos()); return; }
        if (key.isEmpty()) { p.serverLevel().playSound(null, event.getPos(), SoundEvents.CHEST_LOCKED, SoundSource.BLOCKS, 1, .8f); FbRoles.tell(p, "Trancada. O carcereiro leva a chave."); return; }
        key.shrink(1);
        shut(p.serverLevel(), site, false);
        p.serverLevel().playSound(null, event.getPos(), SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1, .8f);
        FbStealth.noise(p, 10);
    }

    @SubscribeEvent(priority = EventPriority.HIGH) static void tough(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer p) || p.isCreative()) return;
        var site = around(p.serverLevel(), event.getPos());
        if (site == null || p.serverLevel().getEntitiesOfClass(ServerPlayer.class, new AABB(BlockPos.of(site.getLong("pos"))).inflate(8), q -> FbPerson.of(q).jailed()).isEmpty()) return;
        event.setCanceled(true);
        FbRoles.tell(p, "A jaula é reforçada. Só a chave abre.");
    }

    // ---- Pena ----------------------------------------------------------------------------------------------------

    private static void serve(ServerPlayer p) {
        var me = FbPerson.of(p);
        var level = p.server.overworld();
        var site = Log.get(level).data.getCompound(me.d.getString("cela"));
        if (site.isEmpty() || p.isCreative()) { leave(p); return; }
        long ticks = me.d.getLong("cela_ticks") + 20;
        me.d.putLong("cela_ticks", ticks);
        p.getFoodData().setFoodLevel(Math.max(6, p.getFoodData().getFoodLevel()));
        if (p.tickCount % 100 == 0) FbNet.send(p, "pena", FbNet.tag("d", (int) (ticks / 24000), "r", (int) ((System.currentTimeMillis() - me.d.getLong("cela_desde")) / 86_400_000L)));
        if (ticks >= GAME_LIMIT || System.currentTimeMillis() - me.d.getLong("cela_desde") >= REAL_LIMIT) {
            FbRoles.tell(p, "Ninguém veio.");
            me.state("caido");
            p.hurt(p.damageSources().genericKill(), Float.MAX_VALUE);
            return;
        }
        if (p.tickCount % 100 == 0) peep(level, BlockPos.of(site.getLong("pos")));
        // Quem prendeu ja venceu: ninguem bate em quem esta atras da grade.
        for (var m : level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(24), m -> m.getTarget() == p)) { m.setTarget(null); m.setLastHurtByMob(null); }
        var at = cell(site);
        if (p.position().distanceTo(at) > 3.4) leave(p);
        else if (p.tickCount % 1200 == 0 && level.getEntity(site.hasUUID("guarda") ? site.getUUID("guarda") : UUID.randomUUID()) == null) {
            var def = FbHorizon.island(p);
            var type = def == null ? null : kind(level, def);
            guard(level, site, type == null ? EntityType.PILLAGER : type, false);
        }
    }

    private static void leave(ServerPlayer p) {
        var me = FbPerson.of(p);
        gone(p);
        me.state("");
        FbHorizon.deed(p, FbPerson.Path.CACADOR, "fuga", 25, "Fugi do cativeiro.");
        FbBounty.add(p, 500, "fuga");
        FbNet.send(p, "livre", new CompoundTag());
        for (var m : p.serverLevel().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(12), m -> FbFall.guard(m) && m.getSensing().hasLineOfSight(p))) m.setTarget(p);
    }

    /** Solta quem esta preso. */
    static boolean free(ServerPlayer p) {
        if (!FbPerson.of(p).jailed()) return false;
        gone(p);
        FbPerson.of(p).state("");
        FbNet.send(p, "livre", new CompoundTag());
        var out = p.serverLevel().getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p.blockPosition().offset(12, 0, 0));
        p.teleportTo(out.getX() + .5, out.getY(), out.getZ() + .5);
        return true;
    }
    static void gone(ServerPlayer p) { for (var k : List.of("cela", "cela_ticks", "cela_desde")) FbPerson.of(p).d.remove(k); }

    /** Para o teste automatico: gira a chave no portao como um clique e sai andando. */
    static String qaOpen(ServerPlayer p) {
        var site = Log.get(p.serverLevel()).data.getCompound(key(p.serverLevel(), p.blockPosition()));
        var at = BlockPos.of(site.getLong("pos"));
        var gate = at.offset(3, 1, 2);
        for (var s : p.getInventory().items) if (s.is(FbItems.CELL_KEY.get())) { p.setItemInHand(InteractionHand.MAIN_HAND, s.copy()); if (s != p.getMainHandItem()) s.setCount(0); break; }
        var hit = new net.minecraft.world.phys.BlockHitResult(gate.getCenter(), net.minecraft.core.Direction.NORTH, gate, false);
        var r = net.neoforged.neoforge.common.CommonHooks.onRightClickBlock(p, InteractionHand.MAIN_HAND, gate, hit);
        var s = p.serverLevel().getBlockState(gate);
        p.teleportTo(at.getX() + 3.5, at.getY() + 1, at.getZ() - 6);
        return r.isCanceled() + " " + s;
    }

    /** O cativeiro da ilha onde a pessoa esta, se ja existe. */
    static BlockPos at(ServerLevel level, BlockPos near) {
        String key = key(level, near);
        var data = Log.get(level).data;
        return key == null || !data.contains(key) ? null : BlockPos.of(data.getCompound(key).getLong("pos"));
    }

    /** Para o teste automatico. */
    static BlockPos qa(ServerPlayer p) {
        String key = key(p.serverLevel(), p.blockPosition());
        var log = Log.get(p.serverLevel());
        for (int n = 0; n < 12 && key != null && !log.data.contains(key); n++) site(p.serverLevel(), p, key, true);
        return key == null || !log.data.contains(key) ? null : BlockPos.of(log.data.getCompound(key).getLong("pos"));
    }
}
