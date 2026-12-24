package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Nuvens do FLOODBORN tambem com shader: desliga as do pacote (uma opcao dele mesmo) e desenha as nossas por cima da imagem pronta. */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
public final class FbPackClouds {
    /** Como cada pacote desliga as proprias nuvens. Vale para qualquer pacote que use o mesmo nome. */
    private static final Map<String, List<String>> OFF = new LinkedHashMap<>();
    static {
        OFF.put("V_CLOUDS", List.of("-1", "0"));
        OFF.put("CLOUDS", List.of("0", "off", "OFF", "false"));
        OFF.put("CLOUD_STYLE", List.of("0", "-1"));
        OFF.put("CLOUD_STYLE_DEFINE", List.of("0", "-1"));
        OFF.put("WORLD0_CLOUDS", List.of("0"));
        OFF.put("WORLD999_CLOUDS", List.of("0"));
        for (var s : new String[]{"VOLUMETRIC_CLOUDS", "CLOUDS_CUMULUS", "CLOUDS_CUMULUS_CONGESTUS", "CLOUDS_CUMULONIMBUS", "CLOUDS_ALTOCUMULUS", "CLOUDS_CIRRUS", "CLOUD_SHADOWS", "GBUFFER_CLOUDS", "CLOUD_REFLECTION"}) OFF.put(s, List.of("false", "0"));
    }
    private static JsonObject saved;
    private static String ready = "";
    private static int wait;

    private FbPackClouds() {}

    private static Path file() { return FbMenu.folder().resolve("nuvens.json"); }

    private static JsonObject saved() {
        if (saved != null) return saved;
        saved = new JsonObject();
        try { if (Files.exists(file())) saved = JsonParser.parseString(Files.readString(file())).getAsJsonObject(); } catch (IOException | RuntimeException e) { LogUtils.getLogger().warn("nuvens.json ilegivel: {}", e.toString()); }
        if (!saved.has("ligado")) saved.addProperty("ligado", true);
        if (!saved.has("pacotes")) saved.add("pacotes", new JsonObject());
        return saved;
    }

    private static void write() {
        try { Files.createDirectories(file().getParent()); Files.writeString(file(), new GsonBuilder().setPrettyPrinting().create().toJson(saved())); }
        catch (IOException e) { LogUtils.getLogger().warn("nuvens.json nao gravado: {}", e.toString()); }
    }

    static boolean on() { return saved().get("ligado").getAsBoolean(); }
    /** O pacote atual ja esta sem as nuvens dele. */
    static boolean active() { return on() && !ready.isEmpty(); }

    static void toggle() { saved().addProperty("ligado", !on()); write(); ready = ""; wait = 0; }

    @SubscribeEvent static void tick(ClientTickEvent.Post e) {
        if (--wait > 0) return;
        wait = 20;
        var mc = Minecraft.getInstance();
        if (mc.level == null || !SmpClimate.rules(mc.level) || !SmpLodClient.shaderpack()) { ready = ""; return; }
        try { Pack.look(); } catch (Throwable t) { if (!ready.equals("?")) LogUtils.getLogger().warn("Nuvens do pacote de shader: {}", t.toString()); ready = "?"; }
    }

    /** Conversa com o Iris por reflexao: ele e opcional. */
    private static final class Pack {
        private static final Class<?> IRIS = iris();
        private static Class<?> iris() { try { return Class.forName("net.irisshaders.iris.Iris"); } catch (ClassNotFoundException e) { throw new IllegalStateException(e); } }
        private static Object get(Object on, String name) throws ReflectiveOperationException { var m = on.getClass().getMethod(name); m.setAccessible(true); return m.invoke(on); }

        @SuppressWarnings("unchecked")
        static void look() throws ReflectiveOperationException {
            String name = (String) IRIS.getMethod("getCurrentPackName").invoke(null);
            if (name.equals(ready)) return;
            var packs = saved().getAsJsonObject("pacotes");
            boolean want = on(), done = packs.has(name);
            if (want == done) { ready = want ? name : ""; return; }
            var pack = ((Optional<Object>) IRIS.getMethod("getCurrentPack").invoke(null)).orElse(null);
            if (pack == null) return;
            var queue = (Map<String, String>) IRIS.getMethod("getShaderPackOptionQueue").invoke(null);
            if (want) {
                var options = get(pack, "getShaderPackOptions");
                var set = get(options, "getOptionSet");
                var values = get(options, "getOptionValues");
                var flags = (Map<String, Object>) get(set, "getBooleanOptions");
                var texts = (Map<String, Object>) get(set, "getStringOptions");
                var before = new JsonObject();
                for (var o : OFF.entrySet()) {
                    String k = o.getKey();
                    if (flags.containsKey(k)) { before.addProperty(k, String.valueOf(values.getClass().getMethod("getBooleanValueOrDefault", String.class).invoke(values, k))); queue.put(k, "false"); }
                    else if (texts.containsKey(k)) {
                        var allowed = (List<String>) get(get(texts.get(k), "getOption"), "getAllowedValues");
                        var off = o.getValue().stream().filter(allowed::contains).findFirst();
                        if (off.isPresent()) { before.addProperty(k, String.valueOf(values.getClass().getMethod("getStringValueOrDefault", String.class).invoke(values, k))); queue.put(k, off.get()); }
                    }
                }
                packs.add(name, before);
                LogUtils.getLogger().info("Nuvens do FLOODBORN no pacote {}: {}", name, before.keySet());
            } else {
                for (var o : packs.getAsJsonObject(name).entrySet()) queue.put(o.getKey(), o.getValue().getAsString());
                packs.remove(name);
            }
            write();
            ready = want ? name : "";
            if (!queue.isEmpty()) IRIS.getMethod("reload").invoke(null);
        }
    }

    /** Com pacote a imagem so fica pronta no fim; a profundidade do mundo continua la, entao montanha e navio cobrem a nuvem. */
    @SubscribeEvent(priority = EventPriority.LOWEST) static void render(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL || !active() || !SmpLodClient.shaderpack()) return;
        var mc = Minecraft.getInstance();
        var eye = e.getCamera().getPosition();
        if (mc.level == null || eye.x < -47000 || mc.options.getCloudsType() == net.minecraft.client.CloudStatus.OFF || e.getCamera().getFluidInCamera() != net.minecraft.world.level.material.FogType.NONE) return;
        mc.getMainRenderTarget().bindWrite(true); // alguns pacotes deixam a area de desenho no tamanho de um mapa interno
        FbClouds.draw(mc.level, e.getModelViewMatrix(), e.getProjectionMatrix(), e.getPartialTick().getGameTimeDeltaPartialTick(false), eye.x, eye.y, eye.z, false, 1 - SmpVolcanoSmokeClient.strength());
    }
}
