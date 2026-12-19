package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.resources.ResourceLocation;

import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.Map;

public class StructureDetectorItem extends Item {
    public StructureDetectorItem(Properties properties) {
        super(properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, net.minecraft.world.entity.Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide() && entity instanceof net.minecraft.server.level.ServerPlayer player) {
            boolean holding = player.getMainHandItem() == stack || player.getOffhandItem() == stack;
            if (holding && player.tickCount % 20 == 0) {
                BlockPos pos = player.blockPosition();
                Map<Structure, LongSet> structures = player.serverLevel().structureManager().getAllStructuresAt(pos);
                for (Map.Entry<Structure, LongSet> entry : structures.entrySet()) {
                    Structure structure = entry.getKey();
                    if (structure != null) {
                        ResourceLocation id = player.serverLevel().registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE).getKey(structure);
                        if (id != null) {
                            player.displayClientMessage(Component.literal("§aStructure: §e" + id.toString()), true);
                            return;
                        }
                    }
                }

                // Fallback to DungeonManager bounding box tracking
                DungeonManager.DungeonInstance dungeon = DungeonManager.getDungeonAt(pos);
                if (dungeon != null && dungeon.structureName != null) {
                    player.displayClientMessage(Component.literal("§aStructure: §e" + dungeon.structureName), true);
                }
            }
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            BlockPos pos = player.blockPosition();
            Map<Structure, LongSet> structures = serverLevel.structureManager().getAllStructuresAt(pos);
            
            boolean found = false;
            for (Map.Entry<Structure, LongSet> entry : structures.entrySet()) {
                Structure structure = entry.getKey();
                if (structure != null) {
                    ResourceLocation id = serverLevel.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE).getKey(structure);
                    if (id != null) {
                        player.displayClientMessage(Component.literal("§aYou are inside structure: §e" + id.toString()), true);
                        found = true;
                        break; // Just show the first one found
                    }
                }
            }
            
            if (!found) {
                DungeonManager.DungeonInstance dungeon = DungeonManager.getDungeonAt(pos);
                if (dungeon != null && dungeon.structureName != null) {
                    player.displayClientMessage(Component.literal("§aYou are inside structure: §e" + dungeon.structureName), true);
                    found = true;
                }
            }
            
            if (!found) {
                player.displayClientMessage(Component.literal("§cNo structure detected at this location."), true);
            }
        }
        return InteractionResultHolder.success(player.getItemInHand(hand));
    }
}
