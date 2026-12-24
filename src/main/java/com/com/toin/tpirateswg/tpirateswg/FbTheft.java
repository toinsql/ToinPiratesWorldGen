package com.com.toin.tpirateswg.tpirateswg;

import com.com.toin.tpirateswg.tpirateswg.FbPerson.Role;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Bater carteira: por tras, agachado, botao direito. O minijogo diz se a mao foi leve; as testemunhas so falam se a pessoa ficar por ali. */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class FbTheft {
    private record Hand(int target, long until, float zone, int speed) {}
    private static final Map<UUID, Hand> HANDS = new HashMap<>();
    /** Quem viu, e ate quando ainda pode apontar. */
    private record Witness(UUID who, long from, long until) {}
    private static final Map<UUID, java.util.List<Witness>> WITNESSES = new HashMap<>();

    private FbTheft() {}

    static void init() { FbNet.onServer("roubo", FbTheft::result); }

    static double skill(ServerPlayer p) { return Math.min(1, FbPerson.of(p).mastery(FbPerson.Path.CACADOR) * .8 + (FbPerson.is(p, Role.LADRAO) ? .5 : 0)); }

    /** Dinheiro que um morador leva no dia. */
    static int purse(LivingEntity e, long day) {
        var tag = e.getPersistentData();
        if (tag.getLong("fb_dia") != day + 1) {
            tag.putLong("fb_dia", day + 1);
            var rng = new java.util.SplittableRandom(e.getUUID().getLeastSignificantBits() ^ day * 31);
            tag.putInt("fb_bolso", 60 + rng.nextInt(340) + (rng.nextInt(9) == 0 ? 900 : 0));
        }
        return tag.getInt("fb_bolso");
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST) static void reach(PlayerInteractEvent.EntityInteract event) {
        var who = event.getEntity();
        if (!who.isShiftKeyDown() || event.getHand() != InteractionHand.MAIN_HAND || !(event.getTarget() instanceof LivingEntity prey) || !who.getMainHandItem().isEmpty()) return;
        boolean guard = prey instanceof Mob m && !who.level().isClientSide && FbFall.guard(m);
        if (!SmpNpcs.person(prey) && !(prey instanceof Player) && !(prey instanceof FbGuard) && !guard || !FbStealth.behind(prey, who) || prey instanceof Player q && FbFall.helpless(q)) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(who.level().isClientSide));
        if (!(who instanceof ServerPlayer p) || HANDS.containsKey(p.getUUID()) || !FbPerson.of(p).state().isEmpty() && !FbPerson.of(p).jailed()) return;
        long now = p.level().getGameTime();
        double s = skill(p);
        boolean aware = prey instanceof Mob m && FbStealth.aware(m, p);
        float zone = (float) Math.clamp(.13 + .2 * s - (aware ? .06 : 0) - (guard ? .03 : 0), .06, .4);
        HANDS.put(p.getUUID(), new Hand(prey.getId(), now + 100, zone, guard ? 26 : 34));
        FbNet.send(p, "roubar", FbNet.tag("i", prey.getId(), "z", zone, "t", guard ? 26 : 34));
        // Mao muito leve nem aparece para os outros.
        if (s < .75) FbNet.near(p, "gesto", FbNet.tag("id", p.getUUID(), "g", "roubo", "t", 30));
    }

    private static void result(ServerPlayer p, CompoundTag t) {
        var h = HANDS.remove(p.getUUID());
        if (h == null) return;
        long now = p.level().getGameTime();
        var prey = p.level().getEntity(h.target);
        if (!(prey instanceof LivingEntity e) || now > h.until || e.distanceToSqr(p) > 14 || !FbStealth.behind(e, p)) { FbRoles.tell(p, "A pessoa se mexeu."); return; }
        boolean hit = t.getBoolean("ok"), thief = FbPerson.is(p, Role.LADRAO), npc = !(e instanceof Player);
        double s = skill(p), luck = npc ? thief ? 1 : .62 + .36 * s : (thief ? .8 : .45 + .35 * s);
        boolean aware = npc && e instanceof Mob m && FbStealth.aware(m, p);
        if (aware && !thief) luck -= .35;
        if (!hit || p.getRandom().nextDouble() > luck) { caught(p, e); return; }
        if (e instanceof Mob m && FbFall.guard(m) && !m.getPersistentData().getBoolean("fb_sem_chave")) {
            m.getPersistentData().putBoolean("fb_sem_chave", true);
            give(p, FbPrison.keyFor(m.getPersistentData().getInt("fb_dente")));
            FbRoles.tell(p, "A chave é sua. Agora, silêncio.");
        } else if (e instanceof ServerPlayer q) {
            long n = Math.min(FbMoney.count(q), (long) (FbMoney.count(q) * (.08 + .17 * s)) + 1);
            n = Math.min(n, 60_000);
            if (n <= 0 || !FbMoney.take(q, n)) { FbRoles.tell(p, "Bolso vazio."); return; }
            FbMoney.pay(p, n, "Do bolso de " + q.getGameProfile().getName());
            // Mesmo com sucesso, a vitima pode sentir falta.
            if (q.getRandom().nextDouble() < .55 - .35 * s) FbNet.send(q, "aviso", FbNet.tag("t", "Seu bolso está mais leve do que deveria."));
        } else {
            int n = purse(e, p.level().getDayTime() / 24000);
            e.getPersistentData().putInt("fb_bolso", 0);
            if (n == 0) { FbRoles.tell(p, "Já levaram tudo daqui hoje."); return; }
            FbMoney.pay(p, n, "Furto");
        }
        FbHorizon.deed(p, FbPerson.Path.CACADOR, "furto", 8, "Aprendi a ter a mão leve.");
        FbHorizon.deed(p, FbPerson.Path.CACADOR, "furto/" + SmpNpcs.role(e) + "/" + (FbHorizon.island(p) == null ? "" : FbHorizon.island(p).id()), 1.5, null);
        FbBounty.add(p, 60, "furto");
        p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.BUNDLE_REMOVE_ONE, SoundSource.PLAYERS, .25f, 1.4f);
        // Dentro do campo de visao de alguem, o furto bem feito ainda pode ser notado.
        if (!thief) witness(p, e, .5 - .4 * s);
    }

    static void give(ServerPlayer p, net.minecraft.world.item.ItemStack s) { if (!p.getInventory().add(s)) p.drop(s, false); }

    private static void caught(ServerPlayer p, LivingEntity e) {
        FbNet.near(p, "gesto", FbNet.tag("id", p.getUUID(), "g", "roubo", "t", 24));
        FbBounty.add(p, 150, "furto");
        if (e instanceof ServerPlayer q) { FbNet.send(q, "aviso", FbNet.tag("t", "Alguém enfiou a mão no seu bolso!")); FbRoles.tell(p, "Sentiu a sua mão."); q.serverLevel().playSound(null, q.blockPosition(), SoundEvents.VILLAGER_NO, SoundSource.PLAYERS, .5f, 1.2f); return; }
        if (e instanceof Mob m && (FbFall.guard(m) || m instanceof FbGuard)) {
            m.getPersistentData().putBoolean("fb_irritado", true);
            if (m instanceof FbGuard g) g.blame(p, 1200); else if (!FbPerson.of(p).jailed()) m.setTarget(p); else { m.getLookControl().setLookAt(p, 60, 60); m.swing(InteractionHand.MAIN_HAND); m.getPersistentData().putLong("fb_volta", p.level().getGameTime()); p.serverLevel().playSound(null, m.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, .35f, 1.7f); }
            FbRoles.tell(p, "O guarda percebeu!");
            return;
        }
        FbRoles.tell(p, "Você foi pego!");
        shout(p, e, 28);
        witness(p, e, 1);
    }

    /** O morador grita e os guardas proximos ouvem. De mascara, eles so sabem do vulto por pouco tempo. */
    static void shout(ServerPlayer p, LivingEntity from, double radius) {
        var level = p.serverLevel();
        level.playSound(null, from.blockPosition(), SoundEvents.VILLAGER_HURT, SoundSource.NEUTRAL, 1.4f, 1.15f);
        FbNet.near(from, "grito", FbNet.tag("i", from.getId()));
        if (from instanceof net.minecraft.world.entity.PathfinderMob m) { var away = net.minecraft.world.entity.ai.util.DefaultRandomPos.getPosAway(m, 14, 5, p.position()); if (away != null) m.getNavigation().moveTo(away.x, away.y, away.z, .9); }
        for (var g : level.getEntitiesOfClass(FbGuard.class, from.getBoundingBox().inflate(radius, 16, radius))) g.blame(p, FbItems.masked(p) ? 300 : 2400);
    }

    /** Quem estava olhando guarda o rosto por um tempo. */
    static void witness(ServerPlayer p, Entity victim, double chance) {
        long now = p.level().getGameTime();
        for (var m : p.serverLevel().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(14, 6, 14), m -> m != victim && (SmpNpcs.person(m) || m instanceof FbGuard))) {
            if (!FbStealth.sees(m, p) || p.getRandom().nextDouble() > chance) continue;
            if (m instanceof FbGuard g) { g.blame(p, FbItems.masked(p) ? 300 : 2400); continue; }
            WITNESSES.computeIfAbsent(p.getUUID(), k -> new java.util.ArrayList<>()).add(new Witness(m.getUUID(), now + 50, now + 500));
            FbNet.send(p, "viu", FbNet.tag("i", m.getId(), "t", 500));
        }
    }

    @SubscribeEvent static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p.tickCount % 10 != 0) return;
        long now = p.level().getGameTime();
        var h = HANDS.get(p.getUUID());
        if (h != null && now > h.until) HANDS.remove(p.getUUID());
        var list = WITNESSES.get(p.getUUID());
        if (list == null) return;
        list.removeIf(w -> {
            if (now > w.until) return true;
            if (now < w.from || !(p.serverLevel().getEntity(w.who) instanceof Mob m) || !m.isAlive()) return false;
            // So fala se a pessoa continua na frente dele.
            if (m.distanceToSqr(p) > 100 || !FbStealth.sees(m, p)) return false;
            FbRoles.tell(p, SmpNpcs.role(m).equals("crianca") ? "Uma criança apontou para você." : "Alguém viu tudo e chamou os guardas.");
            shout(p, m, 40);
            FbBounty.add(p, 200, "denúncia");
            return true;
        });
        if (list.isEmpty()) WITNESSES.remove(p.getUUID());
    }

    /** Ladrao com a Sombra ativa ve o dinheiro de quem olha. */
    static void peek(ServerPlayer p) {
        var from = p.getEyePosition();
        var to = from.add(p.getLookAngle().scale(14));
        var hit = net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(p.level(), p, from, to, p.getBoundingBox().inflate(14), e -> e instanceof LivingEntity && (e instanceof Player || SmpNpcs.person(e)), .3f);
        if (hit == null || hit.getType() == HitResult.Type.MISS) return;
        long n = hit.getEntity() instanceof ServerPlayer q ? FbMoney.count(q) : hit.getEntity() instanceof LivingEntity e ? purse(e, p.level().getDayTime() / 24000) : 0;
        FbNet.send(p, "bolso", FbNet.tag("i", hit.getEntity().getId(), "n", n));
    }

    static ListTag none() { return new ListTag(); }
}
