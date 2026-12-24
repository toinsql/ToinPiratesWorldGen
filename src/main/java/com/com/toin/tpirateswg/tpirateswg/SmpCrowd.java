package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/**
 * Ninhada sem fim pesa no servidor inteiro. No tunel do vulcao 217 brasas e 69 cubos de magma se juntavam em um minuto
 * (75 ms por tick) e ainda quebravam o barco de quem descia, que ficava preso la embaixo.
 */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class SmpCrowd {
    private static final int SAME = 32, EMBER = 8;

    private SmpCrowd() {}

    @SubscribeEvent static void join(EntityJoinLevelEvent e) {
        if (!(e.getLevel() instanceof ServerLevel level) || !(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator gen)) return;
        // Mundos antigos: as mudas e gravetos das florestas que apodreceram vao embora ao carregar.
        if (e.getEntity() instanceof ItemEntity item) {
            if (e.loadedFromDisk() && item.getOwner() == null && item.getItem().is(net.minecraft.tags.ItemTags.SAPLINGS)) e.setCanceled(true);
            return;
        }
        if (!(e.getEntity() instanceof Mob mob)) return;
        // As brasas nao se declaram inimigas do jogo, mas sao as que mais se juntam.
        boolean ember = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getPath().equals("ember");
        if (!(mob instanceof Enemy) && !ember || mob.hasCustomName() || mob.isPersistenceRequired()) return;
        var chart = gen.naturalBiomes().chart();
        if (chart != null && chart.atlas.version() == 2 && SmpVolcanoGate.inPassage(chart, mob.getX(), mob.getZ())) { e.setCanceled(true); return; }
        if (e.loadedFromDisk() && !ember) return;
        int most = ember ? EMBER : SAME;
        var type = mob.getType();
        int near = 0;
        for (var o : level.getEntities(mob, AABB.ofSize(mob.position(), 96, 96, 96), x -> x.getType() == type)) if (++near >= most) { e.setCanceled(true); return; }
    }
}
