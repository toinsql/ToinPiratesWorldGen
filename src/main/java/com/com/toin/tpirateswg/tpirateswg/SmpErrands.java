package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.ItemFishedEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Pedidos dos moradores e bilhetes pregados nas arvores (autor 24/12). Cada ilha unica tem os seus; os gerais mudam por oficio e por dia.
 * Nada aparece sozinho: alguem pede, ou um papel conta. Textos em tools/conteudo/recados_*.txt, montados por tools/smp_recados.py.
 */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class SmpErrands {
    record Errand(String q, String t, List<String> a, int n, String x) {}
    private record File(Map<String, List<Errand>> ilhas, List<Errand> gerais) {}
    private static final File DATA = new Gson().fromJson(SmpGrades.read("recados"), new TypeToken<File>() {}.getType());
    static final int MAX = 4;
    static final String TAG = "fb_recado";

    private SmpErrands() {}

    static final class Log extends SavedData {
        private static final Factory<Log> FACTORY = new Factory<>(Log::new, (tag, r) -> { var l = new Log(); l.all = tag; return l; });
        private CompoundTag all = new CompoundTag();
        static Log get(ServerLevel level) { return level.getServer().overworld().getDataStorage().computeIfAbsent(FACTORY, "tpirateswg_smp_recados"); }
        @Override public CompoundTag save(CompoundTag tag, HolderLookup.Provider r) { return tag.merge(all); }
        CompoundTag of(UUID id) {
            String k = id.toString();
            if (!all.contains(k)) all.put(k, new CompoundTag());
            return all.getCompound(k);
        }
        ListTag active(UUID id) {
            var me = of(id);
            if (!me.contains("ativos")) me.put("ativos", new ListTag());
            return me.getList("ativos", 10);
        }
    }

    private record Here(NaturalChunkGenerator g, NaturalIslands.Island island, SmpAtlas.Definition def, String key) {}

    private static Here at(ServerLevel level, BlockPos p) {
        if (!(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator g)) return null;
        var chart = g.naturalBiomes().chart();
        if (chart == null || !chart.atlas.islets()) return null;
        if (chart.atlas.realm(p.getX()) == SmpAtlas.HELL) {
            var def = chart.hellRingDef(chart.regionAt(p.getX(), p.getZ()));
            var site = def == null ? null : chart.findSite(def.id());
            return site == null ? null : new Here(g, site.island(), def, def.id());
        }
        var island = g.naturalBiomes().layout().cellAt(p.getX(), p.getZ());
        var def = chart.definition(island);
        if (def == null || island.interior(p.getX(), p.getZ()) < -160) return null;
        return new Here(g, island, def, def.repeatable() ? island.cellX() + "," + island.cellZ() : def.id());
    }

    // ---------------------------------------------------------------- o que cada um tem para pedir

    record Offer(String id, Errand e) {}

    private static boolean known(CompoundTag me, String id, long day) {
        for (var a : me.getList("ativos", 10)) if (((CompoundTag) a).getString("id").equals(id)) return true;
        var done = me.getCompound("feitos");
        return done.contains(id) && (!id.startsWith("g/") || day - done.getLong(id) < 2);
    }

    /** O pedido de quem esta na frente, ou nulo. A mesma pessoa pede a mesma coisa o dia inteiro. */
    static Offer offer(ServerPlayer player, UUID who, String role, BlockPos pos) {
        var here = at(player.serverLevel(), pos);
        if (here == null || DATA == null) return null;
        long day = player.level().getDayTime() / 24000;
        var me = Log.get(player.serverLevel()).of(player.getUUID());
        for (var a : me.getList("ativos", 10)) if (((CompoundTag) a).hasUUID("de") && ((CompoundTag) a).getUUID("de").equals(who)) return null;
        var rng = new SplittableRandom(SmpClimate.mix(who.getMostSignificantBits() ^ who.getLeastSignificantBits() * 31 ^ day * 0x9E3779B97F4A7C15L));
        boolean paper = role.equals("bilhete");
        // Ilhas unicas: metade dos moradores conhece um caso proprio daqui.
        var own = here.def.repeatable() ? List.<Errand>of() : DATA.ilhas.getOrDefault(here.def.id(), List.of());
        if (!own.isEmpty() && rng.nextInt(100) < (paper ? 45 : 62)) {
            int first = rng.nextInt(own.size());
            for (int i = 0; i < own.size(); i++) {
                int n = (first + i) % own.size();
                String id = here.def.id() + "/" + n;
                if (!known(me, id, day) && fits(own.get(n), here)) return new Offer(id, own.get(n));
            }
        }
        if (!paper && rng.nextInt(100) >= 58) return null;
        var pool = new ArrayList<Integer>();
        for (int i = 0; i < DATA.gerais.size(); i++) {
            var e = DATA.gerais.get(i);
            if (e.q.equals(role)) { pool.add(i); pool.add(i); pool.add(i); } else if (e.q.equals("todos") && !paper) pool.add(i);
        }
        for (int k = 0; k < 6 && !pool.isEmpty(); k++) {
            int n = pool.get(rng.nextInt(pool.size()));
            String id = "g/" + n + "/" + here.key;
            if (!known(me, id, day) && fits(DATA.gerais.get(n), here)) return new Offer(id, DATA.gerais.get(n));
        }
        return null;
    }

    private static boolean fits(Errand e, Here here) { return !e.t.equals("P") || here.g.naturalBiomes().chart().atlas.realm(here.island.x()) == SmpAtlas.SURFACE; }

    private static EntityType<?> mob(ServerLevel level, List<String> names, int n) {
        var ok = new ArrayList<EntityType<?>>();
        for (var a : names) if (!a.equals("monstros")) BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(a)).ifPresent(ok::add);
        if (ok.isEmpty()) { ok.add(EntityType.ZOMBIE); ok.add(EntityType.SKELETON); ok.add(EntityType.SPIDER); }
        return ok.get(Math.floorMod(n, ok.size()));
    }

    private static boolean matches(CompoundTag a, LivingEntity mob) {
        String list = a.getString("alvo");
        if (list.contains("monstros") || list.isEmpty()) return mob instanceof Enemy;
        return List.of(list.split(",")).contains(BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).toString());
    }

    static MutableComponent goal(String t, String alvo, int n, String place) {
        String first = alvo.split(",")[0];
        var item = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(first.isEmpty() ? "air" : first)).filter(i -> i != net.minecraft.world.item.Items.AIR).orElse(null);
        return switch (t) {
            case "E" -> Component.literal("Traga " + n + "× ").append(item == null ? Component.literal("o combinado") : item.getDescription());
            case "M" -> Component.literal(alvo.contains("monstros") || alvo.isEmpty() ? "Vença " + n + " monstros nesta ilha" : "Vença " + n + " × ").append(alvo.contains("monstros") || alvo.isEmpty() ? Component.empty() : names(alvo));
            case "B" -> Component.literal("Acabe com o acampamento");
            case "A" -> Component.literal("Ache o que se perdeu: ").append(item == null ? Component.literal("um embrulho") : item.getDescription());
            case "R" -> Component.literal("Resgate a pessoa presa e traga de volta");
            case "V" -> Component.literal("Visite os " + n + " marcos da ilha");
            case "D" -> Component.literal("Defenda o lugar por " + n + " ondas");
            case "C" -> Component.literal("Leve a carta até " + place);
            case "P" -> Component.literal("Pesque " + n + " vezes na costa");
            case "N" -> Component.literal("Quebre " + n + " blocos de ").append(item == null ? Component.literal("pedra") : item.getDescription());
            default -> Component.literal(t);
        };
    }

    private static MutableComponent names(String alvo) {
        var out = Component.empty();
        int n = 0;
        for (var a : alvo.split(",")) {
            var type = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(a)).orElse(null);
            if (type != null) out.append(n++ == 0 ? "" : " ou ").append(type.getDescription());
        }
        return n == 0 ? Component.literal("monstros") : out;
    }

    /** Quanto vale: a distancia do centro manda, e o risco soma. */
    static int pay(ServerLevel level, BlockPos p, String t, int n) {
        double tier = SmpTough.tier(level, p.getX(), p.getZ());
        double k = switch (t) { case "B" -> 1.9; case "R" -> 2.1; case "D" -> 1.2 + .4 * n; case "C" -> 1.8; case "M" -> .8 + .05 * n; case "E" -> .9; default -> 1; };
        return (int) Math.round(k * (6 + 6.5 * tier)) * 100;
    }

    static MutableComponent goal(Offer o, String place) { return goal(o.e.t, String.join(",", o.e.a), o.e.n, place); }

    // ---------------------------------------------------------------- aceitar

    /** Aceita e devolve o que dizer quando nao da. Nulo = aceito. */
    static String accept(ServerPlayer player, Offer o, UUID who, String name, BlockPos from, boolean paper) {
        var level = player.serverLevel();
        var here = at(level, from);
        var log = Log.get(level);
        var active = log.active(player.getUUID());
        if (here == null || o == null) return "Agora não. Volte outra hora.";
        if (active.size() >= MAX) return "Você já carrega pedidos demais. Termine algum e volte.";
        var a = new CompoundTag();
        a.putString("id", o.id); a.putString("t", o.e.t); a.putString("alvo", String.join(",", o.e.a)); a.putInt("n", o.e.n); a.putString("ilha", here.key);
        a.putString("lugar", here.def.name()); a.putString("nome", name); a.putUUID("de", who); a.putLong("casa", from.asLong()); a.putBoolean("papel", paper);
        a.putInt("paga", pay(level, from, o.e.t, o.e.n));
        var rng = new SplittableRandom(SmpClimate.mix(level.getGameTime() ^ player.getUUID().getLeastSignificantBits()));
        switch (o.e.t) {
            case "A", "B", "R" -> {
                var spot = spot(level, here, from, rng, o.e.t.equals("A") ? 34 : 52, 150);
                if (spot == null) return "Pensando bem, o caminho está fechado agora. Tente mais tarde.";
                a.putLong("alvo_pos", spot.asLong());
            }
            case "V" -> {
                var list = new ListTag();
                for (int i = 0; i < o.e.n; i++) {
                    BlockPos spot = null;
                    for (int k = 0; k < 6 && spot == null; k++) {
                        var s = spot(level, here, from, rng, 30, 150);
                        if (s == null) continue;
                        boolean far = true;
                        for (var q : list) far &= BlockPos.of(((CompoundTag) q).getLong("p")).distSqr(s) > 34 * 34;
                        if (far || k == 5) spot = s;
                    }
                    if (spot == null) break;
                    var one = new CompoundTag();
                    one.putLong("p", spot.asLong());
                    list.add(one);
                }
                if (list.isEmpty()) return "Os caminhos estão fechados hoje. Tente mais tarde.";
                a.put("marcos", list);
                a.putInt("n", list.size());
            }
            case "C" -> {
                var chart = here.g.naturalBiomes().chart();
                var near = chart.sites().filter(s -> !s.definition().repeatable() && !s.definition().id().equals(here.def.id()) && chart.atlas.realm(s.island().x()) == chart.atlas.realm(from.getX()) && populated(s.definition().id()))
                        .sorted(java.util.Comparator.comparingDouble(s -> Math.hypot(s.island().x() - from.getX(), s.island().z() - from.getZ()))).limit(4).toList();
                if (near.isEmpty()) return "Não há barco para lá esta semana.";
                var s = near.get(rng.nextInt(near.size()));
                a.putString("para", s.definition().id());
                a.putString("para_nome", s.definition().name());
                a.putLong("alvo_pos", new BlockPos(s.island().x(), 64, s.island().z()).asLong());
                a.putInt("paga", a.getInt("paga") + (int) (Math.hypot(s.island().x() - from.getX(), s.island().z() - from.getZ()) / 400) * 100);
            }
            case "D" -> a.putInt("espera", 100);
            default -> { }
        }
        active.add(a);
        log.setDirty();
        announce(player, a, SmpQuests.Phase.INICIO, o.e.x);
        sync(player);
        return null;
    }

    /** Ilhas com gente fixa: servem de destino para cartas. */
    private static boolean populated(String id) { return SmpLife.populated(id); }

    private static void announce(ServerPlayer player, CompoundTag a, SmpQuests.Phase phase, String intro) {
        SmpQuests.errand(player, phase, a.getString("t"), a.getString("papel").isEmpty() && a.getBoolean("papel") ? "Um bilhete" : a.getString("nome"), goal(a), intro.length() > 74 ? "" : intro, a.getInt("v"), a.getInt("n"),
                List.of(FbMoney.of(Math.min(FbMoney.WAD, a.getInt("paga")))));
    }

    static MutableComponent goal(CompoundTag a) { return goal(a.getString("t"), a.getString("alvo"), a.getInt("n"), a.getString("para_nome")); }

    /** Um chao firme e a ceu aberto (ou sob o teto do Inferno) entre as distancias dadas. */
    static BlockPos spot(ServerLevel level, Here here, BlockPos from, SplittableRandom rng, int near, int far) {
        for (int n = 0; n < 90; n++) {
            double ang = rng.nextDouble(Math.TAU), d = near + (far - near) * rng.nextDouble() * (n < 60 ? 1 : .6);
            int x = from.getX() + (int) (d * Math.cos(ang)), z = from.getZ() + (int) (d * Math.sin(ang));
            var p = floor(level, x, z, from.getY(), 40);
            if (p != null && (here == null || here.def.id().startsWith("anel_") || here.island.interior(x, z) > 6)) return p;
        }
        return null;
    }

    static BlockPos floor(ServerLevel level, int x, int z, int y, int reach) {
        var chunk = level.getChunkSource().getChunkNow(x >> 4, z >> 4);
        if (chunk == null) return null;
        var p = new BlockPos.MutableBlockPos();
        for (int k = 0; k <= reach * 2; k++) {
            int v = y + (k % 2 == 0 ? k / 2 : -k / 2 - 1);
            var under = chunk.getBlockState(p.set(x, v - 1, z));
            if (!under.isFaceSturdy(level, p, Direction.UP) || under.is(net.minecraft.tags.BlockTags.LEAVES) || under.is(net.minecraft.tags.BlockTags.LOGS)) continue;
            boolean free = true;
            for (int h = 0; h < 3 && free; h++) { var s = chunk.getBlockState(p.set(x, v + h, z)); free = s.getFluidState().isEmpty() && s.getCollisionShape(level, p).isEmpty(); }
            if (free) return new BlockPos(x, v, z);
        }
        return null;
    }

    // ---------------------------------------------------------------- entregar

    /** O que da para resolver com esta pessoa agora. */
    static CompoundTag ready(ServerPlayer player, UUID who, BlockPos pos) {
        var here = at(player.serverLevel(), pos);
        for (var t : Log.get(player.serverLevel()).active(player.getUUID())) {
            var a = (CompoundTag) t;
            if (a.getString("t").equals("C")) { if (here != null && here.def.id().equals(a.getString("para"))) return a; continue; }
            if (!a.getUUID("de").equals(who)) continue;
            if (a.getBoolean("pronto") || a.getString("t").equals("E") && count(player, a) >= a.getInt("n")) return a;
        }
        return null;
    }

    static CompoundTag open(ServerPlayer player, UUID who) {
        for (var t : Log.get(player.serverLevel()).active(player.getUUID())) if (((CompoundTag) t).getUUID("de").equals(who) && !((CompoundTag) t).getString("t").equals("C")) return (CompoundTag) t;
        return null;
    }

    private static int count(ServerPlayer p, CompoundTag a) {
        var item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(a.getString("alvo").split(",")[0]));
        return p.getInventory().countItem(item);
    }

    static void drop(ServerPlayer player, CompoundTag a) {
        var log = Log.get(player.serverLevel());
        log.active(player.getUUID()).remove(a);
        log.setDirty();
        clean(player, a);
        sync(player);
    }

    static String finish(ServerPlayer player, CompoundTag a) {
        var level = player.serverLevel();
        if (a.getString("t").equals("E")) {
            var item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(a.getString("alvo").split(",")[0]));
            int left = a.getInt("n");
            if (count(player, a) < left) return "Ainda falta um pouco.";
            for (int i = 0; i < player.getInventory().getContainerSize() && left > 0; i++) {
                var s = player.getInventory().getItem(i);
                if (!s.is(item)) continue;
                int k = Math.min(left, s.getCount());
                // Balde e frasco voltam vazios para quem trouxe.
                var rest = s.getCraftingRemainingItem();
                s.shrink(k);
                left -= k;
                if (!rest.isEmpty()) player.getInventory().placeItemBackInInventory(rest.copyWithCount(k));
            }
        }
        var log = Log.get(level);
        log.active(player.getUUID()).remove(a);
        var me = log.of(player.getUUID());
        var done = me.getCompound("feitos");
        done.putLong(a.getString("id"), level.getDayTime() / 24000);
        me.put("feitos", done);
        me.putInt("total", me.getInt("total") + 1);
        log.setDirty();
        int pay = a.getInt("paga");
        announce(player, a, SmpQuests.Phase.FIM, "");
        level.getServer().tell(new net.minecraft.server.TickTask(level.getServer().getTickCount() + 34, () -> {
            FbMoney.pay(player, pay, "Pedido cumprido");
            var gift = gift(level, player.blockPosition(), a.getString("id"));
            if (!gift.isEmpty()) player.getInventory().placeItemBackInInventory(gift);
            player.giveExperiencePoints(12 + pay / 90);
        }));
        boolean own = !a.getString("id").startsWith("g/");
        FbHorizon.deed(player, a.getString("t").equals("C") ? FbPerson.Path.NAVEGADOR : a.getString("t").equals("E") ? FbPerson.Path.COMERCIANTE : FbPerson.Path.EXPLORADOR, "recado/" + a.getString("id"), (own ? 9 : 5) + pay / 900., own ? "Ajudei " + a.getString("nome") + " em " + a.getString("lugar") + "." : null);
        sync(player);
        return null;
    }

    /** As vezes vem uma lembranca do proprio mar junto. */
    private static ItemStack gift(ServerLevel level, BlockPos p, String id) {
        var rng = new SplittableRandom(SmpClimate.mix(id.hashCode() ^ level.getGameTime()));
        if (rng.nextInt(100) >= 45 || !(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator g)) return ItemStack.EMPTY;
        var list = new ArrayList<ItemStack>();
        var pool = SmpLoot.items(SmpAtlas.SEAS.get(g.naturalBiomes().chart().regionAt(p.getX(), p.getZ())));
        if (pool.isEmpty()) return ItemStack.EMPTY;
        list.add(new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(pool.get(rng.nextInt(pool.size()))))));
        SmpLoot.adapt(list, g.naturalBiomes(), p.getX(), p.getZ(), level.random);
        return list.isEmpty() ? ItemStack.EMPTY : list.getFirst();
    }

    // ---------------------------------------------------------------- andamento

    static void sync(ServerPlayer player) {
        var list = new ListTag();
        for (var t : Log.get(player.serverLevel()).active(player.getUUID())) {
            var a = (CompoundTag) t;
            var one = new CompoundTag();
            var p = pointer(player, a);
            boolean back = a.getBoolean("pronto") || a.getString("t").equals("E") && count(player, a) >= a.getInt("n");
            one.putString("t", a.getString("t"));
            one.putString("g", Component.Serializer.toJson(back ? Component.literal(a.getBoolean("papel") ? "Volte ao bilhete" : "Volte e fale com " + a.getString("nome")) : goal(a), player.registryAccess()));
            one.putInt("v", a.getString("t").equals("E") ? Math.min(a.getInt("n"), count(player, a)) : a.getInt("v")); one.putInt("n", a.getInt("n"));
            one.putBoolean("b", back);
            if (p != null) { one.putInt("x", p.getX()); one.putInt("y", p.getY()); one.putInt("z", p.getZ()); one.putBoolean("p", true); }
            list.add(one);
        }
        FbNet.send(player, "recados", FbNet.tag("l", list));
    }

    private static BlockPos pointer(ServerPlayer player, CompoundTag a) {
        String t = a.getString("t");
        if (a.getBoolean("pronto") || t.equals("R") && a.getBoolean("solto") || t.equals("D")) return BlockPos.of(a.getLong("casa"));
        if (t.equals("E")) return count(player, a) >= a.getInt("n") ? BlockPos.of(a.getLong("casa")) : null;
        if (t.equals("V")) {
            BlockPos best = null;
            for (var q : a.getList("marcos", 10)) {
                var one = (CompoundTag) q;
                var p = BlockPos.of(one.getLong("p"));
                if (!one.getBoolean("ok") && (best == null || p.distSqr(player.blockPosition()) < best.distSqr(player.blockPosition()))) best = p;
            }
            return best;
        }
        return a.contains("alvo_pos") ? BlockPos.of(a.getLong("alvo_pos")) : null;
    }

    private static void step(ServerPlayer player, CompoundTag a, int more) {
        if (a.getBoolean("pronto")) return;
        int v = Math.min(a.getInt("n"), a.getInt("v") + more);
        a.putInt("v", v);
        if (v >= a.getInt("n")) done(player, a);
        else { Log.get(player.serverLevel()).setDirty(); player.playNotifySound(SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.PLAYERS, .4f, .8f + .7f * v / a.getInt("n")); sync(player); }
    }

    private static void done(ServerPlayer player, CompoundTag a) {
        a.putBoolean("pronto", true);
        Log.get(player.serverLevel()).setDirty();
        player.playNotifySound(SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, .8f, 1.2f);
        // Bilhete paga na hora: o dinheiro ja estava escondido no lugar.
        if (a.getBoolean("papel")) finish(player, a); else sync(player);
    }

    @SubscribeEvent static void login(PlayerEvent.PlayerLoggedInEvent e) { if (e.getEntity() instanceof ServerPlayer p) sync(p); }
    @SubscribeEvent static void respawn(PlayerEvent.PlayerRespawnEvent e) { if (e.getEntity() instanceof ServerPlayer p) sync(p); }

    @SubscribeEvent(priority = EventPriority.LOWEST) static void killed(LivingDeathEvent event) {
        var mob = event.getEntity();
        if (!(mob.level() instanceof ServerLevel level) || mob instanceof ServerPlayer) return;
        var data = mob.getPersistentData();
        if (data.contains(TAG)) {
            var p = data.hasUUID(TAG + "_de") ? level.getServer().getPlayerList().getPlayer(data.getUUID(TAG + "_de")) : null;
            if (p != null) for (var t : List.copyOf(Log.get(level).active(p.getUUID()))) {
                var a = (CompoundTag) t;
                if (!a.getString("id").equals(data.getString(TAG))) continue;
                a.putInt("vivos", Math.max(0, a.getInt("vivos") - 1));
                Log.get(level).setDirty();
            }
            return;
        }
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;
        for (var t : List.copyOf(Log.get(level).active(player.getUUID()))) {
            var a = (CompoundTag) t;
            if (!a.getString("t").equals("M") || a.getBoolean("pronto") || !matches(a, mob)) continue;
            var here = at(level, mob.blockPosition());
            if (here != null && here.key.equals(a.getString("ilha"))) step(player, a, 1);
        }
    }

    @SubscribeEvent static void fished(ItemFishedEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        var here = at(player.serverLevel(), player.blockPosition());
        for (var t : List.copyOf(Log.get(player.serverLevel()).active(player.getUUID()))) {
            var a = (CompoundTag) t;
            if (a.getString("t").equals("P") && here != null && here.key.equals(a.getString("ilha"))) step(player, a, 1);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST) static void mined(BlockEvent.BreakEvent event) {
        if (event.isCanceled() || !(event.getPlayer() instanceof ServerPlayer player) || player.isCreative()) return;
        var log = Log.get(player.serverLevel()).active(player.getUUID());
        if (log.isEmpty()) return;
        String id = BuiltInRegistries.BLOCK.getKey(event.getState().getBlock()).toString();
        for (var t : List.copyOf(log)) {
            var a = (CompoundTag) t;
            if (a.getString("t").equals("N") && List.of(a.getString("alvo").split(",")).contains(id)) step(player, a, 1);
        }
    }

    @SubscribeEvent static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 10 != 3 || !player.isAlive() || player.isSpectator()) return;
        var log = Log.get(player.serverLevel());
        var list = log.active(player.getUUID());
        if (list.isEmpty()) return;
        for (var t : List.copyOf(list)) {
            var a = (CompoundTag) t;
            if (a.getBoolean("pronto")) continue;
            switch (a.getString("t")) {
                case "A" -> lost(player, a);
                case "B" -> camp(player, a);
                case "R" -> rescue(player, a);
                case "V" -> visit(player, a);
                case "D" -> defend(player, a);
                default -> { }
            }
        }
        if (player.tickCount % 40 == 3) sync(player);
    }

    private static boolean loaded(ServerPlayer p, BlockPos at, int reach) {
        return p.blockPosition().distSqr(at) < (double) reach * reach && p.serverLevel().getChunkSource().getChunkNow(at.getX() >> 4, at.getZ() >> 4) != null;
    }

    private static void beam(ServerPlayer p, BlockPos at, net.minecraft.core.particles.ParticleOptions kind) {
        if (p.tickCount % 20 == 3) for (int i = 0; i < 6; i++) p.serverLevel().sendParticles(p, kind, true, at.getX() + .5, at.getY() + .4 + i * .9, at.getZ() + .5, 2, .12, .3, .12, 0);
    }

    private static void lost(ServerPlayer player, CompoundTag a) {
        var level = player.serverLevel();
        var at = BlockPos.of(a.getLong("alvo_pos"));
        if (!loaded(player, at, 44)) return;
        String mark = TAG + player.getUUID() + a.getString("id");
        ItemEntity drop = null;
        for (var e : level.getEntitiesOfClass(ItemEntity.class, new AABB(at).inflate(8), e -> e.getTags().contains(mark))) drop = e;
        if (drop == null) {
            var item = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(a.getString("alvo").split(",")[0])).orElse(net.minecraft.world.item.Items.BUNDLE);
            drop = new ItemEntity(level, at.getX() + .5, at.getY() + .3, at.getZ() + .5, new ItemStack(item), 0, 0, 0);
            drop.setNeverPickUp();
            drop.setUnlimitedLifetime();
            drop.setInvulnerable(true);
            drop.setGlowingTag(true);
            drop.addTag(mark);
            level.addFreshEntity(drop);
        }
        beam(player, drop.blockPosition(), ParticleTypes.WAX_ON);
        if (drop.distanceToSqr(player) > 5) return;
        drop.discard();
        level.playSound(null, player.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 1, .8f);
        a.putInt("v", a.getInt("n"));
        done(player, a);
    }

    private static Mob raider(ServerPlayer player, CompoundTag a, BlockPos at, int n, boolean hunt) {
        var level = player.serverLevel();
        var type = mob(level, List.of(a.getString("alvo").split(",")), n);
        if (!(type.create(level) instanceof Mob m)) return null;
        m.moveTo(at.getX() + .5, at.getY(), at.getZ() + .5, level.random.nextFloat() * 360, 0);
        m.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.EVENT, null);
        m.setPersistenceRequired();
        m.getPersistentData().putString(TAG, a.getString("id"));
        m.getPersistentData().putUUID(TAG + "_de", player.getUUID());
        if (m instanceof net.minecraft.world.entity.raid.Raider r) r.setCanJoinRaid(false);
        // De dia o sol nao pode vencer a luta no lugar da pessoa.
        if (m.getType().is(net.minecraft.tags.EntityTypeTags.UNDEAD) && m.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).isEmpty()) {
            m.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(net.minecraft.world.item.Items.LEATHER_HELMET));
            m.setDropChance(net.minecraft.world.entity.EquipmentSlot.HEAD, 0);
        }
        if (hunt) { m.setTarget(player); var f = m.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE); if (f != null) f.setBaseValue(Math.max(48, f.getBaseValue())); }
        level.addFreshEntityWithPassengers(m);
        return m;
    }

    private static int alive(ServerLevel level, BlockPos at, ServerPlayer player, CompoundTag a) {
        return level.getEntitiesOfClass(Mob.class, new AABB(at).inflate(72, 40, 72), m -> m.isAlive() && a.getString("id").equals(m.getPersistentData().getString(TAG)) && m.getPersistentData().hasUUID(TAG + "_de") && m.getPersistentData().getUUID(TAG + "_de").equals(player.getUUID())).size();
    }

    /** Fogueira, duas barracas e um barril. So ocupa espaco livre. */
    private static void tents(ServerLevel level, BlockPos at, SplittableRandom rng) {
        put(level, at, Blocks.CAMPFIRE.defaultBlockState());
        net.minecraft.world.level.block.Block[] cloth = {Blocks.BROWN_WOOL, Blocks.GRAY_WOOL, Blocks.RED_WOOL, Blocks.GREEN_WOOL};
        int first = rng.nextInt(4);
        for (int k = 0; k < 2; k++) {
            var dir = Direction.from2DDataValue(first + k * (1 + rng.nextInt(2)));
            var side = dir.getClockWise();
            var c = cloth[rng.nextInt(cloth.length)].defaultBlockState();
            var o = at.relative(dir, 4);
            var ground = floor(level, o.getX(), o.getZ(), at.getY(), 3);
            if (ground == null) continue;
            for (int l = 0; l < 3; l++) {
                var row = ground.relative(dir, l);
                put(level, row.relative(side, 2), c); put(level, row.relative(side, -2), c);
                put(level, row.relative(side, 1).above(), c); put(level, row.relative(side, -1).above(), c);
                put(level, row.above(2), c);
            }
            put(level, ground.relative(dir, 2), Blocks.BARREL.defaultBlockState());
        }
    }

    private static void put(ServerLevel level, BlockPos p, net.minecraft.world.level.block.state.BlockState s) {
        if (level.isEmptyBlock(p) || level.getBlockState(p).canBeReplaced() && level.getFluidState(p).isEmpty()) level.setBlockAndUpdate(p, s);
    }

    private static void camp(ServerPlayer player, CompoundTag a) {
        var level = player.serverLevel();
        var at = BlockPos.of(a.getLong("alvo_pos"));
        if (!loaded(player, at, 56)) return;
        if (!a.getBoolean("montado")) {
            var rng = new SplittableRandom(at.asLong());
            tents(level, at, rng);
            int born = 0;
            for (int n = 0; n < a.getInt("n"); n++) {
                var p = spot(level, null, at, rng, 3, 9);
                if (p != null && raider(player, a, p, n, false) != null) born++;
            }
            if (born == 0) return;
            a.putBoolean("montado", true);
            a.putInt("n", born);
            a.putInt("vivos", born);
            Log.get(level).setDirty();
            return;
        }
        int left = alive(level, at, player, a);
        int v = a.getInt("n") - left;
        if (v != a.getInt("v")) { a.putInt("v", v); if (left == 0) done(player, a); else sync(player); }
    }

    private static void rescue(ServerPlayer player, CompoundTag a) {
        var level = player.serverLevel();
        var at = BlockPos.of(a.getLong("alvo_pos"));
        if (!a.getBoolean("montado")) {
            if (!loaded(player, at, 56)) return;
            var rng = new SplittableRandom(at.asLong());
            tents(level, at.offset(3, 0, 0), rng);
            var v = EntityType.VILLAGER.create(level);
            if (v == null) return;
            v.moveTo(at.getX() + .5, at.getY(), at.getZ() + .5, 0, 0);
            v.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.EVENT, null);
            v.setInvulnerable(true);
            v.setNoAi(true);
            v.setPersistenceRequired();
            v.setGlowingTag(true);
            v.setCustomName(Component.literal("Pessoa presa").withStyle(ChatFormatting.GOLD));
            v.getPersistentData().putUUID(HELD, player.getUUID());
            a.putUUID("preso", v.getUUID());
            level.addFreshEntity(v);
            int born = 0;
            for (int n = 0; n < a.getInt("n"); n++) { var p = spot(level, null, at, rng, 3, 8); if (p != null && raider(player, a, p, n, false) != null) born++; }
            a.putInt("n", Math.max(1, born));
            a.putBoolean("montado", true);
            Log.get(level).setDirty();
            return;
        }
        if (!a.getBoolean("solto")) {
            if (!loaded(player, at, 56)) return;
            int left = alive(level, at, player, a), v = Math.max(0, a.getInt("n") - left);
            if (v != a.getInt("v")) { a.putInt("v", v); sync(player); }
            if (left > 0 || player.blockPosition().distSqr(at) > 30) return;
            a.putBoolean("solto", true);
            a.putLong("visto", level.getGameTime());
            Log.get(level).setDirty();
            player.displayClientMessage(Component.literal("Obrigado! Vou atrás de você."), true);
            level.playSound(null, at, SoundEvents.VILLAGER_YES, SoundSource.NEUTRAL, 1, 1);
            sync(player);
        }
        if (!(level.getEntity(a.getUUID("preso")) instanceof Villager v)) {
            // Ficou para tras, longe demais: alcanca quem a salvou. A antiga some quando o trecho dela carregar.
            if (level.getGameTime() - a.getLong("visto") < 160 || player.getVehicle() != null || FbFall.down(player)) return;
            var p = SmpNpcs.free(level, player.blockPosition(), EntityType.VILLAGER, new SplittableRandom(level.getGameTime()), 10);
            var again = p == null ? null : EntityType.VILLAGER.create(level);
            if (again == null) return;
            again.moveTo(p.getX() + .5, p.getY(), p.getZ() + .5, 0, 0);
            again.finalizeSpawn(level, level.getCurrentDifficultyAt(p), MobSpawnType.EVENT, null);
            again.setInvulnerable(true);
            again.setPersistenceRequired();
            again.setGlowingTag(true);
            again.setCustomName(Component.literal("Pessoa presa").withStyle(ChatFormatting.GOLD));
            again.getPersistentData().putUUID(HELD, player.getUUID());
            a.putUUID("preso", again.getUUID());
            a.putLong("visto", level.getGameTime());
            Log.get(level).setDirty();
            level.addFreshEntity(again);
            return;
        }
        a.putLong("visto", level.getGameTime());
        if (v.isNoAi()) v.setNoAi(false);
        double d = v.distanceToSqr(player);
        if (d > 9 && !player.isPassenger()) {
            v.getBrain().setMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.WALK_TARGET, new net.minecraft.world.entity.ai.memory.WalkTarget(player, .85f, 2));
            if (d > 18 * 18) { var p = SmpNpcs.free(level, player.blockPosition(), v.getType(), new SplittableRandom(level.getGameTime()), 12); if (p != null) v.moveTo(p.getX() + .5, p.getY(), p.getZ() + .5, v.getYRot(), 0); }
        }
        if (v.blockPosition().distSqr(BlockPos.of(a.getLong("casa"))) < 11 * 11) {
            v.setInvulnerable(false);
            v.setGlowingTag(false);
            v.setCustomName(null);
            v.getPersistentData().remove(HELD);
            FbShow.at(level, ParticleTypes.HEART, v.getX(), v.getY() + 2, v.getZ(), 6, .4, .3, .4, 0);
            done(player, a);
        }
    }

    private static final String HELD = "fb_preso";

    @net.neoforged.bus.api.SubscribeEvent static void stale(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e) {
        if (!(e.getEntity() instanceof Villager v) || !(e.getLevel() instanceof ServerLevel level) || !v.getPersistentData().hasUUID(HELD)) return;
        for (var t : Log.get(level).active(v.getPersistentData().getUUID(HELD))) if (((CompoundTag) t).hasUUID("preso") && ((CompoundTag) t).getUUID("preso").equals(v.getUUID())) return;
        e.setCanceled(true);
    }

    private static void visit(ServerPlayer player, CompoundTag a) {
        var level = player.serverLevel();
        for (var q : a.getList("marcos", 10)) {
            var one = (CompoundTag) q;
            if (one.getBoolean("ok")) continue;
            var at = BlockPos.of(one.getLong("p"));
            if (!loaded(player, at, 60)) continue;
            if (!one.getBoolean("feito")) {
                one.putBoolean("feito", true);
                if (level.isEmptyBlock(at) || level.getBlockState(at).canBeReplaced()) {
                    level.setBlockAndUpdate(at, Blocks.MOSSY_STONE_BRICK_WALL.defaultBlockState());
                    if (level.isEmptyBlock(at.above())) level.setBlockAndUpdate(at.above(), Blocks.SOUL_LANTERN.defaultBlockState());
                }
            }
            beam(player, at.above(2), ParticleTypes.END_ROD);
            if (player.blockPosition().distSqr(at) > 14) continue;
            one.putBoolean("ok", true);
            FbShow.at(level, ParticleTypes.TOTEM_OF_UNDYING, at.getX() + .5, at.getY() + 1.5, at.getZ() + .5, 26, .3, .5, .3, .2);
            level.playSound(null, at, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1.4f, .7f + .15f * a.getInt("v"));
            step(player, a, 1);
        }
    }

    private static void defend(ServerPlayer player, CompoundTag a) {
        var level = player.serverLevel();
        var home = BlockPos.of(a.getLong("casa"));
        double d = Math.sqrt(player.blockPosition().distSqr(home));
        if (d > 90 || FbFall.down(player)) {
            if (!a.getBoolean("longe")) { a.putBoolean("longe", true); player.displayClientMessage(Component.literal("Você deixou o lugar. As ondas recomeçam quando voltar.").withStyle(ChatFormatting.RED), true); clean(player, a); a.putInt("v", 0); a.putInt("espera", 100); a.putInt("onda", 0); }
            return;
        }
        a.putBoolean("longe", false);
        if (level.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) { player.displayClientMessage(Component.literal("No pacífico ninguém ataca."), true); return; }
        if (a.getInt("espera") > 0) {
            int left = a.getInt("espera") - 10;
            a.putInt("espera", left);
            if (left == 60) level.playSound(null, home, SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 3, .9f);
            if (left > 0) return;
            int wave = a.getInt("v") + 1, count = 2 + wave + (int) (SmpTough.tier(level, home.getX(), home.getZ()) / 3), born = 0;
            var rng = new SplittableRandom(level.getGameTime());
            for (int n = 0; n < count; n++) { var p = spot(level, null, home, rng, 16, 28); if (p != null && raider(player, a, p, n, true) != null) born++; }
            if (born == 0) { a.putInt("espera", 60); return; }
            player.displayClientMessage(Component.literal("Onda " + wave + " de " + a.getInt("n")).withStyle(ChatFormatting.GOLD), true);
            return;
        }
        var foes = level.getEntitiesOfClass(Mob.class, new AABB(home).inflate(72, 40, 72), m -> m.isAlive() && a.getString("id").equals(m.getPersistentData().getString(TAG)));
        if (foes.isEmpty()) { a.putInt("espera", 90); step(player, a, 1); return; }
        for (var m : foes) if (m.getTarget() == null) m.setTarget(player);
    }

    /** Desiste ou refaz: o que nasceu para o pedido vai embora. */
    private static void clean(ServerPlayer player, CompoundTag a) {
        for (var m : player.serverLevel().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(128), m -> a.getString("id").equals(m.getPersistentData().getString(TAG)))) m.discard();
    }

    // ---------------------------------------------------------------- bilhetes

    static UUID paperId(BlockPos p) { return new UUID(0x62696C68657465L, p.asLong()); }

    static void paper(ServerPlayer player, BlockPos p) {
        var id = paperId(p);
        var have = ready(player, id, p);
        if (have != null) { finish(player, have); return; }
        var on = open(player, id);
        var quest = SmpPurpose.quest(player);
        long day = player.level().getDayTime() / 24000;
        boolean trial = on == null && quest != null && quest.state() == SmpPurpose.State.ESCONDIDA && Math.floorMod(SmpClimate.mix(p.asLong()), 3) != 0;
        var o = on == null && !trial ? offer(player, id, "bilhete", p) : null;
        var data = FbNet.tag("p", p.asLong(), "x", on != null ? "Seu nome já está escrito embaixo deste pedido." : trial ? quest.trial().motivo() : o != null ? o.e.x : BLANK[(int) Math.floorMod(SmpClimate.mix(p.asLong() ^ day), BLANK.length)],
                "s", Math.floorMod((int) SmpClimate.mix(p.asLong()), 997));
        if (on != null || o != null || trial) {
            var goal = on != null ? goal(on) : trial ? SmpPurpose.goal(quest.trial()) : goal(o, "outra ilha");
            data.putString("g", Component.Serializer.toJson(goal, player.registryAccess()));
        }
        if (o != null) data.putString("v", FbMoney.text(pay(player.serverLevel(), p, o.e.t, o.e.n)));
        data.putBoolean("ok", o != null || trial);
        player.serverLevel().playSound(null, p, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 1, .8f);
        FbNet.send(player, "bilhete", data);
    }

    private static final String[] BLANK = {"A chuva levou a tinta. Só sobrou: \"...e nunca olhe para trás\".", "Alguém desenhou esta ilha vista do mar. Está melhor que no mapa.", "\"Fui comprar pão. Volto na primavera.\"",
            "Uma lista de nomes, todos riscados, menos o último.", "\"Se achar meu papagaio, não acredite no que ele disser de mim.\"", "Um coração, duas iniciais e uma mancha de vinho.", "\"Não havia tesouro. Havia amigos. Preferia o tesouro.\"",
            "Uma receita de peixe com três ingredientes e nenhum peixe."};

    static void serverSide() {
        FbNet.onServer("bilhete", (player, t) -> {
            var p = BlockPos.of(t.getLong("p"));
            if (player.blockPosition().distSqr(p) > 64 || !player.serverLevel().getBlockState(p).is(FbBlocks.BILHETE.get())) return;
            var quest = SmpPurpose.quest(player);
            boolean trial = quest != null && quest.state() == SmpPurpose.State.ESCONDIDA && Math.floorMod(SmpClimate.mix(p.asLong()), 3) != 0;
            if (trial) { SmpPurpose.tell(player); return; }
            String no = accept(player, offer(player, paperId(p), "bilhete", p), paperId(p), "o autor do bilhete", p, true);
            if (no != null) player.displayClientMessage(Component.literal(no), true);
        });
    }

    /** So para o QA: aceita um pedido do tipo dado sem procurar quem peca. */
    static boolean qa(ServerPlayer player, String t) {
        var here = at(player.serverLevel(), player.blockPosition());
        if (here == null) return false;
        var pool = new ArrayList<Offer>();
        var own = DATA.ilhas.getOrDefault(here.def.id(), List.of());
        for (int i = 0; i < own.size(); i++) if (own.get(i).t.equals(t)) pool.add(new Offer(here.def.id() + "/" + i, own.get(i)));
        for (int i = 0; i < DATA.gerais.size(); i++) if (DATA.gerais.get(i).t.equals(t)) pool.add(new Offer("g/" + i + "/" + here.key, DATA.gerais.get(i)));
        return !pool.isEmpty() && accept(player, pool.getFirst(), UUID.randomUUID(), "Teste", player.blockPosition(), false) == null;
    }

    static int total(ServerPlayer p) { return Log.get(p.serverLevel()).of(p.getUUID()).getInt("total"); }
}
