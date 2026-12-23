package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Mural de recompensas, corpos e guardas no mundo. */
final class FbTiles {
    private FbTiles() {}

    static void register(EntityRenderersEvent.RegisterRenderers e) {
        e.registerBlockEntityRenderer(FbBlocks.MURAL_TILE.get(), c -> new Mural());
        e.registerEntityRenderer(FbEntities.BODY.get(), Body::new);
        e.registerEntityRenderer(FbEntities.GUARD.get(), Guard::new);
        FbDivine.register(e);
    }

    private static final Map<UUID, GameProfile> FACES = new HashMap<>();
    /** Pele de um cartaz: a de agora, se a pessoa esta no jogo; senao a que o servidor guardou. */
    static PlayerSkin skin(CompoundTag t) {
        var id = t.getUUID("id");
        var mc = Minecraft.getInstance();
        var own = FbSkins.away(id);
        if (own != null) return own;
        if (mc.getConnection() != null && mc.getConnection().getPlayerInfo(id) != null || t.getString("x").isEmpty()) return FbDraw.skin(id);
        var profile = FACES.computeIfAbsent(id, k -> { var p = new GameProfile(id, t.getString("n")); p.getProperties().put("textures", t.contains("y") ? new Property("textures", t.getString("x"), t.getString("y")) : new Property("textures", t.getString("x"))); return p; });
        return mc.getSkinManager().getInsecureSkin(profile);
    }

    static final class Mural implements BlockEntityRenderer<FbBlocks.Tile> {
        /** Lugar, giro e tamanho de cada cartaz na madeira. O maior fica no meio. */
        private static final float[][] SPOTS = {{0, 1.42f, -1.5f, .92f}, {-.92f, 1.5f, 4, .74f}, {.93f, 1.46f, -5, .74f}, {-.98f, .78f, -3, .5f}, {.95f, .74f, 3, .5f}};

        @Override public void render(FbBlocks.Tile tile, float partial, PoseStack pose, MultiBufferSource buf, int light, int overlay) {
            var face = tile.getBlockState().getValue(HorizontalDirectionalBlock.FACING);
            int front = net.minecraft.client.renderer.LevelRenderer.getLightColor(tile.getLevel(), tile.getBlockPos().relative(face).above());
            pose.pushPose();
            pose.translate(.5, 0, .5);
            pose.mulPose(Axis.YP.rotationDegrees(180 - face.toYRot() + 180));
            var list = FbClient.posters;
            for (int i = 0; i < Math.min(SPOTS.length, list.size()); i++) {
                var s = SPOTS[i];
                pose.pushPose();
                pose.translate(s[0], s[1], .155 + i * .002);
                pose.mulPose(Axis.ZP.rotationDegrees(s[2]));
                pose.scale(s[3], s[3], s[3]);
                poster(pose, buf, front, list.getCompound(i));
                pose.popPose();
            }
            pose.popPose();
        }

        private static void quad(PoseStack pose, MultiBufferSource buf, ResourceLocation tex, int light, float x0, float y0, float x1, float y1, float z, float u0, float v0, float u1, float v1) {
            VertexConsumer c = buf.getBuffer(RenderType.entityCutoutNoCull(tex));
            var m = pose.last();
            float[][] q = {{x0, y0, u0, v1}, {x1, y0, u1, v1}, {x1, y1, u1, v0}, {x0, y1, u0, v0}};
            for (var v : q) c.addVertex(m, v[0], v[1], z).setColor(-1).setUv(v[2], v[3]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(m, 0, 0, 1);
        }

        private static void part(PoseStack pose, MultiBufferSource buf, ResourceLocation skin, int light, float px, float py, float w, float h, float z, int u, int v) {
            // Unidades de pixel da pele, com a cabeca de 8 centrada na foto.
            float s = .0285f, x = (px - 4) * s, y = .3f - py * s;
            quad(pose, buf, skin, light, x, y - h * s, x + w * s, y, z, u / 64f, v / 64f, (u + w) / 64f, (v + h) / 64f);
        }

        private static void poster(PoseStack pose, MultiBufferSource buf, int light, CompoundTag t) {
            quad(pose, buf, FbDraw.art("cartaz"), light, -.354f, -.5f, .354f, .5f, 0, 0, 0, 1, 1);
            var skin = skin(t);
            var tex = skin.texture();
            int aw = skin.model() == PlayerSkin.Model.SLIM ? 3 : 4;
            part(pose, buf, tex, light, 0, 8, 8, 6.6f, .003f, 20, 20);
            part(pose, buf, tex, light, -aw, 8, aw, 6.6f, .003f, 44, 20);
            part(pose, buf, tex, light, 8, 8, aw, 6.6f, .003f, 36, 52);
            part(pose, buf, tex, light, 0, 8, 8, 6.6f, .005f, 20, 36);
            part(pose, buf, tex, light, 0, 0, 8, 8, .007f, 8, 8);
            part(pose, buf, tex, light, 0, 0, 8, 8, .009f, 40, 8);
            write(pose, buf, light, t.getString("n").toUpperCase(java.util.Locale.ROOT), -.255f, .0068f, .6f);
            write(pose, buf, light, FbMoney.text(t.getLong("v")), -.335f, .0062f, .58f);
        }

        private static void write(PoseStack pose, MultiBufferSource buf, int light, String s, float y, float scale, float max) {
            var font = Minecraft.getInstance().font;
            var c = FbDraw.say(s, FbDraw.WANTED);
            float k = Math.min(scale, max / Math.max(1, font.width(c)));
            pose.pushPose();
            pose.translate(0, y + 4 * k, .006);
            pose.scale(k, -k, k);
            font.drawInBatch(c, -font.width(c) / 2f, 0, 0xFF46281C, false, pose.last().pose(), buf, Font.DisplayMode.POLYGON_OFFSET, 0, light);
            pose.popPose();
        }

        @Override public int getViewDistance() { return 40; }
        @Override public net.minecraft.world.phys.AABB getRenderBoundingBox(FbBlocks.Tile t) { return new net.minecraft.world.phys.AABB(t.getBlockPos()).inflate(1.5, 1.5, 1.5); }
    }

    static final class Body extends LivingEntityRenderer<FbBody, PlayerModel<FbBody>> {
        private final PlayerModel<FbBody> wide, slim;
        Body(EntityRendererProvider.Context c) { super(c, new PlayerModel<>(c.bakeLayer(ModelLayers.PLAYER), false), .4f); wide = model; slim = new PlayerModel<>(c.bakeLayer(ModelLayers.PLAYER_SLIM), true); }
        private static PlayerSkin skin(FbBody b) { var id = b.owner(); return id == null ? net.minecraft.client.resources.DefaultPlayerSkin.get(b.getUUID()) : FbDraw.skin(id); }
        @Override public ResourceLocation getTextureLocation(FbBody b) { return skin(b).texture(); }
        @Override public void render(FbBody b, float yaw, float partial, PoseStack pose, MultiBufferSource buf, int light) { model = skin(b).model() == PlayerSkin.Model.SLIM ? slim : wide; super.render(b, yaw, partial, pose, buf, light); }
        @Override protected void setupRotations(FbBody b, PoseStack pose, float bob, float yaw, float partial, float scale) {
            super.setupRotations(b, pose, bob, yaw, partial, scale);
            if (b.getVehicle() != null) { pose.translate(-.75, .35, .1); pose.mulPose(Axis.ZP.rotationDegrees(-90)); pose.mulPose(Axis.YP.rotationDegrees(-90)); }
            else { pose.translate(0, .16, .85); pose.mulPose(Axis.XP.rotationDegrees(-90)); }
        }
        @Override protected boolean shouldShowName(FbBody b) { return false; }
    }

    /** Guarda da vila, com a mesma forma de gente dos moradores. */
    static final class Guard extends net.minecraft.client.renderer.entity.HumanoidMobRenderer<FbGuard, PlayerModel<FbGuard>> {
        private static final ResourceLocation[] SKINS = java.util.stream.IntStream.rangeClosed(1, 4).mapToObj(i -> ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "textures/entity/guarda/guarda_" + i + ".png")).toArray(ResourceLocation[]::new);
        Guard(EntityRendererProvider.Context c) { super(c, new PlayerModel<>(c.bakeLayer(ModelLayers.PLAYER), false), .5f); }
        @Override public ResourceLocation getTextureLocation(FbGuard g) { return SKINS[Math.floorMod(g.getUUID().hashCode(), SKINS.length)]; }
    }
}
