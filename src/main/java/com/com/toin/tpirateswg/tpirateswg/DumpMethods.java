package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.world.level.chunk.ChunkGenerator;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.stream.Collectors;

public class DumpMethods {
    public static void main(String[] args) {
        System.out.println(Arrays.stream(ChunkGenerator.class.getDeclaredMethods())
            .map(m -> m.getName() + " " + Arrays.toString(m.getParameterTypes()))
            .collect(Collectors.joining("\n")));
    }
}
