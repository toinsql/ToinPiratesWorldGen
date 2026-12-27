package com.com.toin.tpirateswg.tpirateswg;

import java.util.List;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import spmovesets.spmovesets.Gacha.GachaFruits;

/** Fruta, magia e estilo de luta. Fruta exclui o resto e cada uma tem um so dono; sem estilo cabem tres escolas de magia, com estilo duas. O que se larga so volta depois de um dia real. */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class FbPowers {
    private static final long DAY = 86_400_000L;
    static final boolean MAGIC = ModList.get().isLoaded("irons_spellbooks"), ARTS = ModList.get().isLoaded("fightingarts"), FRUITS = ModList.get().isLoaded("spmovesets");

    private FbPowers() {}

    /** Dono de cada fruta. */
    static final class Fruits extends SavedData {
        private static final Factory<Fruits> FACTORY = new Factory<>(Fruits::new, (t, r) -> { var s = new Fruits(); s.d.merge(t); return s; });
        final CompoundTag d = new CompoundTag();
        static Fruits get(MinecraftServer s) { return s.overworld().getDataStorage().computeIfAbsent(FACTORY, "tpirateswg_frutas"); }
        @Override public CompoundTag save(CompoundTag t, HolderLookup.Provider r) { return t.merge(d); }
    }

    static void init() {
        FbNet.onServer("largar_poder", FbPowers::drop);
        if (MAGIC) NeoForge.EVENT_BUS.register(Magic.class);
    }

    // ---- Dados -------------------------------------------------------------------------------------

    static String fruit(ServerPlayer p) { return FbPerson.of(p).d.getString("fruta"); }
    private static ListTag schools(FbPerson me) { return me.d.getList("escolas", Tag.TAG_STRING); }
    private static CompoundTag left(FbPerson me) { if (!me.d.contains("largados")) me.d.put("largados", new CompoundTag()); return me.d.getCompound("largados"); }
    private static long wait(FbPerson me, String id) { return Math.max(0, left(me).getLong(id) + DAY - System.currentTimeMillis()); }
    static String hours(long ms) { long h = ms / 3_600_000; return h > 0 ? h + " h" : Math.max(1, ms / 60_000) + " min"; }

    /** Larga uma escola ou o estilo pelo livro. */
    private static void drop(ServerPlayer p, CompoundTag t) {
        var me = FbPerson.of(p);
        String id = t.getString("id");
        if (id.equals(me.d.getString("estilo")) && !id.isEmpty()) me.d.remove("estilo");
        else { var list = schools(me); if (!list.removeIf(x -> x.getAsString().equals(id))) return; me.d.put("escolas", list); }
        left(me).putLong(id, System.currentTimeMillis());
        me.touch(false);
        FbRoles.tell(p, "Você deixou " + name(id) + ". O que aprendeu continua seu; em um dia real dá para voltar.");
        FbBook.send(p);
    }

    static String name(String id) {
        return switch (id.substring(id.indexOf(':') + 1)) {
            case "fire" -> "Fogo"; case "ice" -> "Gelo"; case "lightning" -> "Raio"; case "holy" -> "Sagrada"; case "ender" -> "Ender"; case "blood" -> "Sangue"; case "evocation" -> "Evocação"; case "nature" -> "Natureza"; case "eldritch" -> "Ancestral";
            case "santoryu" -> "Santoryu"; case "enxada" -> "Akker"; case "materia" -> "Lâminas de Matéria"; case "kungfu" -> "Kung-Fu"; case "highwood" -> "Highwood";
            default -> { String s = id.substring(id.indexOf(':') + 1).replace('_', ' '); yield s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1); }
        };
    }

    // ---- Magia ----------------------------------------------------------------------------------------

    /** null se pode lancar. Aprende a escola na primeira vez. */
    static String cast(ServerPlayer p, String school) {
        var me = FbPerson.of(p);
        if (!fruit(p).isEmpty()) return "Quem comeu uma fruta não usa magia.";
        var list = schools(me);
        for (var s : list) if (s.getAsString().equals(school)) return null;
        long wait = wait(me, school);
        if (wait > 0) return name(school) + " volta em " + hours(wait) + ".";
        int max = me.d.getString("estilo").isEmpty() ? 3 : 2;
        if (list.size() >= max) return "Você já domina " + String.join(" e ", list.stream().map(s -> name(s.getAsString())).toList()) + ". Para outra, largue uma no livro.";
        list.add(StringTag.valueOf(school));
        me.d.put("escolas", list);
        me.touch(false);
        FbRoles.tell(p, "Escola " + name(school) + ": agora é sua. " + list.size() + " de " + max + ".");
        FbHorizon.deed(p, FbPerson.Path.COMBATENTE, "escola/" + school, 8, "Aprendi a magia de " + name(school) + ".");
        return null;
    }

    private static final class Magic {
        @SubscribeEvent static void pre(io.redspace.ironsspellbooks.api.events.SpellPreCastEvent e) {
            if (!(e.getEntity() instanceof ServerPlayer p) || p.isCreative() || !SmpNpcs.smp(p.level()) || e.getSchoolType() == null) return;
            if (FbFall.helpless(p) || FbPerson.of(p).jailed()) { e.setCanceled(true); return; }
            // As melodias sao do bardo, nao contam como escola.
            if (e.getSpellId().startsWith("tunes_n_tomes:")) return;
            String why = cast(p, e.getSchoolType().getId().toString());
            if (why != null) { e.setCanceled(true); FbRoles.tell(p, why); }
        }
    }

    // ---- Estilo --------------------------------------------------------------------------------------------

    private static final class Arts {
        static String style(ServerPlayer p) { var s = fightingarts.StyleService.current(p); return s == null || s.mode() == fightingarts.StyleMode.NONE || s.style() == null ? "" : s.style().id(); }
        static void leave(ServerPlayer p) { var s = fightingarts.StyleService.current(p); if (s != null && s.mode() != fightingarts.StyleMode.NONE) fightingarts.StyleService.toggle(p, s.mode()); }
    }

    /** O estilo que a pessoa segura agora, para o roteiro de testes. */
    static String styleOf(net.minecraft.world.entity.player.Player p) { return !ARTS ? "" : p instanceof ServerPlayer s ? Arts.style(s) : fightingarts.StyleWeapons.of(p).highwood() ? "highwood" : ""; }

    /** Sai do estilo de luta antes de alguem mexer nas armas dele. */
    static void sheathe(ServerPlayer p) { if (ARTS) Arts.leave(p); }

    private static String fight(ServerPlayer p, String style) {
        var me = FbPerson.of(p);
        if (!fruit(p).isEmpty()) return "Quem comeu uma fruta não usa estilo de luta.";
        String mine = me.d.getString("estilo");
        if (mine.equals(style)) return null;
        if (!mine.isEmpty()) return "Você segue " + name(mine) + ". Para trocar, largue no livro.";
        long wait = wait(me, style);
        if (wait > 0) return name(style) + " volta em " + hours(wait) + ".";
        if (schools(me).size() > 2) return "Com estilo cabem duas escolas de magia. Largue uma no livro.";
        me.d.putString("estilo", style);
        me.touch(false);
        FbRoles.tell(p, "Seu estilo agora é " + name(style) + ".");
        FbHorizon.deed(p, FbPerson.Path.COMBATENTE, "estilo/" + style, 10, "Escolhi lutar com " + name(style) + ".");
        return null;
    }

    // ---- Fruta --------------------------------------------------------------------------------------------------

    private static final class Eaten {
        static String of(ServerPlayer p) { return spmovesets.spmovesets.identity.FruitIdentity.fruitOf(p); }
        static String kind(ItemStack s) { return s.getItem() instanceof spmovesets.spmovesets.items.FruitItem f ? f.element().name().toLowerCase(java.util.Locale.ROOT) : ""; }
        static void set(ServerPlayer p, String kind) { spmovesets.spmovesets.config.PlayerConfigOps.setFruit(p, kind); }
        /** Sorteia entre as que ninguem comeu. As raras pesam mais, as miticas quase nada, e o mar longe de casa melhora a sorte. */
        static ItemStack loose(CompoundTag owned, RandomSource r, double grade) {
            double sum = 0;
            int n = GachaFruits.count();
            double[] w = new double[n];
            for (int i = 0; i < n; i++) {
                var f = GachaFruits.get(i);
                if (owned.contains(f.codename().toLowerCase(java.util.Locale.ROOT)) || !spmovesets.spmovesets.config.BetaConfig.isEnabled(f.codename())) continue;
                w[i] = switch (f.rarity()) { case RARA -> 10; case EPICA -> 4 + grade; case MITICA -> .6 + .5 * grade; default -> 1; };
                sum += w[i];
            }
            double at = r.nextDouble() * sum;
            for (int i = 0; i < n; i++) if (w[i] > 0 && (at -= w[i]) <= 0) return GachaFruits.stack(i);
            return ItemStack.EMPTY;
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH) static void bite(PlayerInteractEvent.RightClickItem e) {
        if (!FRUITS || !(e.getEntity() instanceof ServerPlayer p) || p.isCreative() || !SmpNpcs.smp(p.level())) return;
        String kind = Eaten.kind(e.getItemStack());
        if (kind.isEmpty()) return;
        var d = Fruits.get(p.server).d;
        if (!d.contains(kind) || d.getCompound(kind).getUUID("id").equals(p.getUUID())) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.FAIL);
        FbRoles.tell(p, "O poder desta fruta já vive em " + d.getCompound(kind).getString("n") + ".");
    }

    @SubscribeEvent static void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !SmpNpcs.smp(p.level())) return;
        if (ARTS && p.tickCount % 4 == 0) {
            String style = Arts.style(p);
            // Quem esta caido ou morto guarda as armas do estilo: os golpes dele nao passam pelo ataque comum do jogo.
            if (!style.isEmpty() && FbFall.helpless(p)) Arts.leave(p);
            else if (!style.isEmpty()) { String why = fight(p, style); if (why != null && !p.isCreative()) { Arts.leave(p); FbRoles.tell(p, why); } }
        }
        if (FRUITS && p.tickCount % 40 == 5) {
            var me = FbPerson.of(p);
            String now = Eaten.of(p), was = me.d.getString("fruta");
            if (now.equals(was)) return;
            var all = Fruits.get(p.server);
            if (!was.isEmpty() && all.d.contains(was) && all.d.getCompound(was).getUUID("id").equals(p.getUUID())) all.d.remove(was);
            if (now.isEmpty()) me.d.remove("fruta");
            else {
                me.d.putString("fruta", now);
                all.d.put(now, FbNet.tag("id", p.getUUID(), "n", p.getGameProfile().getName()));
                FbHorizon.deed(p, FbPerson.Path.COMBATENTE, "fruta/" + now, 40, "Mordi a fruta. O mar não me quer mais do mesmo jeito.");
            }
            all.setDirty();
            me.touch(false);
        }
    }

    /** Uma fruta sem dono, ou vazio se todas ja vivem em alguem. */
    static ItemStack loose(ServerPlayer p, double grade) { return FRUITS ? Eaten.loose(Fruits.get(p.server).d, p.getRandom(), grade) : ItemStack.EMPTY; }

    /** O corpo esfria e a fruta renasce em outro lugar do mundo. */
    static void lose(ServerPlayer p) {
        String kind = FRUITS ? Eaten.of(p) : "";
        if (kind.isEmpty()) return;
        var me = FbPerson.of(p);
        me.d.putString("fruta_perdida", kind);
        me.d.remove("fruta");
        Eaten.set(p, "");
        var all = Fruits.get(p.server);
        if (p.getUUID().equals(owner(p.server, kind))) { all.d.remove(kind); all.setDirty(); }
        me.touch(false);
    }

    /** Quem volta da morte recupera a fruta, se ninguem a comeu enquanto isso. */
    static void regain(ServerPlayer p) {
        var me = FbPerson.of(p);
        String kind = me.d.getString("fruta_perdida");
        if (!FRUITS || kind.isEmpty()) return;
        me.d.remove("fruta_perdida");
        if (Fruits.get(p.server).d.contains(kind) || !Eaten.of(p).isEmpty()) FbRoles.tell(p, "Sua fruta renasceu no mundo e já escolheu outra pessoa.");
        else {
            Eaten.set(p, kind);
            me.d.putString("fruta", kind);
            Fruits.get(p.server).d.put(kind, FbNet.tag("id", p.getUUID(), "n", p.getGameProfile().getName()));
            Fruits.get(p.server).setDirty();
        }
        me.touch(false);
    }

    /** Administracao: libera a fruta de quem sumiu. */
    static boolean release(MinecraftServer s, String kind) { var all = Fruits.get(s); if (!all.d.contains(kind)) return false; all.d.remove(kind); all.setDirty(); return true; }
    static List<String> owned(MinecraftServer s) { return List.copyOf(Fruits.get(s).d.getAllKeys()); }
    static UUID owner(MinecraftServer s, String kind) { var d = Fruits.get(s).d; return d.contains(kind) ? d.getCompound(kind).getUUID("id") : null; }

    static void qaOwner(MinecraftServer s, String kind, UUID id) { Fruits.get(s).d.put(kind, FbNet.tag("id", id, "n", "Outra pessoa")); }
    static ItemStack qaStack(String kind) { return GachaFruits.stack(GachaFruits.indexOf(kind)); }
}
