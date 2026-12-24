package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/** Pedidos em andamento, abaixo do cartao da ilha, e o papel do bilhete aberto na mao. */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
final class SmpErrandsClient {
    private record Row(String t, Component goal, int v, int n, boolean back, boolean point, int x, int y, int z) {}
    private static List<Row> rows = List.of();
    private static float show, still;
    private static String last = "";

    private SmpErrandsClient() {}

    static void init() {
        FbNet.onClient("recados", t -> {
            var list = new ArrayList<Row>();
            var sign = new StringBuilder();
            for (var q : t.getList("l", 10)) {
                var a = (CompoundTag) q;
                var goal = Component.Serializer.fromJson(a.getString("g"), Minecraft.getInstance().level.registryAccess());
                list.add(new Row(a.getString("t"), goal == null ? Component.empty() : goal, a.getInt("v"), a.getInt("n"), a.getBoolean("b"), a.getBoolean("p"), a.getInt("x"), a.getInt("y"), a.getInt("z")));
                sign.append(a.getString("t")).append(a.getInt("v")).append(a.getBoolean("b"));
            }
            rows = list;
            if (!last.contentEquals(sign)) { last = sign.toString(); still = 0; }
        });
        FbNet.onClient("bilhete", t -> Minecraft.getInstance().setScreen(new Paper(t)));
    }

    @SubscribeEvent static void out(ClientPlayerNetworkEvent.LoggingOut e) { rows = List.of(); show = 0; }

    /** Altura ocupada, para quem desenha embaixo. */
    static int height() { return rows.isEmpty() ? 0 : 3 + rows.size() * 24; }

    @SubscribeEvent static void render(RenderGuiEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.player == null || rows.isEmpty() || !SmpClimate.rules(mc.level) || FbScene.active() || SmpTalkClient.active() || SmpQuestHud.announcing()
                || mc.screen instanceof FbTheftScreen || mc.screen instanceof FbPickScreen || mc.screen instanceof FbDeathScreen || mc.screen instanceof Paper) { show = Math.max(0, show - .1f); return; }
        float dt = event.getPartialTick().getRealtimeDeltaTicks();
        show = Math.min(1, show + .08f * dt);
        still += dt;
        var g = event.getGuiGraphics();
        float a = show * (1 - .35f * Mth.clamp((still - 260) / 40, 0, 1));
        int w = 154, x = g.guiWidth() - 8 - w + Math.round((1 - SmpQuestHud.out(show)) * (w + 12)), y = SmpQuestHud.bottom() + 3;
        for (var r : rows) {
            SmpQuestHud.plate(g, x, y, w, 22, a * .85f, r.back ? .25f + .2f * Mth.sin(still * .12f) : 0);
            g.pose().pushPose();
            g.pose().translate(x + 11, y + 11, 0);
            g.pose().scale(.75f, .75f, 1);
            g.setColor(1, 1, 1, a);
            g.renderItem(SmpQuestHud.icon(r.t), -8, -8);
            g.setColor(1, 1, 1, 1);
            g.pose().popPose();
            // O texto cabe em duas linhas curtas; o resto da faixa fica para rumo e distancia.
            int room = w - 24 - (r.point ? 30 : r.n > 1 ? 24 : 4), line = 0;
            var split = mc.font.split(r.goal, Math.round(room / .8f));
            for (var row : split) {
                if (line == 2) break;
                g.pose().pushPose();
                g.pose().translate(x + 21, y + (split.size() == 1 ? 8 : 3.5f) + line++ * 8, 0);
                g.pose().scale(.8f, .8f, 1);
                g.drawString(mc.font, row, 0, 0, SmpQuestHud.alpha(r.back ? 0x8FD98A : 0xEBE5D8, a), true);
                g.pose().popPose();
            }
            int cx = x + w - 15;
            if (r.point) {
                double dx = r.x + .5 - mc.player.getX(), dz = r.z + .5 - mc.player.getZ(), d = Math.hypot(dx, dz);
                float turn = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90 - mc.player.getViewYRot(event.getPartialTick().getGameTimeDeltaPartialTick(true));
                arrow(g, cx, y + 7, turn, a);
                small(g, mc, d > 999 ? String.format(java.util.Locale.GERMANY, "%.1f km", d / 1000) : Math.round(d) + " m", cx, y + 14, a);
                if (r.n > 1 && !r.back) small(g, mc, r.v + "/" + r.n, cx - 24 < x ? cx : cx, y - 1 + 1000, a);
            } else if (r.n > 1) small(g, mc, r.v + "/" + r.n, cx, y + 8, a);
            y += 24;
        }
    }

    private static void small(GuiGraphics g, Minecraft mc, String s, int x, int y, float a) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(.7f, .7f, 1);
        g.drawString(mc.font, s, -mc.font.width(s) / 2, 0, SmpQuestHud.alpha(0xB4C0CC, a), true);
        g.pose().popPose();
    }

    /** Seta que gira para o alvo, feita de linhas para nao borrar. */
    private static void arrow(GuiGraphics g, int x, int y, float turn, float a) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(turn));
        int c = SmpQuestHud.alpha(0xF4CA5E, a);
        for (int i = 0; i < 5; i++) g.fill(-i, -5 + i, i + 1, -4 + i, c);
        g.fill(-1, 0, 2, 5, c);
        g.pose().popPose();
    }

    /** O bilhete: um papel gasto, a letra de alguem e, se houver trabalho, a chance de aceitar. */
    static final class Paper extends Screen {
        private final CompoundTag t;
        private float open;

        Paper(CompoundTag t) { super(Component.literal("Bilhete")); this.t = t; }

        @Override public boolean isPauseScreen() { return false; }
        @Override public void renderBackground(GuiGraphics g, int mx, int my, float partial) {}

        private int top() { return height / 2 - 92; }

        @Override public void render(GuiGraphics g, int mx, int my, float partial) {
            open = Math.min(1, open + minecraft.getTimer().getRealtimeDeltaTicks() * .09f);
            float k = SmpQuestHud.out(open);
            g.fill(0, 0, width, height, (int) (110 * k) << 24);
            var pose = g.pose();
            pose.pushPose();
            pose.translate(width / 2f, height / 2f + 30 * (1 - k), 0);
            pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees((t.getInt("s") % 7 - 3) * .5f * k + 6 * (1 - k)));
            pose.scale(.85f + .15f * k, .85f + .15f * k, 1);
            pose.translate(-width / 2f, -height / 2f, 0);
            int w = 190, x = width / 2 - w / 2, y = top(), h = 178;
            // Papel com borda rasgada, sombra e manchas; tudo sai da semente do bilhete.
            var rng = new java.util.SplittableRandom(t.getInt("s") * 7919L + 3);
            for (int i = 0; i < h; i++) {
                int l = rng.nextInt(3), r = rng.nextInt(3);
                g.fill(x + l + 4, y + i + 4, x + w - r + 4, y + i + 5, 0x55000000);
                int shade = 0xE4 - (i < 3 || i > h - 4 ? 26 : 0) - Math.abs(i - h / 2) / 9;
                g.fill(x + l, y + i, x + w - r, y + i + 1, 0xFF000000 | shade << 16 | shade * 92 / 100 << 8 | shade * 74 / 100);
            }
            for (int i = 0; i < 5; i++) { int cx = x + 14 + rng.nextInt(w - 28), cy = y + 14 + rng.nextInt(h - 28), rad = 5 + rng.nextInt(11); for (int d = -rad; d <= rad; d++) { int s = (int) Math.sqrt(rad * rad - d * d); g.fill(cx - s, cy + d, cx + s, cy + d + 1, 0x12704A1C); } }
            g.fill(x + 8, y + h / 2, x + w - 8, y + h / 2 + 1, 0x22503010);
            // Prego.
            g.fill(width / 2 - 2, y + 6, width / 2 + 3, y + 10, 0xFF4A4A50); g.fill(width / 2 - 1, y + 6, width / 2 + 1, y + 8, 0xFF9A9AA4);
            int line = y + 24;
            for (var row : font.split(Component.literal(t.getString("x")), w - 34)) { g.drawString(font, row, x + 17, line, 0xFF3A2814, false); line += 11; }
            if (t.contains("g")) {
                line = Math.max(line + 8, y + 92);
                g.fill(x + 17, line - 4, x + w - 17, line - 3, 0x553A2814);
                var goal = Component.Serializer.fromJson(t.getString("g"), minecraft.level.registryAccess());
                for (var row : font.split(goal == null ? Component.empty() : goal, w - 34)) { g.drawString(font, row, x + 17, line, 0xFF7A2A12, false); line += 10; }
                if (t.contains("v")) g.drawString(font, "Paga: " + t.getString("v"), x + 17, line + 3, 0xFF2E5A28, false);
            }
            boolean job = t.getBoolean("ok");
            button(g, job ? "Aceitar" : "Deixar", 0, job, mx, my);
            if (job) button(g, "Deixar", 1, true, mx, my);
            pose.popPose();
        }

        private int[] box(int i, boolean two) { int w = two ? 72 : 90; return new int[]{two ? width / 2 - 78 + i * 84 : width / 2 - 45, top() + 154, w, 16}; }

        private void button(GuiGraphics g, String s, int i, boolean two, int mx, int my) {
            var b = box(i, two);
            boolean on = mx >= b[0] && mx < b[0] + b[2] && my >= b[1] && my < b[1] + b[3];
            g.fill(b[0], b[1], b[0] + b[2], b[1] + b[3], on ? 0x66623A12 : 0x33623A12);
            g.fill(b[0], b[1] + b[3] - 1, b[0] + b[2], b[1] + b[3], 0xFF5A3614);
            g.drawString(font, s, b[0] + b[2] / 2 - font.width(s) / 2, b[1] + 4, on ? 0xFF2A1404 : 0xFF4A2E12, false);
        }

        @Override public boolean mouseClicked(double mx, double my, int button) {
            boolean job = t.getBoolean("ok");
            for (int i = 0; i < (job ? 2 : 1); i++) {
                var b = box(i, job);
                if (mx < b[0] || mx >= b[0] + b[2] || my < b[1] || my >= b[1] + b[3]) continue;
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1));
                if (job && i == 0) FbNet.up("bilhete", FbNet.tag("p", t.getLong("p")));
                onClose();
                return true;
            }
            return super.mouseClicked(mx, my, button);
        }
    }
}
