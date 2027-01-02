package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.Locale;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Opcoes do mar e dos navios. Os valores moram nos arquivos do Sable Seas e do Calmaria, entao mudar por aqui ou por la da no mesmo;
 * nada disto muda a altura das ondas nem como o navio boia. Sem os mods, ou com uma versao sem estas opcoes, a parte some da tela.
 */
public final class FbSea {
    private static final String QUALITY = "com.toin.piratesableseas.client.Quality", CALM = "com.toin.calmaria.client.Looks";

    /** Nome, explicacao, chave no arquivo do Sable Seas, nome no perfil dele e o valor de cada nivel, do mais leve para o mais bonito. */
    enum Opt {
        MALHA("Detalhe do mar", "Até onde as ondas têm forma fina. É o que mais pesa em alto-mar.", "mar", "sea", new Object[]{"LOW", "MEDIUM", "HIGH", "ULTRA"}, "Baixo", "Médio", "Alto", "Máximo"),
        CONTA("Movimento do mar", "Suavizado calcula as ondas dez vezes por segundo e completa o resto.", "mar_ticks", "seaTicks", new Object[]{2, 1}, "Suavizado", "Completo"),
        CRISTAS("Cristas brancas", "Espuma nas pontas das ondas em alto-mar.", null, null, new Object[]{0, 1}, "Desligadas", "Ligadas"),
        PRAIA("Ondas na praia", "Até onde aparecem as ondas quebrando e a areia molhada. Simples deixa só a onda, mais lisa e bem perto.", "praia", "surf", new Object[]{32, 64, 96, 160}, "Simples", "Perto", "Médias", "Longe"),
        BORRIFO("Borrifo", "Quantidade de respingo e névoa do mar.", "borrifo", "drops", new Object[]{20, 40, 70, 100}, "Pouco", "Médio", "Bastante", "Todo"),
        CORDAS("Cordas dos navios", "Até onde as cordas balançam.", "corda_balanca", "ropeMotion", new Object[]{0, 10, 20, 40, 64}, "Paradas", "Só perto", "Médias", "Longe", "Bem longe"),
        VELAS("Pano das velas", "Quantas dobras a vela tem de perto.", "vela", "cloth", new Object[]{8, 12, 16, 24}, "Simples", "Médio", "Bom", "Completo"),
        PECAS("Peças do convés", "Até onde aparecem canhão, leme, sino e bomba dos navios.", "pecas", "small", new Object[]{24, 48, 96, 256}, "Bem perto", "Perto", "Médias", "Longe"),
        JANELAS("Janelas submersas", "Vista limpa pelas janelas do navio quando ele está submerso.", "janelas", "windows", new Object[]{0, 1}, "Simples", "Limpas"),
        TEXTURAS("Texturas do mar", "Tamanho das figuras do Sable Seas.", "texturas", "looks", new Object[]{4, 2, 1}, "Um quarto", "Metade", "Inteiras"),
        CASCO("Luz dos navios", "Simples tira a luz que muda no casco quando o navio vira e a sombra dele no chão.", null, null, new Object[]{0, 1}, "Simples", "Completa");

        final String title, tip, key, part;
        final Object[] each;
        final String[] steps;
        Opt(String title, String tip, String key, String part, Object[] each, String... steps) { this.title = title; this.tip = tip; this.key = key; this.part = part; this.each = each; this.steps = steps; }
    }

    private FbSea() {}

    /** O que da para mexer com os mods que estao abertos agora. */
    static List<Opt> open() { return java.util.Arrays.stream(Opt.values()).filter(o -> get(o) >= 0).toList(); }

    private static ModConfigSpec spec(String type, String field) throws ReflectiveOperationException {
        var s = (ModConfigSpec) Class.forName(type).getField(field).get(null);
        return s.isLoaded() ? s : null;
    }

    private static boolean has(String mod) { return ModList.get().isLoaded(mod); }

    private static ModConfigSpec.BooleanValue caps() throws ReflectiveOperationException { return (ModConfigSpec.BooleanValue) Class.forName("com.toin.piratesableseas.SableSeasConfig").getField("enableWhitecaps").get(null); }

    /** O que a pessoa escolheu, sem o alivio temporario do minimo de 30 quadros. Versoes antigas do Sable Seas so tem o valor de agora. */
    private static Object picked() throws ReflectiveOperationException {
        var type = Class.forName(QUALITY);
        try { return type.getMethod("chosen").invoke(null); } catch (NoSuchMethodException old) { return type.getMethod("now").invoke(null); }
    }

    /** Nivel que esta valendo, contando o que o perfil do Sable Seas decide sozinho; -1 quando nao existe. */
    static int get(Opt o) {
        try {
            if (o == Opt.CASCO) return !has("calmaria") || spec(CALM, "SPEC") == null ? -1 : (boolean) Class.forName(CALM).getMethod("plain").invoke(null) ? 0 : 1;
            if (!has("sableseas") || spec(QUALITY, "SPEC") == null) return -1;
            if (o == Opt.CRISTAS) return spec("com.toin.piratesableseas.SableSeasConfig", "CLIENT_SPEC") == null ? -1 : caps().get() ? 1 : 0;
            var now = picked();
            var v = now.getClass().getMethod(o.part).invoke(now);
            if (v instanceof Enum<?> e) { for (int i = 0; i < o.each.length; i++) if (e.name().equals(o.each[i])) return i; return 2; }
            double n = v instanceof Boolean b ? b ? 1 : 0 : ((Number) v).doubleValue() * (o == Opt.BORRIFO ? 100 : 1);
            int best = 0;
            for (int i = 1; i < o.each.length; i++) if (Math.abs((int) o.each[i] - n) < Math.abs((int) o.each[best] - n)) best = i;
            return best;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) { return -1; }
    }

    static void set(Opt o, int level) {
        try {
            if (o == Opt.CASCO) { hull(level == 0 ? "LEVE" : "COMPLETO"); return; }
            if (o == Opt.CRISTAS) { caps().set(level > 0); spec("com.toin.piratesableseas.SableSeasConfig", "CLIENT_SPEC").save(); return; }
            var s = spec(QUALITY, "SPEC");
            put(s, "ajustes." + o.key, o.each[level]);
            if (o == Opt.CORDAS) put(s, "ajustes.corda_volume", new int[]{0, 4, 8, 14, 24}[level]);
            s.save();
            refresh();
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) { LogUtils.getLogger().warn("Mar: {} fica como esta: {}", o.title, e.toString()); }
    }

    @SuppressWarnings({"unchecked", "rawtypes"}) private static void put(ModConfigSpec s, String path, Object v) {
        ModConfigSpec.ConfigValue c = s.getValues().get(path);
        c.set(c instanceof ModConfigSpec.EnumValue && v instanceof String name ? Enum.valueOf((Class) c.getDefault().getClass(), name) : v);
    }

    /** O Sable Seas de agora troca sozinho o tamanho das figuras dele. */
    static boolean redraws() { try { return (boolean) Class.forName(QUALITY).getMethod("redraws").invoke(null); } catch (ReflectiveOperationException | LinkageError old) { return false; } }

    private static void refresh() throws ReflectiveOperationException { Class.forName(QUALITY).getMethod("refresh").invoke(null); }

    private static void hull(String look) throws ReflectiveOperationException {
        if (!has("calmaria")) return;
        var s = spec(CALM, "SPEC");
        if (s == null) return;
        put(s, "perfil", look);
        s.save();
        var again = Class.forName(CALM).getDeclaredMethod("changed");
        again.setAccessible(true);
        again.invoke(null);
    }

    /**
     * Poe o mar no conjunto escolhido: o perfil do proprio Sable Seas, sem ajuste nenhum por cima, e no Batata o que ainda da para tirar dele.
     * O nivel antigo do mar volta ao de fabrica, porque qualquer outro valor passa por cima do perfil.
     */
    static void apply(FbProfile.Kind k) {
        if (has("sableseas")) try {
            old("HIGH");
            var s = spec(QUALITY, "SPEC");
            if (s != null) {
                put(s, "perfil", k.sea);
                for (var key : List.of("mar_ticks", "praia", "corda_balanca", "corda_volume", "vela", "borrifo", "texturas", "janelas", "pecas")) put(s, "ajustes." + key, -1);
                // No Leve a onda perto do barco continua com forma: a malha LOW a achata, e so o Batata precisa dela.
                put(s, "ajustes.mar", k == FbProfile.Kind.LEVE ? "MEDIUM" : "CUSTOM");
                if (k == FbProfile.Kind.BATATA) for (var o : List.of(Opt.PRAIA, Opt.BORRIFO, Opt.CORDAS, Opt.VELAS, Opt.PECAS)) put(s, "ajustes." + o.key, o.each[0]);
                if (k == FbProfile.Kind.BATATA) { put(s, "ajustes.corda_volume", 0); put(s, "ajustes.mar_ticks", 3); }
                // No Medio as ondas sao as mesmas, mas a conta cheia sai dez vezes por segundo em vez de vinte.
                if (k == FbProfile.Kind.MEDIO) put(s, "ajustes.mar_ticks", 2);
                s.save();
                refresh();
                set(Opt.CRISTAS, k == FbProfile.Kind.BATATA ? 0 : 1);
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) { LogUtils.getLogger().warn("O mar fica como esta: {}", e.toString()); }
        try { hull(k.ordinal() <= FbProfile.Kind.LEVE.ordinal() ? "LEVE" : "AUTO"); }
        catch (ReflectiveOperationException | RuntimeException | LinkageError e) { LogUtils.getLogger().warn("O casco dos navios fica como esta: {}", e.toString()); }
    }

    /** Nivel do mar de antes dos perfis: LOW, MEDIUM, HIGH ou ULTRA. */
    static void old(String level) throws ReflectiveOperationException {
        var s = spec("com.toin.piratesableseas.SableSeasConfig", "CLIENT_SPEC");
        if (s == null || level.equals(old())) return;
        put(s, "preset", level);
        s.save();
    }
    static String old() throws ReflectiveOperationException {
        var s = has("sableseas") ? spec("com.toin.piratesableseas.SableSeasConfig", "CLIENT_SPEC") : null;
        return s == null ? "" : String.valueOf(((ModConfigSpec.ConfigValue<?>) s.getValues().get("preset")).get());
    }

    /** Para os testes dirigidos: NOME nivel. */
    static String set(String name, int level) {
        var o = Opt.valueOf(name.toUpperCase(Locale.ROOT));
        set(o, Math.clamp(level, 0, o.steps.length - 1));
        return o.title + ": " + (get(o) < 0 ? "nao existe aqui" : o.steps[get(o)]);
    }
}
