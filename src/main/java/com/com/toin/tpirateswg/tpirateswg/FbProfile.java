package com.com.toin.tpirateswg.tpirateswg;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

/** Quatro conjuntos de opcoes de video. O primeiro sai sozinho na primeira abertura do pacote, pelo video e pela memoria do PC; depois quem manda e a pessoa. */
public final class FbProfile {
    enum Kind {
        BATATA("Batata", 6, 5, 0, .5, false, ParticleStatus.MINIMAL, GraphicsStatus.FAST, "FRACO"),
        LEVE("Leve", 8, 5, 1, .75, false, ParticleStatus.DECREASED, GraphicsStatus.FAST, "FRACO"),
        MEDIO("Médio", 8, 5, 1, .85, true, ParticleStatus.ALL, GraphicsStatus.FANCY, "MEDIO"),
        BONITO("Bonito", 12, 8, 3, 1, true, ParticleStatus.ALL, GraphicsStatus.FANCY, "BONITO");
        final String title; final int far, live, blend; final double bodies; final boolean shadows; final ParticleStatus dust; final GraphicsStatus look; final String sea;
        Kind(String title, int far, int live, int blend, double bodies, boolean shadows, ParticleStatus dust, GraphicsStatus look, String sea) {
            this.title = title; this.far = far; this.live = live; this.blend = blend; this.bodies = bodies; this.shadows = shadows; this.dust = dust; this.look = look; this.sea = sea;
        }
    }

    private static boolean fresh;
    private static Kind mine;
    /** Versao dos conjuntos que ja valeu nesta pasta. Na 1 o nivel antigo do mar passava por cima dos perfis do Sable Seas; na 2 o Medio via 10 chunks e nao cabia em video integrado; na 3 o Batata tinha nuvem de volume. */
    private static final int EDITION = 4;
    private static int was = EDITION;
    private static boolean stale;
    /** Igual em todos os conjuntos: trocar este numero faz o jogo ler todas as texturas de novo, e as copias pequenas ate aliviam o video. */
    private static final int MIP = 4;
    /** Escolhido no botao, mas ainda nao posto: quem passa pelos conjuntos procurando o seu nao paga cada um deles. */
    private static Kind next;
    private static long ripe;

    private FbProfile() {}

    private static Path file() { return FMLPaths.GAMEDIR.get().resolve("floodborn").resolve("perfil.txt"); }

    /** Antes de o jogo gravar as opcoes dele: pasta nova e a que ainda tem so as poucas linhas que vem no pacote. */
    static void register() {
        try {
            if (Files.exists(file())) { var a = Files.readString(file()).strip().split("\\s+"); mine = Kind.valueOf(a[0].toUpperCase(Locale.ROOT)); was = a.length < 2 ? 1 : Integer.parseInt(a[1]); stale = was < EDITION; }
            else { var o = FMLPaths.GAMEDIR.get().resolve("options.txt"); fresh = !Files.exists(o) || Files.readAllLines(o).size() < 20; }
        } catch (Exception e) { com.mojang.logging.LogUtils.getLogger().warn("Perfil de video: {}", e.toString()); }
        // Os conjuntos Batata e Leve gravavam 2. Aqui as texturas ainda nao foram lidas, entao subir nao custa uma segunda leitura.
        try { var o = Minecraft.getInstance().options; if (fresh || (mine == Kind.BATATA || mine == Kind.LEVE) && o.mipmapLevels().get() == 2) o.mipmapLevels().set(MIP); }
        catch (RuntimeException e) { com.mojang.logging.LogUtils.getLogger().warn("Texturas de longe ficam como estao: {}", e.toString()); }
        FbGraphics.load(mine == null ? -1 : mine.ordinal());
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.register(FbProfile.class);
    }

    @SubscribeEvent static void first(ClientTickEvent.Post e) {
        var mc = Minecraft.getInstance();
        if (next != null && (System.nanoTime() > ripe || !(mc.screen instanceof OptionsScreen))) { var k = next; next = null; if (k != mine) apply(k); }
        if (!fresh && !stale || mc.getOverlay() != null || mc.screen == null) return;
        if (fresh) apply(fit()); else renew(mc);
        fresh = stale = false;
    }

    /** Quem ja tinha um conjunto recebe o mar certo dele. So passa ao Batata o PC que e dele e que nunca mexeu nas opcoes do Leve. */
    private static void renew(Minecraft mc) {
        var o = mc.options; var k = Kind.LEVE;
        // O Medio ficou mais leve. So muda quem nunca mexeu nas opcoes que ele escreveu.
        if (was < 3 && mine == Kind.MEDIO && o.renderDistance().get() == 10 && o.simulationDistance().get() == 6 && o.biomeBlendRadius().get() == 2 && o.particles().get() == ParticleStatus.ALL) {
            apply(Kind.MEDIO);
            net.minecraft.client.gui.components.toasts.SystemToast.add(mc.getToasts(), net.minecraft.client.gui.components.toasts.SystemToast.SystemToastId.PERIODIC_NOTIFICATION, Component.literal("Desempenho: Médio"), Component.literal("Ficou mais leve. Troque em Opções."));
            return;
        }
        if (mine == Kind.BATATA) {
            // So reescreve tudo para quem nunca mexeu; nos outros entram apenas as nuvens quadradas.
            var b = Kind.BATATA;
            if (o.renderDistance().get() == b.far && o.simulationDistance().get() == b.live && o.biomeBlendRadius().get() == b.blend && o.particles().get() == b.dust) apply(b);
            else { FbGraphics.set("VOLUME", 0); FbGraphics.save(); write(); }
            net.minecraft.client.gui.components.toasts.SystemToast.add(mc.getToasts(), net.minecraft.client.gui.components.toasts.SystemToast.SystemToastId.PERIODIC_NOTIFICATION, Component.literal("Desempenho: Batata"), Component.literal("Ficou bem mais leve, com nuvens quadradas."));
            return;
        }
        if (was >= 3) { write(); return; }
        boolean same = mine == k && o.renderDistance().get() == k.far && o.simulationDistance().get() == k.live && o.biomeBlendRadius().get() == k.blend && o.particles().get() == k.dust && o.graphicsMode().get() == k.look;
        if (was < 2 && same && fit() == Kind.BATATA) {
            apply(Kind.BATATA);
            net.minecraft.client.gui.components.toasts.SystemToast.add(mc.getToasts(), net.minecraft.client.gui.components.toasts.SystemToast.SystemToastId.PERIODIC_NOTIFICATION, Component.literal("Desempenho: Batata"), Component.literal("Mais leve para este PC. Troque em Opções."));
            return;
        }
        // O nivel antigo do mar so sai do caminho se ainda for o que o conjunto antigo escreveu.
        if (was < 2) try { if (FbSea.old().equals(mine == Kind.LEVE ? "MEDIUM" : "HIGH")) FbSea.apply(mine); }
        catch (ReflectiveOperationException | RuntimeException | LinkageError t) { com.mojang.logging.LogUtils.getLogger().warn("Nivel do mar: {}", t.toString()); }
        write();
    }

    static Kind fit() { return fit(memory(), com.mojang.blaze3d.platform.GlUtil.getRenderer()); }

    static long memory() { return ((com.sun.management.OperatingSystemMXBean) java.lang.management.ManagementFactory.getOperatingSystemMXBean()).getTotalMemorySize() >> 20; }

    /** PC de 8 GB sem placa propria e Batata; ate 12 GB e sempre Leve. Com mais, video integrado fica no Medio e placa propria no Bonito. */
    static Kind fit(long megas, String card) {
        if (megas < 9_300 && !own(card)) return Kind.BATATA;
        if (megas < 12_500) return Kind.LEVE;
        return own(card) ? Kind.BONITO : Kind.MEDIO;
    }

    /** Placa de video propria, e nao o video que vem dentro do processador. */
    public static boolean own(String card) {
        var c = card.toLowerCase(Locale.ROOT);
        return c.contains("geforce") || c.contains("rtx") || c.contains("gtx") || c.contains("quadro") || c.contains("radeon rx") || c.contains("radeon pro") || c.contains("arc(tm) a") || c.contains("arc(tm) b") || c.contains("arc a") || c.contains("arc b");
    }

    static void apply(Kind k) {
        var mc = Minecraft.getInstance(); var o = mc.options;
        long began = System.nanoTime();
        // As folhas ja montadas no terreno so mudam quando ele e refeito, e o jogo so o refaz sozinho quando a distancia muda.
        boolean leaves = o.graphicsMode().get() != k.look;
        mine = k; next = null;
        o.renderDistance().set(k.far); o.simulationDistance().set(k.live); o.biomeBlendRadius().set(k.blend);
        o.entityDistanceScaling().set(k.bodies); o.entityShadows().set(k.shadows); o.particles().set(k.dust); o.graphicsMode().set(k.look);
        // Quem desligou ou mudou por conta propria passa a ter o de todos na proxima abertura, sem reler nada agora.
        o.mipmapLevels().set(MIP);
        o.save();
        FbGraphics.preset(k.ordinal());
        FbSea.apply(k);
        if (leaves && mc.level != null) mc.levelRenderer.allChanged();
        if (k == Kind.BATATA) plain();
        write();
        com.mojang.logging.LogUtils.getLogger().info("Perfil de video: {} em {} ms", k.title, (System.nanoTime() - began) / 1_000_000);
    }

    private static void write() {
        try { Files.createDirectories(file().getParent()); Files.writeString(file(), mine.name().toLowerCase(Locale.ROOT) + " " + EDITION); } catch (java.io.IOException e) { com.mojang.logging.LogUtils.getLogger().warn("Perfil de video nao gravou: {}", e.toString()); }
    }

    /** No Batata o shader sai: nenhum cabe em video integrado com 8 GB. */
    private static void plain() {
        if (!net.neoforged.fml.ModList.get().isLoaded("iris")) return;
        try {
            var type = Class.forName("net.irisshaders.iris.api.v0.IrisApi"); var config = type.getMethod("getConfig").invoke(type.getMethod("getInstance").invoke(null));
            var c = Class.forName("net.irisshaders.iris.api.v0.IrisApiConfig");
            if ((boolean) c.getMethod("areShadersEnabled").invoke(config)) c.getMethod("setShadersEnabledAndApply", boolean.class).invoke(config, false);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) { com.mojang.logging.LogUtils.getLogger().warn("Shader fica como esta: {}", e.toString()); }
    }

    static boolean bare() { return mine == Kind.BATATA; }

    static String title() { return mine == null ? "sem conjunto" : mine.title; }

    @SubscribeEvent static void button(ScreenEvent.Init.Post e) {
        if (!(e.getScreen() instanceof OptionsScreen s)) return;
        e.addListener(CycleButton.<Kind>builder(k -> Component.literal(k.title)).withValues(Kind.values()).withInitialValue(next != null ? next : mine == null ? Kind.MEDIO : mine)
            .withTooltip(k -> Tooltip.create(Component.literal(switch (k) { case BATATA -> "Notebook de 8 GB sem placa de vídeo. Desliga os shaders"; case LEVE -> "Vídeo integrado mais novo ou PC de 12 GB"; case MEDIO -> "Meio-termo"; case BONITO -> "Placa de vídeo própria. Aqui cabem os shaders"; })))
            .create(s.width - 126, 6, 120, 20, Component.literal("Desempenho"), (b, k) -> { next = k; ripe = System.nanoTime() + 600_000_000L; }));
    }
}
