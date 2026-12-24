package com.com.toin.tpirateswg.tpirateswg;

import java.util.SplittableRandom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** A civilizacao dos Pequeninos (autor 24/12): casas de cogumelo, toco, abobora e bota, hortas, feira e praca na escala de quem mora la. */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class SmpTiny {
    static final String ID = "ilha_dos_pequeninos";
    private static final float SIZE = .4f;

    private SmpTiny() {}

    private static BlockState st(Block b) { return b.defaultBlockState(); }

    /** Raio da capital: ruas, feira, praca e casa em quase todo canto plano. Fora dela, vilarejos. */
    private static final double CAPITAL = 120;
    /** Contagem para o teste: trechos visitados, sem chao plano, casas e gente. */
    static final java.util.concurrent.atomic.AtomicIntegerArray DONE = new java.util.concurrent.atomic.AtomicIntegerArray(5);

    static void put(SmpLife.Land land, NaturalIslands.Island island, boolean old, SplittableRandom rng) {
        double far = Math.hypot(land.x0 + 8 - island.x(), land.z0 + 8 - island.z());
        boolean city = far < CAPITAL;
        DONE.incrementAndGet(0);
        if (!city && rng.nextInt(100) >= 58) return;
        // O miolo antigo ja tem as ruas dele.
        if (city && !old) streets(land, island);
        int made = 0, want = city ? 4 : 3, folk = city ? rng.nextInt(3) == 0 ? 0 : 1 : rng.nextInt(4) == 0 ? 1 : 0;
        for (int n = 0; n < 90 && made < want; n++) {
            int cx = 3 + rng.nextInt(10), cz = 3 + rng.nextInt(10), kind = rng.nextInt(9);
            int y = land.flat(cx, cz, 3, n < 45 ? 2 : 3);
            if (y == Integer.MIN_VALUE) { DONE.incrementAndGet(1); continue; }
            if (busy(land, cx, cz)) { DONE.incrementAndGet(2); continue; }
            var f = Direction.from2DDataValue(rng.nextInt(4));
            switch (kind) {
                case 0, 1, 2 -> mushroom(land, cx, y, cz, f, rng);
                case 3 -> stump(land, cx, y, cz, f, rng);
                case 4 -> pumpkin(land, cx, y, cz, f, rng);
                case 5 -> boot(land, cx, y, cz, f, rng);
                case 6 -> garden(land, cx, y, cz, rng);
                case 7 -> market(land, cx, cz, rng);
                default -> square(land, cx, y, cz);
            }
            lawn(land, cx, cz);
            path(land, cx + f.getStepX() * 3, cz + f.getStepZ() * 3, f);
            if (folk-- > 0) person(land, cx + f.getStepX() * 3 + rng.nextInt(-1, 2), cz + f.getStepZ() * 3 + rng.nextInt(-1, 2), rng);
            made++;
            DONE.incrementAndGet(3);
        }
    }

    /** Cinco ruas tortas que saem do meio e duas voltas em anel, com lampioes baixos. */
    private static void streets(SmpLife.Land land, NaturalIslands.Island island) {
        for (int i = 0; i < 256; i++) {
            if (!land.ok[i]) continue;
            int x = i & 15, z = i >> 4;
            double dx = land.x0 + x - island.x(), dz = land.z0 + z - island.z(), r = Math.hypot(dx, dz), a = Math.atan2(dz, dx) + .22 * Math.sin(r * .07) + (island.salt() & 63) * .1;
            double step = 2 * Math.PI / 5, off = Math.abs(a - Math.rint(a / step) * step) * r, ring = Math.min(Math.abs(r - 42 - 4 * Math.sin(a * 3)), Math.abs(r - 88 - 6 * Math.sin(a * 4)));
            double way = Math.min(r > 5 ? off : 9, ring);
            if (way > 1.7) continue;
            int h = (land.x0 + x) * 73856093 ^ (land.z0 + z) * 19349663;
            if (way < 1.1) land.set(x, land.y(x, z), z, st((h >>> 5) % 5 == 0 ? Blocks.COARSE_DIRT : (h >>> 5) % 7 == 0 ? Blocks.GRAVEL : Blocks.DIRT_PATH));
            else if (Math.floorMod(h, 29) == 0) { land.soft(x, land.y(x, z) + 1, z, st(Blocks.SPRUCE_FENCE)); land.soft(x, land.y(x, z) + 2, z, st(Blocks.LANTERN)); }
        }
    }

    /** Grama aparada em volta: com a altura deles, mato comum e floresta. */
    private static void lawn(SmpLife.Land land, int cx, int cz) {
        for (int x = cx - 5; x <= cx + 5; x++) for (int z = cz - 5; z <= cz + 5; z++) {
            if (x < 0 || x > 15 || z < 0 || z > 15 || (x - cx) * (x - cx) + (z - cz) * (z - cz) > 27) continue;
            for (int v = 2; v > 0; v--) { var s = land.get(x, land.y(x, z) + v, z); if (s.is(Blocks.SHORT_GRASS) || s.is(Blocks.TALL_GRASS) || s.is(Blocks.FERN) || s.is(Blocks.LARGE_FERN) || s.is(net.minecraft.tags.BlockTags.TALL_FLOWERS)) land.set(x, land.y(x, z) + v, z, st(Blocks.AIR)); }
        }
    }

    private static boolean busy(SmpLife.Land land, int cx, int cz) {
        for (int x = cx - 3; x <= cx + 3; x++) for (int z = cz - 3; z <= cz + 3; z++) for (int v = 0; v < 5; v++) if (land.kept.containsKey(BlockPos.asLong(land.x0 + x, land.y(x, z) + v, land.z0 + z))) return true;
        return false;
    }

    private static void hollow(SmpLife.Land land, int cx, int y, int cz, int r, int h, BlockState wall, BlockState floor) {
        for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
            if (Math.abs(x) == r && Math.abs(z) == r && r > 1) continue;
            boolean edge = Math.abs(x) == r || Math.abs(z) == r || r > 1 && Math.abs(x) + Math.abs(z) == 2 * r - 1;
            for (int v = land.y(cx + x, cz + z); v <= y; v++) land.set(cx + x, v, cz + z, floor);
            for (int v = 1; v <= h; v++) land.set(cx + x, y + v, cz + z, edge ? wall : st(Blocks.AIR));
        }
    }

    /** Porta de um bloco, alcapao de janela, vela, tapete e um barrilzinho com o que a familia guarda. */
    private static void home(SmpLife.Land land, int cx, int y, int cz, int r, Direction f, SplittableRandom rng) {
        var s = f.getClockWise();
        land.set(cx + f.getStepX() * r, y + 1, cz + f.getStepZ() * r, st(Blocks.AIR));
        land.set(cx + f.getStepX() * r, y + 2, cz + f.getStepZ() * r, st(Blocks.SPRUCE_TRAPDOOR).setValue(TrapDoorBlock.FACING, f).setValue(TrapDoorBlock.OPEN, true));
        land.set(cx + s.getStepX() * r, y + 2, cz + s.getStepZ() * r, st(Blocks.YELLOW_STAINED_GLASS));
        land.set(cx - s.getStepX() * r, y + 2, cz - s.getStepZ() * r, st(Blocks.YELLOW_STAINED_GLASS));
        int bx = cx - f.getStepX() * (r - 1), bz = cz - f.getStepZ() * (r - 1);
        land.set(bx, y + 1, bz, st(Blocks.BARREL));
        var t = new CompoundTag();
        t.putString("id", "minecraft:barrel");
        t.putString("LootTable", SmpStock.table(ID, true, rng.nextLong()).location().toString());
        t.putLong("LootTableSeed", rng.nextLong());
        land.data(bx, y + 1, bz, t);
        if (r > 1) {
            land.set(cx + s.getStepX(), y + 1, cz + s.getStepZ(), new BlockState[]{st(Blocks.RED_CARPET), st(Blocks.LIGHT_BLUE_CARPET), st(Blocks.POTTED_DANDELION), st(Blocks.POTTED_AZURE_BLUET)}[rng.nextInt(4)]);
            land.set(cx - s.getStepX(), y + 1, cz - s.getStepZ(), st(Blocks.CANDLE).setValue(BlockStateProperties.LIT, true).setValue(BlockStateProperties.CANDLES, 1 + rng.nextInt(3)));
        }
        int lx = cx + f.getStepX() * (r + 1) + s.getStepX(), lz = cz + f.getStepZ() * (r + 1) + s.getStepZ();
        if (lx >= 0 && lx < 16 && lz >= 0 && lz < 16) land.soft(lx, land.y(lx, lz) + 1, lz, st(Blocks.LANTERN));
    }

    private static void mushroom(SmpLife.Land land, int cx, int y, int cz, Direction f, SplittableRandom rng) {
        var cap = st(new Block[]{Blocks.RED_MUSHROOM_BLOCK, Blocks.BROWN_MUSHROOM_BLOCK, Blocks.ORANGE_TERRACOTTA, Blocks.PURPLE_WOOL, Blocks.LIGHT_BLUE_WOOL}[rng.nextInt(5)]);
        int h = 3 + rng.nextInt(2);
        hollow(land, cx, y, cz, 2, h, st(Blocks.MUSHROOM_STEM), st(Blocks.SPRUCE_PLANKS));
        for (int v = 0; v < 3; v++) for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
            double d = Math.sqrt(x * x + z * z), r = v == 0 ? 3.5 : v == 1 ? 2.8 : 1.6;
            if (d <= r && (v > 0 || d > 1.9)) land.soft(cx + x, y + h + 1 + v - (v == 0 ? 1 : 0), cz + z, v > 0 && d > r - 1.2 && rng.nextInt(5) == 0 ? st(Blocks.WHITE_WOOL) : cap);
        }
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) if (Math.abs(x) + Math.abs(z) < 4) land.set(cx + x, y + h + 1, cz + z, cap);
        home(land, cx, y, cz, 2, f, rng);
    }

    private static void stump(SmpLife.Land land, int cx, int y, int cz, Direction f, SplittableRandom rng) {
        hollow(land, cx, y, cz, 2, 4, st(Blocks.OAK_WOOD), st(Blocks.OAK_PLANKS));
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) if (Math.abs(x) + Math.abs(z) < 4) land.set(cx + x, y + 5, cz + z, st(Math.abs(x) + Math.abs(z) < 2 ? Blocks.STRIPPED_OAK_WOOD : Blocks.MOSS_BLOCK));
        for (var c : new int[][]{{-2, -2}, {2, 2}}) land.soft(cx + c[0], y + 6, cz + c[1], st(Blocks.OAK_FENCE));
        land.set(cx, y + 6, cz, st(Blocks.CAMPFIRE).setValue(BlockStateProperties.LIT, true));
        land.soft(cx + 1, y + 6, cz, st(Blocks.RED_MUSHROOM));
        home(land, cx, y, cz, 2, f, rng);
    }

    private static void pumpkin(SmpLife.Land land, int cx, int y, int cz, Direction f, SplittableRandom rng) {
        hollow(land, cx, y, cz, 2, 3, st(Blocks.PUMPKIN), st(Blocks.OAK_PLANKS));
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) if (Math.abs(x) + Math.abs(z) < 4) land.set(cx + x, y + 4, cz + z, st(Blocks.PUMPKIN));
        land.set(cx, y + 5, cz, st(Blocks.STRIPPED_JUNGLE_LOG)); land.set(cx, y + 6, cz, st(Blocks.JUNGLE_FENCE));
        home(land, cx, y, cz, 2, f, rng);
        var s = f.getClockWise();
        for (int k = -1; k <= 1; k += 2) land.set(cx + f.getStepX() * 2 + s.getStepX() * k, y + 3, cz + f.getStepZ() * 2 + s.getStepZ() * k, st(Blocks.JACK_O_LANTERN).setValue(HorizontalDirectionalBlock.FACING, f));
    }

    /** Uma bota que alguem grande esqueceu. */
    private static void boot(SmpLife.Land land, int cx, int y, int cz, Direction f, SplittableRandom rng) {
        var skin = st(rng.nextBoolean() ? Blocks.BROWN_TERRACOTTA : Blocks.BROWN_WOOL);
        int bx = cx - f.getStepX(), bz = cz - f.getStepZ();
        hollow(land, bx, y, bz, 1, 6, skin, st(Blocks.DARK_OAK_PLANKS));
        for (int v = 1; v <= 2; v++) for (int k = 2; k <= 3; k++) for (int a = -1; a <= 1; a++) {
            var s = f.getClockWise();
            int x = bx + f.getStepX() * k + s.getStepX() * a, z = bz + f.getStepZ() * k + s.getStepZ() * a;
            land.set(x, y + v, z, v == 1 && a == 0 ? st(Blocks.AIR) : k == 3 && v == 2 && a != 0 ? st(Blocks.AIR) : skin);
        }
        land.set(bx + f.getStepX(), y + 1, bz + f.getStepZ(), st(Blocks.AIR));
        land.set(bx + f.getStepX(), y + 4, bz + f.getStepZ(), st(Blocks.YELLOW_STAINED_GLASS));
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) land.set(bx + x, y + 7, bz + z, st(x == 0 && z == 0 ? Blocks.SHROOMLIGHT : Blocks.WHITE_WOOL));
        land.set(bx, y + 1, bz, st(Blocks.CANDLE).setValue(BlockStateProperties.LIT, true));
    }

    private static void garden(SmpLife.Land land, int cx, int y, int cz, SplittableRandom rng) {
        var crop = new Block[]{Blocks.WHEAT, Blocks.CARROTS, Blocks.POTATOES}[rng.nextInt(3)];
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
            int g = land.y(cx + x, cz + z);
            if (x == 0 && z == 0) { land.set(cx, g, cz, st(Blocks.OAK_SLAB).setValue(BlockStateProperties.WATERLOGGED, true)); land.set(cx, g + 1, cz, st(Blocks.AIR)); continue; }
            land.set(cx + x, g, cz + z, st(Blocks.FARMLAND).setValue(BlockStateProperties.MOISTURE, 7));
            land.set(cx + x, g + 1, cz + z, st(crop).setValue(BlockStateProperties.AGE_7, 3 + rng.nextInt(5)));
        }
        // Espantalho do tamanho deles.
        int g = land.y(cx + 3, cz + 3);
        land.soft(cx + 3, g + 1, cz + 3, st(Blocks.OAK_FENCE)); land.soft(cx + 3, g + 2, cz + 3, st(Blocks.CARVED_PUMPKIN));
    }

    private static void market(SmpLife.Land land, int cx, int cz, SplittableRandom rng) {
        var cloth = new Block[]{Blocks.RED_CARPET, Blocks.YELLOW_CARPET, Blocks.LIME_CARPET, Blocks.LIGHT_BLUE_CARPET, Blocks.PINK_CARPET};
        var goods = new Block[]{Blocks.CAKE, Blocks.POTTED_RED_TULIP, Blocks.POTTED_FERN, Blocks.MELON, Blocks.HAY_BLOCK, Blocks.POTTED_CORNFLOWER, Blocks.DECORATED_POT};
        for (int a = -2; a <= 2; a += 2) for (int b = -2; b <= 2; b += 4) {
            int x = cx + a, z = cz + b, g = land.y(x, z);
            land.soft(x, g + 1, z, st(goods[rng.nextInt(goods.length)]));
            int w = z + (b > 0 ? 1 : -1), h = land.y(x, w);
            land.soft(x, h + 1, w, st(Blocks.SPRUCE_FENCE)); land.soft(x, h + 2, w, st(Blocks.SPRUCE_FENCE)); land.soft(x, h + 3, w, st(cloth[rng.nextInt(cloth.length)]));
        }
        for (int x = -3; x <= 3; x++) for (int z = -1; z <= 1; z++) land.set(cx + x, land.y(cx + x, cz + z), cz + z, st(rng.nextInt(4) == 0 ? Blocks.GRAVEL : Blocks.DIRT_PATH));
        land.soft(cx, land.y(cx, cz) + 1, cz, st(Blocks.LANTERN));
    }

    private static void square(SmpLife.Land land, int cx, int y, int cz) {
        for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) if (x * x + z * z < 12) land.set(cx + x, land.y(cx + x, cz + z), cz + z, st((x + z & 1) == 0 ? Blocks.STONE_BRICKS : Blocks.MOSSY_STONE_BRICKS));
        land.set(cx, land.y(cx, cz) + 1, cz, Blocks.WATER_CAULDRON.defaultBlockState().setValue(net.minecraft.world.level.block.LayeredCauldronBlock.LEVEL, 3));
        for (var c : new int[][]{{2, 0}, {-2, 0}, {0, 2}, {0, -2}}) land.soft(cx + c[0], land.y(cx + c[0], cz + c[1]) + 1, cz + c[1], st(Blocks.CANDLE).setValue(BlockStateProperties.LIT, true).setValue(BlockStateProperties.CANDLES, 3));
        for (var c : new int[][]{{2, 2}, {-2, -2}}) land.soft(cx + c[0], land.y(cx + c[0], cz + c[1]) + 1, cz + c[1], st(Blocks.SPRUCE_SLAB));
    }

    private static void path(SmpLife.Land land, int x, int z, Direction f) {
        for (int n = 0; n < 6 && x >= 0 && x < 16 && z >= 0 && z < 16; n++, x += f.getStepX(), z += f.getStepZ()) { if (!land.ok[z << 4 | x] || land.kept.containsKey(BlockPos.asLong(land.x0 + x, land.y(x, z) + 1, land.z0 + z))) return; land.set(x, land.y(x, z), z, st(Blocks.DIRT_PATH)); land.set(x, land.y(x, z) + 1, z, st(Blocks.AIR)); }
    }

    private static void person(SmpLife.Land land, int x, int z, SplittableRandom rng) {
        if (x < 0 || x > 15 || z < 0 || z > 15 || !(land.chunk instanceof ProtoChunk proto) || !land.ok[z << 4 | x]) return;
        int y = land.y(x, z) + 1;
        if (land.get(x, y, z).isSolid()) return;
        var t = new CompoundTag();
        t.putString("id", net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(ModRegistries.NPC.get()).toString());
        var pos = new ListTag();
        pos.add(DoubleTag.valueOf(land.x0 + x + .5)); pos.add(DoubleTag.valueOf(y)); pos.add(DoubleTag.valueOf(land.z0 + z + .5));
        t.put("Pos", pos);
        t.putString("Role", SmpNpcEntity.Role.PEQUENINO.key());
        t.putLong("Home", BlockPos.asLong(land.x0 + x, y, land.z0 + z));
        t.putUUID("UUID", new java.util.UUID(rng.nextLong(), rng.nextLong()));
        t.putBoolean("PersistenceRequired", true);
        proto.addEntity(t);
        DONE.incrementAndGet(4);
    }

    /** Quem mora na ilha e pequeno, inclusive quem ja estava la. */
    @SubscribeEvent static void born(EntityJoinLevelEvent e) {
        if (e.getLevel().isClientSide || !(e.getEntity() instanceof LivingEntity l) || !SmpNpcs.person(l) || !(e.getLevel() instanceof net.minecraft.server.level.ServerLevel level)) return;
        boolean small = l instanceof SmpNpcEntity n && n.role() == SmpNpcEntity.Role.PEQUENINO;
        if (!small && level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator g && g.naturalBiomes().chart() != null) {
            var def = g.naturalBiomes().chart().definition(g.naturalBiomes().layout().cellAt(l.getBlockX(), l.getBlockZ()));
            small = def != null && def.id().equals(ID) && l.getType() != net.minecraft.world.entity.EntityType.WANDERING_TRADER;
        }
        var a = l.getAttribute(Attributes.SCALE);
        if (small && a != null) a.setBaseValue(SIZE);
    }

    // ---------------------------------------------------------------- do tamanho deles

    static boolean small(ServerPlayer p) { return p.getPersistentData().contains("fb_pequeno"); }

    static void shrink(ServerPlayer p) {
        p.getPersistentData().putLong("fb_pequeno", p.serverLevel().getGameTime() + 14400);
        FbHorizon.modify(p, Attributes.SCALE, "pequeno", -.62, Operation.ADD_MULTIPLIED_TOTAL);
        puff(p, 1.7f);
    }

    static void grow(ServerPlayer p) {
        p.getPersistentData().remove("fb_pequeno");
        FbHorizon.modify(p, Attributes.SCALE, "pequeno", 0, Operation.ADD_MULTIPLIED_TOTAL);
        puff(p, .7f);
    }

    private static void puff(ServerPlayer p, float pitch) {
        FbShow.at(p.serverLevel(), ParticleTypes.POOF, p.getX(), p.getY() + .6, p.getZ(), 24, .4, .5, .4, .03);
        p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.PUFFER_FISH_BLOW_UP, SoundSource.PLAYERS, 1, pitch);
    }

    @SubscribeEvent static void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.tickCount % 20 != 7 || !small(p)) return;
        var def = FbHorizon.island(p);
        // O tamanho e da ilha: no mar ou no fim do cha, volta ao normal.
        if (def == null || !def.id().equals(ID) || p.getPersistentData().getLong("fb_pequeno") < p.serverLevel().getGameTime()) grow(p);
    }
}
