package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.client.model.data.ModelData;

final class StudioClientModels {
    private static final ResourceLocation BLOCK_ATLAS = net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS;
    private static final java.util.concurrent.ConcurrentMap<ResourceLocation, byte[]> ATLASES = new java.util.concurrent.ConcurrentHashMap<>();

    private StudioClientModels() {}

    static byte[] asset(ResourceLocation texture) throws IOException {
        var resource = Minecraft.getInstance().getResourceManager().getResource(texture);
        if (resource.isPresent()) {
            try (var input = resource.get().open()) {
                return input.readAllBytes();
            }
        }
        if (!texture.getPath().startsWith("textures/atlas/")) return null;
        byte[] cached = ATLASES.get(texture);
        if (cached != null) return cached;
        try {
            byte[] image = Minecraft.getInstance().submit(() -> atlas(texture)).get(10, java.util.concurrent.TimeUnit.SECONDS);
            if (image != null) ATLASES.put(texture, image);
            return image;
        } catch (Exception error) {
            throw new IOException("A textura do atlas está indisponível", error);
        }
    }

    private static byte[] atlas(ResourceLocation id) {
        var texture = Minecraft.getInstance().getTextureManager().getTexture(id);
        if (!(texture instanceof net.minecraft.client.renderer.texture.TextureAtlas)) return null;
        int previous = org.lwjgl.opengl.GL11.glGetInteger(org.lwjgl.opengl.GL11.GL_TEXTURE_BINDING_2D);
        texture.bind();
        try {
            int width = org.lwjgl.opengl.GL11.glGetTexLevelParameteri(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, 0,
                    org.lwjgl.opengl.GL11.GL_TEXTURE_WIDTH);
            int height = org.lwjgl.opengl.GL11.glGetTexLevelParameteri(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, 0,
                    org.lwjgl.opengl.GL11.GL_TEXTURE_HEIGHT);
            if (width < 1 || height < 1) return null;
            try (var image = new com.mojang.blaze3d.platform.NativeImage(width, height, false)) {
                image.downloadTexture(0, false);
                return image.asByteArray();
            } catch (IOException error) {
                throw new java.io.UncheckedIOException(error);
            }
        } finally {
            com.mojang.blaze3d.systems.RenderSystem.bindTexture(previous);
        }
    }

    static JsonObject block(String input) {
        var client = Minecraft.getInstance();
        try {
            var state = BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), input, false).blockState();
            var result = new JsonObject();
            var quads = new JsonArray();
            result.add("faces", quads);
            result.addProperty("opaque", state.isSolidRender(EmptyBlockGetter.INSTANCE, BlockPos.ZERO));
            if (state.isAir()) return result;
            if (state.getBlock() instanceof net.minecraft.world.level.block.LiquidBlock && client.level != null) {
                var captured = new ModelVertices();
                client.getBlockRenderer().renderLiquid(BlockPos.ZERO, new LiquidSample(state, client.level),
                        captured, state, state.getFluidState());
                appendQuads(quads, BLOCK_ATLAS, true, captured);
                return result;
            }
            if (state.getRenderShape() == RenderShape.ENTITYBLOCK_ANIMATED && state.getBlock() instanceof EntityBlock block) {
                var entity = block.newBlockEntity(BlockPos.ZERO, state);
                if (entity != null && client.level != null) {
                    entity.setLevel(client.level);
                    appendBlockEntity(client, quads, entity);
                }
                return result;
            }
            if (state.getRenderShape() != RenderShape.MODEL) return result;
            var model = client.getBlockRenderer().getBlockModel(state);
            var random = RandomSource.create(42L);
            for (var layer : model.getRenderTypes(state, random, ModelData.EMPTY)) {
                random.setSeed(42L);
                for (var quad : model.getQuads(state, null, random, ModelData.EMPTY, layer)) {
                    quads.add(blockFace(client, state, quad, null, layer));
                }
                for (var direction : Direction.values()) {
                    random.setSeed(42L);
                    for (var quad : model.getQuads(state, direction, random, ModelData.EMPTY, layer)) {
                        quads.add(blockFace(client, state, quad, direction, layer));
                    }
                }
            }
            if (state.getBlock() instanceof EntityBlock block && client.level != null) {
                var entity = block.newBlockEntity(BlockPos.ZERO, state);
                if (entity != null) {
                    entity.setLevel(client.level);
                    appendBlockEntity(client, quads, entity);
                }
            }
            return result;
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException error) {
            throw new IllegalArgumentException(error.getRawMessage().getString());
        }
    }

    private static <T extends net.minecraft.world.level.block.entity.BlockEntity> void appendBlockEntity(
            Minecraft client, JsonArray quads, T block) {
        var renderer = client.getBlockEntityRenderDispatcher().getRenderer(block);
        if (renderer == null) return;
        var buffers = new LinkedHashMap<RenderType, ModelVertices>();
        renderer.render(block, 0, new PoseStack(), type -> buffers.computeIfAbsent(type, ignored -> new ModelVertices()),
                LightTexture.FULL_BRIGHT, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);
        buffers.forEach((layer, data) -> appendLayer(quads, layer, data));
    }

    private static JsonObject blockFace(Minecraft client, net.minecraft.world.level.block.state.BlockState state,
                                        BakedQuad quad, Direction cull, RenderType layer) {
        var sprite = quad.getSprite();
        var resource = sprite.contents().name();
        var face = new JsonObject();
        face.addProperty("texture", resource.withPath(path -> "textures/" + path + ".png").toString());
        face.addProperty("frame_width", sprite.contents().width());
        face.addProperty("frame_height", sprite.contents().height());
        face.addProperty("translucent", layer == RenderType.translucent());
        if (cull != null) face.addProperty("cull", cull.getName());
        if (quad.isTinted()) {
            face.addProperty("tint", client.getBlockColors().getColor(state, null, null, quad.getTintIndex()) & 0xffffff);
        }
        var vertices = new JsonArray();
        int[] data = quad.getVertices();
        int stride = data.length / 4;
        for (int i = 0; i < data.length; i += stride) {
            var point = new JsonArray();
            for (int axis = 0; axis < 3; axis++) point.add(Float.intBitsToFloat(data[i + axis]));
            point.add((Float.intBitsToFloat(data[i + 4]) - sprite.getU0()) / (sprite.getU1() - sprite.getU0()));
            point.add((Float.intBitsToFloat(data[i + 5]) - sprite.getV0()) / (sprite.getV1() - sprite.getV0()));
            vertices.add(point);
        }
        face.add("vertices", vertices);
        return face;
    }

    static JsonObject entity(ResourceLocation id) {
        var client = Minecraft.getInstance();
        if (client.level == null) throw new IllegalStateException("Entre em um mundo para visualizar a entidade.");
        var type = BuiltInRegistries.ENTITY_TYPE.getOptional(id)
                .orElseThrow(() -> new IllegalArgumentException("Entidade indisponível: " + id));
        var entity = type.create(client.level);
        if (entity == null || type == net.minecraft.world.entity.EntityType.PLAYER) {
            throw new IllegalArgumentException("Esta entidade precisa de dados adicionais para renderizar.");
        }
        var buffers = new LinkedHashMap<RenderType, ModelVertices>();
        var dispatcher = client.getEntityRenderDispatcher();
        var renderer = dispatcher.getRenderer(entity);
        renderer.render(entity, 0, 0, new PoseStack(),
                layer -> buffers.computeIfAbsent(layer, ignored -> new ModelVertices()), LightTexture.FULL_BRIGHT);
        var faces = new JsonArray();
        buffers.forEach((layer, captured) -> appendLayer(faces, layer, captured));
        if (faces.isEmpty()) throw new IllegalArgumentException("O renderizador da entidade não expôs uma malha de quadriláteros.");
        var result = new JsonObject();
        result.add("faces", faces);
        return result;
    }

    private static void appendLayer(JsonArray faces, RenderType layer, ModelVertices captured) {
        if (!(layer instanceof RenderType.CompositeRenderType composite)
                || layer.mode() != com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS) return;
        var textureState = composite.state().textureState;
        ResourceLocation texture = textureState instanceof RenderStateShard.TextureStateShard single
                ? single.texture.orElse(null) : textureState instanceof RenderStateShard.MultiTextureStateShard multi
                ? multi.cutoutTexture.orElse(null) : null;
        if (texture != null) appendQuads(faces, texture, layer.toString().contains("translucent"), captured);
    }

    private static void appendQuads(JsonArray faces, ResourceLocation texture, boolean translucent, ModelVertices captured) {
        for (int i = 0; i + 3 < captured.vertices.size(); i += 4) {
            var face = new JsonObject();
            face.addProperty("texture", texture.toString());
            face.addProperty("translucent", translucent);
            var vertices = new JsonArray();
            for (int j = i; j < i + 4; j++) vertices.add(captured.vertices.get(j));
            face.add("vertices", vertices);
            faces.add(face);
        }
    }

    static JsonObject render(Supplier<JsonObject> job) throws Exception {
        // GeckoLib emissive layers synchronously submit texture work. Run outside
        // Minecraft's reentrant task pump so those nested calls can execute inline.
        var result = new java.util.concurrent.CompletableFuture<JsonObject>();
        com.mojang.blaze3d.systems.RenderSystem.recordRenderCall(() -> {
            if (result.isDone()) return;
            try {
                result.complete(job.get());
            } catch (Exception failure) {
                result.completeExceptionally(failure);
            }
        });
        return result.orTimeout(12, java.util.concurrent.TimeUnit.SECONDS).get();
    }

    private record LiquidSample(BlockState liquid, net.minecraft.client.multiplayer.ClientLevel level) implements BlockAndTintGetter {
        @Override public BlockState getBlockState(BlockPos pos) { return pos.equals(BlockPos.ZERO) ? liquid : Blocks.AIR.defaultBlockState(); }
        @Override public FluidState getFluidState(BlockPos pos) { return getBlockState(pos).getFluidState(); }
        @Override public net.minecraft.world.level.block.entity.BlockEntity getBlockEntity(BlockPos pos) { return null; }
        @Override public float getShade(Direction direction, boolean shade) { return level.getShade(direction, shade); }
        @Override public net.minecraft.world.level.lighting.LevelLightEngine getLightEngine() { return level.getLightEngine(); }
        @Override public int getBlockTint(BlockPos pos, net.minecraft.world.level.ColorResolver resolver) {
            return level.getBlockTint(pos, resolver);
        }
        @Override public int getHeight() { return level.getHeight(); }
        @Override public int getMinBuildHeight() { return level.getMinBuildHeight(); }
    }

    private static final class ModelVertices implements VertexConsumer {
        private final List<JsonArray> vertices = new ArrayList<>();
        private JsonArray point;

        @Override public VertexConsumer addVertex(float x, float y, float z) {
            point = new JsonArray();
            point.add(x);
            point.add(y);
            point.add(z);
            point.add(0);
            point.add(0);
            point.add(1);
            point.add(1);
            point.add(1);
            vertices.add(point);
            return this;
        }

        @Override public VertexConsumer setUv(float u, float v) {
            point.set(3, new com.google.gson.JsonPrimitive(u));
            point.set(4, new com.google.gson.JsonPrimitive(v));
            return this;
        }

        @Override public VertexConsumer setColor(int r, int g, int b, int a) {
            point.set(5, new com.google.gson.JsonPrimitive(r / 255.0f));
            point.set(6, new com.google.gson.JsonPrimitive(g / 255.0f));
            point.set(7, new com.google.gson.JsonPrimitive(b / 255.0f));
            return this;
        }
        @Override public VertexConsumer setUv1(int u, int v) { return this; }
        @Override public VertexConsumer setUv2(int u, int v) { return this; }
        @Override public VertexConsumer setNormal(float x, float y, float z) { return this; }
    }
}
