package com.com.toin.tpirateswg.tpirateswg;

import java.util.concurrent.atomic.LongAdder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Com folhas detalhadas o jogo desenha as duas faces entre cada par de folhas, ate no miolo da copa, atras de camadas que ja taparam tudo. Aqui a face
 * entre duas folhas que estao as duas cercadas de folha por todos os lados fica de fora. A casca e a camada logo atras dela continuam inteiras, entao
 * quem olha pelos furos ainda ve folha atras de folha.
 */
public final class FbCanopy {
    /** Ligada so nos testes, para comparar a mesma arvore com e sem. */
    static volatile boolean whole = Boolean.getBoolean("tpirateswg.copaInteira");
    private static final boolean COUNT = Boolean.getBoolean("tpirateswg.contaCopa");
    static final LongAdder kept = new LongAdder(), cut = new LongAdder();
    private static final Direction[] SIDES = Direction.values();

    private FbCanopy() {}

    public static boolean buried(BlockState leaf, BlockGetter view, BlockPos at, Direction side) {
        if (whole || !(leaf.getBlock() instanceof LeavesBlock)) return false;
        int dx = side.getStepX(), dy = side.getStepY(), dz = side.getStepZ(), x = at.getX(), y = at.getY(), z = at.getZ();
        var p = new BlockPos.MutableBlockPos();
        if (!(view.getBlockState(p.set(x + dx, y + dy, z + dz)).getBlock() instanceof LeavesBlock)) return false;
        boolean in = wrapped(view, p, x, y, z, side) && wrapped(view, p, x + dx, y + dy, z + dz, side.getOpposite());
        if (COUNT) { (in ? cut : kept).increment(); }
        return in;
    }

    static String tally() { return "folhas: " + kept.sum() + " faces de dentro desenhadas, " + cut.sum() + " poupadas"; }

    private static boolean wrapped(BlockGetter view, BlockPos.MutableBlockPos p, int x, int y, int z, Direction known) {
        for (var d : SIDES) {
            if (d == known) continue;
            var s = view.getBlockState(p.set(x + d.getStepX(), y + d.getStepY(), z + d.getStepZ()));
            if (!(s.getBlock() instanceof LeavesBlock) && !s.isSolidRender(view, p)) return false;
        }
        return true;
    }
}
