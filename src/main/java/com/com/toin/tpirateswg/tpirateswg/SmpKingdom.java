package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityMobGriefingEvent;
import net.neoforged.neoforge.event.entity.living.LivingDestroyBlockEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.level.PistonEvent;

/** Server-side rules for the island and its four physical piers. */
@EventBusSubscriber(modid = tpirateswg.MODID)
public final class SmpKingdom {
    static final int PIER_END = 390;
    static final int PIER_HALF_WIDTH = 5;

    static boolean contains(NaturalBiomeSource source, BlockPos pos) {
        int x = Math.abs(pos.getX()), z = Math.abs(pos.getZ());
        if (x > PIER_END || z > PIER_END || source.chart() == null) return false;
        var hub = source.layout().cellAt(0, 0);
        return hub.biomeIndex() == SmpTerrain.HUB && (Math.min(x,z) <= PIER_HALF_WIDTH
                || hub.interior(pos.getX(), pos.getZ()) >= -22
                || x<=294 && z<=102 || x<=112 && z<=334 || x<=334 && z<=40);
    }

    public static boolean protectedAt(LevelAccessor level, BlockPos pos) {
        return Math.abs(pos.getX())<=PIER_END && Math.abs(pos.getZ())<=PIER_END
                && level instanceof ServerLevel server
                && server.getChunkSource().getGenerator() instanceof NaturalChunkGenerator generator
                && contains(generator.naturalBiomes(), pos);
    }

    private static boolean builder(Entity entity) {
        return entity instanceof Player player && player.isCreative() && player.hasPermissions(2);
    }

    private static boolean safe(Entity entity) {
        return protectedAt(entity.level(), entity.blockPosition());
    }

    @SubscribeEvent
    static void attack(AttackEntityEvent event) {
        if (event.getTarget() instanceof Player victim && (safe(victim) || safe(event.getEntity())))
            event.setCanceled(true);
    }

    @SubscribeEvent
    static void damage(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof Player victim && event.getSource().getEntity() instanceof Player attacker
                && attacker != victim && (safe(victim) || safe(attacker))) event.setCanceled(true);
    }

    @SubscribeEvent
    static void breaking(BlockEvent.BreakEvent event) {
        if (!builder(event.getPlayer()) && (protectedAt(event.getLevel(), event.getPos()) || event.getLevel() instanceof ServerLevel s && FbPort.guarded(s, event.getPos()))) event.setCanceled(true);
    }

    @SubscribeEvent
    static void placement(BlockEvent.EntityPlaceEvent event) {
        if (builder(event.getEntity())) return;
        if (protectedAt(event.getLevel(), event.getPos()) || event instanceof BlockEvent.EntityMultiPlaceEvent multi
                && multi.getReplacedBlockSnapshots().stream().anyMatch(b -> protectedAt(event.getLevel(), b.getPos())))
            event.setCanceled(true);
    }

    @SubscribeEvent
    static void tools(BlockEvent.BlockToolModificationEvent event) {
        if (!builder(event.getPlayer()) && protectedAt(event.getLevel(), event.getPos())) event.setCanceled(true);
    }

    @SubscribeEvent
    static void ignition(PlayerInteractEvent.RightClickBlock event) {
        var stack = event.getItemStack();
        if (!(stack.is(Items.FLINT_AND_STEEL) || stack.is(Items.FIRE_CHARGE)) || builder(event.getEntity())) return;
        var face = event.getFace();
        if (protectedAt(event.getLevel(), event.getPos()) || face != null
                && protectedAt(event.getLevel(), event.getPos().relative(face))) event.setCanceled(true);
    }

    @SubscribeEvent
    static void buckets(PlayerInteractEvent.RightClickItem event) {
        var player = event.getEntity();
        if (!(player.level() instanceof ServerLevel) || !(event.getItemStack().getItem() instanceof BucketItem)
                || builder(player)) return;
        if (player.pick(player.blockInteractionRange(), 1, event.getItemStack().is(Items.BUCKET)) instanceof BlockHitResult hit
                && hit.getType() == HitResult.Type.BLOCK && (protectedAt(player.level(),hit.getBlockPos())
                || protectedAt(player.level(),hit.getBlockPos().relative(hit.getDirection())))) event.setCanceled(true);
    }

    @SubscribeEvent
    static void explosion(ExplosionEvent.Detonate event) {
        if (event.getLevel() instanceof ServerLevel server
                && server.getChunkSource().getGenerator() instanceof NaturalChunkGenerator generator
                && generator.naturalBiomes().chart() != null)
            event.getAffectedBlocks().removeIf(pos -> contains(generator.naturalBiomes(), pos) || FbPort.guarded(server, pos));
    }

    @SubscribeEvent
    static void destroy(LivingDestroyBlockEvent event) {
        if (protectedAt(event.getEntity().level(), event.getPos())) event.setCanceled(true);
    }

    @SubscribeEvent
    static void grief(EntityMobGriefingEvent event) {
        if (safe(event.getEntity())) event.setCanGrief(false);
    }

    @SubscribeEvent
    static void fluidReaction(BlockEvent.FluidPlaceBlockEvent event) {
        if (protectedAt(event.getLevel(),event.getPos())) event.setCanceled(true);
    }

    @SubscribeEvent
    static void piston(PistonEvent.Pre event) {
        var pos=event.getPos();
        // Only resolve real piston moves near the SMP border. Include sticky side branches.
        if (Math.abs(pos.getX())>PIER_END+14 || Math.abs(pos.getZ())>PIER_END+14
                || !(event.getLevel() instanceof ServerLevel level)
                || !(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator generator)) return;
        var source=generator.naturalBiomes();
        if (source.chart()==null) return;
        if (contains(source,pos) || contains(source,event.getFaceOffsetPos())) {
            event.setCanceled(true);
            return;
        }
        if (!event.getPistonMoveType().isExtend) {
            if (!event.getState().is(Blocks.STICKY_PISTON)) return;
            // At Pre the head still occupies the space the pulled block will enter.
            var pulled=pos.relative(event.getDirection(),2);
            if (contains(source,pulled) && !level.isEmptyBlock(pulled)) {
                event.setCanceled(true);
                return;
            }
        }
        var move=event.getStructureHelper();
        if (move==null || !move.resolve()) return;
        if (move.getToDestroy().stream().anyMatch(block -> contains(source,block))
                || move.getToPush().stream().anyMatch(block -> contains(source,block)
                        || contains(source,block.relative(move.getPushDirection())))) event.setCanceled(true);
    }
}
