package com.com.toin.tpirateswg.tpirateswg;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;

public class ExampleModClient {
    static final int FRAME_COUNT = 32;
    private static final ResourceLocation ANGLE = ResourceLocation.withDefaultNamespace("angle");

    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ModRegistries.LOG_POSES.forEach(pose -> ItemProperties.register(pose.get(),
                ANGLE, (stack, level, entity, seed) -> frame(stack, level, entity, 0) / (float) FRAME_COUNT)));
    }

    static void registerPoseFrames(ModelEvent.RegisterAdditional event) {
        for (int frame = 0; frame < FRAME_COUNT; frame++) event.register(frameModel(frame));
    }

    static void bakeTriplePoses(ModelEvent.ModifyBakingResult event) {
        var models = event.getModels();
        var headFrames = new ArrayList<List<List<BakedQuad>>>(3);
        for (int head = 0; head < 3; head++) {
            var frames = new ArrayList<List<BakedQuad>>(FRAME_COUNT);
            for (int i = 0; i < FRAME_COUNT; i++) {
                var model = models.get(frameModel(i));
                if (model == null) return;
                int slot = head;
                frames.add(model.getQuads(null, null, RandomSource.create(42)).stream()
                        .map(quad -> placeHead(quad, slot)).toList());
            }
            headFrames.add(List.copyOf(frames));
        }
        for (Supplier<LoguePoseItem> entry : ModRegistries.LOG_POSES) {
            var item = entry.get();
            if (item.heads() != 3) continue;
            var key = ModelResourceLocation.inventory(BuiltInRegistries.ITEM.getKey(item));
            var base = models.get(key);
            if (base != null) models.put(key, new TriplePoseModel(base, headFrames));
        }
    }

    private static ModelResourceLocation frameModel(int frame) {
        return ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID,
                "item/triple_needle_" + frameName(frame)));
    }

    static String frameName(int frame) {
        return frame < 10 ? "0" + frame : Integer.toString(frame);
    }

    private static BakedQuad placeHead(BakedQuad quad, int head) {
        int[] data = quad.getVertices().clone();
        int stride = data.length / 4;
        float x = (29 + head * 45) / 148f;
        for (int i = 0; i < data.length; i += stride) {
            data[i] = Float.floatToIntBits(x + (Float.intBitsToFloat(data[i]) - .5f) * .26f);
            data[i + 1] = Float.floatToIntBits(.5f + (Float.intBitsToFloat(data[i + 1]) - .5f) * .26f);
            data[i + 2] = Float.floatToIntBits(.5f + (Float.intBitsToFloat(data[i + 2]) - .5f) * 1.35f);
        }
        return new BakedQuad(data, quad.getTintIndex(), quad.getDirection(), quad.getSprite(), quad.isShade(),
                quad.hasAmbientOcclusion());
    }

    static int frame(ItemStack stack, ClientLevel clientLevel, LivingEntity entity, int head) {
        Entity reference = entity != null ? entity : stack.getFrame();
        if (reference == null) return 0;
        Level level = clientLevel == null ? reference.level() : clientLevel;
        CompoundTag data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        long time = level.getGameTime();
        if (level.isClientSide && SmpRemakeClient.clockwork(reference.getX(), reference.getZ())) {
            // Ilha do Relógio: a agulha dispara, trava e volta.
            long beat = Mth.getSeed((int) (time / 14), head, 77) >> 11;
            return Math.floorMod((int) (beat % 3 == 0 ? beat / 3 : time * (beat % 2 == 0 ? 3 : -2)), FRAME_COUNT);
        }
        boolean triple = stack.getItem() instanceof LoguePoseItem pose && pose.heads() == 3;
        if (!triple && data.contains("RechargeDuration")) {
            long remaining = LoguePoseItem.remaining(data, time);
            return Math.floorMod(Math.round(-remaining * (FRAME_COUNT * 8.0f / 360.0f)), FRAME_COUNT);
        }
        var targets = data.getList(LoguePoseItem.DESTINATIONS, Tag.TAG_COMPOUND);
        if (!level.dimension().equals(Level.OVERWORLD) || head >= targets.size()) return 0;
        var target = targets.getCompound(head);
        var position = BlockPos.of(target.getLong("Position"));
        double yaw = Mth.wrapDegrees(reference.getYRot()) / 360.0;
        double direction = Math.atan2(position.getZ() + .5 - reference.getZ(), position.getX() + .5 - reference.getX())
                / (Math.PI * 2);
        // The red end sits opposite the direction encoded by the sprite frame.
        int pointer = (int) Math.round((.75 - yaw + direction) * FRAME_COUNT) + FRAME_COUNT / 2;
        int instability = triple ? Math.clamp(target.getInt("Instability"), 0, 3) : 0;
        int amplitude = switch (instability) { case 1 -> 1; case 2 -> 2; case 3 -> 4; default -> 0; };
        if (amplitude > 0) {
            long wobble = Mth.getSeed((int) (time / 2), head, position.getX() ^ position.getZ());
            pointer += Math.floorMod(wobble, amplitude * 2 + 1) - amplitude;
        }
        return Math.floorMod(pointer, FRAME_COUNT);
    }

    private static final class TriplePoseModel extends BakedModelWrapper<BakedModel> {
        private final Cache<Integer, BakedModel> renders = CacheBuilder.newBuilder().maximumSize(128).build();
        private final ItemOverrides override;

        TriplePoseModel(BakedModel base, List<List<List<BakedQuad>>> headFrames) {
            super(base);
            var housing = List.copyOf(base.getQuads(null, null, RandomSource.create(42)));
            override = new ItemOverrides() {
                @Override
                public BakedModel resolve(BakedModel model, ItemStack stack, ClientLevel level, LivingEntity entity, int seed) {
                    int a = frame(stack, level, entity, 0);
                    int b = frame(stack, level, entity, 1);
                    int c = frame(stack, level, entity, 2);
                    int key = (a << 10) | (b << 5) | c;
                    var cached = renders.getIfPresent(key);
                    if (cached != null) return cached;
                    var quads = new ArrayList<>(housing);
                    quads.addAll(headFrames.get(0).get(a));
                    quads.addAll(headFrames.get(1).get(b));
                    quads.addAll(headFrames.get(2).get(c));
                    var result = new PoseFrame(originalModel, List.copyOf(quads));
                    renders.put(key, result);
                    return result;
                }
            };
        }

        @Override
        public ItemOverrides getOverrides() { return override; }
    }

    private static final class PoseFrame extends BakedModelWrapper<BakedModel> {
        private final List<BakedQuad> quads;

        PoseFrame(BakedModel base, List<BakedQuad> quads) {
            super(base);
            this.quads = quads;
        }

        @Override
        public BakedModel applyTransform(ItemDisplayContext context, PoseStack pose, boolean leftHand) {
            originalModel.applyTransform(context, pose, leftHand);
            return this;
        }

        @Override
        public List<BakedModel> getRenderPasses(ItemStack stack, boolean fabulous) { return List.of(this); }

        @Override
        public List<BakedQuad> getQuads(BlockState state, Direction face, RandomSource random) {
            return face == null ? quads : List.of();
        }
    }
}

