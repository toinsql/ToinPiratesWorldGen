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
        // Kappa separa as nuvens baixas, altas e noturnas.
        for (var s : new String[]{"RSKY_SB_CloudVolume", "RSKY_SB_CirrocumulusCloud", "RSKY_SB_CirrusCloud",
                "RSKY_SB_NoctilucentCloud", "cloudShadowsEnabled", "cloudReflectionsToggle", "VOLUMETRIC_CLOUDS", "CLOUDS_CUMULUS", "CLOUDS_CUMULUS_CONGESTUS", "CLOUDS_CUMULONIMBUS", "CLOUDS_ALTOCUMULUS", "CLOUDS_CIRRUS", "CLOUD_SHADOWS", "GBUFFER_CLOUDS", "CLOUD_REFLECTION"}) OFF.put(s, List.of("false", "0"));
    }
    private static JsonObject saved;
    private static String ready = "";
    private static int wait;
    private static boolean failed;
    private static String pending = "";
    private static java.lang.ref.WeakReference<Object> checked = new java.lang.ref.WeakReference<>(null);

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

    private static boolean write() {
        try { Files.createDirectories(file().getParent()); Files.writeString(file(), new GsonBuilder().setPrettyPrinting().create().toJson(saved())); return true; }
        catch (IOException e) { LogUtils.getLogger().warn("nuvens.json nao gravado: {}", e.toString()); return false; }
    }

    static boolean on() { return saved().get("ligado").getAsBoolean(); }
    /** O pacote atual ja esta sem as nuvens dele. */
    static boolean active() { return on() && !ready.isEmpty(); }

    static void toggle() { saved().addProperty("ligado", !on()); write(); ready = pending = ""; checked.clear(); wait = 0; }

    @SubscribeEvent static void tick(ClientTickEvent.Post e) {
        var mc = Minecraft.getInstance();
        if (mc.level == null || !SmpLodClient.shaderpack()) { ready = pending = ""; checked.clear(); return; }
        if (--wait > 0) return;
        wait = 20;
        try {
            Pack.look(on() && SmpClimate.rules(mc.level) && FbGraphics.on(FbGraphics.Opt.NUVENS));
            failed = false;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError t) {
            ready = "";
            checked.clear();
            if (!failed) LogUtils.getLogger().warn("Nuvens do pacote de shader", t);
            failed = true;
        }
    }

    /** Conversa com o Iris por reflexao: ele e opcional. */
    private static final class Pack {
        private static final Class<?> IRIS = iris();
        private static Class<?> iris() { try { return Class.forName("net.irisshaders.iris.Iris"); } catch (ClassNotFoundException e) { throw new IllegalStateException(e); } }
        private static Object get(Object on, String name) throws ReflectiveOperationException { var m = on.getClass().getMethod(name); m.setAccessible(true); return m.invoke(on); }

        @SuppressWarnings("unchecked")
        static void look(boolean want) throws ReflectiveOperationException {
            var pack = ((Optional<Object>) IRIS.getMethod("getCurrentPack").invoke(null)).orElse(null);
            if (pack == null) { ready = pending = ""; checked.clear(); return; }
            if (checked.get() == pack && want == !ready.isEmpty()) return;
            ready = "";
            String name = (String) IRIS.getMethod("getCurrentPackName").invoke(null);
            var packs = saved().getAsJsonObject("pacotes");
            if (!want && !packs.has(name)) { checked = new java.lang.ref.WeakReference<>(pack); return; }
            var queue = (Map<String, String>) IRIS.getMethod("getShaderPackOptionQueue").invoke(null);
            if (!queue.isEmpty()) return; // o jogador ainda esta editando o pacote
            var options = get(pack, "getShaderPackOptions");
            var set = get(options, "getOptionSet");
            var values = get(options, "getOptionValues");
            var flags = (Map<String, Object>) get(set, "getBooleanOptions");
            var texts = (Map<String, Object>) get(set, "getStringOptions");
            var original = packs.getAsJsonObject(name);
            var before = original == null ? new JsonObject() : original.deepCopy();
            Map<String, String> changes = new LinkedHashMap<>();
            boolean clouds = false;
            for (var o : OFF.entrySet()) {
                String k = o.getKey(), off, current;
                List<String> allowed;
                if (flags.containsKey(k)) {
                    allowed = List.of("true", "false");
                    off = "false";
                    current = String.valueOf(values.getClass().getMethod("getBooleanValueOrDefault", String.class).invoke(values, k));
                } else if (texts.containsKey(k)) {
                    allowed = (List<String>) get(get(texts.get(k), "getOption"), "getAllowedValues");
                    off = o.getValue().stream().filter(allowed::contains).findFirst().orElse(null);
                    if (off == null) continue;
                    current = String.valueOf(values.getClass().getMethod("getStringValueOrDefault", String.class).invoke(values, k));
                } else continue;
                if (!k.toLowerCase(java.util.Locale.ROOT).matches(".*(shadow|reflection).*")) clouds = true;
                if (want && !current.equals(off)) {
                    before.addProperty(k, current);
                    changes.put(k, off);
                } else if (!want && current.equals(off) && before.has(k)) {
                    String old = before.get(k).getAsString();
                    if (allowed.contains(old) && !old.equals(current)) changes.put(k, old);
                }
            }
            if (want && !clouds) return;
            // Se o pacote ignorar uma opcao, nao recarregar o mundo em ciclo.
            String request = name + want + changes;
            if (!changes.isEmpty() && request.equals(pending)) return;
            pending = "";
            // Salvar antes da troca. Uma opcao sem suporte nunca autoriza duas camadas.
            if (want && !before.equals(original)) {
                packs.add(name, before);
                if (!write()) {
                    if (original == null) packs.remove(name); else packs.add(name, original);
                    return;
                }
            }
            if (!changes.isEmpty()) {
                pending = request;
                queue.putAll(changes);
                try { IRIS.getMethod("reload").invoke(null); }
                finally { changes.forEach((key, value) -> queue.remove(key, value)); }
                checked.clear();
                wait = 1;
                return;
            }
            if (!want && original != null) { packs.remove(name); write(); }
            checked = new java.lang.ref.WeakReference<>(pack);
            ready = want ? name : "";
            if (want) LogUtils.getLogger().info("Nuvens do FLOODBORN no pacote {}", name);
        }
    }

    /** Com pacote a imagem so fica pronta no fim; a profundidade do mundo continua la, entao montanha e navio cobrem a nuvem. */
    @SubscribeEvent(priority = EventPriority.LOWEST) static void render(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL || !active() || !SmpLodClient.shaderpack()) return;
        var mc = Minecraft.getInstance();
        var eye = e.getCamera().getPosition();
        // Iris overrides getCloudsType() to suppress vanilla clouds. Our separate layer
        // must read the player's actual setting, even when the pack declares clouds=off.
        FbClouds.drawn = 0;
        if (mc.level == null || eye.x < -47000 || mc.options.cloudStatus().get() == net.minecraft.client.CloudStatus.OFF || e.getCamera().getFluidInCamera() != net.minecraft.world.level.material.FogType.NONE) return;
        mc.getMainRenderTarget().bindWrite(true); // alguns pacotes deixam a area de desenho no tamanho de um mapa interno
        FbClouds.draw(mc.level, e.getModelViewMatrix(), e.getProjectionMatrix(), e.getPartialTick().getGameTimeDeltaPartialTick(false), eye.x, eye.y, eye.z, false, 1 - SmpVolcanoSmokeClient.strength());
    }
}
