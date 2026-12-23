package com.com.toin.tpirateswg.tpirateswg;

import com.com.toin.tpirateswg.tpirateswg.FbPerson.Role;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Ver, ouvir e desconfiar. Cada monstro e morador tem um olhar proprio sobre cada pessoa, de 0 (nem sabe) a 1 (achou). */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class FbStealth {
    private static final int RANGE = 26;
    /** suspeita por (observador, pessoa) */
    private static final Map<UUID, Map<UUID, Float>> SEEN = new HashMap<>();
    /** Ruido feito agora: raio em blocos, que cai depressa. */
    private static final Map<UUID, Float> NOISE = new HashMap<>();
    private static final Map<UUID, Vec3> LAST = new HashMap<>();

    private FbStealth() {}

    static void noise(ServerPlayer p, float radius) {
        if (FbPerson.is(p, Role.LADRAO)) radius *= .5f;
        NOISE.merge(p.getUUID(), radius, Math::max);
    }

    static float suspicion(LivingEntity who, ServerPlayer p) { var m = SEEN.get(p.getUUID()); return m == null ? 0 : m.getOrDefault(who.getUUID(), 0f); }
    static boolean aware(LivingEntity who, ServerPlayer p) { return suspicion(who, p) >= .6f || who instanceof Mob m && m.getTarget() == p; }

    /** Dentro do angulo de visao e sem parede no caminho. */
    static boolean sees(LivingEntity who, ServerPlayer p) {
        if (who.isSleeping() || who.hasEffect(MobEffects.BLINDNESS) || p.isInvisible() && who.distanceToSqr(p) > 4) return false;
        var to = p.getEyePosition().subtract(who.getEyePosition());
        double d = to.length();
        if (d > RANGE) return false;
        double dot = to.normalize().dot(Vec3.directionFromRotation(0, who.getYHeadRot()));
        return dot > (d < 3 ? .05 : .35) && who.hasLineOfSight(p);
    }

    static boolean behind(LivingEntity who, LivingEntity p) {
        var to = p.position().subtract(who.position()).multiply(1, 0, 1).normalize();
        return to.dot(Vec3.directionFromRotation(0, who.yBodyRot)) < -.25;
    }

    @SubscribeEvent static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !SmpNpcs.smp(p.level())) return;
        steps(p);
        if (p.tickCount % 5 != 0) return;
        var level = p.serverLevel();
        var eyes = SEEN.computeIfAbsent(p.getUUID(), k -> new HashMap<>());
        float noise = NOISE.getOrDefault(p.getUUID(), 0f);
        NOISE.computeIfPresent(p.getUUID(), (k, v) -> v < 1 ? null : v * .6f);
        boolean hidden = p.isSpectator() || p.isCreative() || !FbPerson.of(p).state().isEmpty() && !FbPerson.of(p).jailed();
        var out = new ListTag();
        var here = new java.util.HashSet<UUID>();
        for (var m : level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(RANGE, 14, RANGE), m -> m instanceof Enemy || SmpNpcs.person(m) || m instanceof FbGuard)) {
            here.add(m.getUUID());
            float k = eyes.getOrDefault(m.getUUID(), 0f);
            boolean see = !hidden && sees(m, p);
            double d = m.distanceTo(p);
            if (m.getTarget() == p) k = 1;
            else if (see) {
                // Perto, em pe, correndo e com luz: aparece rapido. Agachado no escuro: devagar.
                double light = .45 + .55 * level.getMaxLocalRawBrightness(p.blockPosition()) / 15.0;
                double body = p.isCrouching() ? .38 : p.isSprinting() ? 1.5 : 1;
                double skill = 1 - .35 * FbPerson.of(p).mastery(FbPerson.Path.CACADOR) - (FbPerson.is(p, Role.LADRAO) ? .2 : 0);
                k += (float) (.34 * Math.pow(1 - d / (RANGE + 1), 1.2) * light * body * skill);
            } else k -= .035f;
            if (!hidden && noise > d) { k += (float) (.22 * (1 - d / noise)); if (k > .15f && m.getTarget() == null) m.getLookControl().setLookAt(p, 40, 40); }
            k = Math.clamp(k, 0, 1);
            // Curiosidade: vai olhar o que foi.
            if (k > .45f && k < 1 && m.getTarget() == null && m instanceof Enemy && !FbFall.guard(m) && m.tickCount % 20 < 5) m.getNavigation().moveTo(p.getX(), p.getY(), p.getZ(), .8);
            eyes.put(m.getUUID(), k);
            if (d < 20) out.add(FbNet.tag("i", m.getId(), "k", k, "v", see));
        }
        eyes.keySet().retainAll(here);
        // So interessa na tela de quem anda agachado, rouba ou esta sendo procurado.
        if (p.isCrouching() || !out.isEmpty() && p.tickCount % 10 == 0) FbNet.send(p, "olhos", FbNet.tag("l", out, "n", noise));
    }

    // ---- Passos ----------------------------------------------------------------------------------

    private static void steps(ServerPlayer p) {
        if (!p.onGround() || p.isSpectator() || p.isPassenger() || p.isInWater() || FbPerson.is(p, Role.LADRAO)) { LAST.remove(p.getUUID()); return; }
        var at = local(p);
        var last = LAST.get(p.getUUID());
        if (last == null) { LAST.put(p.getUUID(), at); return; }
        double d = at.subtract(last).horizontalDistance(), stride = p.isSprinting() ? 1.35 : p.isCrouching() ? .8 : 1.0;
        if (d > 6) { LAST.put(p.getUUID(), at); return; }
        if (d < stride) return;
        LAST.put(p.getUUID(), at);
        float loud = p.isCrouching() ? 1.6f : p.isSprinting() ? 11 : 6;
        var boots = p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.FEET);
        if (!boots.isEmpty() && boots.getItem() instanceof net.minecraft.world.item.ArmorItem a) loud *= a.getMaterial().is(net.minecraft.world.item.ArmorMaterials.LEATHER) ? .75f : a.getMaterial().is(net.minecraft.world.item.ArmorMaterials.NETHERITE) || a.getMaterial().is(net.minecraft.world.item.ArmorMaterials.IRON) ? 1.35f : 1;
        noise(p, loud);
    }

    private static Vec3 local(ServerPlayer p) { return FbShips.local(p); }

    @SubscribeEvent static void broke(BlockEvent.BreakEvent e) { if (e.getPlayer() instanceof ServerPlayer p) noise(p, 12); }
    @SubscribeEvent static void placed(BlockEvent.EntityPlaceEvent e) { if (e.getEntity() instanceof ServerPlayer p) noise(p, 7); }
    @SubscribeEvent static void used(PlayerInteractEvent.RightClickBlock e) { if (e.getEntity() instanceof ServerPlayer p && !p.isCrouching()) noise(p, 5); }

    // ---- Pelas costas -------------------------------------------------------------------------------

    @SubscribeEvent(priority = EventPriority.HIGH) static void stab(LivingIncomingDamageEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer p)) return;
        boolean melee = event.getSource().getDirectEntity() == p;
        noise(p, melee ? 9 : 6);
        if (!(event.getEntity() instanceof Mob m) || !SmpNpcs.smp(p.level())) return;
        boolean clean = m.getTarget() != p && suspicion(m, p) < .6f;
        if (clean && (melee && behind(m, p) || !melee && suspicion(m, p) < .2f) && !FbBounty.boss(m)) {
            event.setAmount(event.getAmount() * (melee ? FbPerson.is(p, Role.LADRAO) ? 4 : 3 : 1.6f));
            p.serverLevel().sendParticles(ParticleTypes.CRIT, m.getX(), m.getY(.7), m.getZ(), 16, .3, .3, .3, .3);
            p.serverLevel().playSound(null, m.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1, .6f);
            FbNet.send(p, "costas", FbNet.tag("i", m.getId()));
        }
        SEEN.computeIfAbsent(p.getUUID(), k -> new HashMap<>()).put(m.getUUID(), 1f);
    }

    /** Monstro que ainda nao percebeu nao comeca a perseguir do nada. */
    @SubscribeEvent static void target(LivingChangeTargetEvent event) {
        if (!(event.getEntity() instanceof Mob m) || !(event.getNewAboutToBeSetTarget() instanceof ServerPlayer p) || !p.isCrouching() || !SmpNpcs.smp(p.level())) return;
        if (m.getLastHurtByMob() == p || m.getTarget() == p || FbBounty.boss(m) || event.getTargetType() != LivingChangeTargetEvent.LivingTargetType.MOB_TARGET) return;
        if (suspicion(m, p) < .95f) event.setCanceled(true);
    }

    static void forget(ServerPlayer p) { SEEN.remove(p.getUUID()); NOISE.remove(p.getUUID()); LAST.remove(p.getUUID()); }
    @SubscribeEvent static void quit(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent e) { if (e.getEntity() instanceof ServerPlayer p) forget(p); }
}
