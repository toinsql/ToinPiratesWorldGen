package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Quem e gente no SMP e onde mora quem tem papel proprio. Os aldeoes continuam aldeoes por dentro: oficio, trocas, cama e sino. */
@EventBusSubscriber(modid = tpirateswg.MODID)
public final class SmpNpcs {
    private SmpNpcs() {}

    /** Vale ja na carga do mundo, antes de as regras do clima chegarem. */
    public static boolean smp(net.minecraft.world.level.Level level) {
        return level instanceof ServerLevel s ? s.getChunkSource().getGenerator() instanceof NaturalChunkGenerator g && g.naturalBiomes().chart() != null && g.naturalBiomes().chart().atlas.islets() : SmpClimate.rules(level);
    }

    public static boolean person(Entity e) { return e instanceof SmpNpcEntity || e.getType() == net.minecraft.world.entity.EntityType.VILLAGER || e.getType() == net.minecraft.world.entity.EntityType.WANDERING_TRADER; }

    /** O que cabe no colo: bicho manso de tamanho normal. */
    public static boolean liftable(Entity e) {
        if (e instanceof net.minecraft.world.entity.monster.Enemy || person(e) || e instanceof FbGuard || e instanceof FbBody || e instanceof Player) return false;
        if (e instanceof net.minecraft.world.entity.Mob m && (FbPrison.captor(m) || m.getTarget() != null || m.getMaxHealth() > 80)) return false;
        return e.getBbWidth() <= 1.5f && e.getBbHeight() <= 1.9f;
    }

    static String role(Entity e) {
        if (e instanceof SmpNpcEntity npc) return npc.role().key();
        if (e instanceof WanderingTrader) return "andarilho";
        if (!(e instanceof Villager v)) return "none";
        if (v.isBaby()) return "crianca";
        VillagerProfession job = v.getVillagerData().getProfession();
        var id = BuiltInRegistries.VILLAGER_PROFESSION.getKey(job);
        return id.getNamespace().equals("minecraft") ? id.getPath() : "none";
    }

    /** Ilhas que ja receberam seus moradores especiais. */
    static final class Settled extends SavedData {
        private static final Factory<Settled> FACTORY = new Factory<>(Settled::new, (tag, r) -> { var s = new Settled(); s.done.merge(tag); return s; });
        final CompoundTag done = new CompoundTag();
        static Settled get(ServerLevel level) { return level.getServer().overworld().getDataStorage().computeIfAbsent(FACTORY, "tpirateswg_smp_moradores"); }
        @Override public CompoundTag save(CompoundTag tag, HolderLookup.Provider r) { return tag.merge(done); }
    }

    @SubscribeEvent static void settle(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 60 != 31 || player.isSpectator()) return;
        var level = player.serverLevel();
        if (!(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator g) || !SmpClimate.rules(level)) return;
        var chart = g.naturalBiomes().chart();
        var island = g.naturalBiomes().layout().cellAt(player.getBlockX(), player.getBlockZ());
        var def = chart.definition(island);
        if (def == null || chart.atlas.realm(player.getBlockX()) == SmpAtlas.HELL) return;
        String key = island.cellX() + "," + island.cellZ();
        var log = Settled.get(level);
        if (def.hub()) populate(player, island, log);
        if (log.done.contains(key)) {
            // A tenda do peixeiro espera alguem passar perto de uma praia que sirva; depois de um tempo desiste.
            int tries = log.done.getInt("p" + key);
            if (tries < 200) { log.done.putInt("p" + key, SmpFishing.stall(player, new SplittableRandom(island.salt() ^ tries * 0x9E37L)) ? 1000 : tries + 1); log.setDirty(); }
            return;
        }
        var people = level.getEntitiesOfClass(Villager.class, player.getBoundingBox().inflate(56, 24, 56), v -> !v.isBaby() && v.onGround());
        if (people.size() < 3) return;
        var rng = new SplittableRandom(island.salt() ^ 0x4E5043L);
        var roles = new ArrayList<>(List.of(SmpNpcEntity.Role.CAPITAO, SmpNpcEntity.Role.CARTOGRAFA, SmpNpcEntity.Role.TAVERNEIRA, SmpNpcEntity.Role.BARDO, SmpNpcEntity.Role.VIGIA, SmpNpcEntity.Role.MERCADOR));
        if (!def.hub()) { for (int n = roles.size(); n > 1; n--) java.util.Collections.swap(roles, n - 1, rng.nextInt(n)); roles.subList(3, roles.size()).clear(); }
        int placed = 0;
        for (int i = 0; i < roles.size(); i++) if (place(level, people.get((i * 7 + 1) % people.size()).blockPosition(), roles.get(i), rng) != null) placed++;
        if (placed > 0) { log.done.putInt(key, placed); log.setDirty(); }
    }

    /** Uma pessoa sozinha perto de ruina ou naufragio: chegou antes e tambem procura alguma coisa. */
    static void wanderer(ServerPlayer player, NaturalIslands.Island island) {
        var level = player.serverLevel();
        String key = "s" + island.cellX() + "," + island.cellZ();
        var log = Settled.get(level);
        if (log.done.contains(key) || log.done.contains(key.substring(1))) return;
        log.done.putInt(key, 1);
        log.setDirty();
        var rng = new SplittableRandom(island.salt() ^ 0x534FL);
        if (rng.nextDouble() < .4) place(level, player.blockPosition(), rng.nextBoolean() ? SmpNpcEntity.Role.ARQUEOLOGA : SmpNpcEntity.Role.NAUFRAGO, rng);
    }

    private static final int[] TRY = {4, 5, 3, 6, 7, 2};

    static BlockPos free(ServerLevel level, BlockPos near, net.minecraft.world.entity.EntityType<?> type, SplittableRandom rng, int tries) {
        for (int n = 0; n < tries; n++) {
            double a = rng.nextDouble(Math.TAU), d = TRY[n % TRY.length];
            var base = near.offset((int) Math.round(d * Math.cos(a)), 0, (int) Math.round(d * Math.sin(a)));
            if (level.getChunkSource().getChunkNow(base.getX() >> 4, base.getZ() >> 4) == null) continue;
            for (int y : new int[]{0, 1, -1, 2, -2}) {
                var at = base.above(y);
                if (!level.getBlockState(at.below()).isFaceSturdy(level, at.below(), net.minecraft.core.Direction.UP) || !level.getFluidState(at).isEmpty()
                        || !level.noCollision(type.getDimensions().makeBoundingBox(at.getX() + .5, at.getY(), at.getZ() + .5))) continue;
                if (!level.getEntitiesOfClass(SmpNpcEntity.class, new net.minecraft.world.phys.AABB(at).inflate(3)).isEmpty()) continue;
                return at;
            }
        }
        return null;
    }

    static SmpNpcEntity place(ServerLevel level, BlockPos near, SmpNpcEntity.Role role, SplittableRandom rng) {
        var type = ModRegistries.NPC.get();
        var at = free(level, near, type, rng, 48);
        var npc = at == null ? null : type.create(level);
        if (npc == null) return null;
        npc.moveTo(at.getX() + .5, at.getY(), at.getZ() + .5, (float) rng.nextDouble(360), 0);
        npc.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.STRUCTURE, null);
        npc.settle(role, at);
        level.addFreshEntity(npc);
        return npc;
    }

    private static final int CROWD = 14, CITIZENS = 70;

    /** A capital e feita de construcoes prontas, sem aldeoes. Quem passa por uma porta encontra quem mora ali, um por quarteirao. */
    private static void populate(ServerPlayer player, NaturalIslands.Island island, Settled log) {
        var level = player.serverLevel();
        String total = "n" + island.cellX() + "," + island.cellZ();
        if (log.done.getInt(total) >= CITIZENS || level.getEntitiesOfClass(Villager.class, player.getBoundingBox().inflate(44, 24, 44)).size() >= CROWD) return;
        var rng = new SplittableRandom(level.getGameTime() ^ island.salt());
        int born = 0, px = player.getBlockX() >> 4, pz = player.getBlockZ() >> 4;
        for (int n = 0; n < 49 && born < 3; n++) {
            int cx = px + n % 7 - 3, cz = pz + n / 7 - 3;
            String block = "q" + cx + "," + cz;
            if (log.done.contains(block)) continue;
            var chunk = level.getChunkSource().getChunkNow(cx, cz);
            var pos = chunk == null ? null : home(chunk, player.getBlockY());
            if (pos == null) continue;
            log.done.putInt(block, 1);
            log.setDirty();
            var at = free(level, pos, net.minecraft.world.entity.EntityType.VILLAGER, rng, 24);
            var v = at == null ? null : net.minecraft.world.entity.EntityType.VILLAGER.create(level);
            if (v == null) continue;
            v.moveTo(at.getX() + .5, at.getY(), at.getZ() + .5, (float) rng.nextDouble(360), 0);
            v.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.STRUCTURE, null);
            var jobs = BuiltInRegistries.VILLAGER_PROFESSION.stream().filter(j -> BuiltInRegistries.VILLAGER_PROFESSION.getKey(j).getNamespace().equals("minecraft") && j != VillagerProfession.NITWIT).toList();
            // Nivel 2 com experiencia: mantem o oficio mesmo sem bancada por perto.
            v.setVillagerXp(12);
            v.setVillagerData(v.getVillagerData().setProfession(jobs.get(rng.nextInt(jobs.size()))).setLevel(2));
            v.setPersistenceRequired();
            level.addFreshEntity(v);
            log.done.putInt(total, log.done.getInt(total) + 1);
            born++;
        }
    }

    /** Porta, cama ou movel de trabalho: sinal de casa. */
    private static boolean lived(net.minecraft.world.level.block.state.BlockState s) {
        return s.is(net.minecraft.tags.BlockTags.DOORS) || s.is(net.minecraft.tags.BlockTags.BEDS) || s.is(net.minecraft.world.level.block.Blocks.BARREL) || s.is(net.minecraft.world.level.block.Blocks.CRAFTING_TABLE)
                || s.is(net.minecraft.world.level.block.Blocks.CHEST) || s.is(net.minecraft.world.level.block.Blocks.BELL) || s.is(net.minecraft.world.level.block.Blocks.LECTERN) || s.is(net.minecraft.world.level.block.Blocks.CAMPFIRE);
    }

    private static BlockPos home(net.minecraft.world.level.chunk.LevelChunk chunk, int eye) {
        for (int dy : new int[]{0, 16, -16, 32}) {
            int index = chunk.getSectionIndex(eye + dy);
            if (index < 0 || index >= chunk.getSections().length) continue;
            var section = chunk.getSection(index);
            if (section.hasOnlyAir() || !section.maybeHas(SmpNpcs::lived)) continue;
            int low = net.minecraft.core.SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(index));
            for (int k = 0; k < 4096; k++)
                if (lived(section.getBlockState(k & 15, k >> 8, k >> 4 & 15))) return new BlockPos(chunk.getPos().getMinBlockX() + (k & 15), low + (k >> 8), chunk.getPos().getMinBlockZ() + (k >> 4 & 15));
        }
        return null;
    }
}
