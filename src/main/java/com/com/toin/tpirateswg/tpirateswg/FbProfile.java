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

/** Tres conjuntos de opcoes de video. O primeiro sai sozinho na primeira abertura do pacote, pelo video e pela memoria do PC; depois quem manda e a pessoa. */
public final class FbProfile {
    enum Kind {
        LEVE("Leve", 8, 5, 1, 2, .75, false, ParticleStatus.DECREASED, GraphicsStatus.FAST, "MEDIUM"),
        MEDIO("Médio", 10, 6, 2, 4, 1, true, ParticleStatus.ALL, GraphicsStatus.FANCY, "HIGH"),
        BONITO("Bonito", 12, 8, 3, 4, 1, true, ParticleStatus.ALL, GraphicsStatus.FANCY, "HIGH");
        final String title; final int far, live, blend, mip; final double bodies; final boolean shadows; final ParticleStatus dust; final GraphicsStatus look; final String sea;
        Kind(String title, int far, int live, int blend, int mip, double bodies, boolean shadows, ParticleStatus dust, GraphicsStatus look, String sea) {
            this.title = title; this.far = far; this.live = live; this.blend = blend; this.mip = mip; this.bodies = bodies; this.shadows = shadows; this.dust = dust; this.look = look; this.sea = sea;
        }
    }

    private static boolean fresh;
    private static Kind mine;

    private FbProfile() {}

    private static Path file() { return FMLPaths.GAMEDIR.get().resolve("floodborn").resolve("perfil.txt"); }

    /** Antes de o jogo gravar as opcoes dele: pasta nova e a que ainda tem so as poucas linhas que vem no pacote. */
    static void register() {
        try {
            if (Files.exists(file())) mine = Kind.valueOf(Files.readString(file()).strip().toUpperCase(Locale.ROOT));
            else { var o = FMLPaths.GAMEDIR.get().resolve("options.txt"); fresh = !Files.exists(o) || Files.readAllLines(o).size() < 20; }
        } catch (Exception e) { com.mojang.logging.LogUtils.getLogger().warn("Perfil de video: {}", e.toString()); }
        FbGraphics.load(mine == null ? -1 : mine.ordinal());
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.register(FbProfile.class);
    }

    @SubscribeEvent static void first(ClientTickEvent.Post e) {
        if (!fresh || Minecraft.getInstance().getOverlay() != null || Minecraft.getInstance().screen == null) return;
        fresh = false;
        apply(fit(memory(), com.mojang.blaze3d.platform.GlUtil.getRenderer()));
    }

    static long memory() { return ((com.sun.management.OperatingSystemMXBean) java.lang.management.ManagementFactory.getOperatingSystemMXBean()).getTotalMemorySize() >> 20; }

    /** Ate 12 GB e sempre Leve. Com mais, video integrado fica no Medio e placa propria no Bonito. */
    static Kind fit(long megas, String card) {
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
        mine = k;
        o.renderDistance().set(k.far); o.simulationDistance().set(k.live); o.biomeBlendRadius().set(k.blend);
        o.entityDistanceScaling().set(k.bodies); o.entityShadows().set(k.shadows); o.particles().set(k.dust); o.graphicsMode().set(k.look);
        boolean atlas = o.mipmapLevels().get() != k.mip;
        o.mipmapLevels().set(k.mip);
        if (atlas) { mc.updateMaxMipLevel(k.mip); mc.delayTextureReload(); }
        o.save();
        FbGraphics.preset(k.ordinal());
        sea(k.sea);
        try { Files.createDirectories(file().getParent()); Files.writeString(file(), k.name().toLowerCase(Locale.ROOT)); } catch (java.io.IOException e) { com.mojang.logging.LogUtils.getLogger().warn("Perfil de video nao gravou: {}", e.toString()); }
        com.mojang.logging.LogUtils.getLogger().info("Perfil de video: {}", k.title);
    }

    /** Alcance e detalhe das ondas, pelos niveis que o proprio Sable Seas oferece. */
    @SuppressWarnings({"unchecked", "rawtypes"}) static void sea(String level) {
        if (!net.neoforged.fml.ModList.get().isLoaded("sableseas")) return;
        try {
            var type = Class.forName("com.toin.piratesableseas.client.GraphicsPreset");
            for (var f : Class.forName("com.toin.piratesableseas.SableSeasConfig").getFields())
                if (f.get(null) instanceof net.neoforged.neoforge.common.ModConfigSpec.EnumValue v && v.getDefault().getClass() == type) { v.set(Enum.valueOf((Class) type, level)); v.save(); }
        } catch (Throwable t) { com.mojang.logging.LogUtils.getLogger().warn("Nivel do mar fica como esta: {}", t.toString()); }
    }

    @SubscribeEvent static void button(ScreenEvent.Init.Post e) {
        if (!(e.getScreen() instanceof OptionsScreen s)) return;
        e.addListener(CycleButton.<Kind>builder(k -> Component.literal(k.title)).withValues(Kind.values()).withInitialValue(mine == null ? Kind.MEDIO : mine)
            .withTooltip(k -> Tooltip.create(Component.literal(switch (k) { case LEVE -> "PC de 8 GB ou vídeo integrado"; case MEDIO -> "Meio-termo"; case BONITO -> "Placa de vídeo própria. Aqui cabem os shaders"; })))
            .create(s.width - 126, 6, 120, 20, Component.literal("Desempenho"), (b, k) -> apply(k)));
    }
}
