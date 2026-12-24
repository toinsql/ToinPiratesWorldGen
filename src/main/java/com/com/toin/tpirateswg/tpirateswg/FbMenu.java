package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

/** Abertura do FLOODBORN: o endereco do servidor, o horizonte guardado da ultima visita e o fundo pintado. */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
final class FbMenu {
    static final String NAME = "FLOODBORN", MOTTO = "A Nova Era dos Piratas", WORLD = "FLOODBORN";
    private static ShaderInstance shader, below;
    /** O navio de blocos do menu, desenhado a parte para o mar poder refleti-lo. */
    private static final java.util.Map<String, java.util.Optional<FbPortScreen.Hull>> SHIPS = new java.util.HashMap<>();
    private static com.mojang.blaze3d.pipeline.TextureTarget frame;
    private static com.mojang.blaze3d.pipeline.TextureTarget sheet, deck, echo;
    /** Visto de tras, em tres quartos: a proa vai para longe e para a esquerda, rumo a ilha. O destino fica sempre a frente. */
    static float TURN = -162;
    /** So para teste: forca a noite (0) ou a tarde (1). */
    static int force = -1;
    private static final int SW = 1280, SH = 1080, ROW = 860;
    private static final long BORN = System.nanoTime();
    /** Quem segura Shift ao abrir o menu ve o do jogo, para mexer em mundos antigos. */
    private static boolean plain;

    private FbMenu() {}

    // ---- Configuracao --------------------------------------------------------------------------------------------------

    static Path folder() { return FMLPaths.CONFIGDIR.get().resolve(tpirateswg.MODID); }

    /** config/tpirateswg/floodborn.json. Com "servidor" vazio, o botao comeca um mundo novo. */
    static JsonObject config() {
        var file = folder().resolve("floodborn.json");
        var out = new JsonObject();
        out.addProperty("servidor", "");
        out.addProperty("senha", true);
        try {
            if (Files.exists(file)) { for (var e : JsonParser.parseString(Files.readString(file)).getAsJsonObject().entrySet()) out.add(e.getKey(), e.getValue()); }
            else { Files.createDirectories(file.getParent()); Files.writeString(file, new GsonBuilder().setPrettyPrinting().create().toJson(out)); }
        } catch (IOException | RuntimeException e) { LogUtils.getLogger().warn("floodborn.json ilegivel: {}", e.toString()); }
        return out;
    }

    static String address() { return config().get("servidor").getAsString().trim(); }

    // ---- Ultimo horizonte visto --------------------------------------------------------------------------------------------

    private static Path memory() { return folder().resolve("horizonte.nbt"); }

    static FbPerson last() {
        var me = new FbPerson();
        try { if (Files.exists(memory())) me.d = NbtIo.readCompressed(memory(), NbtAccounter.create(1 << 20)); }
        catch (IOException | RuntimeException e) { me.d = new CompoundTag(); }
        return me;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST) static void logout(ClientPlayerNetworkEvent.LoggingOut e) {
        if (!FbPerson.mine.chosen()) return;
        try { Files.createDirectories(folder()); NbtIo.writeCompressed(FbPerson.mine.d.copy(), memory()); }
        catch (IOException x) { LogUtils.getLogger().warn("Horizonte nao guardado: {}", x.toString()); }
    }

    // ---- Telas trocadas ---------------------------------------------------------------------------------------------------------

    @SubscribeEvent static void open(ScreenEvent.Opening e) {
        var s = e.getNewScreen();
        if (s == null) return;
        if (s.getClass() == TitleScreen.class) {
            if (Screen.hasShiftDown() || plain) { plain = true; return; }
            e.setNewScreen(new FbMenuScreen());
        } else if (s.getClass() == PauseScreen.class && ((PauseScreen) s).showsPauseMenu() && Minecraft.getInstance().level != null && SmpClimate.CLIENT.on()) e.setNewScreen(new FbPauseScreen());
    }

    /** Nenhum botao de outro mod por cima do nosso desenho. */
    @SubscribeEvent(priority = EventPriority.LOWEST) static void built(ScreenEvent.Init.Post e) {
        if (e.getScreen() instanceof FbMenuScreen || e.getScreen() instanceof FbPauseScreen) for (var w : java.util.List.copyOf(e.getListenersList())) e.removeListener(w);
    }

    /** O servidor aceita conta sem Mojang; o aviso azul de mensagem sem assinatura apareceria em toda entrada. */
    @SubscribeEvent static void toast(net.neoforged.neoforge.client.event.ToastAddEvent e) {
        if (e.getToast() instanceof net.minecraft.client.gui.components.toasts.SystemToast t && t.getToken() == net.minecraft.client.gui.components.toasts.SystemToast.SystemToastId.UNSECURE_SERVER_WARNING) e.setCanceled(true);
    }

    private static boolean fitted;

    /** As telas foram desenhadas para 640 x 360. Janela pequena ou escala grande: a nossa tela usa a maior escala em que cabe, e a do jogo volta ao fechar. */
    @SubscribeEvent static void fit(net.neoforged.neoforge.client.event.RenderFrameEvent.Pre e) {
        var mc = Minecraft.getInstance();
        boolean ours = mc.screen != null && mc.screen.getClass().getPackage() == FbMenu.class.getPackage() && mc.screen.getClass().getSimpleName().startsWith("Fb");
        if (!ours && !fitted) return;
        var w = mc.getWindow();
        double normal = w.calculateScale(mc.options.guiScale().get(), mc.isEnforceUnicode()), want = normal;
        if (ours) {
            double most = Math.min(w.getWidth() / 600.0, w.getHeight() / 335.0);
            if (most < normal) want = most >= 2 ? Math.floor(most) : Math.max(.5, most);
        }
        fitted = want != normal;
        if (Math.abs(w.getGuiScale() - want) < .001) return;
        w.setGuiScale(want);
        if (mc.screen != null) mc.screen.resize(mc, w.getGuiScaledWidth(), w.getGuiScaledHeight());
    }

    static void vanilla() { plain = true; Minecraft.getInstance().setScreen(new TitleScreen()); plain = false; }

    // ---- Entrar -------------------------------------------------------------------------------------------------------------------

    static boolean saved() { return Minecraft.getInstance().getLevelSource().levelExists(WORLD); }

    static void enter(Screen from, boolean again) {
        var mc = Minecraft.getInstance();
        String ip = address();
        if (!ip.isEmpty()) {
            ConnectScreen.startConnecting(from, mc, ServerAddress.parseString(ip), new ServerData(NAME, ip, ServerData.Type.OTHER), false, null);
            return;
        }
        if (again) { mc.createWorldOpenFlows().openWorld(WORLD, () -> mc.setScreen(from)); return; }
        String name = WORLD;
        for (int n = 2; mc.getLevelSource().levelExists(name); n++) name = WORLD + " " + n;
        var preset = ResourceKey.create(Registries.WORLD_PRESET, ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "smp"));
        mc.createWorldOpenFlows().createFreshLevel(name, new LevelSettings(name, GameType.SURVIVAL, false, Difficulty.NORMAL, true, new GameRules(), WorldDataConfiguration.DEFAULT), WorldOptions.defaultWithRandomSeed(),
                r -> r.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(preset).value().createWorldDimensions(), from);
    }

    // ---- Desenho -------------------------------------------------------------------------------------------------------------------

    private static ShaderInstance horizon;
    private static String drawn, framed;
    private static float lit;
    private static long painted;
    private static final String[] HOURS = {"menu_mar_noite", "menu_mar"};

    /** O mar do menu acompanha o relogio de quem joga. */
    private static int clock() { if (force >= 0) return force; int h = java.time.LocalTime.now().getHour(); return h >= 20 || h < 5 ? 0 : 1; }

    static void backdrop(GuiGraphics g, double mx, double my, float light, float dark) {
        var mc = Minecraft.getInstance();
        int w = g.guiWidth(), h = g.guiHeight();
        if (shader == null) { g.fillGradient(0, 0, w, h, 0xFF101830, 0xFF7A3A40); return; }
        g.flush();
        float lx = (float) (mx / w * 2 - 1), ly = (float) (my / h * 2 - 1), wide = mc.getWindow().getWidth() / (float) mc.getWindow().getHeight();
        paint(mc.getMainRenderTarget(), null, clock(), .5f + .2f * Math.min(wide, 2) / wide, 1, lx, ly, light, dark);
    }

    /** O quadro do livro. Sol de 0 (noite) a 1 (alto); o navio cresce junto. Devolve a textura, de cabeca para baixo como toda folha de desenho. */
    static int picture(float sun, String ship, float size) {
        if (horizon == null) return 0;
        if (frame == null) { frame = new com.mojang.blaze3d.pipeline.TextureTarget(696, 552, false, Minecraft.ON_OSX); frame.setFilterMode(org.lwjgl.opengl.GL11.GL_LINEAR); }
        // Trinta quadros por segundo bastam para uma pintura; entre um e outro o livro so mostra a mesma folha.
        long clock = System.nanoTime();
        if (ship.equals(framed) && sun == lit && clock - painted < 31_000_000L) return frame.getColorTextureId();
        framed = ship; lit = sun; painted = clock;
        boolean cut = org.lwjgl.opengl.GL11.glIsEnabled(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
        var box = new int[4];
        if (cut) { org.lwjgl.opengl.GL11.glGetIntegerv(org.lwjgl.opengl.GL11.GL_SCISSOR_BOX, box); RenderSystem.disableScissor(); }
        boolean afloat = sail(ship);
        frame.bindWrite(true);
        RenderSystem.disableDepthTest();
        RenderSystem.disableBlend();
        RenderSystem.setShader(() -> horizon);
        RenderSystem.setShaderTexture(0, ResourceLocation.withDefaultNamespace("textures/block/water_still.png"));
        if (afloat) RenderSystem.setShaderTexture(1, sheet.getColorTextureId());
        RenderSystem.setShaderTexture(3, ResourceLocation.withDefaultNamespace("textures/environment/sun.png"));
        horizon.safeGetUniform("Size").set((float) frame.width, (float) frame.height);
        horizon.safeGetUniform("Time").set((System.nanoTime() - BORN) / 1e9f);
        horizon.safeGetUniform("Rise").set(sun);
        horizon.safeGetUniform("Boat").set(Math.max(26, size * 42 + 5), size, afloat ? 1 : 0);
        screen();
        Minecraft.getInstance().getMainRenderTarget().bindWrite(true);
        if (cut) RenderSystem.enableScissor(box[0], box[1], box[2], box[3]);
        return frame.getColorTextureId();
    }

    private static void screen() {
        var b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        b.addVertex(-1, -1, 0); b.addVertex(1, -1, 0); b.addVertex(1, 1, 0); b.addVertex(-1, 1, 0);
        BufferUploader.drawWithShader(b.buildOrThrow());
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
    }

    private static void paint(com.mojang.blaze3d.pipeline.RenderTarget to, String name, float hour, float place, float size, float lx, float ly, float light, float dark) {
        float now = (System.nanoTime() - BORN) / 1e9f;
        boolean afloat = cruise(name, now, lx, ly);
        int h = net.minecraft.util.Mth.clamp((int) hour, 0, 1);
        float turn = h == 1 ? 0 : FbDraw.ease((hour - h - .38f) / .24f);
        to.bindWrite(true);
        RenderSystem.disableDepthTest();
        RenderSystem.disableBlend();
        RenderSystem.setShader(() -> shader);
        RenderSystem.setShaderTexture(0, FbDraw.art(HOURS[h]));
        if (afloat) { RenderSystem.setShaderTexture(1, deck.getColorTextureId()); RenderSystem.setShaderTexture(3, echo.getColorTextureId()); }
        RenderSystem.setShaderTexture(2, FbDraw.art(HOURS[Math.min(1, h + 1)]));
        shader.safeGetUniform("Size").set((float) to.width, (float) to.height);
        shader.safeGetUniform("Time").set(now);
        shader.safeGetUniform("Look").set(lx, ly);
        shader.safeGetUniform("Fade").set(light, dark, afloat ? 1 : 0);
        shader.safeGetUniform("Hour").set((float) h, turn);
        shader.safeGetUniform("Place").set(place, size);
        var b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        b.addVertex(-1, -1, 0); b.addVertex(1, -1, 0); b.addVertex(1, 1, 0); b.addVertex(-1, 1, 0);
        BufferUploader.drawWithShader(b.buildOrThrow());
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
    }

    /** O fundo da tela de morte: a superficie de verdade, vista de baixo, cada vez mais longe. */
    static void abyss(GuiGraphics g, float deep, float in) {
        if (below == null) { g.fillGradient(0, 0, g.guiWidth(), g.guiHeight(), SmpQuestHud.alpha(0x0C2C40, in), SmpQuestHud.alpha(0x01060C, in)); return; }
        g.flush();
        var w = Minecraft.getInstance().getWindow();
        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(() -> below);
        RenderSystem.setShaderTexture(0, FbDraw.art("fundo_mar"));
        below.safeGetUniform("Size").set((float) w.getWidth(), (float) w.getHeight());
        below.safeGetUniform("Time").set((System.nanoTime() - BORN) / 1e9f);
        below.safeGetUniform("Deep").set(deep, in);
        var b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        b.addVertex(-1, -1, 0); b.addVertex(1, -1, 0); b.addVertex(1, 1, 0); b.addVertex(-1, 1, 0);
        BufferUploader.drawWithShader(b.buildOrThrow());
    }

    private static java.util.Optional<FbPortScreen.Hull> build(String name) {
        try {
            var t = FbPort.menuShip(name.isEmpty() ? null : name);
            if (t != null) { var hull = new FbPortScreen.Hull(t); hull.sea = false; return java.util.Optional.of(hull); }
        } catch (Exception | LinkageError e) { LogUtils.getLogger().warn("Menu sem navio {}: {}", name, e.toString()); }
        return java.util.Optional.empty();
    }

    /** O navio de blocos e montado uma vez so e vira imagem. Dali em diante o menu custa o mesmo que mostrar uma foto. */
    private static boolean sail(String name) {
        var key = name == null ? "" : name;
        if (key.equals(drawn) && sheet != null) return true;
        var ship = SHIPS.computeIfAbsent(key, FbMenu::build).orElse(null);
        if (ship == null) return false;
        if (sheet == null) { sheet = new com.mojang.blaze3d.pipeline.TextureTarget(SW, SH, true, Minecraft.ON_OSX); sheet.setClearColor(0, 0, 0, 0); sheet.setFilterMode(org.lwjgl.opengl.GL11.GL_LINEAR); }
        sheet.clear(Minecraft.ON_OSX);
        sheet.bindWrite(true);
        RenderSystem.backupProjectionMatrix();
        float reach = SH / 2f / (float) Math.tan(Math.toRadians(13));
        RenderSystem.setProjectionMatrix(new org.joml.Matrix4f().setPerspective((float) Math.toRadians(26), SW / (float) SH, 50, 12000), com.mojang.blaze3d.vertex.VertexSorting.DISTANCE_TO_ORIGIN);
        var stack = RenderSystem.getModelViewStack();
        stack.pushMatrix();
        stack.identity().scale(1, -1, 1).translate(-SW / 2f, -SH / 2f, -(400 + reach));
        RenderSystem.applyModelViewMatrix();
        float wide = 1010, turn = 180 - ship.bow.toYRot() + 52;
        boolean ok = true;
        try { ship.draw(new com.mojang.blaze3d.vertex.PoseStack(), SW / 2f, ROW - ship.sink(wide), wide, turn, 5, 0, 1); }
        catch (RuntimeException e) { LogUtils.getLogger().warn("Navio do menu desligado", e); SHIPS.put(key, java.util.Optional.empty()); ok = false; }
        stack.popMatrix();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.restoreProjectionMatrix();
        drawn = ok ? key : null;
        return ok;
    }

    /** Distancia da camera e altura dela sobre o mar, em tamanhos de navio; foco em alturas de folha. */
    private static final float AWAY = 1.3f, FOCUS = 1.16f, RISE = .135f / 1.02f;

    /** O navio do menu e vivo: os blocos sao desenhados a cada quadro, de popa em tres quartos, subindo e descendo na onda. */
    private static String cruised;
    private static long sailed;
    private static float lookX, lookY;

    private static boolean cruise(String name, float time, float lx, float ly) {
        var key = name == null ? "" : name;
        var ship = SHIPS.computeIfAbsent(key, FbMenu::build).orElse(null);
        if (ship == null) return false;
        // O casco balanca devagar: trinta desenhos por segundo bastam, e a agua em volta segue solta. Com o rato andando o navio acompanha na hora.
        long beat = System.nanoTime();
        if (FbTune.menu && deck != null && key.equals(cruised) && beat - sailed < 31_000_000L && Math.abs(lx - lookX) + Math.abs(ly - lookY) < .004f) return true;
        if (deck == null) {
            deck = new com.mojang.blaze3d.pipeline.TextureTarget(SW, SH, true, Minecraft.ON_OSX); deck.setClearColor(0, 0, 0, 0); deck.setFilterMode(org.lwjgl.opengl.GL11.GL_LINEAR);
            echo = new com.mojang.blaze3d.pipeline.TextureTarget(SW / 2, SH / 2, true, Minecraft.ON_OSX); echo.setClearColor(0, 0, 0, 0); echo.setFilterMode(org.lwjgl.opengl.GL11.GL_LINEAR);
        }
        float size = ship.size(), away = size * AWAY, eye = away * RISE / FOCUS, near = size * .08f, far = size * 4;
        // O centro da folha nao e o centro do olhar: o horizonte da camera cai em cima do horizonte da foto.
        float row = 1 - ROW / (float) SH + RISE, k = near / FOCUS, half = SW / (float) SH / 2;
        var proj = new org.joml.Matrix4f().setFrustum(-half * k, half * k, -row * k, (1 - row) * k, near, far);
        float swell = org.joml.Math.sin(time * .74f), after = org.joml.Math.sin(time * .74f - 1.1f);
        var view = new org.joml.Matrix4f().translate(0, -eye, -away).rotateY((float) Math.toRadians(TURN + ship.bow.toYRot() + lx * 2.5f + .9f * Math.sin(time * .21)));
        var hull = new org.joml.Matrix4f(view).translate(0, size * .006f * swell, 0);
        // Arfada no eixo da proa, balanco no eixo do comprimento.
        var fore = ship.bow.step();
        hull.rotate((float) Math.toRadians(2.1 * after), new org.joml.Vector3f(-fore.z, 0, fore.x)).rotate((float) Math.toRadians(1.9 * Math.sin(time * .53 + .6)), fore);
        var stack = RenderSystem.getModelViewStack();
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(proj, com.mojang.blaze3d.vertex.VertexSorting.DISTANCE_TO_ORIGIN);
        stack.pushMatrix();
        stack.identity();
        RenderSystem.applyModelViewMatrix();
        boolean ok = true;
        try {
            deck.clear(Minecraft.ON_OSX);
            deck.bindWrite(true);
            // A lamina da agua entra so na profundidade: o que afunda some na linha certa, bloco por bloco.
            RenderSystem.enableDepthTest(); RenderSystem.depthMask(true); RenderSystem.disableCull(); RenderSystem.colorMask(false, false, false, false);
            RenderSystem.setShader(net.minecraft.client.renderer.GameRenderer::getPositionShader);
            var b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
            float w = size * 1.6f;
            b.addVertex(view, -w, 0, -w); b.addVertex(view, w, 0, -w); b.addVertex(view, w, 0, w); b.addVertex(view, -w, 0, w);
            BufferUploader.drawWithShader(b.buildOrThrow());
            RenderSystem.colorMask(true, true, true, true); RenderSystem.enableCull();
            ship.sail(hull, proj, time * 20, false);
            echo.clear(Minecraft.ON_OSX);
            echo.bindWrite(true);
            // No reflexo o corte e o contrario: a janela da camera comeca na agua, so entra o que esta embaixo dela.
            var sea = new org.joml.Matrix4f(view).invert().transpose().transform(new org.joml.Vector4f(0, -1, 0, 0));
            var cut = oblique(proj, sea);
            RenderSystem.setProjectionMatrix(cut, com.mojang.blaze3d.vertex.VertexSorting.DISTANCE_TO_ORIGIN);
            var under = new org.joml.Matrix4f(view).scale(1, -1, 1).mul(new org.joml.Matrix4f(view).invert().mul(hull)).scale(1, -1, 1);
            ship.sail(under, cut, time * 20, true);
        } catch (RuntimeException e) { LogUtils.getLogger().warn("Navio do menu desligado", e); SHIPS.put(key, java.util.Optional.empty()); ok = false; }
        RenderSystem.colorMask(true, true, true, true);
        stack.popMatrix();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.restoreProjectionMatrix();
        cruised = ok ? key : null; sailed = beat; lookX = lx; lookY = ly;
        return ok;
    }

    /** Troca o plano de perto da camera por um plano qualquer (Lengyel). */
    private static org.joml.Matrix4f oblique(org.joml.Matrix4f proj, org.joml.Vector4f plane) {
        var q = new org.joml.Vector4f((Math.signum(plane.x) + proj.m20()) / proj.m00(), (Math.signum(plane.y) + proj.m21()) / proj.m11(), -1, (1 + proj.m22()) / proj.m32());
        var c = new org.joml.Vector4f(plane).mul(2 / plane.dot(q));
        return new org.joml.Matrix4f(proj).m02(c.x).m12(c.y).m22(c.z + 1).m32(c.w);
    }

    static void logo(GuiGraphics g, float x, float y, float scale, float a) {
        FbDraw.text(g, NAME, FbDraw.PIRATE, x + 1.4f * scale, y + 1.6f * scale, 4 * scale, 0x1A0B10, .75f * a, false);
        FbDraw.text(g, NAME, FbDraw.PIRATE, x, y, 4 * scale, 0xFFE3A8, a, false);
        FbDraw.rect(g, x + 2, y + 41 * scale, x + 2 + 44 * scale, y + 41.8f * scale, SmpQuestHud.alpha(0xE9A65C, a));
        FbDraw.text(g, MOTTO, FbDraw.SLANT, x + 2, y + 46 * scale, 1.35f * scale, 0xF6D7B0, a, true);
    }

    /** Linha do menu: um losango que acende e o texto que anda um pouco para a frente. */
    static void item(GuiGraphics g, String s, float x, float y, float scale, float k, float a) {
        FbDraw.glow(g, x + 42, y + 7 * scale, 60, 0xE9863C, .30f * k * a);
        g.pose().pushPose();
        g.pose().translate(x + 4, y + 6.6f * scale, 0);
        g.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(45 + 90 * k));
        float r = 1.6f + 1.3f * k;
        FbDraw.rect(g, -r, -r, r, r, SmpQuestHud.alpha(FbFx.mix(0xB98A68, 0xFFD27A, k), a));
        g.pose().popPose();
        FbDraw.text(g, s, FbDraw.PIRATE, x + 13 + 5 * k, y, 1.5f * scale, FbFx.mix(0xF1DFC8, 0xFFD88A, k), a, true);
    }

    static void hover() { FbDraw.sound(SoundEvents.BOOK_PAGE_TURN, 1.5f, .25f); }
    static void press() { FbDraw.sound(SoundEvents.UI_BUTTON_CLICK.value(), .8f, .5f); }

    @EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    static final class Setup {
        @SubscribeEvent static void shaders(RegisterShadersEvent e) throws IOException {
            e.registerShader(new ShaderInstance(e.getResourceProvider(), ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "menu"), DefaultVertexFormat.POSITION), s -> shader = s);
            e.registerShader(new ShaderInstance(e.getResourceProvider(), ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "fundo"), DefaultVertexFormat.POSITION), s -> below = s);
            e.registerShader(new ShaderInstance(e.getResourceProvider(), ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "horizonte"), DefaultVertexFormat.POSITION), s -> { horizon = s; drawn = null; });
        }
    }
}
