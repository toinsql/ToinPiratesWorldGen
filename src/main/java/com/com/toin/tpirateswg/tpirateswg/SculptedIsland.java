package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.InflaterInputStream;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;

record SculptedIsland(int cellX, int cellZ, Holder<Biome> biome, Heights heights, Optional<Palette> surface) {
    static final int CELL_LIMIT = 29999;
    static final Codec<SculptedIsland> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.intRange(-CELL_LIMIT, CELL_LIMIT).fieldOf("cell_x").forGetter(SculptedIsland::cellX),
            Codec.intRange(-CELL_LIMIT, CELL_LIMIT).fieldOf("cell_z").forGetter(SculptedIsland::cellZ),
            Biome.CODEC.fieldOf("biome").forGetter(SculptedIsland::biome),
            Heights.CODEC.fieldOf("heights").forGetter(SculptedIsland::heights),
            Palette.CODEC.optionalFieldOf("surface").forGetter(SculptedIsland::surface)
    ).apply(instance, SculptedIsland::new));

    int height(int x, int z) {
        return heights.at(Math.floorMod(x, NaturalIslands.CELL_SIZE), Math.floorMod(z, NaturalIslands.CELL_SIZE));
    }

    record Palette(BlockState top, BlockState under, BlockState underwater) {
        static final Codec<Palette> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                BlockState.CODEC.fieldOf("top").forGetter(Palette::top),
                BlockState.CODEC.fieldOf("under").forGetter(Palette::under),
                BlockState.CODEC.fieldOf("underwater").forGetter(Palette::underwater)
        ).apply(instance, Palette::new));
    }

    static final class Heights {
        private static final int SIZE = NaturalIslands.CELL_SIZE;
        private static final int SEGMENT_LENGTH = 16000;
        static final Codec<Heights> CODEC = Codec.STRING.listOf().comapFlatMap(Heights::decode, Heights::encode);

        private final short[] values;

        private Heights(short[] values) {
            this.values = values;
        }

        int at(int x, int z) {
            return values[z * SIZE + x];
        }

        static DataResult<Heights> decode(List<String> segments) {
            if (segments.isEmpty() || segments.size() > 180 || segments.stream().anyMatch(s -> s.length() > SEGMENT_LENGTH)) {
                return DataResult.error(() -> "Invalid compressed heightmap size");
            }
            try {
                byte[] compressed = Base64.getDecoder().decode(String.join("", segments));
                short[] values = new short[SIZE * SIZE];
                try (var stream = new DataInputStream(new InflaterInputStream(new ByteArrayInputStream(compressed)))) {
                    for (int z = 0; z < SIZE; z++) {
                        for (int x = 0; x < SIZE; x++) {
                            short value = stream.readShort();
                            if (value < NaturalIslands.MIN_BUILD_Y || value > NaturalIslands.MAX_BUILD_Y
                                    || (!NaturalIslands.editable(x, z) && value > NaturalIslands.SEA_LEVEL - 2)) {
                                int invalidX = x;
                                int invalidZ = z;
                                return DataResult.error(() -> "Invalid height at " + invalidX + ", " + invalidZ);
                            }
                            values[z * SIZE + x] = value;
                        }
                    }
                    if (stream.read() != -1) return DataResult.error(() -> "Extra data in heightmap");
                }
                return DataResult.success(new Heights(values));
            } catch (IllegalArgumentException | IOException e) {
                return DataResult.error(() -> "Unreadable heightmap: " + e.getMessage());
            }
        }

        List<String> encode() {
            var output = new ByteArrayOutputStream();
            try (var stream = new DataOutputStream(new DeflaterOutputStream(output))) {
                for (short value : values) stream.writeShort(value);
            } catch (IOException e) {
                throw new IllegalStateException("Could not encode heightmap", e);
            }
            String encoded = Base64.getEncoder().encodeToString(output.toByteArray());
            var segments = new ArrayList<String>();
            for (int i = 0; i < encoded.length(); i += SEGMENT_LENGTH) {
                segments.add(encoded.substring(i, Math.min(i + SEGMENT_LENGTH, encoded.length())));
            }
            return segments;
        }
    }
}
