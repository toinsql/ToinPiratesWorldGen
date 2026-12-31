package com.com.toin.tpirateswg.tpirateswg;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

/**
 * Cor de um bloco visto de longe: a media da textura que o jogador tem instalada, tingida pelo bioma como no jogo. So a linha do
 * desenho usa. Cada celula vira duas cores (o que domina e o que salpica), que o shader espalha em pontos do tamanho de um bloco.
 */
final class SmpLodColors {
    private static final Long2IntOpenHashMap KNOWN = new Long2IntOpenHashMap(), FLANKS = new Long2IntOpenHashMap();
    private static final Map<TextureAtlasSprite, float[]> SPRITES = new IdentityHashMap<>();
    private static final RandomSource DICE = RandomSource.create(42);

    private SmpLodColors() {}

    static void forget() { KNOWN.clear(); FLANKS.clear(); SPRITES.clear(); }

    /** Sem quads (bau, placa) ou com textura ilegivel, vale a cor de mapa do bloco. */
    static int block(int state, int biome) { return face(KNOWN, Direction.UP, state, biome); }

    /** Do mar a encosta mostra o lado dos blocos: no pasto e terra com um fio de capim, nao so o verde de cima.
     *  {@code top} e a cor da face de cima; o lado sai com o mesmo salpico dela. O bit 24 diz que e solo raso, com pedra embaixo. */
    static int flank(SmpPaint paint, double tone, int top) {
        if (paint == null || paint.parts() == 0) return 0;
        var mix = paint.mix();
        int soil = -1, most = 0;
        if (paint.biome() >= 0) for (int i = 0; i < mix.length; i += 2) if (mix[i + 1] > most && SmpSwatch.cover(Block.stateById(mix[i])) == 0) { soil = mix[i]; most = mix[i + 1]; }
        if (soil < 0) return top & ~(1 << 24);
        int side = SmpLod.shade(face(FLANKS, Direction.NORTH, soil, paint.biome()), tone), out = top >>> 24 & 254 | (Block.stateById(soil).is(net.minecraft.tags.BlockTags.DIRT) ? 1 : 0);
        for (int n = 16; n >= 0; n -= 8) out = out << 8 | ((side >> n & 255) * 5 + (top >> n & 255) * 3) / 8;
        return out;
    }

    private static int face(Long2IntOpenHashMap known, Direction from, int state, int biome) {
        long key = (long) state << 32 | biome;
        if (known.containsKey(key)) return known.get(key);
        int rgb;
        try { rgb = measure(Block.stateById(state), biome, from); }
        catch (RuntimeException | LinkageError e) { rgb = SmpLod.color(Block.stateById(state)); }
        known.put(key, rgb);
        return rgb;
    }

    private static int measure(BlockState state, int biome, Direction from) {
        var mc = Minecraft.getInstance();
        var model = mc.getBlockRenderer().getBlockModel(state);
        DICE.setSeed(42);
        var quads = model.getQuads(state, from, DICE);
        if (quads.isEmpty()) { DICE.setSeed(42); quads = model.getQuads(state, null, DICE); }
        if (quads.isEmpty()) { DICE.setSeed(42); quads = model.getQuads(state, Direction.NORTH, DICE); }
        var sum = new float[4];
        boolean herb = SmpSwatch.cover(state) == SmpSwatch.HERB;
        var here = new Here(mc.level.registryAccess().registryOrThrow(Registries.BIOME).byId(biome));
        for (int i = 0; i < Math.min(8, quads.size()); i++) {
            var quad = quads.get(i);
            var c = sprite(quad.getSprite(), herb);
            if (c == null) continue;
            int tint = quad.isTinted() ? mc.getBlockColors().getColor(state, here, BlockPos.ZERO, quad.getTintIndex()) : -1;
            for (int n = 0; n < 3; n++) sum[n] += c[n] * linear((tint >> 16 - 8 * n & 255) / 255f) * c[3];
            sum[3] += c[3];
        }
        if (sum[3] <= 0) {
            var c = sprite(model.getParticleIcon(net.neoforged.neoforge.client.model.data.ModelData.EMPTY), herb);
            if (c == null) return SmpLod.color(state);
            System.arraycopy(c, 0, sum, 0, 4);
            for (int n = 0; n < 3; n++) sum[n] *= c[3];
        }
        // Entre as folhas aparece a sombra de dentro da copa.
        float solid = state.getBlock() instanceof net.minecraft.world.level.block.LeavesBlock ? .62f + .38f * sum[3] / Math.max(1, Math.min(8, quads.size())) : 1;
        int rgb = 0;
        for (int n = 0; n < 3; n++) rgb = rgb << 8 | (int) (Math.clamp(solid * gamma(sum[n] / sum[3]), 0, 1) * 255 + .5f);
        return rgb;
    }

    /** Media dos pontos visiveis e a parte da figura que eles ocupam. */
    private static float[] sprite(TextureAtlasSprite s, boolean herb) {
        if (SPRITES.containsKey(s)) return SPRITES.get(s);
        float[] out = null;
        int w = s.contents().width(), h = s.contents().height();
        if (!s.contents().name().equals(MissingTextureAtlasSprite.getLocation())) try {
            var sum = new double[3];
            int count = 0, seen = 0, step = Math.max(1, w / 32), first = 0, last = h;
            if (herb) {
                // Na planta vale a metade de cima do desenho: a petala fica no alto e tapa o caule de quem olha do mar.
                first = h;
                last = 0;
                for (int y = 0; y < h; y += step) for (int x = 0; x < w; x += step) if (s.getPixelRGBA(0, x, y) >>> 24 >= 26) { first = Math.min(first, y); last = Math.max(last, y + 1); }
                last = first + (last - first + 1) / 2;
            }
            for (int y = first; y < last; y += step) for (int x = 0; x < w; x += step) {
                int p = s.getPixelRGBA(0, x, y);
                seen++;
                if ((p >>> 24) < 26) continue;
                count++;
                for (int n = 0; n < 3; n++) sum[n] += linear((p >> 8 * n & 255) / 255f);
            }
            if (count > 0) out = new float[]{(float) (sum[0] / count), (float) (sum[1] / count), (float) (sum[2] / count), (float) count / seen};
        } catch (RuntimeException e) { out = null; }
        SPRITES.put(s, out);
        return out;
    }

    private static float linear(float v) { return (float) Math.pow(v, 2.2); }
    private static float gamma(float v) { return (float) Math.pow(v, 1 / 2.2); }

    /** Cor que domina no resultado (com a parte do salpico no byte alto) e a cor do salpico em {@code spot[at]}. */
    static int resolve(SmpPaint paint, double tone, int[] spot, int at) {
        if (paint == null || paint.parts() == 0) { spot[at] = 0; return 0; }
        var mix = paint.mix();
        int base = paint.biome() < 0 ? mix[0] : block(mix[0], paint.biome());
        int share, other;
        if (mix.length == 2) {
            // Um bloco so: o salpico e o proprio grao da textura.
            other = SmpLod.shade(base, .9);
            share = 90;
        } else {
            var sum = new float[3];
            int weight = 0;
            for (int i = 2; i < mix.length; i += 2) {
                int c = block(mix[i], paint.biome());
                for (int n = 0; n < 3; n++) sum[n] += linear((c >> 16 - 8 * n & 255) / 255f) * mix[i + 1];
                weight += mix[i + 1];
            }
            other = 0;
            for (int n = 0; n < 3; n++) other = other << 8 | (int) (gamma(sum[n] / weight) * 255 + .5f);
            share = Math.min(230, 255 * weight / (weight + mix[1]));
        }
        spot[at] = SmpLod.shade(other, tone);
        return share << 24 | SmpLod.shade(base, tone);
    }

    /** O jogo pergunta o tom de grama e folha a um lugar; este responde sempre com o mesmo bioma. */
    private record Here(Biome biome) implements BlockAndTintGetter {
        @Override public float getShade(Direction d, boolean shade) { return 1; }
        @Override public net.minecraft.world.level.lighting.LevelLightEngine getLightEngine() { return Minecraft.getInstance().level.getLightEngine(); }
        @Override public int getBlockTint(BlockPos p, ColorResolver r) { return biome == null ? -1 : r.getColor(biome, p.getX(), p.getZ()); }
        @Override public BlockEntity getBlockEntity(BlockPos p) { return null; }
        @Override public BlockState getBlockState(BlockPos p) { return EmptyBlockGetter.INSTANCE.getBlockState(p); }
        @Override public FluidState getFluidState(BlockPos p) { return EmptyBlockGetter.INSTANCE.getFluidState(p); }
        @Override public int getHeight() { return 384; }
        @Override public int getMinBuildHeight() { return -64; }
    }
}
