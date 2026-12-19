package com.com.toin.tpirateswg.tpirateswg;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

@EventBusSubscriber(modid = tpirateswg.MODID)
public class StructureDumper {
    private static final Logger LOGGER = LogUtils.getLogger();

    @SubscribeEvent
    public static void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("[PiratesWG DUMP] === DUMPING ALL REGISTERED ALEXS CAVES STRUCTURES ===");
        var reg = event.getServer().registryAccess().registry(Registries.STRUCTURE);
        if (reg.isPresent()) {
            for (var entry : reg.get().entrySet()) {
                ResourceLocation key = entry.getKey().location();
                if (key.getNamespace().equals("alexscaves")) {
                    Structure s = entry.getValue();
                    String extra = "";
                    if (s instanceof net.minecraft.world.level.levelgen.structure.structures.JigsawStructure) {
                        extra = " (JigsawStructure)";
                    }
                    LOGGER.info("[PiratesWG DUMP] Registered Structure: {} -> {}{}", key, s.getClass().getName(), extra);
                }
            }
        }
        LOGGER.info("[PiratesWG DUMP] === DUMPING ALL TEMPLATE POOLS (alexscaves) ===");
        var poolReg = event.getServer().registryAccess().registry(Registries.TEMPLATE_POOL);
        if (poolReg.isPresent()) {
            for (ResourceLocation key : poolReg.get().keySet()) {
                if (key.getNamespace().equals("alexscaves")) {
                    LOGGER.info("[PiratesWG DUMP] Template Pool: {}", key);
                }
            }
        }
    }
}
