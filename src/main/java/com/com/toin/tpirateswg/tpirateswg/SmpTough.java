package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;

/** Autor 24/12: quanto mais longe do centro, mais duro o monstro. O que ele deixa cresce junto. */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class SmpTough {
    private SmpTough() {}

    static final String KEY = "dureza", MARK = "fb_dureza";

    /** 0 no centro, perto de 10 no fim do Inferno. Dentro do proprio mar inicial a distancia tambem pesa. */
    static double tier(ServerLevel level, int x, int z) {
        if (!(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator g)) return 0;
        var chart = g.naturalBiomes().chart();
        if (chart == null || !chart.atlas.islets()) return 0;
        double grade = chart.grade(x, z);
        if (chart.atlas.realm(x) == SmpAtlas.SURFACE) grade = Math.max(grade, Math.min(3.2, Math.max(0, Math.hypot(x, z) - 2500) / 8000));
        return Math.clamp(grade, 0, 10);
    }

    @SubscribeEvent static void join(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof Mob mob) || !(mob instanceof Enemy) || mob instanceof FbGuard || mob instanceof FbDivinity || FbZenith.hers(mob)) return;
        var data = mob.getPersistentData();
        if (data.contains(MARK)) return;
        double t = tier(level, mob.getBlockX(), mob.getBlockZ());
        data.putFloat(MARK, (float) t);
        if (t < .15) return;
        boolean boss = mob.getMaxHealth() >= 150;
        float part = mob.getHealth() / mob.getMaxHealth();
        add(mob, Attributes.MAX_HEALTH, t * (boss ? .16 : .34), Operation.ADD_MULTIPLIED_BASE);
        add(mob, Attributes.ATTACK_DAMAGE, t * (boss ? .09 : .17), Operation.ADD_MULTIPLIED_BASE);
        add(mob, Attributes.ARMOR, Math.min(12, t * 1.3), Operation.ADD_VALUE);
        add(mob, Attributes.FOLLOW_RANGE, Math.min(.6, t * .08), Operation.ADD_MULTIPLIED_BASE);
        if (!boss) {
            add(mob, Attributes.MOVEMENT_SPEED, Math.min(.16, t * .018), Operation.ADD_MULTIPLIED_BASE);
            add(mob, Attributes.KNOCKBACK_RESISTANCE, Math.min(.5, t * .055), Operation.ADD_VALUE);
        }
        mob.setHealth(Math.max(1, mob.getMaxHealth() * part));
    }

    static float of(net.minecraft.world.entity.Entity e) { return e.getPersistentData().getFloat(MARK); }

    private static void add(Mob mob, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> a, double v, Operation op) {
        var i = mob.getAttribute(a);
        if (i != null) i.addOrReplacePermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, KEY), v, op));
    }

    /** Disparo e magia de monstro nao usam o atributo de ataque: a forca entra aqui. */
    @SubscribeEvent static void hurt(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
        var by = event.getSource().getEntity();
        if (!(by instanceof Enemy) || by == event.getSource().getDirectEntity()) return;
        float t = of(by);
        if (t > .15f) event.setAmount(event.getAmount() * (1 + t * .13f));
    }

    @SubscribeEvent static void xp(LivingExperienceDropEvent event) {
        float t = of(event.getEntity());
        if (t > .15f) event.setDroppedExperience(Math.round(event.getDroppedExperience() * (1 + t * .35f)));
    }
}
