package com.com.toin.tpirateswg.tpirateswg;

import com.com.toin.tpirateswg.tpirateswg.FbPerson.Role;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Cair em vez de morrer: a pessoa rasteja por um minuto, pode ser levantada, carregada ou levada presa. Cinco vidas. */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class FbFall {
    static final int TIME = 1200, REVIVE = 100;
    private static final double ALLY = 50;

    /** So enquanto a pessoa esta caida; ao sair do jogo o tempo restante fica nos dados dela. */
    private static final class Fall {
        float left = TIME;
        int hold, rescue, pulse;
        long touched;
        ServerPlayer savior;
        /** Quem vem buscar. Enquanto existir, desistir nao e opcao. */
        UUID captor;
        String cause = "";
    }

    private static final Map<UUID, Fall> DOWN = new HashMap<>();
    /** Mortes que ja podem acontecer de verdade. */
    private static final java.util.Set<UUID> FINAL = new java.util.HashSet<>();

    private FbFall() {}

    static void init() {
        FbNet.onServer("largar", (p, t) -> letGo(p));
        FbNet.onServer("assombrar", FbFall::haunt);
        FbNet.onServer("renascer", (p, t) -> { if (p.isDeadOrDying()) p.connection.handleClientCommand(new net.minecraft.network.protocol.game.ServerboundClientCommandPacket(net.minecraft.network.protocol.game.ServerboundClientCommandPacket.Action.PERFORM_RESPAWN)); });
    }

    static boolean guard(Mob m) { return m.getPersistentData().getBoolean("fb_carcereiro"); }
    static void captor(ServerPlayer p, UUID who) { var f = DOWN.get(p.getUUID()); if (f != null) f.captor = who; }
    static boolean down(Player p) { return FbPerson.stateOf(p).equals("caido"); }

    // ---- Cair -------------------------------------------------------------------

    @SubscribeEvent(priority = EventPriority.HIGH) static void dying(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !SmpNpcs.smp(p.level()) && FbDivineStage.of(p) == null && !FbZenith.sky(p.level()) || p.isCreative()) return;
        var me = FbPerson.of(p);
        // Nos ceus do Zenith ninguem perde vida nem pertences: quem cai de vez volta para a arena.
        if (FbZenith.sky(p.level()) && !me.ghost() && (FINAL.contains(p.getUUID()) || me.downed() || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY))) { FINAL.remove(p.getUUID()); DOWN.remove(p.getUUID()); event.setCanceled(true); if (FbZenith.expel(p)) return; }
        if (FbDivineStage.of(p) != null && (FINAL.contains(p.getUUID()) || me.downed() || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) && !me.ghost() && FbPerson.of(p).d.contains("divindade_volta")) { FINAL.remove(p.getUUID()); DOWN.remove(p.getUUID()); event.setCanceled(true); if (FbDivineStage.expel(p)) return; }
        if (FINAL.remove(p.getUUID())) { die(p, event.getSource()); return; }
        // Vazio e comando matam na hora; o resto derruba.
        if (event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY) || me.downed() || me.ghost()) { if (!me.ghost()) die(p, event.getSource()); return; }
        event.setCanceled(true);
        if (!me.jailed() && SmpLifeTower.seed(p)) return;
        p.setHealth(1);
        fall(p, event.getSource());
    }

    private static void fall(ServerPlayer p, DamageSource source) {
        var me = FbPerson.of(p);
        boolean jailed = me.jailed();
        var f = new Fall();
        f.cause = source.getLocalizedDeathMessage(p).getString();
        DOWN.put(p.getUUID(), f);
        p.stopRiding();
        p.ejectPassengers();
        p.stopUsingItem();
        p.closeContainer();
        p.clearFire();
        p.setAirSupply(p.getMaxAirSupply());
        p.removeAllEffects();
        me.d.putFloat("caido_resta", f.left);
        me.state("caido");
        FbHorizon.modify(p, Attributes.MOVEMENT_SPEED, "caido", -.72, Operation.ADD_MULTIPLIED_TOTAL);
        FbHorizon.modify(p, Attributes.JUMP_STRENGTH, "caido", -1, Operation.ADD_MULTIPLIED_TOTAL);
        p.setForcedPose(Pose.SWIMMING);
        p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 1, .8f);
        FbShow.at(p.serverLevel(), ParticleTypes.POOF, p.getX(), p.getY() + .2, p.getZ(), 14, .5, .1, .5, .02);
        for (var m : p.serverLevel().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(40), m -> m.getTarget() == p)) { m.setTarget(null); m.setLastHurtByMob(null); }
        for (var q : FbCrew.near(p, 200)) if (q != p) FbNet.send(q, "socorro", FbNet.tag("id", p.getUUID(), "n", p.getGameProfile().getName(), "x", p.getX(), "y", p.getY(), "z", p.getZ()));
        if (!jailed && source.getEntity() instanceof Mob killer) FbPrison.hunt(p, killer);
    }

    /** De volta de pe. */
    static void rise(ServerPlayer p, float health, boolean weak) {
        DOWN.remove(p.getUUID());
        var me = FbPerson.of(p);
        me.d.remove("caido_resta");
        me.state("");
        p.setForcedPose(null);
        p.stopRiding();
        FbHorizon.modify(p, Attributes.MOVEMENT_SPEED, "caido", 0, Operation.ADD_MULTIPLIED_TOTAL);
        FbHorizon.modify(p, Attributes.JUMP_STRENGTH, "caido", 0, Operation.ADD_MULTIPLIED_TOTAL);
        p.setHealth(Math.max(1, health));
        p.invulnerableTime = 40;
        if (weak) { p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1)); p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 300)); }
    }

    @SubscribeEvent static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        var me = FbPerson.of(p);
        if (me.ghost()) { ghost(p); return; }
        if (!me.downed()) { if (!DOWN.isEmpty()) DOWN.remove(p.getUUID()); return; }
        var f = DOWN.computeIfAbsent(p.getUUID(), k -> { var n = new Fall(); n.left = me.d.contains("caido_resta") ? me.d.getFloat("caido_resta") : TIME; return n; });
        if (p.isDeadOrDying()) return;
        p.setForcedPose(Pose.SWIMMING);
        if (p.getHealth() > 1.5f) p.setHealth(1);
        p.getFoodData().setExhaustion(0);
        boolean carried = p.getVehicle() != null, chased = f.captor != null || p.getVehicle() instanceof Mob;
        boolean friend = false;
        for (var q : FbCrew.near(p, ALLY)) if (q != p && FbPerson.of(q).state().isEmpty()) { friend = true; break; }
        f.hold = p.isShiftKeyDown() && !carried ? f.hold + 1 : 0;
        // O jogo pergunta duas coisas: ha alguem perto? a pessoa quer desistir?
        float speed = chased ? 0 : f.hold > 10 ? 5 : friend ? 0 : 1;
        if (f.savior != null) {
            boolean here = f.savior.isAlive() && f.savior.distanceToSqr(p) < 20 && f.savior.level() == p.level() && p.level().getGameTime() - f.touched < 9;
            if (!here) { f.savior = null; f.rescue = Math.max(0, f.rescue - 20); }
            else { speed = 0; rescue(p, f); if (!me.downed()) return; }
        } else if (f.rescue > 0) f.rescue--;
        f.left -= speed;
        me.d.putFloat("caido_resta", f.left);
        if (p.tickCount % 2 == 0) {
            var t = FbNet.tag("r", f.left / TIME, "s", speed, "a", friend, "c", chased, "v", f.rescue / (float) need(f.savior), "n", f.savior == null ? "" : f.savior.getGameProfile().getName(), "m", me.is(Role.MEDICO) && ready(p));
            FbNet.send(p, "caido", t);
            if (f.savior != null) FbNet.send(f.savior, "socorrendo", FbNet.tag("v", f.rescue / (float) need(f.savior), "n", p.getGameProfile().getName()));
        }
        if (f.left <= 0) { FINAL.add(p.getUUID()); finish(p, p.damageSources().genericKill()); }
    }

    private static void finish(ServerPlayer p, DamageSource source) {
        p.stopRiding();
        p.setForcedPose(null);
        p.setHealth(0);
        p.die(source);
    }

    // ---- Levantar -------------------------------------------------------------------

    private static int need(ServerPlayer savior) { return FbKings.king(savior, Role.MEDICO) ? 8 : savior != null && FbPerson.is(savior, Role.MEDICO) ? REVIVE * 2 / 5 : REVIVE; }

    private static void rescue(ServerPlayer p, Fall f) {
        f.rescue++;
        if (f.rescue % 10 == 0) {
            p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.WOOL_PLACE, SoundSource.PLAYERS, .7f, 1 + .5f * f.rescue / need(f.savior));
            FbShow.at(p.serverLevel(), ParticleTypes.HAPPY_VILLAGER, p.getX(), p.getY() + .4, p.getZ(), 2, .4, .2, .4, 0);
        }
        if (f.rescue < need(f.savior)) return;
        var s = f.savior;
        boolean medic = FbPerson.is(s, Role.MEDICO);
        if (!medic) { var kit = s.getMainHandItem().is(FbItems.KIT.get()) ? s.getMainHandItem() : s.getOffhandItem(); if (!kit.is(FbItems.KIT.get())) { f.savior = null; return; } if (!s.isCreative()) kit.shrink(1); }
        rise(p, p.getMaxHealth() * (medic ? .6f : .35f), !medic);
        p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, .5f, 1.4f);
        FbShow.at(p.serverLevel(), ParticleTypes.HEART, p.getX(), p.getY() + 1.2, p.getZ(), 6, .4, .4, .4, 0);
        FbNet.send(p, "levantou", new CompoundTag());
        FbHorizon.deed(s, FbPerson.Path.COMBATENTE, "resgate/" + p.getUUID(), 6, "Levantei " + p.getGameProfile().getName() + " no meio da luta.");
    }

    private static boolean ready(ServerPlayer p) { var me = FbPerson.of(p); int slot = me.role(0) == Role.MEDICO ? 0 : 1; return p.server.overworld().getGameTime() >= me.d.getLong("recarga" + slot); }

    /** Habilidade do medico: caido levanta a si; de pe faz o segundo folego. */
    static String medic(ServerPlayer p) {
        var me = FbPerson.of(p);
        long now = p.server.overworld().getGameTime();
        if (me.downed()) {
            var f = DOWN.get(p.getUUID());
            if (f != null && (f.captor != null || p.getVehicle() instanceof Mob)) return "Estão com você. Agora não dá.";
            rise(p, p.getMaxHealth() * .5f, false);
            p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, .6f, 1.2f);
            FbNet.send(p, "levantou", new CompoundTag());
            return null;
        }
        // Tres por hora do jogo aberto.
        var made = java.util.Arrays.stream(me.d.getLongArray("folegos")).filter(t -> now - t < 72000).toArray();
        if (made.length >= 3) return "Você já preparou três nesta hora. Próximo em " + FbRoles.time((72000 - now + made[0]) / 20) + ".";
        if (p.getInventory().countItem(FbItems.SECOND.get()) > 0) return "Você já leva um Segundo Fôlego.";
        if (!FbRoles.spend(p, FbItems.KIT.get(), Items.GOLDEN_APPLE)) return "Precisa de 1 kit médico e 1 maçã dourada.";
        made = java.util.Arrays.copyOf(made, made.length + 1);
        made[made.length - 1] = now;
        me.d.putLongArray("folegos", made);
        me.touch(false);
        p.getInventory().placeItemBackInInventory(new ItemStack(FbItems.SECOND.get()));
        p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.BREWING_STAND_BREW, SoundSource.PLAYERS, 1, 1.3f);
        return "";
    }

    /** Quem esta caido com o item aperta usar e levanta. */
    private static void second(ServerPlayer p) {
        var f = DOWN.get(p.getUUID());
        if (f == null || f.captor != null || p.getVehicle() instanceof Mob) return;
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            var s = p.getInventory().getItem(i);
            if (!s.is(FbItems.SECOND.get())) continue;
            s.shrink(1);
            rise(p, p.getMaxHealth() * .4f, true);
            p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, .8f, 1.1f);
            FbNet.send(p, "levantou", new CompoundTag());
            return;
        }
    }

    @SubscribeEvent static void oneOnly(ItemEntityPickupEvent.Pre event) {
        var s = event.getItemEntity().getItem();
        if (s.is(FbItems.SECOND.get()) && event.getPlayer().getInventory().countItem(FbItems.SECOND.get()) > 0) event.setCanPickup(net.neoforged.neoforge.common.util.TriState.FALSE);
    }

    // ---- Mãos que ajudam ----------------------------------------------------------------

    @SubscribeEvent(priority = EventPriority.HIGHEST) static void touch(PlayerInteractEvent.EntityInteract event) {
        var who = event.getEntity();
        if (event.getTarget() instanceof FbBody body) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.sidedSuccess(who.level().isClientSide));
            if (event.getHand() == InteractionHand.MAIN_HAND && who instanceof ServerPlayer p && FbPerson.of(p).state().isEmpty()) {
                if (p.getMainHandItem().is(FbItems.ANCHOR.get())) FbBody.recall(p, body);
                else if (p.isShiftKeyDown()) carry(p, body);
                else body.search(p);
            }
            return;
        }
        if (!(event.getTarget() instanceof Player other) || !down(other)) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.CONSUME);
        if (event.getHand() != InteractionHand.MAIN_HAND || !(who instanceof ServerPlayer p) || !(other instanceof ServerPlayer hurt) || !FbPerson.of(p).state().isEmpty()) return;
        if (p.isShiftKeyDown()) { carry(p, hurt); return; }
        var f = DOWN.get(hurt.getUUID());
        if (f == null || f.savior != null && f.savior != p) return;
        if (!FbPerson.is(p, Role.MEDICO) && !p.getMainHandItem().is(FbItems.KIT.get()) && !p.getOffhandItem().is(FbItems.KIT.get())) { FbRoles.tell(p, "Precisa de um kit médico na mão."); return; }
        f.savior = p;
        f.touched = p.level().getGameTime();
        p.swing(InteractionHand.MAIN_HAND);
    }

    static void carry(ServerPlayer p, LivingEntity who) {
        if (!p.getPassengers().isEmpty() || p.isPassenger() || who.getVehicle() instanceof Mob) return;
        if (who.getVehicle() != null) who.stopRiding();
        if (who.startRiding(p, true)) {
            passengers(p);
            FbHorizon.modify(p, Attributes.MOVEMENT_SPEED, "carregando", -.25, Operation.ADD_MULTIPLIED_TOTAL);
            p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.PLAYERS, 1, .8f);
        }
    }

    /** Quem carrega nao recebe do jogo a lista de quem esta em cima dele. */
    static void passengers(Entity vehicle) { if (vehicle instanceof ServerPlayer p) p.connection.send(new ClientboundSetPassengersPacket(p)); }

    static void letGo(ServerPlayer p) {
        if (p.getPassengers().isEmpty()) return;
        for (var e : List.copyOf(p.getPassengers())) {
            if (!(e instanceof FbBody) && !(e instanceof Player)) continue;
            FREE.add(e.getUUID());
            e.stopRiding();
            var at = p.position().add(p.getLookAngle().multiply(1, 0, 1).normalize().scale(.9));
            if (!p.level().noCollision(e, e.getBoundingBox().move(at.subtract(e.position())))) at = p.position();
            if (e instanceof ServerPlayer q) q.teleportTo(at.x, at.y, at.z); else e.moveTo(at);
        }
        FbHorizon.modify(p, Attributes.MOVEMENT_SPEED, "carregando", 0, Operation.ADD_MULTIPLIED_TOTAL);
        passengers(p);
    }

    private static final java.util.Set<UUID> FREE = new java.util.HashSet<>();

    /** Shift de quem esta nos bracos acelera o tempo; nao desce do colo. */
    @SubscribeEvent static void dismount(EntityMountEvent event) {
        if (!event.isDismounting() || !(event.getEntityMounting() instanceof ServerPlayer p) || !p.isAlive() || p.hasDisconnected()) return;
        if (FREE.remove(p.getUUID()) || !FbPerson.of(p).downed() || event.getEntityBeingMounted() == null || !event.getEntityBeingMounted().isAlive()) return;
        if (event.getEntityBeingMounted() instanceof ServerPlayer q && FbPerson.of(q).state().isEmpty() || event.getEntityBeingMounted() instanceof Mob) if (p.isShiftKeyDown()) event.setCanceled(true);
    }

    static void free(Entity e) { FREE.add(e.getUUID()); e.stopRiding(); FREE.remove(e.getUUID()); }

    @SubscribeEvent static void hands(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer p && p.tickCount % 20 == 3 && p.getPassengers().isEmpty() && p.getAttribute(Attributes.MOVEMENT_SPEED).hasModifier(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "fb_carregando")))
            FbHorizon.modify(p, Attributes.MOVEMENT_SPEED, "carregando", 0, Operation.ADD_MULTIPLIED_TOTAL);
    }

    // ---- O que nao se faz caido, preso ou morto -----------------------------------------------

    /** Caido e fantasma nao mexem em nada. Preso mexe, mas nao quebra nem constroi. */
    static boolean helpless(Entity e) { return e instanceof Player p && (FbPerson.stateOf(p).equals("caido") || FbPerson.stateOf(p).equals("fantasma")); }
    private static boolean caged(Entity e) { return e instanceof Player p && FbPerson.stateOf(p).equals("preso"); }
    private static void stop(Entity e, ICancellableEvent event) { if (helpless(e)) event.setCanceled(true); }

    @SubscribeEvent static void a(AttackEntityEvent e) { stop(e.getEntity(), e); }
    @SubscribeEvent static void b(PlayerInteractEvent.LeftClickBlock e) { if (helpless(e.getEntity()) || caged(e.getEntity())) e.setCanceled(true); }
    @SubscribeEvent(priority = EventPriority.HIGH) static void c(PlayerInteractEvent.RightClickBlock e) {
        if (helpless(e.getEntity())) { if (e.getEntity() instanceof ServerPlayer p) second(p); e.setCanceled(true); }
        else if (caged(e.getEntity()) && e.getItemStack().getItem() instanceof net.minecraft.world.item.BlockItem) e.setUseItem(net.neoforged.neoforge.common.util.TriState.FALSE);
    }
    @SubscribeEvent(priority = EventPriority.HIGH) static void d(PlayerInteractEvent.RightClickItem e) { if (helpless(e.getEntity())) { if (e.getEntity() instanceof ServerPlayer p) second(p); e.setCanceled(true); } }
    @SubscribeEvent static void e(LivingEntityUseItemEvent.Start e) { stop(e.getEntity(), e); }
    @SubscribeEvent static void f(BlockEvent.BreakEvent e) { if (helpless(e.getPlayer()) || caged(e.getPlayer())) e.setCanceled(true); }
    @SubscribeEvent static void g(BlockEvent.EntityPlaceEvent e) { if (helpless(e.getEntity()) || caged(e.getEntity())) e.setCanceled(true); }
    @SubscribeEvent static void h(ItemTossEvent e) { if (helpless(e.getPlayer())) { e.setCanceled(true); e.getPlayer().getInventory().add(e.getEntity().getItem()); } }

    @SubscribeEvent(priority = EventPriority.HIGHEST) static void hurt(LivingIncomingDamageEvent e) {
        if (e.getSource().getEntity() instanceof ServerPlayer q && helpless(q)) { e.setCanceled(true); return; }
        if (caged(e.getEntity()) && e.getSource().getEntity() instanceof Mob) { e.setCanceled(true); return; }
        if (!(e.getEntity() instanceof ServerPlayer p) || !helpless(p) || e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        e.setCanceled(true);
        // Golpe de um rival encurta o tempo; monstro ja perdeu o interesse.
        var f = DOWN.get(p.getUUID());
        if (f != null && f.captor == null && e.getSource().getEntity() instanceof ServerPlayer q && !FbCrew.allies(p, q) && p.level().getGameTime() - f.pulse > 10) { f.pulse = (int) p.level().getGameTime(); f.left -= 200; }
    }

    @SubscribeEvent static void target(LivingChangeTargetEvent e) {
        if (e.getNewAboutToBeSetTarget() instanceof ServerPlayer p && (helpless(p) || caged(p))) e.setCanceled(true);
    }

    // ---- Vidas -----------------------------------------------------------------------------

    private static void die(ServerPlayer p, DamageSource source) {
        var me = FbPerson.of(p);
        var f = DOWN.remove(p.getUUID());
        FbPrison.gone(p);
        me.d.remove("caido_resta");
        me.d.remove("estado");
        me.lives(me.lives() - 1);
        p.setForcedPose(null);
        boolean last = me.lives() == 0;
        if (last) {
            me.state("fantasma");
            FbPowers.lose(p);
            FbBody.leave(p);
        }
        me.touch(true);
        FbNet.send(p, "morte", FbNet.tag("v", me.lives(), "c", f == null || f.cause.isEmpty() ? source.getLocalizedDeathMessage(p).getString() : f.cause, "d", (int) (p.level().getDayTime() / 24000) + 1, "f", last));
    }

    @SubscribeEvent static void back(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && FbPerson.of(p).ghost()) FbBody.follow(p);
    }

    @SubscribeEvent static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        var me = FbPerson.of(p);
        if (me.d.getBoolean("chamado")) { me.d.remove("chamado"); alive(p, me.d.getInt("chamado_vidas")); }
        else if (me.ghost()) FbBody.follow(p);
        // Cabeca enterrada no horizonte: quem saiu caido volta caido, no mesmo tempo.
    }

    /** Concha: +1 vida. */
    static InteractionResultHolder<ItemStack> shell(Level level, Player p, ItemStack s) {
        if (!(p instanceof ServerPlayer sp)) return InteractionResultHolder.success(s);
        var me = FbPerson.of(sp);
        if (me.lives() >= FbPerson.LIVES) { FbRoles.tell(sp, "Você já tem todas as vidas."); return InteractionResultHolder.fail(s); }
        me.lives(me.lives() + 1);
        s.shrink(1);
        sp.serverLevel().playSound(null, sp.blockPosition(), SoundEvents.CONDUIT_ACTIVATE, SoundSource.PLAYERS, 1, 1.2f);
        FbNet.send(sp, "vida", FbNet.tag("v", me.lives()));
        return InteractionResultHolder.consume(s);
    }

    /** Traz de volta quem virou fantasma, ou enche as vidas de quem esta vivo. */
    static void alive(ServerPlayer p, int lives) {
        var me = FbPerson.of(p);
        boolean ghost = me.ghost();
        if (me.downed()) rise(p, p.getMaxHealth(), false);
        me.lives(lives);
        if (ghost) {
            me.state("");
            FbBody.return_(p);
            FbPowers.regain(p);
            p.setGameMode(GameType.SURVIVAL);
            p.setHealth(p.getMaxHealth());
            p.getFoodData().setFoodLevel(20);
            p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1, .8f);
            FbShow.at(p.serverLevel(), ParticleTypes.SOUL, p.getX(), p.getY() + 1, p.getZ(), 40, .5, 1, .5, .05);
            FbNet.send(p, "levantou", new CompoundTag());
        }
        FbHorizon.strengthen(p);
        FbNet.send(p, "vida", FbNet.tag("v", me.lives()));
    }

    // ---- Fantasma -----------------------------------------------------------------------------

    private static void ghost(ServerPlayer p) {
        if (p.isDeadOrDying()) return;
        if (!p.isSpectator()) p.setGameMode(GameType.SPECTATOR);
        if (p.getCamera() != p) p.setCamera(p);
        if (p.tickCount % 10 == 0) FbBody.leash(p);
        if (p.tickCount % 6 == 0) FbShow.at(p.serverLevel(), ParticleTypes.SOUL, p.getX(), p.getY() + 1, p.getZ(), 1, .2, .4, .2, .005);
    }

    private static void haunt(ServerPlayer p, CompoundTag t) {
        var me = FbPerson.of(p);
        long now = p.server.overworld().getGameTime();
        if (!me.ghost() || now < me.d.getLong("assombro")) return;
        ServerPlayer victim = null;
        double best = 14 * 14;
        for (var q : p.serverLevel().players()) if (q != p && !q.isSpectator() && q.distanceToSqr(p) < best) { best = q.distanceToSqr(p); victim = q; }
        if (victim == null) { FbRoles.tell(p, "Ninguém por perto para assombrar."); return; }
        me.d.putLong("assombro", now + 900);
        me.touch(false);
        victim.addEffect(new MobEffectInstance(FbEffects.HAUNTED, 200, 0, false, false));
        victim.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 80, 0, false, false));
        FbNet.near(victim, "aparicao", FbNet.tag("id", p.getUUID(), "x", p.getX(), "y", p.getY(), "z", p.getZ(), "q", victim.getUUID()));
        FbRoles.tell(p, victim.getGameProfile().getName() + " sentiu você.");
    }
}
