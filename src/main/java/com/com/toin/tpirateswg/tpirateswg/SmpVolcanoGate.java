package com.com.toin.tpirateswg.tpirateswg;

import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.phys.Vec3;

/**
 * Geometria da Garganta do Vulcão (descida para o Inferno).
 *
 * <p>Superfície: a cratera é um lago de lava aberto até o nível do mar, com um canal de água ao sul. Ao norte,
 * um túnel de lava desce ~100 blocos por dentro do Vulcão; o trecho final fica coberto de fumaça.
 * Inferno: na borda externa, uma agulha de basalto de ~270 blocos guarda o fim do túnel (ainda na fumaça);
 * ao sair pela face norte começa uma calha de lava sobre uma crista que desce até uma doca de água, de onde
 * o Rio de Lava segue ao Núcleo. {@link SmpVolcanoRide} conduz quem atravessa, em trilho.
 */
final class SmpVolcanoGate {
    /** Raio do lago de lava da cratera. */
    static final int PIT = 44;
    /** Meia-largura do canal de água. */
    static final int CHANNEL = 14;
    static final int FLOOR = 46;
    /** Meia-largura interna do túnel e da calha. */
    static final int TUBE = 11;
    static final int TUBE_HEIGHT = 14;
    static final double DECK = 63.2;
    static final int SPIRE_RADIUS = 64;
    static final int DOCK_RADIUS = 36;

    private SmpVolcanoGate() {}

    // ------------------------------------------------------------------ pontos do trajeto

    static int tunnelLength(SmpAtlas.Chart c) {
        return Math.clamp(c.volcanoRadius - 60, 200, 380);
    }

    /** Início do trajeto: fim do canal, na borda sul do lago de lava. */
    static Vec3 a0(SmpAtlas.Chart c) { return new Vec3(c.volcanoX + .5, DECK, c.volcanoZ + PIT + 6); }
    /** Boca do túnel, na borda norte do lago. */
    static Vec3 a1(SmpAtlas.Chart c) { return new Vec3(c.volcanoX + .5, DECK, c.volcanoZ - PIT + 4); }
    /** Fundo do túnel, no meio da fumaça: ponto da troca. */
    static Vec3 a2(SmpAtlas.Chart c) { return new Vec3(c.volcanoX + .5, -40, c.volcanoZ - PIT - tunnelLength(c)); }

    static double spireZ(SmpAtlas.Chart c) { return c.hellEntryZ + 40; }
    /** Gêmeo da troca, dentro da agulha. */
    static Vec3 b0(SmpAtlas.Chart c) { return new Vec3(c.hellEntryX + .5, 250, c.hellEntryZ + 80); }
    /** Saída pela face norte da agulha: começa a vista do Inferno. */
    static Vec3 b1(SmpAtlas.Chart c) { return new Vec3(c.hellEntryX + .5, 240, c.hellEntryZ - 24); }
    /** Pé da calha. */
    static Vec3 b2(SmpAtlas.Chart c) { return new Vec3(c.hellEntryX + .5, 66, c.hellEntryZ - 700); }
    /** Dentro da doca. */
    static Vec3 b3(SmpAtlas.Chart c) { return new Vec3(c.hellEntryX + .5, DECK, c.hellEntryZ - 728); }
    static double dockZ(SmpAtlas.Chart c) { return c.hellEntryZ - 740; }
    /** O Rio de Lava começa ao norte da doca. */
    static int riverStartZ(SmpAtlas.Chart c) { return c.hellEntryZ - 790; }

    static BlockPos shift(SmpAtlas.Chart c) {
        Vec3 d = b0(c).subtract(a2(c));
        return BlockPos.containing(d.x, d.y, d.z);
    }

    /** Altura do convés na calha do Inferno (entre b1 e b2). */
    static double chuteY(SmpAtlas.Chart c, double z) {
        Vec3 top = b1(c), foot = b2(c);
        double t = Math.clamp((top.z - z) / (top.z - foot.z), 0, 1);
        return top.y + (foot.y - top.y) * t;
    }

    // ------------------------------------------------------------------ terreno por coluna

    /** Vulcão da superfície (atlas v2), em coordenadas relativas ao centro. */
    static SmpTerrain.Column volcano(int lx, int lz, int radius, long salt) {
        double r = Math.hypot(lx, lz) / radius;
        double n = NaturalIslands.noise(salt, lx / 37.0, lz / 37.0);
        int h = r < 1 ? (int) (63 + 118 * Math.min((1 - r) / .76, .48 + 2.2 * r) + n * 5) : 40;
        if (lx * lx + lz * lz <= PIT * PIT)
            return new SmpTerrain.Column(-64, FLOOR + (int) Math.round(n * 2), Blocks.BASALT, Blocks.MAGMA_BLOCK, Blocks.LAVA, false);
        if (Math.abs(lx) <= CHANNEL && lz > 0 && lz <= radius + 40)
            return new SmpTerrain.Column(-64, FLOOR + (int) Math.round(n * 2), Blocks.BASALT, Blocks.BASALT, Blocks.WATER, false);
        return new SmpTerrain.Column(-64, h, Blocks.BASALT, r < .22 ? Blocks.MAGMA_BLOCK : Blocks.BLACKSTONE, Blocks.WATER, false);
    }

    /** Região reservada à Garganta no Inferno (sem estruturas nem anéis). */
    static boolean inHellGorge(SmpAtlas.Chart c, int x, int z) {
        return Math.abs(x - c.hellEntryX) <= 100 && z >= riverStartZ(c) - 10 && z <= c.hellEntryZ + 120;
    }

    /** Coluna da agulha, da crista da calha ou da doca; {@code null} fora delas. */
    static SmpTerrain.Column hellColumn(SmpAtlas.Chart c, int x, int z) {
        int dx = x - c.hellEntryX;
        long salt = salt(c);
        double n = NaturalIslands.noise(salt ^ 0x5A17EL, x / 19.0, z / 23.0);
        // Agulha
        double ds = Math.hypot(dx, z - spireZ(c));
        double edge = SPIRE_RADIUS + 9 * n;
        if (ds <= edge) {
            int top = (int) (272 + 14 * n - 30 * Math.max(0, ds - edge + 18) / 18);
            return new SmpTerrain.Column(-64, top, Blocks.BASALT, n > .35 ? Blocks.MAGMA_BLOCK : Blocks.BLACKSTONE, Blocks.LAVA, false);
        }
        // Doca de água ao pé da calha
        double dd = Math.hypot(dx, z - dockZ(c));
        if (dd <= DOCK_RADIUS || Math.abs(dx) <= TUBE && z >= dockZ(c) && z <= b2(c).z)
            return new SmpTerrain.Column(-64, 50, Blocks.OBSIDIAN, Blocks.BLACKSTONE, Blocks.WATER, false);
        if (dd <= DOCK_RADIUS + 6)
            return new SmpTerrain.Column(-64, 67, Blocks.OBSIDIAN, Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.LAVA, false);
        // Crista com a calha no topo
        Vec3 top = b1(c), foot = b2(c);
        if (z <= top.z && z >= foot.z) {
            int deck = (int) Math.floor(chuteY(c, z));
            int ax = Math.abs(dx);
            if (ax <= TUBE) return new SmpTerrain.Column(-64, deck - 2, Blocks.BASALT, Blocks.MAGMA_BLOCK, Blocks.LAVA, false);
            if (ax <= TUBE + 3) return new SmpTerrain.Column(-64, deck + 2, Blocks.BASALT, Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.LAVA, false);
            double spread = 10 + 8 * (deck - 66) / 174.0;
            if (ax <= TUBE + 3 + spread) {
                double f = (ax - TUBE - 3) / spread;
                int h = (int) (deck - 1 - (deck - 70) * f * f + 3 * n);
                return new SmpTerrain.Column(-64, h, Blocks.BASALT, Blocks.BASALT, Blocks.LAVA, false);
            }
        }
        return null;
    }

    static long salt(SmpAtlas.Chart c) {
        return c.volcanoX * 341873128712L ^ c.volcanoZ * 132897987541L ^ 0x564F4CL;
    }

    // ------------------------------------------------------------------ escavação dos túneis

    /** Escava o túnel do Vulcão e o fim do túnel dentro da agulha; enche a calha de lava. */
    static void carve(SmpAtlas.Chart c, ChunkAccess chunk) {
        int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
        carveTube(chunk, x0, z0, a1(c), a2(c));
        carveTube(chunk, x0, z0, b0(c).add(0, 0, 30), b1(c).add(0, 0, -2));
        // Lava na calha do Inferno, uma camada sob o convés.
        Vec3 top = b1(c), foot = b2(c);
        int cx = c.hellEntryX;
        if (x0 + 15 < cx - TUBE || x0 > cx + TUBE || z0 > top.z || z0 + 15 < foot.z) return;
        var pos = new BlockPos.MutableBlockPos();
        BlockState lava = Blocks.LAVA.defaultBlockState();
        for (int x = Math.max(x0, cx - TUBE); x <= Math.min(x0 + 15, cx + TUBE); x++)
            for (int z = Math.max(z0, (int) foot.z); z <= Math.min(z0 + 15, (int) top.z); z++) {
                int y = (int) Math.floor(chuteY(c, z)) - 1;
                chunk.setBlockState(pos.set(x, y, z), lava, false);
                for (int a = 1; a <= 4; a++) chunk.setBlockState(pos.set(x, y + a, z), Blocks.AIR.defaultBlockState(), false);
            }
    }

    private static void carveTube(ChunkAccess chunk, int x0, int z0, Vec3 from, Vec3 to) {
        double minZ = Math.min(from.z, to.z), maxZ = Math.max(from.z, to.z);
        int cx = (int) Math.floor(from.x);
        if (x0 + 15 < cx - TUBE - 1 || x0 > cx + TUBE + 1 || z0 > maxZ || z0 + 15 < minZ) return;
        var pos = new BlockPos.MutableBlockPos();
        BlockState lava = Blocks.LAVA.defaultBlockState(), air = Blocks.AIR.defaultBlockState();
        Block[] wall = {Blocks.BASALT, Blocks.BLACKSTONE, Blocks.MAGMA_BLOCK};
        for (int z = Math.max(z0, (int) minZ); z <= Math.min(z0 + 15, (int) maxZ); z++) {
            double t = (z - from.z) / (to.z - from.z);
            int deck = (int) Math.floor(from.y + (to.y - from.y) * t);
            for (int x = Math.max(x0, cx - TUBE - 1); x <= Math.min(x0 + 15, cx + TUBE + 1); x++) {
                int ax = Math.abs(x - cx);
                int roof = deck + TUBE_HEIGHT - (ax * ax) / 14;
                for (int y = deck - 3; y <= roof + 1; y++) {
                    pos.set(x, y, z);
                    boolean shell = ax == TUBE + 1 || y == roof + 1 || y <= deck - 2;
                    if (shell) {
                        if (chunk.getBlockState(pos).isAir() || !chunk.getFluidState(pos).isEmpty())
                            chunk.setBlockState(pos, wall[Math.floorMod(x * 7 + y * 3 + z * 5, 3)].defaultBlockState(), false);
                    } else {
                        chunk.setBlockState(pos, y == deck - 1 ? lava : air, false);
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------ deslocamento de entidades

    /** Barco, cavalo ou jogador a pé: translada a raiz com os passageiros, sem desmontar ninguém. */
    static boolean translateEntity(Entity root, double dx, double dy, double dz, Vec3 velocity) {
        List<Entity> riders = new java.util.ArrayList<>(); root.getIndirectPassengers().forEach(riders::add);
        if (root instanceof ServerPlayer player) {
            relativeTeleport(player, dx, dy, dz);
            player.setDeltaMovement(velocity);
        } else {
            root.teleportTo(root.getX() + dx, root.getY() + dy, root.getZ() + dz);
            root.setDeltaMovement(velocity);
            root.hurtMarked = true;
            // Barco ou montaria guiados pelo cliente: o cliente só aceita a nova posição por este pacote.
            if (root.getControllingPassenger() instanceof ServerPlayer driver)
                driver.connection.send(new net.minecraft.network.protocol.game.ClientboundMoveVehiclePacket(root));
        }
        for (Entity rider : riders) {
            rider.fallDistance = 0;
            if (rider instanceof ServerPlayer p) p.serverLevel().getChunkSource().move(p);
        }
        return true;
    }

    static boolean translateEntity(Entity root, int dx, int dz) {
        return translateEntity(root, dx, 0, dz, root.getDeltaMovement());
    }

    /** Teleporte relativo em todos os eixos: o cliente soma o deslocamento e mantém velocidade e olhar. */
    static void relativeTeleport(ServerPlayer player, double dx, double dy, double dz) {
        player.fallDistance = 0;
        player.connection.teleport(player.getX() + dx, player.getY() + dy, player.getZ() + dz,
                player.getYRot(), player.getXRot(), EnumSet.allOf(RelativeMovement.class));
        player.serverLevel().getChunkSource().move(player);
    }

    static void relativeTeleport(ServerPlayer player, double dx, double dz) {
        relativeTeleport(player, dx, 0, dz);
    }
}
