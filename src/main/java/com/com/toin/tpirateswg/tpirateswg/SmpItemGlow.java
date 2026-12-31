package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ContainerScreenEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/** Item bom nao se perde no chao nem na mochila: feixe e anel na cor da raridade, nome ao olhar, e uma estrela no que acabou de chegar. */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
final class SmpItemGlow {
    private static final int SLOTS = 36;
    private static final Item[] HAD = new Item[SLOTS];
    private static final int[] COUNT = new int[SLOTS];
    /** Tique em que o item novo entrou no espaco; 0 = ja visto. */
    private static final long[] FRESH = new long[SLOTS], SWEEP = new long[SLOTS];
    private static final Set<Item> KNOWN = new HashSet<>();
    private static List<ItemEntity> near = List.of();
    private static ItemEntity looked;
    private static float look;
    private static int warm;

    private SmpItemGlow() {}

    /** 0 comum, 1 incomum, 2 raro, 3 epico ou melhor. */
    private static int worth(ItemStack s) {
        int n = s.getRarity() == Rarity.COMMON ? 0 : s.getRarity() == Rarity.UNCOMMON ? 1 : s.getRarity() == Rarity.RARE ? 2 : 3;
        if (n == 0 && (s.isEnchanted() || s.has(DataComponents.STORED_ENCHANTMENTS) || s.has(DataComponents.CUSTOM_NAME))) n = 1;
        return n;
    }

    private static int color(ItemStack s) {
        var c = s.getRarity().getStyleModifier().apply(net.minecraft.network.chat.Style.EMPTY).getColor();
        int rgb = c == null ? 0xFFFFFF : c.getValue();
        if (worth(s) == 1 && s.getRarity() == Rarity.COMMON) rgb = 0x7FD8FF;
        return rgb;
    }

    @SubscribeEvent static void logout(ClientPlayerNetworkEvent.LoggingOut event) { KNOWN.clear(); java.util.Arrays.fill(HAD, null); java.util.Arrays.fill(FRESH, 0); java.util.Arrays.fill(SWEEP, 0); near = List.of(); looked = null; warm = 0; }

    @SubscribeEvent static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.isPaused()) return;
        long now = mc.level.getGameTime();
        var bag = mc.player.getInventory();
        // Os primeiros instantes so decoram o que a pessoa ja tinha.
        boolean learning = ++warm < 40;
        for (int i = 0; i < SLOTS; i++) {
            var s = bag.items.get(i);
            var item = s.isEmpty() ? null : s.getItem();
            if (item != HAD[i]) {
                FRESH[i] = 0;
                if (item != null && KNOWN.add(item) && !learning) FRESH[i] = now;
                if (item != null && !learning && mc.screen == null) SWEEP[i] = now;
            } else if (item != null && s.getCount() > COUNT[i] && mc.screen == null) SWEEP[i] = now;
            HAD[i] = item;
            COUNT[i] = s.getCount();
        }
        if (FRESH[bag.selected] > 0 && now - FRESH[bag.selected] > 30 && mc.screen == null) FRESH[bag.selected] = 0;
        if (now % 5 == 0) near = mc.level.getEntitiesOfClass(ItemEntity.class, AABB.ofSize(mc.player.position(), 56, 32, 56));
        var eye = mc.player.getEyePosition();
        var way = mc.player.getViewVector(1);
        ItemEntity best = null;
        double close = .985;
        for (var e : near) {
            if (e.isRemoved() || e.isInvisible() || e.level() != mc.level || e.getItem().isEmpty()) continue;
            var to = e.position().add(0, .25, 0).subtract(eye);
            double d = to.length(), dot = to.dot(way) / Math.max(.01, d);
            if (e.onGround() && d < 7 && dot > close - .02 / Math.max(1, d)) { close = Math.max(close, dot); best = e; }
            if (!FbInk.late() && FbGraphics.on(FbGraphics.Opt.ITENS) && worth(e.getItem()) >= 2 && mc.level.random.nextInt(9) == 0) {
                int c = color(e.getItem());
                mc.level.addParticle(new DustParticleOptions(Vec3.fromRGB24(c).toVector3f(), .55f), e.getX() + (mc.level.random.nextDouble() - .5) * .5, e.getY() + .1 + mc.level.random.nextDouble() * .9, e.getZ() + (mc.level.random.nextDouble() - .5) * .5, 0, .03, 0);
            }
        }
        if (best != looked) { looked = best; look = 0; }
        look = Math.min(1, look + .16f);
    }

    private static void v(BufferBuilder b, double x, double y, double z, int c, double a) { b.addVertex((float) x, (float) y, (float) z).setColor(c >> 16 & 255, c >> 8 & 255, c & 255, (int) (255 * Math.clamp(a, 0, 1))); }

    /** Com o Loot Beams no pacote, o feixe e o nome sao dele; aqui ficam o anel no chao e o brilho na mochila. */
    private static final boolean BEAMS = net.neoforged.fml.ModList.get().isLoaded("lootbeams");

    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOWEST) static void world(RenderLevelStageEvent event) {
        if (near.isEmpty() || !FbGraphics.on(FbGraphics.Opt.ITENS) || !FbInk.now(event, RenderLevelStageEvent.Stage.AFTER_PARTICLES)) return;
        FbInk.world(event, () -> markers(event));
    }

    private static void square(BufferBuilder b, double x, double y, double z, double s, int c, double opacity) {
        v(b, x - s, y, z - s, c, opacity); v(b, x + s, y, z - s, c, opacity);
        v(b, x + s, y, z + s, c, opacity); v(b, x - s, y, z + s, c, opacity);
    }

    private static void markers(RenderLevelStageEvent event) {
        boolean pack = FbInk.late();
        var mc = Minecraft.getInstance();
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        var cam = event.getCamera().getPosition();
        var side = new Vec3(event.getCamera().getLeftVector());
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, pack ? GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA : GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE);
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        var b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (var e : near) {
            if (e.isRemoved() || e.isInvisible() || e.level() != mc.level || e.getItem().isEmpty()) continue;
            int rank = worth(e.getItem()), c = color(e.getItem());
            var p = e.getPosition(partial).subtract(cam);
            double d = p.length(), t = e.getAge() + partial, in = SmpQuestHud.back((float) t / 12), fade = Math.clamp((26 - d) / 8, 0, 1) * (rank == 0 ? .38 : 1), pulse = .8 + .2 * Math.sin(t * .12 + e.getId());
            if (fade <= 0) continue;
            // Anel de pixels no chao, que gira devagar.
            if (e.onGround()) {
                int bits = 12;
                double r = (.30 + .04 * rank) * in, s = .035;
                for (int k = 0; k < bits; k++) {
                    double a = Math.TAU * k / bits + t * .025 * (rank > 1 ? 1.6 : 1), x = p.x + r * Math.cos(a), z = p.z + r * Math.sin(a), y = p.y + .025, on = fade * pulse * (k % 3 == 0 ? .95 : .45);
                    if (pack) {
                        // A dark rim preserves white and yellow pixels on sunlit sand.
                        double strength = Math.clamp((26 - d) / 8, 0, 1);
                        square(b, x, y, z, s + .014, 0x141622, .75 * strength);
                        on = strength * (k % 3 == 0 ? 1 : .80 + .16 * pulse);
                    }
                    square(b, x, y, z, s, c, on);
                }
            }
            // Match the rare-item sparks to the ring without a second trip through bloom.
            if (pack && rank >= 2) {
                var up = new Vec3(event.getCamera().getUpVector());
                for (int i = 0; i < 3; i++) {
                    double f = ((t + e.getId() * 3 + 10 * i) % 30) / 30;
                    double angle = e.getId() + i * 2.1 + t * .04;
                    var q = p.add(.23 * Math.sin(angle), .1 + f * .95, .23 * Math.cos(angle));
                    double size = .025 * Math.sin(f * Math.PI);
                    for (int k = 0; k < 4; k++) {
                        var pos = q.add(side.scale(k == 0 || k == 3 ? -size : size)).add(up.scale(k < 2 ? -size : size));
                        v(b, pos.x, pos.y, pos.z, c, fade * .95);
                    }
                }
            }
            if (rank == 0 || BEAMS) continue;
            // Feixe fino com nucleo claro; quanto mais raro, mais alto.
            double h = (.9 + .75 * rank) * in * (.94 + .06 * Math.sin(t * .09));
            for (int k = 0; k < 2; k++) {
                double w = k == 0 ? .10 + .02 * rank : .032;
                double on = fade * (pack ? (k == 0 ? .52 * pulse : 1) : (k == 0 ? .20 : .55) * pulse);
                int tone = k == 0 ? c : SmpLod.mix(c, 0xFFFFFF, pack ? .12 : .6);
                v(b, p.x - side.x * w, p.y + .05, p.z - side.z * w, tone, on); v(b, p.x + side.x * w, p.y + .05, p.z + side.z * w, tone, on);
                v(b, p.x + side.x * w * .5, p.y + h, p.z + side.z * w * .5, tone, 0); v(b, p.x - side.x * w * .5, p.y + h, p.z - side.z * w * .5, tone, 0);
            }
        }
        var mesh = b.build();
        if (mesh != null) BufferUploader.drawWithShader(mesh);
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        if (!BEAMS && looked != null && !looked.isRemoved() && !looked.isInvisible() && looked.level() == mc.level && !SmpTalkClient.active()) label(event, mc, partial);
    }

    /** Placa com o nome, que abre do meio quando a pessoa olha. */
    private static void label(RenderLevelStageEvent event, Minecraft mc, float partial) {
        var cam = event.getCamera().getPosition();
        var p = looked.getPosition(partial).subtract(cam);
        var pose = event.getPoseStack();
        var stack = looked.getItem();
        float k = SmpQuestHud.back(look);
        pose.pushPose();
        pose.translate(p.x, p.y + .72 + .04 * Math.sin((looked.getAge() + partial) * .1), p.z);
        pose.mulPose(event.getCamera().rotation());
        float s = .0175f * (float) Math.clamp(p.length() / 3, .8, 1.7);
        pose.scale(s * k, -s, s);
        Component text = stack.getCount() > 1 ? Component.empty().append(stack.getHoverName()).append(Component.literal(" ×" + stack.getCount()).withStyle(c -> c.withColor(0xB9C2CC))) : stack.getHoverName();
        var font = mc.font;
        var buffers = mc.renderBuffers().bufferSource();
        float left = -font.width(text) / 2f;
        // A placa não deve escrever profundidade sobre os glifos nem cobrir o texto.
        var matrix = pose.last().pose();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        var plate = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        int bg = 0xD0101820;
        plate.addVertex(matrix, left - 2, -6, 0).setColor(bg);
        plate.addVertex(matrix, left - 2, 6, 0).setColor(bg);
        plate.addVertex(matrix, -left + 2, 6, 0).setColor(bg);
        plate.addVertex(matrix, -left + 2, -6, 0).setColor(bg);
        BufferUploader.drawWithShader(plate.buildOrThrow());
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        font.drawInBatch(text, left, -4, 0xFF000000 | color(stack), false, pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
        buffers.endBatch();
        pose.popPose();
    }

    private static void star(GuiGraphics g, float cx, float cy, float t, int color) {
        float size = 3.2f + .9f * Mth.sin(t * .22f), turn = .5f + .5f * Mth.sin(t * .11f);
        var pose = g.pose();
        pose.pushPose();
        pose.translate(cx, cy, 300);
        pose.scale(.5f, .5f, 1);
        int r = Math.round(size * 2), a = SmpQuestHud.alpha(color, .95f), w = SmpQuestHud.alpha(0xFFFFFF, 1);
        g.drawManaged(() -> {
        for (int i = 0; i <= r; i++) { int w2 = i < r / 2 ? 1 : 0; g.fill(-i - 1, -w2, -i, w2 + 1, a); g.fill(i, -w2, i + 1, w2 + 1, a); g.fill(-w2, -i - 1, w2 + 1, -i, a); g.fill(-w2, i, w2 + 1, i + 1, a); }
        int q = Math.round(2 + 2 * turn);
        for (int i = 1; i <= q; i++) { g.fill(i, i, i + 1, i + 1, a); g.fill(-i, i, -i + 1, i + 1, a); g.fill(i, -i, i + 1, -i + 1, a); g.fill(-i, -i, -i + 1, -i + 1, a); }
        g.fill(-1, -1, 2, 2, w);
        });
        pose.popPose();
    }

    private static int gold(ItemStack s) { return worth(s) == 0 ? 0xFFD75E : color(s); }

    @SubscribeEvent static void bag(ContainerScreenEvent.Render.Foreground event) {
        var mc = Minecraft.getInstance();
        if (mc.level == null) return;
        var g = event.getGuiGraphics();
        float t = mc.level.getGameTime() + mc.getTimer().getGameTimeDeltaPartialTick(true);
        var hover = event.getContainerScreen().getSlotUnderMouse();
        for (var slot : event.getContainerScreen().getMenu().slots) {
            int i = slot.getContainerSlot();
            if (!(slot.container instanceof Inventory) || i < 0 || i >= SLOTS || FRESH[i] == 0 || !slot.isActive()) continue;
            if (slot == hover) { FRESH[i] = 0; continue; }
            float a = .20f + .12f * Mth.sin(t * .16f);
            int c = gold(slot.getItem());
            RenderSystem.enableBlend();
            g.fillGradient(slot.x, slot.y + 6, slot.x + 16, slot.y + 16, SmpQuestHud.alpha(c, .016f), SmpQuestHud.alpha(c, a));
            star(g, slot.x + 13.5f, slot.y + 2.5f, t + i * 3, c);
        }
    }

    /** Na barra de baixo o que chegou ganha um brilho que atravessa o espaco. */
    @SubscribeEvent static void hotbar(RenderGuiLayerEvent.Post event) {
        if (!event.getName().equals(VanillaGuiLayers.HOTBAR)) return;
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.options.hideGui || mc.player.isSpectator()) return;
        var g = event.getGuiGraphics();
        float t = mc.level.getGameTime() + event.getPartialTick().getGameTimeDeltaPartialTick(true);
        for (int i = 0; i < 9; i++) {
            var s = mc.player.getInventory().items.get(i);
            if (s.isEmpty()) continue;
            int x = g.guiWidth() / 2 - 88 + i * 20, y = g.guiHeight() - 19;
            float p = (t - SWEEP[i]) / 9;
            if (SWEEP[i] > 0 && p >= 0 && p < 1) {
                int c = gold(s);
                g.pose().pushPose();
                g.pose().translate(0, 0, 250);
                g.drawManaged(() -> { for (int k = 0; k < 16; k++) {
                    int row = Math.round(p * 34) - 9 - k;
                    for (int w = 0; w < 4; w++) if (row + w >= 0 && row + w < 16) g.fill(x + row + w, y + k, x + row + w + 1, y + k + 1, SmpQuestHud.alpha(w == 1 || w == 2 ? 0xFFFFFF : c, (w == 1 || w == 2 ? .6f : .35f) * (1 - p * .5f)));
                } });
                g.pose().popPose();
            }
            if (FRESH[i] > 0 && FbGraphics.on(FbGraphics.Opt.ITENS)) star(g, x + 14, y + 2, t, gold(s));
        }
    }
}
