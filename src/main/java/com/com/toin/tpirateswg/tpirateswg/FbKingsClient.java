package com.com.toin.tpirateswg.tpirateswg;

import com.com.toin.tpirateswg.tpirateswg.FbPerson.Role;
import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** O fim de tudo: o sol nasce, cada um que derrubou a Divindade ganha seu momento e o grupo posa junto como os novos Reis dos Mares. */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
final class FbKingsClient {
    private record King(UUID id, String name, Role a, Role b, int times, Doll doll) {}
    private static List<King> kings = List.of();
    private static int t = -1, wait;
    private static boolean trial;
    private static final int OPEN = 150, GROUP = 330, FADE = 50;
    /** Que pose cada funcao faz. */
    private static final class Doll extends RemotePlayer {
        private final PlayerSkin skin;
        Doll(net.minecraft.client.multiplayer.ClientLevel l, GameProfile p, PlayerSkin s) { super(l, p); skin = s; }
        @Override public PlayerSkin getSkin() { return skin; }
        @Override public boolean isModelPartShown(net.minecraft.world.entity.player.PlayerModelPart part) { return true; }
        @Override public boolean shouldShowName() { return false; }
        @Override public boolean isSpectator() { return false; }
        @Override public boolean isCreative() { return false; }
    }

    private FbKingsClient() {}

    static boolean on() { return t >= 0; }
    static boolean covers() { return false; }

    static void init() {
        FbNet.onClient("reis", m -> {
            var mc = Minecraft.getInstance();
            if (mc.level == null) return;
            var l = new ArrayList<King>();
            for (var x : m.getList("q", 10)) {
                var c = (CompoundTag) x; var id = c.getUUID("id");
                var info = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(id);
                Role a = c.getInt("f0") < 0 ? null : Role.values()[c.getInt("f0")], b = c.getInt("f1") < 0 ? null : Role.values()[c.getInt("f1")];
                Doll d = null;
                try { d = doll(mc, id, c.getString("n"), info == null ? FbDraw.skin(id) : info.getSkin(), a); } catch (RuntimeException e) { com.mojang.logging.LogUtils.getLogger().warn("[floodborn] sem modelo de {} na tela final: {}", c.getString("n"), e.toString()); }
                l.add(new King(id, c.getString("n"), a, b, c.getInt("v"), d));
            }
            kings = l; trial = m.getBoolean("e"); t = 0; wait = 0;
            mc.setScreen(null);
            FbScore.kings(length());
        });
    }

    private static Doll doll(Minecraft mc, UUID id, String name, PlayerSkin skin, Role a) {
        var d = new Doll(mc.level, new GameProfile(id, name), skin);
        var real = mc.level.getPlayerByUUID(id);
        if (real != null) for (var s : EquipmentSlot.values()) if (s.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) d.setItemSlot(s, real.getItemBySlot(s).copy());
        d.setItemSlot(EquipmentSlot.HEAD, new ItemStack(FbRelics.CROWN.get()));
        var hold = a == null ? new ItemStack(Items.TRIDENT) : switch (a) {
            case ARTILHEIRO -> new ItemStack(Items.FIRE_CHARGE); case LADRAO -> new ItemStack(FbItems.PICK.get()); case GUERREIRO -> new ItemStack(Items.TRIDENT); case COZINHEIRO -> new ItemStack(Items.GOLDEN_CARROT); case MEDICO -> new ItemStack(FbItems.SHELL.get());
            case TIMONEIRO -> new ItemStack(Items.RECOVERY_COMPASS); case BARDO -> new ItemStack(FbItems.GUITAR.get()); case NAVEGADOR -> new ItemStack(Items.SPYGLASS); case MERGULHADOR -> new ItemStack(FbRelics.TRIDENT.get()); case CARPINTEIRO -> new ItemStack(Items.NETHERITE_AXE); };
        d.setItemSlot(EquipmentSlot.MAINHAND, hold);
        FbPose.act(id, "rei" + (a == null ? 2 : a.ordinal()), length(20) + 400);
        return d;
    }

    private static int each() { return kings.size() > 6 ? 72 : 104; }
    private static int length(int n) { return OPEN + n * 104 + GROUP + FADE; }
    private static int length() { return OPEN + kings.size() * each() + GROUP + FADE; }

    @SubscribeEvent static void logout(ClientPlayerNetworkEvent.LoggingOut e) { t = -1; kings = List.of(); }
    @SubscribeEvent static void tick(ClientTickEvent.Post e) {
        var mc = Minecraft.getInstance();
        if (t < 0 || mc.level == null || mc.isPaused()) return;
        if (t == 0 && mc.level.dimension() != Level.OVERWORLD && ++wait < 100) return;
        t++;
        if (t == 2) FbDraw.sound(SoundEvents.TOTEM_USE, .5f, .8f);
        int k = t - OPEN;
        if (k >= 0 && k < kings.size() * each() && k % each() == 4) { FbDraw.sound(SoundEvents.BELL_RESONATE, .6f, .9f); FbDraw.sound(SoundEvents.PLAYER_LEVELUP, .7f, .6f); }
        if (k == kings.size() * each() + 10) FbDraw.sound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, .6f, 1);
        // Agachar por um segundo pula, mas so depois da propria vez.
        if (mc.options.keyShift.isDown() && t > OPEN + kings.size() * each() + 60 && t < length() - FADE) t = length() - FADE;
        if (t > length()) t = -1;
    }

    @SubscribeEvent(priority = EventPriority.HIGH) static void clean(RenderGuiLayerEvent.Pre e) { if (t >= 0) e.setCanceled(true); }

    @SubscribeEvent(priority = EventPriority.LOWEST) static void draw(RenderGuiEvent.Post e) {
        if (t < 0) return;
        var g = e.getGuiGraphics();
        float now = t + e.getPartialTick().getGameTimeDeltaPartialTick(true);
        int w = g.guiWidth(), h = g.guiHeight();
        float out = 1 - FbDraw.ease((now - length() + FADE) / FADE), sun = FbDraw.ease((now - 10) / (length() * .7f));
        g.pose().pushPose(); g.pose().translate(0, 0, 400);
        sea(g, w, h, now, sun, out);
        float intro = FbDraw.ease((now - 34) / 24) * (1 - FbDraw.ease((now - OPEN + 16) / 14));
        if (intro > 0) { FbDraw.center(g, "A Nova Era", FbDraw.PIRATE, w / 2f, h * .3f, 4.4f, 0xFFF4DC, intro, true); FbDraw.center(g, "O silêncio acabou. O mar ficou.", FbDraw.SLANT, w / 2f, h * .3f + 52, 1.3f, 0xFFF4DC, intro * FbDraw.ease((now - 58) / 22), true); }
        float k = now - OPEN;
        int i = (int) Math.floor(k / each());
        if (k >= 0 && i < kings.size()) one(g, w, h, kings.get(i), k - i * each(), i, now, out);
        if (k >= kings.size() * each()) all(g, w, h, k - kings.size() * each(), now, out);
        if (now < 26) g.fill(0, 0, w, h, SmpQuestHud.alpha(0xFFFFFF, 1 - FbDraw.ease(now / 26)));
        g.pose().popPose();
    }

    private static void sea(GuiGraphics g, int w, int h, float t, float sun, float a) {
        float line = h * .62f, sy = line + 20 - sun * h * .3f;
        int top = FbFx.mix(0x0B1530, 0x3E78B4, sun), low = FbFx.mix(0x3A2A50, 0xFFCF8A, sun), deep = FbFx.mix(0x06101F, 0x1B5A7E, sun);
        g.fillGradient(0, 0, w, (int) line, SmpQuestHud.alpha(top, a), SmpQuestHud.alpha(low, a));
        // Raios de sol girando devagar.
        for (int i = 0; i < 14; i++) { double r = i * Math.PI / 7 + t * .003, q = h * 1.3; FbDraw.line(g, w / 2f, sy, (float) (w / 2f + Math.cos(r) * q), (float) Math.min(line, sy + Math.sin(r) * q), h * .035f, SmpQuestHud.alpha(0xFFF0C0, .07f * sun * a)); }
        FbDraw.glow(g, w / 2f, sy, h * .6f, 0xFFD890, .75f * a);
        FbDraw.disc(g, w / 2f, sy, h * .09f, SmpQuestHud.alpha(0xFFF6D8, a));
        for (int i = 0; i < 6; i++) { float x = ((i * .37f + t * .00035f * (1 + i % 3)) % 1.3f - .15f) * w, y = h * (.08f + .07f * i); for (int j = 0; j < 4; j++) FbDraw.glow(g, x + j * 26 - 40, y + (j % 2) * 5, 26 + 7 * (j % 3), FbFx.mix(0x8A7AA8, 0xFFE9D0, sun), .22f * a); }
        g.fillGradient(0, (int) line, w, h, SmpQuestHud.alpha(FbFx.mix(low, deep, .45f), a), SmpQuestHud.alpha(deep, a));
        for (int i = 0; i < 30; i++) { float y = line + 2 + i * i * .15f + i, ww = (8 + i * 4f) * (.75f + .25f * Mth.sin(t * .07f + i * 1.9f)); if (y < h) FbDraw.rect(g, w / 2f - ww + 4 * Mth.sin(t * .04f + i), y, w / 2f + ww, y + 1 + i * .05f, SmpQuestHud.alpha(0xFFE2A8, .45f * a * (1 - i / 32f))); }
        for (int i = 0; i < 26; i++) { float u = (i * .618f + t * .0016f * (1 + i % 4 * .3f)) % 1; FbDraw.glow(g, (i * 97 % 101) / 101f * w + 12 * Mth.sin(t * .03f + i), h * (1.05f - 1.1f * u), 2.2f, 0xFFE8A8, .8f * a * Mth.sin(u * Mth.PI)); }
        FbDraw.image(g, "vinheta", 0, 0, w, h, 0, .35f * a);
    }

    /** O conves onde todos posam. */
    private static void deck(GuiGraphics g, int w, int h, float y, float a) {
        g.fillGradient(0, (int) y, w, h, SmpQuestHud.alpha(0x5A3A22, a), SmpQuestHud.alpha(0x2A180E, a));
        for (int i = 0; i < 6; i++) FbDraw.rect(g, 0, y + 1 + i * i * 2.6f, w, y + 2 + i * i * 2.6f, SmpQuestHud.alpha(0x1E100A, .55f * a));
        for (int i = -12; i <= 12; i++) FbDraw.line(g, w / 2f + i * w * .055f, y, w / 2f + i * w * .13f, h, 1, SmpQuestHud.alpha(0x1E100A, .4f * a));
        FbDraw.rect(g, 0, y - 2, w, y + 1, SmpQuestHud.alpha(0xD6A24A, a));
    }

    private static void model(GuiGraphics g, King k, float x, float feet, float size, float turn, float bob) {
        if (k.doll == null) { FbDraw.bust(g, FbDraw.skin(k.id), x - size * .5f, feet - size * 1.6f, size); return; }
        var d = k.doll;
        d.tickCount = t; d.yBodyRot = d.yBodyRotO = 180 + turn; d.setYRot(180 + turn * .6f); d.yRotO = d.getYRot(); d.yHeadRot = d.yHeadRotO = 180 + turn * .35f; d.setXRot(-6); d.xRotO = -6;
        var up = new Quaternionf().rotateZ(Mth.PI); up.mul(new Quaternionf().rotateX(-.09f));
        g.pose().pushPose();
        try { InventoryScreen.renderEntityInInventory(g, x, feet + bob, size, new Vector3f(0, 0, 0), up, null, d); } catch (RuntimeException e) { FbDraw.bust(g, FbDraw.skin(k.id), x - size * .5f, feet - size * 1.6f, size); }
        g.pose().popPose();
    }

    private static void one(GuiGraphics g, int w, int h, King k, float now, int i, float t, float a) {
        float in = FbDraw.ease(now / 12), go = 1 - FbDraw.ease((now - each() + 10) / 10), v = in * go * a;
        boolean left = i % 2 == 0;
        float cx = left ? w * .29f : w * .71f, feet = h * .92f, slide = (1 - in) * (left ? -60 : 60) + (1 - go) * (left ? -60 : 60);
        g.fill(0, 0, w, h, SmpQuestHud.alpha(0x08101E, .5f * v));
        deck(g, w, h, h * .86f, v);
        FbDraw.glow(g, cx, h * .55f, h * .5f, 0xFFD27A, .55f * v);
        for (int j = 0; j < 12; j++) { double r = j * Math.PI / 6 + t * .012; FbDraw.line(g, cx, h * .5f, (float) (cx + Math.cos(r) * h * .46), (float) (h * .5f + Math.sin(r) * h * .46), 5, SmpQuestHud.alpha(0xFFE2A0, .12f * v)); }
        if (v > .15f) model(g, k, cx + slide, feet, h * .33f, (left ? -28 : 28) + 6 * Mth.sin(t * .03f), Mth.sin(t * .08f));
        float x = left ? w * .5f : w * .06f, max = w * .44f, y = h * .13f;
        FbDraw.text(g, k.times > 1 ? "Rei dos Mares outra vez" : "Novo Rei dos Mares", FbDraw.SLANT, x - slide * .4f, y, 1.4f, 0xFFD76A, v, true);
        float s = Math.min(3.4f, max / Math.max(1, FbDraw.width(k.name, FbDraw.PIRATE)));
        FbDraw.text(g, k.name, FbDraw.PIRATE, x - slide * .6f, y + 25, s, 0xFFFFFF, v, true);
        y += 25 + s * 11 + 6;
        int n = 0;
        for (var r : new Role[]{k.a, k.b}) {
            if (r == null) continue;
            float q = v * FbDraw.ease((now - 16 - n * 12) / 12);
            FbDraw.rect(g, x - 4, y - 4, x + max, y + 53, SmpQuestHud.alpha(0x0A1426, .62f * q)); FbDraw.rect(g, x - 4, y - 4, x - 2, y + 53, SmpQuestHud.alpha(0xFFD76A, q));
            FbDraw.image(g, "anel", x, y + 1, 26, 26, 0xFFFFFF, q); FbDraw.image(g, "f_" + r.key(), x + 5, y + 6, 16, 16, 0xFFFFFF, q);
            FbDraw.text(g, r.label, FbDraw.SLANT, x + 28, y - 1, 1, 0xBFD8F0, q, true);
            FbDraw.text(g, FbKings.GIFT[r.ordinal()][0], FbDraw.PIRATE, x + 28, y + 11, Math.min(1.4f, (max - 32) / FbDraw.width(FbKings.GIFT[r.ordinal()][0], FbDraw.PIRATE)), 0xFFE9B0, q, true);
            FbDraw.wrap(g, FbKings.GIFT[r.ordinal()][1], FbDraw.BOOK, x + 2, y + 31, (int) max - 8, 1, 10, 0xF4F8FF, q, false);
            y += 62; n++;
        }
        float q = v * FbDraw.ease((now - 40) / 12);
        FbDraw.text(g, "+10 corações, habilidades que voltam três vezes mais rápido", FbDraw.SLANT, x, y, Math.min(1, max / FbDraw.width("+10 corações, habilidades que voltam três vezes mais rápido", FbDraw.SLANT)), 0xFFF4DC, q, true);
    }

    private static void all(GuiGraphics g, int w, int h, float now, float t, float a) {
        float in = FbDraw.ease(now / 26) * a;
        deck(g, w, h, h * .8f, in);
        int n = kings.size(), front = Math.min(n, n > 6 ? (n + 1) / 2 : n);
        for (int row = n > front ? 1 : 0; row >= 0; row--) {
            int from = row == 0 ? 0 : front, m = row == 0 ? front : n - front;
            float size = h * (row == 0 ? .24f : .2f) * Math.min(1, 7f / Math.max(5, m)), step = Math.min(size * 1.15f, w * .86f / Math.max(1, m));
            for (int i = 0; i < m; i++) {
                float x = w / 2f + (i - (m - 1) / 2f) * step, rise = FbDraw.ease((now - 6 - i * 5) / 16);
                if (rise <= .05f || a < .2f) continue;
                FbDraw.glow(g, x, h * (row == 0 ? .9f : .82f), size * .7f, 0, .35f * in);
                model(g, kings.get(from + i), x, h * (row == 0 ? .93f : .84f) + (1 - rise) * 40, size, (x - w / 2f) / w * -46, 0);
                FbDraw.center(g, kings.get(from + i).name, FbDraw.BOOK, x, h * (row == 0 ? .945f : .7f), Math.min(1, step / Math.max(1, FbDraw.width(kings.get(from + i).name, FbDraw.BOOK))), 0xFFF0D0, in * rise, true);
            }
        }
        float s = Math.min(4.2f, w * .9f / FbDraw.width("Os Novos Reis dos Mares", FbDraw.PIRATE));
        FbDraw.center(g, n > 1 ? "Os Novos Reis dos Mares" : "O Novo Rei dos Mares", FbDraw.PIRATE, w / 2f, h * .07f - (1 - in) * 20, s, 0xFFF4DC, in, true);
        FbDraw.center(g, trial ? "Ensaio: na luta de verdade, tudo isto fica para sempre." : "O mundo afundou. Vocês o fizeram flutuar.", FbDraw.SLANT, w / 2f, h * .07f + s * 11 + 2, 1.3f, 0xFFF4DC, in * FbDraw.ease((now - 40) / 24), true);
        if (now > 90) FbDraw.text(g, "Agachar: voltar ao mar", FbDraw.SLANT, w - 8 - .9f * FbDraw.width("Agachar: voltar ao mar", FbDraw.SLANT), h - 12, .9f, 0xE0D8C0, .6f * in, true);
    }
}
