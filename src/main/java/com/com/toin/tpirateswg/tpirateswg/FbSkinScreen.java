package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.JsonObject;
import com.mojang.math.Axis;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

/** Escolha da pele: a da conta, uma da galeria do SMP ou um PNG qualquer. Vale para toda conta. */
final class FbSkinScreen extends Screen {
    private final Screen back;
    private final List<String> gallery = new ArrayList<>();
    private final JsonObject meta;
    private PlayerModel<?> wide, thin;
    private float age, turn = -24, roll, goal;
    private boolean drag, slim = FbSkinsClient.slim();
    private String said = "";
    private float saidAt = -999;
    private int over = -1;

    FbSkinScreen(Screen back) {
        super(Component.literal("Aparência"));
        this.back = back;
        meta = SmpGrades.read("npc_skins").getAsJsonObject("skins");
        gallery.addAll(meta.keySet());
    }

    @Override protected void init() {
        wide = new PlayerModel<>(minecraft.getEntityModels().bakeLayer(ModelLayers.PLAYER), false);
        thin = new PlayerModel<>(minecraft.getEntityModels().bakeLayer(ModelLayers.PLAYER_SLIM), true);
        wide.young = thin.young = false;
    }

    @Override public void onClose() { minecraft.setScreen(back); }
    @Override protected void renderBlurredBackground(float partial) {}

    private float s() { return Mth.clamp(Math.min(width / 480f, height / 270f), .7f, 1.6f); }
    private float gx() { return width * .44f; }
    private float gy() { return height * .20f; }
    private float gw() { return width - gx() - 18; }
    private float gh() { return height - gy() - 62 * s(); }
    private float cell() { return 27 * s(); }
    private int cols() { return Math.max(1, (int) (gw() / cell())); }
    private float most() { return Math.max(0, (float) Math.ceil(gallery.size() / (double) cols()) * cell() - gh()); }
    private ResourceLocation tex(String n) { return ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "textures/entity/npc/" + n + ".png"); }

    private String[] actions() { return new String[]{"Abrir um PNG", slim ? "Braço fino" : "Braço normal", "Usar a da conta", "Voltar"}; }
    private float ax(int i) { return gx() + i * (gw() / 4); }
    private float ay() { return height - 44 * s(); }

    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        age += partial;
        if (!drag) turn += partial * .5f;
        roll += (goal - roll) * Math.min(1, .35f * partial);
        float in = FbDraw.ease(age / 10), s = s();
        if (minecraft.level == null) FbMenu.backdrop(g, mx, my, .55f, 1); else FbDraw.rect(g, 0, 0, width, height, SmpQuestHud.alpha(0x080C16, .82f * in));
        FbDraw.rect(g, gx() - 10, 0, width, height, SmpQuestHud.alpha(0x0B0E1A, .55f * in));
        FbDraw.text(g, "Aparência", FbDraw.PIRATE, gx(), height * .06f, 2.1f * s, 0xFFE3A8, in, true);
        FbDraw.text(g, "Todos veem, em qualquer tipo de conta.", FbDraw.SLANT, gx() + 1, height * .06f + 23 * s, 1.05f * s, 0xE9CDAF, in, true);
        // A pessoa, de corpo inteiro, girando devagar.
        float px = gx() * .5f, py = height * .86f, size = height * .30f;
        FbDraw.glow(g, px, py - size * 1.1f, size * 1.3f, 0xF0A050, .32f * in);
        FbDraw.glow(g, px, py, size * .55f, 0x000000, .6f * in);
        body(g, FbSkinsClient.mine(), px, py, size);
        // Galeria.
        g.enableScissor((int) gx() - 2, (int) gy(), width, (int) (gy() + gh()));
        int now = -1;
        for (int i = 0; i < gallery.size(); i++) {
            float x = gx() + i % cols() * cell(), y = gy() + i / cols() * cell() - roll, f = 23 * s;
            if (y < gy() - cell() || y > gy() + gh()) continue;
            boolean hot = my >= gy() && my < gy() + gh() && FbDraw.over(mx, my, x, y, f, f);
            if (hot) now = i;
            FbDraw.rect(g, x - 1, y - 1, x + f + 1, y + f + 1, SmpQuestHud.alpha(hot ? 0xFFD27A : 0x5A4436, in));
            FbDraw.face(g, tex(gallery.get(i)), x, y, f);
        }
        g.disableScissor();
        if (now != over) { over = now; if (now >= 0) FbMenu.hover(); }
        if (most() > 0) { float k = gh() * gh() / (gh() + most()); FbDraw.rect(g, width - 8, gy() + (gh() - k) * roll / most(), width - 6, gy() + (gh() - k) * roll / most() + k, SmpQuestHud.alpha(0xE9C78E, .7f * in)); }
        var a = actions();
        for (int i = 0; i < a.length; i++) {
            boolean hot = FbDraw.over(mx, my, ax(i), ay(), gw() / 4 - 6, 18 * s);
            FbDraw.rect(g, ax(i), ay(), ax(i) + gw() / 4 - 6, ay() + 18 * s, SmpQuestHud.alpha(hot ? 0x7A4A26 : 0x2A2028, .92f * in));
            FbDraw.rect(g, ax(i), ay(), ax(i) + gw() / 4 - 6, ay() + 1, SmpQuestHud.alpha(hot ? 0xFFD27A : 0x8A6A4A, in));
            FbDraw.fit(g, a[i], FbDraw.PIRATE, ax(i) + gw() / 8 - 3, ay() + 5.5f * s, .82f * s, gw() / 4 - 12, hot ? 0xFFE3A8 : 0xF1DFC8, in, true);
        }
        float left = 1 - (age - saidAt) / 70;
        FbDraw.text(g, left > 0 ? said : "Também dá para arrastar o arquivo para dentro da janela.", FbDraw.BOOK, gx(), height - 18 * s, .95f * s, left > 0 ? 0xFFD27A : 0xBFA88E, in, true);
    }

    private void body(GuiGraphics g, PlayerSkin skin, float x, float y, float size) {
        g.flush();
        var m = skin.model() == PlayerSkin.Model.SLIM ? thin : wide;
        m.setAllVisible(true);
        float sway = Mth.sin(age * .06f);
        m.head.yRot = m.hat.yRot = .22f * Mth.sin(age * .035f);
        m.head.xRot = m.hat.xRot = .05f * sway;
        m.rightArm.zRot = .07f + .03f * sway; m.leftArm.zRot = -.07f - .03f * sway;
        m.rightArm.xRot = .06f * sway; m.leftArm.xRot = -.06f * sway;
        m.rightSleeve.copyFrom(m.rightArm); m.leftSleeve.copyFrom(m.leftArm);
        var p = g.pose();
        p.pushPose();
        p.translate(x, y, 120);
        p.scale(size, size, -size);
        p.mulPose(Axis.XP.rotationDegrees(-8));
        p.mulPose(Axis.YP.rotationDegrees(turn));
        p.translate(0, -1.5f, 0);
        com.mojang.blaze3d.platform.Lighting.setupForEntityInInventory();
        com.mojang.blaze3d.systems.RenderSystem.enableDepthTest();
        m.renderToBuffer(p, g.bufferSource().getBuffer(RenderType.entityTranslucent(skin.texture())), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
        g.flush();
        com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
        p.popPose();
    }

    private void say(String s) { said = s; saidAt = age; }

    private void take(byte[] b, boolean fine) {
        if (FbSkinsClient.choose(b, fine)) { slim = fine; say(b == null ? "Voltou para a pele da conta." : "Pele trocada."); } else say("Esse arquivo não é uma pele de 64 por 64.");
    }

    private void open(Path f) {
        try { take(Files.size(f) > FbSkins.LIMIT ? new byte[0] : Files.readAllBytes(f), slim); } catch (IOException e) { say("Não deu para ler o arquivo."); }
    }

    @Override public void onFilesDrop(List<Path> files) { if (!files.isEmpty()) open(files.getFirst()); }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        for (int i = 0; i < 4; i++) if (FbDraw.over(mx, my, ax(i), ay(), gw() / 4 - 6, 18 * s())) {
            FbMenu.press();
            switch (i) {
                case 0 -> pickFile();
                case 1 -> { slim = !slim; try { if (Files.exists(FbSkinsClient.own())) take(Files.readAllBytes(FbSkinsClient.own()), slim); } catch (IOException e) { say("Não deu para ler o arquivo."); } }
                case 2 -> take(null, slim);
                default -> onClose();
            }
            return true;
        }
        if (mx < gx() - 10) { drag = true; return true; }
        if (over >= 0) {
            FbMenu.press();
            String n = gallery.get(over);
            try (var in = minecraft.getResourceManager().open(tex(n))) { take(in.readAllBytes(), meta.getAsJsonObject(n).get("fina").getAsBoolean()); } catch (IOException e) { say("Não deu para abrir essa pele."); }
            return true;
        }
        return false;
    }

    private void pickFile() {
        String f;
        try (var stack = MemoryStack.stackPush()) {
            PointerBuffer kinds = stack.mallocPointer(1);
            kinds.put(stack.UTF8("*.png")).flip();
            f = TinyFileDialogs.tinyfd_openFileDialog("Escolha a pele", "", kinds, "PNG", false);
        }
        if (f != null) open(Path.of(f));
    }

    @Override public boolean mouseReleased(double mx, double my, int button) { drag = false; return true; }
    @Override public boolean mouseDragged(double mx, double my, int button, double dx, double dy) { if (drag) turn -= (float) dx; return true; }
    @Override public boolean mouseScrolled(double mx, double my, double sx, double sy) { goal = Mth.clamp(goal - (float) sy * cell(), 0, most()); return true; }
}
