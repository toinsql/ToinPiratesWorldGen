package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** Colher com um toque: o que esta maduro salta para a mao e a muda volta para a terra. A enxada colhe em onda. */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class SmpHarvest {
    private record Cut(ServerPlayer player, ServerLevel level, BlockPos pos, long at, ItemStack tool, int order) {}
    private static final List<Cut> WAVE = new ArrayList<>();

    private SmpHarvest() {}

    private static IntegerProperty age(BlockState s) {
        for (var p : s.getProperties()) if (p instanceof IntegerProperty i && p.getName().equals("age")) return i;
        return null;
    }

    private static boolean ripe(BlockState s) {
        if (s.getBlock() instanceof CropBlock c) return c.isMaxAge(s);
        if (!(s.getBlock() instanceof NetherWartBlock || s.getBlock() instanceof CocoaBlock || s.is(BlockTags.CROPS))) return false;
        // Tochaflor e planta-jarro viram outro bloco quando prontas; ficam como sao.
        if (s.is(Blocks.TORCHFLOWER_CROP) || s.is(Blocks.PITCHER_CROP) || s.is(Blocks.MELON_STEM) || s.is(Blocks.PUMPKIN_STEM)) return false;
        var age = age(s);
        return age != null && s.getValue(age) == age.getPossibleValues().stream().mapToInt(v -> v).max().orElse(-1);
    }

    /** Cana, cacto e bambu: corta do segundo gomo para cima. */
    private static BlockPos stalk(Level level, BlockPos pos, BlockState s) {
        if (!(s.getBlock() instanceof SugarCaneBlock || s.getBlock() instanceof CactusBlock || s.getBlock() instanceof BambooStalkBlock)) return null;
        var base = pos;
        while (level.getBlockState(base.below()).is(s.getBlock())) base = base.below();
        return level.getBlockState(base.above()).is(s.getBlock()) ? base.above() : null;
    }

    // Antes do Quark, que colhe do jeito dele. A protecao de terreno e conferida em allowed().
    @SubscribeEvent(priority = EventPriority.HIGH) static void click(PlayerInteractEvent.RightClickBlock event) {
        var player = event.getEntity();
        var level = event.getLevel();
        if (event.getHand() != InteractionHand.MAIN_HAND || player.isSecondaryUseActive() || player.isSpectator()) return;
        var pos = event.getPos();
        var state = level.getBlockState(pos);
        var tool = event.getItemStack();
        var stalk = stalk(level, pos, state);
        // Com muda da mesma planta na mao o jogador quer plantar mais alto, nao cortar.
        if (stalk != null && (tool.is(state.getBlock().asItem()) || tool.is(Items.BONE_MEAL) || tool.getItem() instanceof net.minecraft.world.item.BlockItem)) return;
        if (stalk == null && !ripe(state)) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
        if (!(player instanceof ServerPlayer sp) || !(level instanceof ServerLevel server)) return;
        if (stalk != null) { chop(sp, server, stalk, tool); return; }
        int reach = tool.getItem() instanceof HoeItem hoe ? Math.clamp(Math.round(hoe.getTier().getSpeed() / 3) - 1, 0, 3) : 0;
        long now = level.getGameTime();
        int order = 0;
        for (int d = 0; d <= reach * 2; d++) for (int x = -reach; x <= reach; x++) for (int z = -reach; z <= reach; z++) {
            if (Math.round(Math.sqrt(x * x + z * z)) != d || x * x + z * z > reach * reach + 1) continue;
            for (int y : new int[]{0, 1, -1}) {
                var at = pos.offset(x, y, z);
                if (d > 0 && !level.getBlockState(at).is(state.getBlock()) || !ripe(level.getBlockState(at)) || d == 0 && y != 0) continue;
                if (d == 0) cut(new Cut(sp, server, at, now, tool, 0));
                else WAVE.add(new Cut(sp, server, at.immutable(), now + d * 2L, tool, ++order));
                break;
            }
        }
    }

    @SubscribeEvent static void wave(LevelTickEvent.Post event) {
        if (WAVE.isEmpty() || !(event.getLevel() instanceof ServerLevel level)) return;
        var due = new ArrayList<Cut>();
        WAVE.removeIf(c -> { boolean go = c.level == level && c.at <= level.getGameTime(); if (go) due.add(c); return go; });
        due.forEach(SmpHarvest::cut);
    }

    @SubscribeEvent static void stop(ServerStoppedEvent event) { WAVE.clear(); }

    private static boolean allowed(ServerLevel level, BlockPos pos, BlockState state, ServerPlayer player) {
        if (!level.mayInteract(player, pos)) return false;
        // A pergunta e so sobre a permissao no terreno: com a enxada na mao, o Quark quebraria os pes vizinhos em resposta.
        var bag = player.getInventory();
        var tool = bag.getSelected();
        bag.items.set(bag.selected, ItemStack.EMPTY);
        try { return !NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, pos, state, player)).isCanceled(); }
        finally { bag.items.set(bag.selected, tool); }
    }

    private static void cut(Cut c) {
        var state = c.level.getBlockState(c.pos);
        if (!c.level.isLoaded(c.pos) || !ripe(state) || c.player.isRemoved() || !allowed(c.level, c.pos, state, c.player)) return;
        var drops = Block.getDrops(state, c.level, c.pos, null, c.player, c.tool);
        var seed = state.getBlock().getCloneItemStack(c.level, c.pos, state);
        // Uma semente volta para a terra.
        for (var s : drops) if (!seed.isEmpty() && s.is(seed.getItem())) { s.shrink(1); break; }
        var young = state.getBlock() instanceof CropBlock crop ? copyFacing(state, crop.getStateForAge(0)) : state.setValue(age(state), 0);
        c.level.setBlock(c.pos, young, 3);
        fly(c.level, c.player, c.pos, drops);
        c.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), c.pos.getX() + .5, c.pos.getY() + .4, c.pos.getZ() + .5, 9, .25, .2, .25, .06);
        c.level.sendParticles(ParticleTypes.COMPOSTER, c.pos.getX() + .5, c.pos.getY() + .25, c.pos.getZ() + .5, 4, .3, .1, .3, 0);
        // Cada pe colhido sobe uma nota: a onda da enxada vira uma escala.
        c.level.playSound(null, c.pos, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, .7f, Math.min(1.7f, .95f + .05f * c.order));
        if (c.order % 3 == 0) c.level.playSound(null, c.pos, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, .5f, 1.1f);
        if (c.tool.getItem() instanceof HoeItem) c.tool.hurtAndBreak(1, c.player, EquipmentSlot.MAINHAND);
    }

    private static BlockState copyFacing(BlockState from, BlockState to) { return to.hasProperty(CropBlock.AGE) || to.getBlock() == from.getBlock() ? to : from; }

    private static void chop(ServerPlayer player, ServerLevel level, BlockPos from, ItemStack tool) {
        var state = level.getBlockState(from);
        var top = from;
        while (level.getBlockState(top.above()).is(state.getBlock())) top = top.above();
        if (!allowed(level, from, state, player)) return;
        var drops = new ArrayList<ItemStack>();
        for (var p = top; p.getY() >= from.getY(); p = p.below()) {
            var s = level.getBlockState(p);
            drops.addAll(Block.getDrops(s, level, p, null, player, tool));
            level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, s), p.getX() + .5, p.getY() + .5, p.getZ() + .5, 6, .2, .3, .2, .05);
        }
        fly(level, player, from, drops);
        level.playSound(null, from, state.getSoundType().getBreakSound(), SoundSource.BLOCKS, .8f, 1.1f);
        level.playSound(null, from, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, .3f, 1.5f);
    }

    /** A colheita salta num arco ate quem colheu. */
    private static void fly(ServerLevel level, ServerPlayer player, BlockPos pos, List<ItemStack> drops) {
        for (var stack : drops) {
            if (stack.isEmpty()) continue;
            var from = new Vec3(pos.getX() + .5, pos.getY() + .35, pos.getZ() + .5);
            var item = new ItemEntity(level, from.x, from.y, from.z, stack);
            var way = player.position().subtract(from);
            double far = Math.max(.6, way.horizontalDistance());
            item.setDeltaMovement(way.x * .085 + level.random.triangle(0, .02), .24 + .02 * far, way.z * .085 + level.random.triangle(0, .02));
            item.setPickUpDelay(8);
            level.addFreshEntity(item);
        }
    }
}
