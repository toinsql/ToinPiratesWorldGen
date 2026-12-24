package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

/** Opcoes de graficos dos efeitos do mod. Nada aqui muda regra do jogo: evento, recompensa e perigo continuam iguais com tudo no minimo. */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
public final class FbGraphics {
    /** Nome, explicacao, valor em cada conjunto (Leve, Medio, Bonito) e os niveis, do mais leve para o mais bonito. */
    public enum Opt {
        NUVENS("Nuvens", "Até onde as nuvens do mod aparecem. Perto é mais leve.", 1, 2, 3, "Desligadas", "Perto", "Médias", "Longe"),
        VISTA("Vista ao longe", "Ilhas, mar e marcos além da distância de visão do jogo.", 1, 2, 2, "Desligada", "Perto", "Longe"),
        AURORA("Aurora boreal", "Força das luzes no céu à noite. O evento acontece do mesmo jeito.", 2, 2, 2, "Desligada", "Fraca", "Normal", "Forte"),
        CADENTES("Estrelas cadentes", "Riscos no céu nas noites de chuva de estrelas. A que cai no mundo sempre aparece.", 1, 2, 2, "Desligadas", "Poucas", "Todas"),
        ARCO("Arco-íris", "Arco depois da chuva.", 1, 1, 1, "Desligado", "Ligado"),
        CHUVA("Chuva ao longe", "Cortinas de chuva vistas de fora da tempestade.", 0, 1, 1, "Desligada", "Ligada"),
        NEVOA("Neblina", "Neblina dos dias fechados. Fraca deixa ver mais longe.", 2, 2, 2, "Desligada", "Fraca", "Normal"),
        MAR("Mar brilhante", "Brilho e faíscas do mar nas noites de plâncton.", 1, 2, 2, "Desligado", "Só o brilho", "Completo"),
        FUMACA("Fumaça do vulcão", "Quantidade de rolos de fumaça no vulcão e na descida.", 1, 2, 2, "Pouca", "Média", "Toda"),
        PEGADAS("Pegadas", "Marcas de passos no chão.", 1, 2, 2, "Desligadas", "Só perto", "Todas"),
        ITENS("Brilho dos itens", "Anel, feixe e nome nos itens caídos, e a estrela na mochila.", 1, 1, 1, "Desligado", "Ligado"),
        PEDACOS("Blocos no ar", "Pedaços do chão que voam nos golpes da Divindade.", 1, 2, 2, "Desligados", "Poucos", "Todos"),
        TREMOR("Tremor da tela", "Força do tremor nas pancadas e explosões.", 3, 3, 3, "Desligado", "Fraco", "Médio", "Normal"),
        CLAROES("Clarões", "Força dos clarões que cobrem a tela.", 2, 2, 2, "Mínimos", "Fracos", "Normais");

        final String title, tip;
        final int[] sets;
        final String[] steps;
        int value;
        Opt(String title, String tip, int light, int mid, int rich, String... steps) { this.title = title; this.tip = tip; sets = new int[]{light, mid, rich}; this.steps = steps; value = rich; }
    }

    /** Teto temporario, para quem precisa aliviar o video por um instante sem mudar a escolha da pessoa. */
    private static final int[] CAP = new int[Opt.values().length];
    static { java.util.Arrays.fill(CAP, Integer.MAX_VALUE); }

    private FbGraphics() {}

    public static int get(Opt o) { return Math.min(o.value, CAP[o.ordinal()]); }
    public static boolean on(Opt o) { return get(o) > 0; }
    /** Valor do nivel atual, na ordem dos niveis. */
    public static float of(Opt o, float... each) { return each[Math.min(get(o), each.length - 1)]; }
    public static void cap(Opt o, int most) { CAP[o.ordinal()] = Math.max(0, most); }
    public static void uncap() { java.util.Arrays.fill(CAP, Integer.MAX_VALUE); }

    // ---- Guardar --------------------------------------------------------------------------------------------------

    private static Path file() { return FbMenu.folder().resolve("graficos.json"); }

    /** Sem arquivo ainda, vale o conjunto de desempenho que a pessoa ja usa. */
    static void load(int set) {
        if (set >= 0) for (var o : Opt.values()) o.value = o.sets[set];
        try {
            if (!Files.exists(file())) return;
            var j = JsonParser.parseString(Files.readString(file())).getAsJsonObject();
            for (var o : Opt.values()) { var k = o.name().toLowerCase(Locale.ROOT); if (j.has(k)) o.value = Math.clamp(j.get(k).getAsInt(), 0, o.steps.length - 1); }
        } catch (IOException | RuntimeException e) { LogUtils.getLogger().warn("graficos.json ilegivel, valem os valores de fabrica: {}", e.toString()); }
    }

    static void save() {
        var j = new JsonObject();
        for (var o : Opt.values()) j.addProperty(o.name().toLowerCase(Locale.ROOT), o.value);
        try { Files.createDirectories(file().getParent()); Files.writeString(file(), new GsonBuilder().setPrettyPrinting().create().toJson(j)); }
        catch (IOException e) { LogUtils.getLogger().warn("graficos.json nao gravado: {}", e.toString()); }
    }

    static void preset(int set) { for (var o : Opt.values()) o.value = o.sets[set]; save(); }

    /** Para os testes dirigidos: NOME nivel. */
    static String set(String name, int level) {
        var o = Opt.valueOf(name.toUpperCase(Locale.ROOT));
        o.value = Math.clamp(level, 0, o.steps.length - 1);
        return o.title + ": " + o.steps[o.value];
    }

    // ---- Tela -----------------------------------------------------------------------------------------------------

    static final class Page extends OptionsSubScreen {
        Page(Screen last) { super(last, Minecraft.getInstance().options, Component.literal("Gráficos do mod")); }

        private static OptionInstance<Integer> row(Opt o) {
            return new OptionInstance<>(o.title, v -> Tooltip.create(Component.literal(o.tip)), (name, v) -> Component.literal(o.steps[v]),
                new OptionInstance.Enum<>(IntStream.range(0, o.steps.length).boxed().toList(), Codec.INT), o.value, v -> o.value = v);
        }

        @Override protected void addOptions() {
            List<OptionInstance<?>> rows = new ArrayList<>();
            for (var o : Opt.values()) rows.add(row(o));
            rows.add(OptionInstance.createBoolean("Nuvens do mod com shader", v -> Tooltip.create(Component.literal("Troca as nuvens do pacote de shader pelas do mod.")),
                (name, v) -> Component.literal(v ? "Ligadas" : "Desligadas"), FbPackClouds.on(), v -> { if (v != FbPackClouds.on()) FbPackClouds.toggle(); }));
            list.addSmall(rows.toArray(OptionInstance[]::new));
        }

        @Override protected void addFooter() {
            var foot = layout.addToFooter(LinearLayout.horizontal().spacing(6));
            for (var k : FbProfile.Kind.values()) foot.addChild(Button.builder(Component.literal(k.title), b -> { preset(k.ordinal()); minecraft.setScreen(new Page(lastScreen)); })
                .width(64).tooltip(Tooltip.create(Component.literal("Usa os valores do conjunto " + k.title + " só nos efeitos do mod."))).build());
            foot.addChild(Button.builder(net.minecraft.network.chat.CommonComponents.GUI_DONE, b -> onClose()).width(100).build());
        }

        @Override public void removed() { save(); super.removed(); }
    }

    @SubscribeEvent static void button(ScreenEvent.Init.Post e) {
        if (e.getScreen() instanceof OptionsScreen s)
            e.addListener(Button.builder(Component.literal(s.width < 480 ? "Efeitos" : "Gráficos do mod"), b -> Minecraft.getInstance().setScreen(new Page(s))).bounds(6, 6, Math.clamp(s.width / 2 - 162, 60, 120), 20)
                .tooltip(Tooltip.create(Component.literal("Nuvens, aurora, estrelas cadentes, neblina e os outros efeitos do mod"))).build());
    }
}
