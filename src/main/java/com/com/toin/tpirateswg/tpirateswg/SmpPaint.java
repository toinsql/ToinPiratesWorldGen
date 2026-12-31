package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.IdMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Do que uma celula da vista ao longe e feita: blocos e pesos (soma {@link #WHOLE}), mais o bioma que os tinge. O servidor nao tem
 * texturas; quem transforma isto em cor e o cliente (SmpLodColors), com a textura do proprio jogo. Bioma negativo = cor pronta.
 */
record SmpPaint(int biome, int[] mix) {
    static final int WHOLE = 16;
    static final SmpPaint NONE = rgb(0);

    static SmpPaint rgb(int rgb) { return new SmpPaint(-1, new int[]{rgb & 0xFFFFFF, WHOLE}); }

    static SmpPaint of(int biome, BlockState state) { return new SmpPaint(biome, new int[]{Block.getId(state), WHOLE}); }

    static int biome(net.minecraft.core.RegistryAccess access, Holder<Biome> biome) {
        IdMap<Biome> ids = access.registryOrThrow(Registries.BIOME);
        return Math.max(0, ids.getId(biome.value()));
    }

    int parts() { return mix.length / 2; }

    @Override public boolean equals(Object o) { return o instanceof SmpPaint p && p.biome == biome && Arrays.equals(p.mix, mix); }
    @Override public int hashCode() { return biome * 31 + Arrays.hashCode(mix); }

    void write(FriendlyByteBuf b) {
        b.writeVarInt(biome + 1);
        b.writeByte(parts());
        for (int i = 0; i < mix.length; i += 2) { b.writeVarInt(mix[i]); b.writeByte(mix[i + 1]); }
    }

    static SmpPaint read(FriendlyByteBuf b) {
        int biome = b.readVarInt() - 1;
        var mix = new int[(b.readByte() & 15) * 2];
        for (int i = 0; i < mix.length; i += 2) { mix[i] = b.readVarInt(); mix[i + 1] = b.readByte(); }
        return new SmpPaint(biome, mix);
    }

    static void write(FriendlyByteBuf b, List<SmpPaint> all) {
        b.writeVarInt(all.size());
        for (var p : all) p.write(b);
    }

    static List<SmpPaint> readAll(FriendlyByteBuf b) {
        int n = b.readVarInt();
        if (n < 0 || n > 1024) throw new io.netty.handler.codec.DecoderException("paleta da vista grande demais: " + n);
        var out = new ArrayList<SmpPaint>(n);
        for (int i = 0; i < n; i++) out.add(read(b));
        return out;
    }

    /** Junta os blocos vistos numa celula e fica com os quatro que mais aparecem. */
    static final class Blend {
        private final it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap sum = new it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap();

        void add(BlockState state, int weight) { if (weight > 0) sum.addTo(Block.getId(state), weight); }
        void add(Blend other) { other.sum.forEach((k, v) -> sum.addTo(k.intValue(), v.intValue())); }
        boolean empty() { return sum.isEmpty(); }

        SmpPaint paint(int biome) {
            if (sum.isEmpty()) return NONE;
            var top = new ArrayList<>(sum.int2IntEntrySet());
            top.sort((a, b) -> a.getIntValue() != b.getIntValue() ? Integer.compare(b.getIntValue(), a.getIntValue()) : Integer.compare(a.getIntKey(), b.getIntKey()));
            int total = 0, n = Math.min(4, top.size());
            for (int i = 0; i < n; i++) total += top.get(i).getIntValue();
            var parts = new int[8];
            int used = 0, left = WHOLE;
            for (int i = 1; i < n; i++) {
                int w = Math.round((float) WHOLE * top.get(i).getIntValue() / total);
                if (w == 0) continue;
                parts[2 + 2 * used] = top.get(i).getIntKey();
                parts[3 + 2 * used++] = w;
                left -= w;
            }
            parts[0] = top.getFirst().getIntKey();
            parts[1] = Math.max(1, left);
            return new SmpPaint(biome, Arrays.copyOf(parts, 2 + 2 * used));
        }
    }
}
