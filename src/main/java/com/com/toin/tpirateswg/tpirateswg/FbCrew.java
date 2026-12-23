package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** O bando principal, de todos, conta a historia ate a batalha final. Os bandos proprios definem quem e aliado de quem. */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class FbCrew {
    static final class Data extends SavedData {
        private static final Factory<Data> FACTORY = new Factory<>(Data::new, (t, r) -> { var s = new Data(); s.d.merge(t); return s; });
        /** bandos: id -> {nome, cor, lema, capitao, membros, contrato}; historia: {cap, f0.., feito}. */
        final CompoundTag d = new CompoundTag();
        static Data get(MinecraftServer s) { return s.overworld().getDataStorage().computeIfAbsent(FACTORY, "tpirateswg_bandos"); }
        @Override public CompoundTag save(CompoundTag t, HolderLookup.Provider r) { return t.merge(d); }
        CompoundTag crews() { if (!d.contains("bandos")) d.put("bandos", new CompoundTag()); return d.getCompound("bandos"); }
        CompoundTag story() { if (!d.contains("historia")) d.put("historia", new CompoundTag()); return d.getCompound("historia"); }
    }

    record Front(String tipo, List<String> alvos, int n, String mar, String ilha, String texto) {}
    record Chapter(String id, String nome, String historia, List<Front> frentes, long premio) {}
    static final List<Chapter> STORY = load();

    private static final java.util.Map<UUID, String> INVITES = new java.util.HashMap<>();

    private FbCrew() {}

    static void init() { FbNet.onServer("bando", FbCrew::act); FbNet.onServer("livro", (p, t) -> FbBook.send(p)); }

    private static List<Chapter> load() {
        var out = new ArrayList<Chapter>();
        for (var e : SmpGrades.read("bando_missoes").getAsJsonArray("capitulos")) {
            JsonObject c = e.getAsJsonObject();
            var fronts = new ArrayList<Front>();
            for (var f : c.getAsJsonArray("frentes")) {
                var o = f.getAsJsonObject();
                var alvos = new ArrayList<String>();
                if (o.has("alvos")) o.getAsJsonArray("alvos").forEach(a -> alvos.add(a.getAsString()));
                if (o.has("item")) alvos.add(o.get("item").getAsString());
                fronts.add(new Front(o.get("tipo").getAsString(), List.copyOf(alvos), o.get("n").getAsInt(), o.has("mar") ? o.get("mar").getAsString() : "", o.has("ilha") ? o.get("ilha").getAsString() : "", o.get("texto").getAsString()));
            }
            out.add(new Chapter(c.get("id").getAsString(), c.get("nome").getAsString(), c.get("historia").getAsString(), List.copyOf(fronts), c.get("premio").getAsLong()));
        }
        return List.copyOf(out);
    }

    // ---- Quem e de quem ------------------------------------------------------------------

    static String crew(Player p) { return FbPerson.of(p).d.getString("bando"); }

    /** Sem bando proprio, todos seguem o principal. Com bando, aliado e quem usa a mesma bandeira. */
    static boolean allies(ServerPlayer a, ServerPlayer b) { return a == b || crew(a).equals(crew(b)); }

    static List<ServerPlayer> near(ServerPlayer p, double r) {
        var out = new ArrayList<ServerPlayer>();
        for (var q : p.serverLevel().players()) if (!q.isSpectator() && q.distanceToSqr(p) <= r * r && allies(p, q)) out.add(q);
        return out;
    }

    @SubscribeEvent(priority = EventPriority.HIGH) static void friendly(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer hurt)) return;
        var by = event.getSource().getEntity();
        if (by instanceof OwnableEntity pet && pet.getOwner() instanceof ServerPlayer o) by = o;
        if (by instanceof ServerPlayer p && p != hurt && SmpNpcs.smp(p.level()) && allies(p, hurt)) event.setCanceled(true);
    }

    // ---- Bando proprio -------------------------------------------------------------------------

    private static void act(ServerPlayer p, CompoundTag t) {
        var data = Data.get(p.server);
        var me = FbPerson.of(p);
        String mine = me.d.getString("bando");
        var crew = data.crews().getCompound(mine);
        boolean boss = !mine.isEmpty() && crew.hasUUID("capitao") && crew.getUUID("capitao").equals(p.getUUID());
        switch (t.getString("a")) {
            case "criar" -> {
                String name = t.getString("n").strip().replaceAll("[^\\p{L}\\p{N} '-]", "");
                if (!mine.isEmpty() || name.length() < 3 || name.length() > 24) { FbRoles.tell(p, "O nome precisa ter de 3 a 24 letras."); return; }
                for (var k : data.crews().getAllKeys()) if (data.crews().getCompound(k).getString("nome").equalsIgnoreCase(name)) { FbRoles.tell(p, "Já existe um bando com esse nome."); return; }
                String id = Long.toString(p.getRandom().nextLong() & 0x7FFFFFFFFFFFL, 36);
                data.crews().put(id, FbNet.tag("nome", name, "cor", t.getInt("c") & 0xFFFFFF, "simbolo", Math.floorMod(t.getInt("s"), 8), "capitao", p.getUUID(), "membros", new ListTag()));
                join(p, id);
                FbHorizon.note(p, FbPerson.Path.NAVEGADOR, "Hasteei a bandeira do " + name + ".");
                for (var q : p.server.getPlayerList().getPlayers()) FbNet.send(q, "aviso", FbNet.tag("t", p.getGameProfile().getName() + " fundou o bando " + name + "."));
            }
            case "convidar" -> {
                var q = p.server.getPlayerList().getPlayerByName(t.getString("n"));
                if (!boss || q == null || q == p) { FbRoles.tell(p, boss ? "Essa pessoa não está no mar agora." : "Só quem comanda o bando convida."); return; }
                INVITES.put(q.getUUID(), mine);
                FbNet.send(q, "convite", FbNet.tag("n", crew.getString("nome"), "p", p.getGameProfile().getName()));
                FbRoles.tell(p, "Convite enviado.");
            }
            case "aceitar" -> { var id = INVITES.remove(p.getUUID()); if (id != null && mine.isEmpty() && data.crews().contains(id)) join(p, id); }
            case "sair" -> { if (!mine.isEmpty()) leave(p, p.getUUID(), mine); }
            case "expulsar" -> { if (boss && t.hasUUID("id") && !t.getUUID("id").equals(p.getUUID())) leave(p, t.getUUID("id"), mine); }
            case "entregar" -> deliver(p);
            case "contrato" -> { if (!mine.isEmpty() || true) take(p, t.getInt("n")); }
            default -> { }
        }
        data.setDirty();
        FbBook.send(p);
    }

    static void accept(ServerPlayer p) { act(p, FbNet.tag("a", "aceitar")); }
    static void quit(ServerPlayer p) { act(p, FbNet.tag("a", "sair")); }

    private static void join(ServerPlayer p, String id) {
        var data = Data.get(p.server);
        var c = data.crews().getCompound(id);
        var list = c.getList("membros", Tag.TAG_COMPOUND);
        list.add(FbNet.tag("id", p.getUUID(), "n", p.getGameProfile().getName()));
        c.put("membros", list);
        FbPerson.of(p).d.putString("bando", id);
        FbPerson.of(p).touch(true);
        data.setDirty();
        names(p.server);
    }

    private static void leave(ServerPlayer by, UUID who, String id) {
        var data = Data.get(by.server);
        var c = data.crews().getCompound(id);
        var list = c.getList("membros", Tag.TAG_COMPOUND);
        list.removeIf(m -> ((CompoundTag) m).getUUID("id").equals(who));
        var q = by.server.getPlayerList().getPlayer(who);
        if (q != null) { FbPerson.of(q).d.remove("bando"); FbPerson.of(q).touch(true); FbRoles.tell(q, "Você deixou o " + c.getString("nome") + "."); }
        if (list.isEmpty()) data.crews().remove(id);
        else if (c.getUUID("capitao").equals(who)) c.putUUID("capitao", list.getCompound(0).getUUID("id"));
        data.setDirty();
        names(by.server);
    }

    /** Quem foi expulso fora do jogo descobre ao entrar. */
    @SubscribeEvent static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        String id = crew(p);
        if (!id.isEmpty()) {
            boolean in = false;
            for (var m : Data.get(p.server).crews().getCompound(id).getList("membros", Tag.TAG_COMPOUND)) if (((CompoundTag) m).getUUID("id").equals(p.getUUID())) in = true;
            if (!in) { FbPerson.of(p).d.remove("bando"); FbPerson.of(p).touch(true); }
        }
        names(p.server);
    }

    /** Nome, cor e simbolo de cada bandeira para todos. */
    static void names(MinecraftServer s) {
        var out = new CompoundTag();
        var all = Data.get(s).crews();
        for (var k : all.getAllKeys()) out.put(k, FbNet.tag("n", all.getCompound(k).getString("nome"), "c", all.getCompound(k).getInt("cor"), "s", all.getCompound(k).getInt("simbolo")));
        FbNet.all(s, "bandeiras", out);
    }

    // ---- Historia do bando principal ---------------------------------------------------------------

    static Chapter chapter(MinecraftServer s) { int n = Data.get(s).story().getInt("cap"); return n < STORY.size() ? STORY.get(n) : null; }
    static int progress(MinecraftServer s, int front) { return Data.get(s).story().getInt("f" + front); }

    private static String sea(ServerPlayer p) {
        if (!(p.serverLevel().getChunkSource().getGenerator() instanceof NaturalChunkGenerator g) || g.naturalBiomes().chart() == null) return "";
        var chart = g.naturalBiomes().chart();
        int realm = chart.atlas.realm(p.getBlockX());
        if (realm == SmpAtlas.HELL) return "inferno";
        var id = SmpAtlas.SEAS.get(chart.regionAt(p.getBlockX(), p.getBlockZ()));
        return id.equals("claro") || id.equals("branco") || id.equals("afrodite") ? "ceu" : id;
    }

    private static void advance(ServerPlayer p, int front, int by) {
        var c = chapter(p.server);
        var data = Data.get(p.server);
        var f = c.frentes.get(front);
        int was = progress(p.server, front), now = Math.min(f.n, was + by);
        if (now == was) return;
        data.story().putInt("f" + front, now);
        var who = data.story().getList("por" + front, Tag.TAG_STRING);
        var name = StringTag.valueOf(p.getGameProfile().getName());
        if (!who.contains(name)) who.add(name);
        data.story().put("por" + front, who);
        data.setDirty();
        for (var q : p.server.getPlayerList().getPlayers()) FbNet.send(q, "frente", FbNet.tag("t", f.texto, "v", now, "n", f.n, "p", p.getGameProfile().getName(), "c", c.nome));
        if (now >= f.n) FbHorizon.add(p, FbPerson.Path.EXPLORADOR, 12);
        for (int i = 0; i < c.frentes.size(); i++) if (progress(p.server, i) < c.frentes.get(i).n) return;
        next(p.server);
    }

    private static void next(MinecraftServer s) {
        var data = Data.get(s);
        int n = data.story().getInt("cap");
        var c = STORY.get(n);
        var fresh = new CompoundTag();
        fresh.putInt("cap", n + 1);
        data.d.put("historia", fresh);
        data.setDirty();
        var then = n + 1 < STORY.size() ? STORY.get(n + 1) : null;
        for (var q : s.getPlayerList().getPlayers()) {
            if (c.premio > 0) FbMoney.pay(q, c.premio, c.nome);
            FbHorizon.deed(q, FbPerson.Path.EXPLORADOR, "historia/" + c.id, 25 + n * 12, "O bando concluiu: " + c.nome + ".");
            FbNet.send(q, "capitulo", FbNet.tag("f", c.nome, "n", then == null ? "" : then.nome, "h", then == null ? "" : then.historia, "i", n + 2));
        }
        for (var q : s.getPlayerList().getPlayers()) recheck(q);
    }

    /** O que ja foi descoberto antes conta quando o capitulo chega. */
    private static void recheck(ServerPlayer p) {
        var c = chapter(p.server);
        if (c == null) return;
        for (int i = 0; i < c.frentes.size() && c == chapter(p.server); i++) {
            var f = c.frentes.get(i);
            if (f.tipo.equals("visitar") && FbHorizon.seen(p, "tipo/" + f.ilha) > 0) advance(p, i, 1);
        }
    }

    @SubscribeEvent static void island(SmpIslandDiscoveredEvent e) {
        var p = (ServerPlayer) e.getEntity();
        var c = chapter(p.server);
        if (c != null) for (int i = 0; i < c.frentes.size() && c == chapter(p.server); i++) {
            var f = c.frentes.get(i);
            if (f.tipo.equals("visitar") && f.ilha.equals(e.islandId)) advance(p, i, 1);
            if (!f.tipo.equals("descobrir") || !f.mar.isEmpty() && !f.mar.equals(e.sea)) continue;
            // Cada ilha conta uma vez para o bando, nao importa quantos pisem nela.
            var seen = Data.get(p.server).story().getList("vistas", Tag.TAG_STRING);
            var key = StringTag.valueOf(e.centerX + "," + e.centerZ);
            if (seen.contains(key)) continue;
            seen.add(key);
            Data.get(p.server).story().put("vistas", seen);
            advance(p, i, 1);
        }
    }

    @SubscribeEvent static void treasure(SmpTreasureFoundEvent e) {
        var p = (ServerPlayer) e.getEntity();
        var c = chapter(p.server);
        if (c != null) for (int i = 0; i < c.frentes.size(); i++) if (c.frentes.get(i).tipo.equals("tesouro") && c.frentes.get(i).mar.equals(sea(p))) { advance(p, i, 1); break; }
        contract(p, "tesouro", "");
    }

    @SubscribeEvent(priority = EventPriority.LOWEST) static void kill(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer p) || !SmpNpcs.smp(p.level())) return;
        String id = BuiltInRegistries.ENTITY_TYPE.getKey(event.getEntity().getType()).toString();
        var c = chapter(p.server);
        if (c != null) for (int i = 0; i < c.frentes.size(); i++) {
            var f = c.frentes.get(i);
            if (!f.tipo.equals("vencer") || !f.alvos.contains(id) || !f.mar.isEmpty() && !f.mar.equals(sea(p))) continue;
            var here = FbHorizon.island(p);
            if (!f.ilha.isEmpty() && (here == null || !here.id().equals(f.ilha))) continue;
            advance(p, i, 1);
            break;
        }
        contract(p, "vencer", id);
    }

    /** Entrega o que tiver na mochila para as frentes abertas. Vale em qualquer lugar habitado. */
    private static void deliver(ServerPlayer p) {
        var c = chapter(p.server);
        if (!FbLocks.lived(p.serverLevel(), p.blockPosition())) { FbRoles.tell(p, "Entregue numa vila ou cidade, com alguém por perto."); return; }
        boolean any = contractDeliver(p);
        if (c != null) for (int i = 0; i < c.frentes.size() && c == chapter(p.server); i++) {
            var f = c.frentes.get(i);
            int need = f.n - progress(p.server, i);
            if (need <= 0) continue;
            if (f.tipo.equals("doar")) { long n = Math.min(need, FbMoney.count(p)); if (n > 0 && FbMoney.take(p, n)) { advance(p, i, (int) n); any = true; } continue; }
            if (!f.tipo.equals("entregar") && !f.tipo.equals("mostrar")) continue;
            var item = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(f.alvos.get(0))).orElse(null);
            int n = item == null ? 0 : Math.min(need, p.getInventory().countItem(item));
            if (n <= 0) continue;
            if (f.tipo.equals("entregar")) p.getInventory().clearOrCountMatchingItems(s -> s.is(item), n, p.inventoryMenu.getCraftSlots());
            advance(p, i, n);
            any = true;
        }
        FbRoles.tell(p, any ? "Entrega feita." : "Você não tem nada do que falta.");
    }

    /** Chamado pelos pedestais e pela divindade. */
    static void mark(ServerPlayer p, String tipo, int total) {
        var c = chapter(p.server);
        if (c != null) for (int i = 0; i < c.frentes.size(); i++) if (c.frentes.get(i).tipo.equals(tipo)) { advance(p, i, Math.max(0, total - progress(p.server, i))); return; }
    }

    // ---- Contratos: missoes do bando proprio, ou de quem navega sozinho -------------------------------------

    /** Tres por dia em cada mar. Cada bando pega um de cada vez. */
    static ListTag offers(ServerPlayer p) {
        var out = new ListTag();
        String sea = sea(p).equals("inferno") || sea(p).isEmpty() ? "salmoura" : sea(p).equals("ceu") ? "claro" : sea(p);
        long day = p.level().getDayTime() / 24000;
        var rng = new java.util.SplittableRandom(sea.hashCode() * 31L + day * 0x9E3779B9L ^ p.serverLevel().getSeed());
        double grade = Math.max(.5, SmpAtlas.SEAS.indexOf(sea) == 2 ? .6 : FbHorizon.grade(p));
        var foes = SmpPurpose.champions(sea);
        if (!foes.isEmpty()) { String id = foes.get(rng.nextInt(foes.size())); out.add(FbNet.tag("t", "vencer", "a", id, "n", 1, "v", (long) (2500 + 2600 * grade), "s", sea, "d", day)); }
        var loot = SmpLoot.items(sea);
        if (!loot.isEmpty()) { var id = loot.get(rng.nextInt(loot.size())); int n = 8 + rng.nextInt(17); out.add(FbNet.tag("t", "entregar", "a", id, "n", Math.min(n, 24), "v", (long) (900 + 900 * grade + 40L * n), "s", sea, "d", day)); }
        out.add(FbNet.tag("t", "tesouro", "a", "", "n", 1, "v", (long) (1800 + 1700 * grade), "s", sea, "d", day));
        return out;
    }

    private static CompoundTag holder(ServerPlayer p) { String id = crew(p); return id.isEmpty() ? FbPerson.of(p).d : Data.get(p.server).crews().getCompound(id); }
    static CompoundTag contract(ServerPlayer p) { return holder(p).getCompound("contrato"); }

    private static void take(ServerPlayer p, int n) {
        var offers = offers(p);
        var h = holder(p);
        if (n == -1) { h.remove("contrato"); FbPerson.of(p).touch(false); return; }
        if (n < 0 || n >= offers.size() || h.contains("contrato")) { FbRoles.tell(p, "Termine ou largue o contrato atual."); return; }
        var c = offers.getCompound(n);
        String key = c.getString("t") + c.getString("a") + c.getLong("d");
        for (var t : h.getList("contratos", Tag.TAG_STRING)) if (t.getAsString().equals(key)) { FbRoles.tell(p, "Este já foi feito."); return; }
        h.put("contrato", c);
        FbPerson.of(p).touch(false);
        p.serverLevel().playSound(null, p.blockPosition(), net.minecraft.sounds.SoundEvents.BOOK_PAGE_TURN, net.minecraft.sounds.SoundSource.PLAYERS, 1, 1);
    }

    private static void contract(ServerPlayer p, String tipo, String id) {
        var h = holder(p);
        var c = h.getCompound("contrato");
        if (c.isEmpty() || !c.getString("t").equals(tipo) || !c.getString("a").equals(id)) return;
        c.putInt("p", c.getInt("p") + 1);
        if (c.getInt("p") >= c.getInt("n")) finish(p, h, c);
        Data.get(p.server).setDirty();
    }

    private static boolean contractDeliver(ServerPlayer p) {
        var h = holder(p);
        var c = h.getCompound("contrato");
        if (c.isEmpty() || !c.getString("t").equals("entregar")) return false;
        var item = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(c.getString("a"))).orElse(null);
        int n = item == null ? 0 : Math.min(c.getInt("n") - c.getInt("p"), p.getInventory().countItem(item));
        if (n <= 0) return false;
        p.getInventory().clearOrCountMatchingItems(s -> s.is(item), n, p.inventoryMenu.getCraftSlots());
        c.putInt("p", c.getInt("p") + n);
        if (c.getInt("p") >= c.getInt("n")) finish(p, h, c);
        Data.get(p.server).setDirty();
        return true;
    }

    private static void finish(ServerPlayer p, CompoundTag h, CompoundTag c) {
        var done = h.getList("contratos", Tag.TAG_STRING);
        done.add(StringTag.valueOf(c.getString("t") + c.getString("a") + c.getLong("d")));
        while (done.size() > 30) done.remove(0);
        h.put("contratos", done);
        h.remove("contrato");
        var team = new ArrayList<ServerPlayer>();
        for (var q : p.server.getPlayerList().getPlayers()) if (q == p || !crew(p).isEmpty() && allies(p, q)) team.add(q);
        for (var q : team) {
            FbMoney.pay(q, c.getLong("v") / team.size() + c.getLong("v") / 5, "Contrato cumprido");
            FbHorizon.deed(q, FbPerson.Path.COMERCIANTE, "contrato/" + c.getString("t") + c.getString("a"), 8, "Cumpri um contrato em " + FbHorizon.sea(c.getString("s")) + ".");
            FbBounty.add(q, c.getLong("v") / 4, "contrato");
            FbPerson.of(q).touch(false);
        }
    }

    static Component foe(String id) { return BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(id)).map(t -> (Component) t.getDescription()).orElse(Component.literal(id)); }
    static boolean enemy(LivingEntity e) { return e instanceof Enemy; }
    static ServerLevel world(MinecraftServer s) { return s.overworld(); }
}
