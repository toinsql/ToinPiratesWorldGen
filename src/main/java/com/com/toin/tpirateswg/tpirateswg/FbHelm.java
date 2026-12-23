package com.com.toin.tpirateswg.tpirateswg;

import com.com.toin.tpirateswg.tpirateswg.FbPerson.Role;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Pontes com o mod de navegacao, chamadas pelos mixins. */
public final class FbHelm {
    private static double speed = 1;

    private FbHelm() {}

    public static void sail(Level level, BlockPos pos) { speed = level instanceof ServerLevel s ? FbShips.drive(s, pos)[0] : 1; }
    public static double speed() { return speed; }
    public static double turn(ServerLevel level, BlockPos pos) { return FbShips.drive(level, pos)[1]; }

    public static void patch(Player p, ItemStack stack, int n) {
        if (!FbPerson.is(p, Role.CARPINTEIRO)) stack.shrink(n);
        if (p instanceof net.minecraft.server.level.ServerPlayer sp) FbHorizon.deed(sp, FbPerson.Path.ARTIFICE, "remendo", 6, "Tapei um furo no casco antes que o mar entrasse.");
    }
}
