package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

/** Morrer e afundar: a luz da superficie fica longe, uma vela se apaga e o mar decide. */
final class FbDeathScreen extends Screen {
    private final CompoundTag t;
    private final int lives;
    private final boolean last;
    private float age, leaving = -1;
    private boolean out, gone;
    private int ticks;

    FbDeathScreen(CompoundTag t) { super(Component.literal("O mar levou você")); this.t = t; lives = t.getInt("v"); last = t.getBoolean("f"); }

    @Override public boolean isPauseScreen() { return false; }
    @Override public boolean shouldCloseOnEsc() { return false; }
    @Override protected void renderBlurredBackground(float partial) {}
    @Override protected void init() { if (age == 0) FbDraw.sound(SoundEvents.AMBIENT_UNDERWATER_ENTER, .5f, .9f); }

    @Override public void tick() {
        if (age > 66 && !out) { out = true; FbDraw.sound(SoundEvents.CANDLE_EXTINGUISH, .7f, 1.4f); }
        // A vida zerada chega um pouco depois da tela; so vale voltar depois de ter morrido de fato.
        if (minecraft.player != null && !minecraft.player.isAlive()) gone = true;
        if (minecraft.player != null && minecraft.player.isAlive() && minecraft.player.deathTime == 0 && (gone || ++ticks > 100)) { FbClient.death = null; minecraft.setScreen(null); FbScene.dark(1, 4, 40); }
    }

    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        age += partial;
        float in = FbDraw.ease(age / 26), deep = FbDraw.ease(age / 150);
        FbMenu.abyss(g, deep, in);
        // O corpo desce devagar, com os bracos soltos, ate sumir no escuro.
        sinking(g, in * (1 - FbDraw.ease((age - 190) / 160)), deep);
        // Bolhas do jogo: sobem do peito e das laterais, balancando.
        for (int i = 0; i < 40; i++) {
            float seed = (i * 7919 % 997) / 997f, sp = .5f + seed * 1.1f, rise = (age * sp + seed * 900) % (height + 60);
            boolean own = i < 14 && age < 210;
            // As da pessoa saem do peito; as outras, do fundo.
            float y = own ? height * (.14f + .56f * deep) - rise % (height * .5f) : height + 20 - rise;
            float x = (own ? width * .77f + (seed - .5f) * 46 : (i * 6271 % 991) / 991f * width) + 5 * Mth.sin(age * .06f + i), r = 3 + (i % 4) * 1.6f + (own ? 1 : 0);
            bubble(g, x, y, r, (own ? .75f : .42f) * in * Math.min(1, (height + 20 - y) / 30) * (1 - .5f * deep));
        }
        float cy = height * .27f, a = FbDraw.ease((age - 18) / 26);
        FbDraw.center(g, last ? "Seu corpo ficou" : "O mar levou você", FbDraw.PIRATE, width / 2f, cy - 6 * (1 - a), 2.9f, 0xEAF6F2, a, true);
        FbDraw.fit(g, t.getString("c"), FbDraw.SLANT, width / 2f, cy + 33, 1.1f, width * .8f, 0xA9D4D8, FbDraw.ease((age - 34) / 20), true);
        FbDraw.center(g, "Dia " + t.getInt("d"), FbDraw.BOOK, width / 2f, cy + 47, .9f, 0x7FAEB8, FbDraw.ease((age - 40) / 20), true);
        float ca = FbDraw.ease((age - 46) / 14);
        g.pose().pushPose();
        g.pose().translate(width / 2f, height * .56f, 0);
        g.pose().scale(1.9f, 1.9f, 1);
        // Ate a hora certa ainda ha uma vela a mais acesa.
        FbClient.lives(g, 0, 0, out ? lives : lives + 1, ca);
        if (out && age < 110) for (int i = 0; i < 6; i++) { float k = (age - 66) / 44f + i * .06f; if (k < 1) FbDraw.ring(g, (lives - 2) * 13 + 2.5f * Mth.sin(k * 7 + i), -4 - k * 15, 1 + k * 1.8f, SmpQuestHud.alpha(0xB8C4C8, .3f * (1 - k))); }
        g.pose().popPose();
        String text = last ? "Sem vidas, você fica rondando o próprio corpo até alguém trazer a Âncora da Alma." : lives == 1 ? "Resta uma vida." : "Restam " + lives + " vidas.";
        FbDraw.wrap(g, text, FbDraw.BOOK, width / 2f - 140, height * .56f + 30, 280, 1, 11, 0xCFE6E4, FbDraw.ease((age - 74) / 16), true);
        float ba = FbDraw.ease((age - 88) / 14);
        boolean hot = ba > .9f && button(mx, my);
        if (ba > .03f) {
            float y = height * .8f, w = hot ? 78 : 70;
            FbDraw.rect(g, width / 2f - w, y + 19, width / 2f + w, y + 20, SmpQuestHud.alpha(hot ? FbDraw.GOLD : 0x9ADCE8, ba * .8f));
            FbDraw.center(g, last ? "Levantar como fantasma" : "Voltar à superfície", FbDraw.PIRATE, width / 2f, y, 1.4f, hot ? FbDraw.GOLD : 0xEAF6F2, ba, true);
        }
        if (leaving >= 0) { leaving += partial; g.fill(0, 0, width, height, SmpQuestHud.alpha(0, FbDraw.ease(leaving / 16))); if (leaving > 18 && leaving < 900) { leaving = 1000; FbNet.up("renascer"); } if (leaving > 1080) leaving = 17; }
    }

    private static final net.minecraft.resources.ResourceLocation BUBBLE = net.minecraft.resources.ResourceLocation.withDefaultNamespace("textures/particle/bubble.png");

    private static void bubble(GuiGraphics g, float x, float y, float r, float a) {
        if (a < .02f) return;
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        g.setColor(1, 1, 1, a);
        g.pose().pushPose();
        g.pose().translate(x - r, y - r, 0);
        g.pose().scale(r / 4, r / 4, 1);
        g.blit(BUBBLE, 0, 0, 0, 0, 8, 8, 8, 8);
        g.pose().popPose();
        g.setColor(1, 1, 1, 1);
    }

    private net.minecraft.client.model.PlayerModel<net.minecraft.client.player.AbstractClientPlayer> wide, slim;

    private void sinking(GuiGraphics g, float a, float deep) {
        if (a < .03f || minecraft.player == null) return;
        if (wide == null) {
            wide = new net.minecraft.client.model.PlayerModel<>(minecraft.getEntityModels().bakeLayer(net.minecraft.client.model.geom.ModelLayers.PLAYER), false);
            slim = new net.minecraft.client.model.PlayerModel<>(minecraft.getEntityModels().bakeLayer(net.minecraft.client.model.geom.ModelLayers.PLAYER_SLIM), true);
        }
        g.flush();
        var skin = minecraft.player.getSkin();
        var m = skin.model() == net.minecraft.client.resources.PlayerSkin.Model.SLIM ? slim : wide;
        m.young = false; // o modelo nasce de crianca: cabeca enorme em corpo pequeno
        m.setAllVisible(true);
        float t = age * .045f, flow = Mth.sin(t);
        m.head.xRot = .55f + .08f * flow; m.head.yRot = .12f * Mth.sin(t * .7f); m.head.zRot = .10f * flow;
        m.rightArm.xRot = -.35f + .10f * flow; m.rightArm.zRot = 2.05f + .13f * Mth.sin(t * .9f);
        m.leftArm.xRot = -.25f - .10f * flow; m.leftArm.zRot = -1.85f - .13f * Mth.sin(t * .8f + 1);
        m.rightLeg.xRot = -.30f + .10f * Mth.sin(t * .8f + 2); m.leftLeg.xRot = -.62f - .10f * flow;
        m.rightLeg.zRot = .10f; m.leftLeg.zRot = -.12f;
        m.hat.copyFrom(m.head); m.rightSleeve.copyFrom(m.rightArm); m.leftSleeve.copyFrom(m.leftArm); m.rightPants.copyFrom(m.rightLeg); m.leftPants.copyFrom(m.leftLeg); m.jacket.copyFrom(m.body);
        var p = g.pose();
        p.pushPose();
        float size = height * (.46f - .16f * deep) * .5f;
        // Ao lado do texto e atras dele.
        p.translate(width * .77f + 6 * Mth.sin(age * .02f), height * (.14f + .56f * deep), -900);
        p.scale(size, size, -size);
        p.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(-16 + 5 * flow));
        p.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-38));
        p.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180 + 24 + age * .12f));
        p.translate(0, -.6f, 0);
        com.mojang.blaze3d.platform.Lighting.setupForEntityInInventory();
        com.mojang.blaze3d.systems.RenderSystem.enableDepthTest();
        int tint = FbFx.mix(0x9CC8D4, 0x24485A, deep);
        m.renderToBuffer(p, g.bufferSource().getBuffer(net.minecraft.client.renderer.RenderType.entityTranslucent(skin.texture())), net.minecraft.client.renderer.LightTexture.FULL_BRIGHT, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, SmpQuestHud.alpha(tint, a));
        g.flush();
        com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
        com.mojang.blaze3d.systems.RenderSystem.disableDepthTest();
        p.popPose();
    }

    private boolean button(double mx, double my) { return FbDraw.over(mx, my, width / 2f - 90, height * .8f - 5, 180, 30); }
    @Override public boolean mouseClicked(double mx, double my, int b) { if (age > 98 && leaving < 0 && button(mx, my)) { leaving = 0; FbDraw.sound(SoundEvents.AMBIENT_UNDERWATER_EXIT, .8f, 1); return true; } return false; }
    @Override public boolean keyPressed(int code, int scan, int mod) { if (age > 98 && leaving < 0 && (code == 257 || code == 32)) { leaving = 0; return true; } return false; }
}
