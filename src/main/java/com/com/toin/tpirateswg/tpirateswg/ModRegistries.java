package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.function.Supplier;

public class ModRegistries {
    public static final DeferredRegister<MapCodec<? extends BiomeSource>> BIOME_SOURCES =
            DeferredRegister.create(Registries.BIOME_SOURCE, "tpirateswg");

    public static final DeferredRegister<MapCodec<? extends ChunkGenerator>> CHUNK_GENERATORS =
            DeferredRegister.create(Registries.CHUNK_GENERATOR, "tpirateswg");

    // AQUI ESTÁ A LINHA QUE FALTAVA: A "gaveta" de itens do mod!
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("tpirateswg");

    public static final Supplier<MapCodec<PiratesBiomeSource>> PIRATES_SOURCE =
            BIOME_SOURCES.register("gerador_de_fronteira", () -> PiratesBiomeSource.CODEC);

    public static final Supplier<MapCodec<PiratesChunkGenerator>> PIRATES_GENERATOR =
            CHUNK_GENERATORS.register("pirates_generator", () -> PiratesChunkGenerator.CODEC);

    // Registrando o Logue Pose
    public static final Supplier<Item> LOGUE_POSE = ITEMS.register("logue_pose",
            () -> new LoguePoseItem(new Item.Properties().stacksTo(1)));
}