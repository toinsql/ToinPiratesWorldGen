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
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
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
    /** Nome, explicacao, valor em cada conjunto (Batata, Leve, Medio, Bonito) e os niveis, do mais leve para o mais bonito. */
    public enum Opt {
        NUVENS("Nuvens", "Até onde as nuvens do mod aparecem. Perto é mais leve.", 1, 1, 2, 3, "Desligadas", "Perto", "Médias", "Longe"),
        VOLUME("Forma das nuvens", "Quadradas são lisas como as do jogo, no lugar e na cor do clima: as mais leves. Simples usa blocos maiores cedo e tira o véu das bordas.", 0, 2, 2, 3, "Quadradas", "Simples", "Sem véu", "Completa"),
        VISTA("Vista ao longe", "Qualidade das ilhas, do mar e dos marcos além da distância de visão do jogo. Batata: formas simples e alcance curto. Baixa: mata simplificada. Média: vegetação completa. Alta: ladeiras e copas quase como as de verdade. Desligada tira tudo.", 1, 2, 3, 4, "Desligada", "Batata", "Baixa", "Média", "Alta"),
        AURORA("Aurora boreal", "Força das luzes no céu à noite. O evento acontece do mesmo jeito.", 2, 2, 2, 2, "Desligada", "Fraca", "Normal", "Forte"),
        CADENTES("Estrelas cadentes", "Riscos no céu nas noites de chuva de estrelas. A que cai no mundo sempre aparece.", 1, 1, 2, 2, "Desligadas", "Poucas", "Todas"),
        ARCO("Arco-íris", "Arco depois da chuva.", 1, 1, 1, 1, "Desligado", "Ligado"),
        CHUVA("Chuva ao longe", "Cortinas de chuva vistas de fora da tempestade.", 0, 0, 1, 1, "Desligada", "Ligada"),
        NEVOA("Neblina", "Neblina dos dias fechados. Fraca deixa ver mais longe.", 2, 2, 2, 2, "Desligada", "Fraca", "Normal"),
        MAR("Mar brilhante", "Brilho e faíscas do mar nas noites de plâncton.", 1, 1, 2, 2, "Desligado", "Só o brilho", "Completo"),
        FUMACA("Fumaça do vulcão", "Quantidade de rolos de fumaça no vulcão e na descida.", 0, 1, 2, 2, "Pouca", "Média", "Toda"),
        PEGADAS("Pegadas", "Marcas de passos no chão.", 0, 1, 2, 2, "Desligadas", "Só perto", "Todas"),
        ITENS("Brilho dos itens", "Anel, feixe e nome nos itens caídos, e a estrela na mochila.", 1, 1, 1, 1, "Desligado", "Ligado"),
        PEDACOS("Blocos no ar", "Pedaços do chão que voam nos golpes da Divindade.", 1, 1, 2, 2, "Desligados", "Poucos", "Todos"),
        TREMOR("Tremor da tela", "Força do tremor nas pancadas e explosões.", 3, 3, 3, 3, "Desligado", "Fraco", "Médio", "Normal"),
        CLAROES("Clarões", "Força dos clarões que cobrem a tela.", 2, 2, 2, 2, "Mínimos", "Fracos", "Normais"),
        PAINEL("Painel do jogo", "Barra de itens, vida, bússola e textos. Suave refaz um quadro sim e outro não quando o jogo pesa, sem diferença para o olho. Aliviado refaz nove vezes por segundo. A mira é sempre na hora.", 0, 1, 1, 2, "Aliviado", "Suave", "A cada quadro"),
        BRACOS("Braços na primeira pessoa", "Animados são os braços do Punchy, com balanço, física e poses próprias. Simples são os do jogo, mais leves.", 0, 1, 1, 1, "Simples", "Animados"),
        GUARDA("Guarda dos 60 quadros", "Quando o jogo pesa, espalha o trabalho do mar, das velas e das partículas entre os quadros. Com folga não muda nada.", 1, 1, 1, 1, "Desligada", "Ligada"),
        MINIMO("Mínimo de 30 quadros", "Se nem assim o jogo chega a 30 quadros, diminui por um tempo nuvens, vista ao longe, mar e, por último, a distância de visão. Com folga tudo volta sozinho.", 1, 1, 1, 1, "Desligado", "Ligado"),
        RESOLUCAO("Resolução do mundo", "Automática desenha o mundo um pouco menor só enquanto o vídeo não dá conta. Letras e menus ficam sempre nítidos.", 0, 0, 0, 0, "Automática", "Sempre cheia");

        final String title, tip;
        final int[] sets;
        final String[] steps;
        int value;
        Opt(String title, String tip, int bare, int light, int mid, int rich, String... steps) { this.title = title; this.tip = tip; sets = new int[]{bare, light, mid, rich}; this.steps = steps; value = rich; }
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
            // Antes a vista tinha so Perto e Longe: quem desligou continua sem ela, os outros ficam no nivel parecido.
            if (j.has("vista") && !j.has(key(Opt.VISTA))) Opt.VISTA.value = new int[]{0, 2, 3}[Math.clamp(j.get("vista").getAsInt(), 0, 2)];
            // Antes a forma comecava na Simples; as quadradas entraram embaixo dela.
            if (j.has("volume") && !j.has(key(Opt.VOLUME))) Opt.VOLUME.value = Math.clamp(j.get("volume").getAsInt() + 1, 1, 3);
            for (var o : Opt.values()) { var k = key(o); if (j.has(k)) o.value = Math.clamp(j.get(k).getAsInt(), 0, o.steps.length - 1); }
        } catch (IOException | RuntimeException e) { LogUtils.getLogger().warn("graficos.json ilegivel, valem os valores de fabrica: {}", e.toString()); }
    }

    private static String key(Opt o) { return o == Opt.VISTA ? "vista_qualidade" : o == Opt.VOLUME ? "nuvens_forma" : o.name().toLowerCase(Locale.ROOT); }

    static void save() {
        var j = new JsonObject();
        for (var o : Opt.values()) j.addProperty(key(o), o.value);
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

    /** Tamanho das figuras dos navios quando a tela abriu; -2 fora dela. */
    private static int began = -2;

    static final class Page extends OptionsSubScreen {
        Page(Screen last) { super(last, Minecraft.getInstance().options, Component.literal("Gráficos do mod")); }

        private static OptionInstance<Integer> row(String title, String tip, String[] steps, int now, java.util.function.IntConsumer put) {
            return new OptionInstance<>(title, v -> Tooltip.create(Component.literal(tip)), (name, v) -> Component.literal(steps[v]),
                new OptionInstance.Enum<>(IntStream.range(0, steps.length).boxed().toList(), Codec.INT), now, put::accept);
        }

        private void part(String title, List<OptionInstance<?>> rows) {
            if (rows.isEmpty()) return;
            list.addSmall(new StringWidget(310, 20, Component.literal(title).withStyle(ChatFormatting.GOLD), font), null);
            list.addSmall(rows.toArray(OptionInstance[]::new));
        }

        private static List<OptionInstance<?>> rows(Opt... of) {
            var rows = new ArrayList<OptionInstance<?>>();
            for (var o : of) rows.add(row(o.title, o.tip, o.steps, o.value, v -> o.value = v));
            return rows;
        }

        @Override protected void addOptions() {
            var sky = rows(Opt.NUVENS, Opt.VOLUME, Opt.VISTA, Opt.AURORA, Opt.CADENTES, Opt.ARCO, Opt.CHUVA, Opt.NEVOA);
            sky.add(OptionInstance.createBoolean("Nuvens com shader", v -> Tooltip.create(Component.literal("Troca as nuvens do pacote de shader pelas do mod.")),
                (name, v) -> Component.literal(v ? "Ligadas" : "Desligadas"), FbPackClouds.on(), v -> { if (v != FbPackClouds.on()) FbPackClouds.toggle(); }));
            part("Céu e nuvens", sky);
            var sea = rows(Opt.MAR);
            for (var o : FbSea.open()) sea.add(row(o.title, o.tip, o.steps, FbSea.get(o), v -> FbSea.set(o, v)));
            if (began == -2) began = FbSea.get(FbSea.Opt.TEXTURAS);
            part("Mar e navios", sea);
            part("Efeitos", rows(Opt.FUMACA, Opt.PEGADAS, Opt.ITENS, Opt.PEDACOS, Opt.TREMOR, Opt.CLAROES));
            part("Desempenho", rows(Opt.PAINEL, Opt.BRACOS, Opt.GUARDA, Opt.MINIMO, Opt.RESOLUCAO));
            list.addSmall(Button.builder(Component.literal("Escolher tudo pelo meu PC"), b -> { FbProfile.apply(FbProfile.fit()); minecraft.setScreen(new Page(lastScreen)); })
                .tooltip(Tooltip.create(Component.literal("Olha a memória e o vídeo deste computador e põe o conjunto que cabe nele, também nas opções do jogo."))).width(150).build(), null);
        }

        @Override protected void addFooter() {
            var foot = layout.addToFooter(LinearLayout.horizontal().spacing(5));
            for (var k : FbProfile.Kind.values()) foot.addChild(Button.builder(Component.literal(k.title), b -> { preset(k.ordinal()); FbSea.apply(k); minecraft.setScreen(new Page(lastScreen)); })
                .width(52).tooltip(Tooltip.create(Component.literal("Põe o conjunto " + k.title + " nesta tela inteira. As opções de vídeo do jogo ficam como estão."))).build());
            foot.addChild(Button.builder(net.minecraft.network.chat.CommonComponents.GUI_DONE, b -> onClose()).width(80).build());
        }

        @Override public void removed() {
            save();
            super.removed();
        }

        @Override public void onClose() {
            super.onClose();
            // No Sable Seas antigo as figuras so mudam de tamanho quando o jogo le tudo de novo.
            if (began != FbSea.get(FbSea.Opt.TEXTURAS) && !FbSea.redraws()) minecraft.reloadResourcePacks();
            began = -2;
        }
    }

    @SubscribeEvent static void button(ScreenEvent.Init.Post e) {
        if (e.getScreen() instanceof OptionsScreen s)
            e.addListener(Button.builder(Component.literal(s.width < 480 ? "Gráficos" : "Gráficos do mod"), b -> Minecraft.getInstance().setScreen(new Page(s))).bounds(6, 6, Math.clamp(s.width / 2 - 162, 60, 120), 20)
                .tooltip(Tooltip.create(Component.literal("Nuvens, mar, navios, neblina e os outros efeitos, do mais leve ao mais bonito"))).build());
    }
}
