package com.com.toin.tpirateswg.tpirateswg;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** O corpo de quem gastou a ultima vida. Fica onde caiu e pode ser levado nos bracos. */
public final class FbBody extends LivingEntity {
    private static final EntityDataAccessor<Optional<UUID>> OWNER = SynchedEntityData.defineId(FbBody.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<String> NAME = SynchedEntityData.defineId(FbBody.class, EntityDataSerializers.STRING);
    /** O que a pessoa tinha: lugar de origem e item. 0 a 35 mochila, 36 a 39 armadura, 40 mao esquerda, 41 em diante o resto. */
    private final java.util.TreeMap<Integer, ItemStack> bag = new java.util.TreeMap<>();
    private boolean open;

    public FbBody(EntityType<? extends FbBody> type, Level level) { super(type, level); }

    static AttributeSupplier.Builder attributes() { return LivingEntity.createLivingAttributes(); }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(OWNER, Optional.empty()); b.define(NAME, ""); }
    UUID owner() { return entityData.get(OWNER).orElse(null); }
    String ownerName() { return entityData.get(NAME); }

    @Override public void addAdditionalSaveData(CompoundTag t) { super.addAdditionalSaveData(t); if (owner() != null) t.putUUID("Dono", owner()); t.putString("Nome", ownerName());
        var l = new net.minecraft.nbt.ListTag();
        bag.forEach((k, s) -> { if (!s.isEmpty()) { var c = FbNet.tag("k", k); c.put("i", s.save(registryAccess())); l.add(c); } });
        t.put("Itens", l);
    }
    @Override public void readAdditionalSaveData(CompoundTag t) { super.readAdditionalSaveData(t); if (t.hasUUID("Dono")) entityData.set(OWNER, Optional.of(t.getUUID("Dono"))); entityData.set(NAME, t.getString("Nome"));
        bag.clear();
        for (var x : t.getList("Itens", net.minecraft.nbt.Tag.TAG_COMPOUND)) { var c = (CompoundTag) x; ItemStack.parse(registryAccess(), c.getCompound("i")).ifPresent(s -> bag.put(c.getInt("k"), s)); }
    }

    @Override public Iterable<ItemStack> getArmorSlots() { return java.util.List.of(); }
    @Override public ItemStack getItemBySlot(EquipmentSlot slot) { return ItemStack.EMPTY; }
    @Override public void setItemSlot(EquipmentSlot slot, ItemStack stack) { }
    @Override public HumanoidArm getMainArm() { return HumanoidArm.RIGHT; }
    @Override public boolean isInvulnerableTo(DamageSource s) { return !s.isCreativePlayer(); }
    @Override public boolean isPushable() { return false; }
    @Override protected void doPush(net.minecraft.world.entity.Entity e) { }
    @Override public boolean isAffectedByPotions() { return false; }
    @Override public Component getName() { return Component.literal(ownerName()); }

    @Override public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level) || owner() == null) return;
        // Boia em vez de afundar.
        if (isInWater() || isInLava()) setDeltaMovement(getDeltaMovement().multiply(.9, .8, .9).add(0, .035, 0));
        if (tickCount % 30 == 0) level.sendParticles(ParticleTypes.SOUL, getX(), getY() + .4, getZ(), 1, .4, .1, .4, .01);
        if (tickCount % 40 == 0) {
            var log = Souls.get(level);
            var s = log.data.getCompound(owner().toString());
            boolean soul = !s.isEmpty() && s.getUUID("corpo").equals(getUUID());
            bag.values().removeIf(ItemStack::isEmpty);
            // Um corpo so por fantasma; sem alma e sem pertences ele some.
            if (!soul && bag.isEmpty() && !open) { free(level); return; }
            if (soul) mark(s, level);
            var things = log.data.getCompound(owner() + "!");
            if (!things.isEmpty() && things.getUUID("corpo").equals(getUUID())) { mark(things, level); point(level); }
            log.setDirty();
        }
    }

    private void mark(CompoundTag s, ServerLevel level) {
        var at = position();
        if (net.neoforged.fml.ModList.get().isLoaded("sable")) at = FbShips.world(this);
        s.putLong("pos", BlockPos.containing(at).asLong());
        s.putString("dim", level.dimension().location().toString());
    }

    private void free(ServerLevel level) {
        if (getVehicle() != null) { var v = getVehicle(); FbFall.free(this); FbFall.passengers(v); }
        level.sendParticles(ParticleTypes.POOF, getX(), getY() + .3, getZ(), 12, .5, .1, .5, .01);
        discard();
    }

    // ---- Pertences ------------------------------------------------------------------

    /** O mod de corpos cria o dele na hora da morte: o nosso entra no lugar, com tudo o que ele levava. */
    static void adopt(ServerLevel level, UUID owner, String name, net.minecraft.world.phys.Vec3 at, float yaw, java.util.List<ItemStack> main, java.util.List<ItemStack> armor, java.util.List<ItemStack> off, java.util.List<ItemStack> more) {
        var log = Souls.get(level);
        var s = log.data.getCompound(owner.toString());
        FbBody body = !s.isEmpty() && level.getEntity(s.getUUID("corpo")) instanceof FbBody b && b.position().distanceToSqr(at) < 64 ? b : null;
        boolean made = body == null;
        if (made) {
            body = FbEntities.BODY.get().create(level);
            if (body == null) return;
            body.moveTo(at.x, Math.max(at.y, level.getMinBuildHeight() + 2), at.z, yaw, 0);
            body.setYBodyRot(yaw);
            body.entityData.set(OWNER, Optional.of(owner));
            body.entityData.set(NAME, name);
        }
        put(body, 0, main); put(body, 36, armor); put(body, 40, off);
        int k = 41;
        for (var i : more) if (!i.isEmpty()) { while (body.bag.containsKey(k)) k++; body.bag.put(k, i.copy()); }
        if (body.bag.isEmpty()) return;
        if (made) level.addFreshEntity(body);
        log.data.put(owner + "!", FbNet.tag("corpo", body.getUUID(), "pos", body.blockPosition().asLong(), "dim", level.dimension().location().toString()));
        log.setDirty();
        body.point(level);
    }

    private static void put(FbBody body, int from, java.util.List<ItemStack> all) { for (int i = 0; i < all.size(); i++) if (!all.get(i).isEmpty()) body.bag.put(from + i, all.get(i).copy()); }

    /** A bussola do ultimo suspiro aponta para o corpo onde ele estiver, mesmo levado para longe ou escondido. */
    private void point(ServerLevel level) {
        var p = level.getServer().getPlayerList().getPlayer(owner());
        if (p != null) guide(p);
    }

    static void guide(ServerPlayer p) {
        var t = Souls.get(p.serverLevel()).data.getCompound(p.getUUID() + "!");
        var last = p.getPersistentData().getCompound("pirate_maps_recovery");
        if (t.isEmpty() || !last.hasUUID("session") || last.getBoolean("done")) return;
        last.putUUID("body", t.getUUID("corpo"));
        last.putLong("position", t.getLong("pos"));
        last.putString("dimension", t.getString("dim"));
        var to = new net.minecraft.world.item.component.LodestoneTracker(Optional.of(net.minecraft.core.GlobalPos.of(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, net.minecraft.resources.ResourceLocation.parse(t.getString("dim"))), BlockPos.of(t.getLong("pos")))), false);
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            var s = p.getInventory().getItem(i);
            if (!s.isEmpty() && net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem()).toString().equals("pirate_maps:recovery_compass") && !to.equals(s.get(net.minecraft.core.component.DataComponents.LODESTONE_TRACKER)))
                s.set(net.minecraft.core.component.DataComponents.LODESTONE_TRACKER, to);
        }
    }

    private static void found(ServerPlayer p) {
        var last = p.getPersistentData().getCompound("pirate_maps_recovery");
        if (last.hasUUID("session")) last.putBoolean("done", true);
        var log = Souls.get(p.serverLevel());
        log.data.remove(p.getUUID() + "!");
        log.setDirty();
    }

    boolean hasThings() { return bag.values().stream().anyMatch(s -> !s.isEmpty()); }

    /** O dono recebe tudo de volta no lugar certo; os outros abrem como um bau. */
    void search(ServerPlayer p) {
        if (!hasThings()) { FbRoles.tell(p, "Não sobrou nada com " + ownerName() + "."); return; }
        if (p.getUUID().equals(owner())) {
            var inv = p.getInventory();
            for (var e : java.util.List.copyOf(bag.entrySet())) {
                int k = e.getKey();
                var s = e.getValue();
                if (k < 41 && inv.getItem(k).isEmpty()) { inv.setItem(k, s.copy()); bag.remove(k); }
            }
            for (var e : java.util.List.copyOf(bag.entrySet())) if (inv.add(e.getValue()) || e.getValue().isEmpty()) bag.remove(e.getKey());
            p.serverLevel().playSound(null, blockPosition(), net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_LEATHER.value(), net.minecraft.sounds.SoundSource.PLAYERS, 1, 1);
            if (hasThings()) FbRoles.tell(p, "Sua mochila encheu. O resto continua com o corpo.");
            else { FbRoles.tell(p, "Você recuperou tudo o que era seu."); found(p); }
            return;
        }
        if (open) { FbRoles.tell(p, "Alguém já está mexendo aqui."); return; }
        open = true;
        var box = new net.minecraft.world.SimpleContainer(54) {
            @Override public boolean stillValid(net.minecraft.world.entity.player.Player q) { return isAlive() && q.distanceToSqr(FbBody.this) < 36; }
            @Override public boolean canPlaceItem(int slot, ItemStack s) { return false; }
            @Override public void stopOpen(net.minecraft.world.entity.player.Player q) { for (int i = 0; i < 54; i++) if (!getItem(i).isEmpty()) { int k = i; while (bag.containsKey(k)) k++; bag.put(k, getItem(i)); } clearContent(); open = false; }
        };
        // Abre com os objetos fora da bolsa; ao fechar, o que ficou volta para ela.
        for (int i = 0; i < 54; i++) if (bag.containsKey(i)) box.setItem(i, bag.remove(i));
        for (int i = 0; i < 54 && !bag.isEmpty(); i++) if (box.getItem(i).isEmpty()) box.setItem(i, bag.pollFirstEntry().getValue());
        p.openMenu(new net.minecraft.world.SimpleMenuProvider((id, inv, q) -> net.minecraft.world.inventory.ChestMenu.sixRows(id, inv, box), Component.literal("Pertences de " + ownerName())));
        if (p.containerMenu == p.inventoryMenu) box.stopOpen(p);
    }

    @net.neoforged.fml.common.EventBusSubscriber(modid = tpirateswg.MODID)
    static final class Swap {
        private Swap() {}
        private static final boolean CORPSE = net.neoforged.fml.ModList.get().isLoaded("corpse");
        @net.neoforged.bus.api.SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.HIGHEST) static void join(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e) {
            if (CORPSE && !e.loadedFromDisk() && e.getLevel() instanceof ServerLevel level && SmpNpcs.smp(level) && Theirs.is(e.getEntity())) { e.setCanceled(true); Theirs.take(level, e.getEntity()); }
        }
        @net.neoforged.bus.api.SubscribeEvent static void login(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent e) { if (e.getEntity() instanceof ServerPlayer p) guide(p); }
        @net.neoforged.bus.api.SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOWEST) static void back(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerRespawnEvent e) { if (e.getEntity() instanceof ServerPlayer p) guide(p); }
    }

    private static final class Theirs {
        static boolean is(net.minecraft.world.entity.Entity e) { return e instanceof de.maxhenkel.corpse.entities.CorpseEntity; }
        static void take(ServerLevel level, net.minecraft.world.entity.Entity e) {
            var d = ((de.maxhenkel.corpse.entities.CorpseEntity) e).getDeath();
            if (d != null) adopt(level, d.getPlayerUUID(), d.getPlayerName(), e.position(), e.getYRot(), d.getMainInventory(), d.getArmorInventory(), d.getOffHandInventory(), d.getAdditionalItems());
        }
    }

    // ---- Registro dos corpos --------------------------------------------------------

    static final class Souls extends net.minecraft.world.level.saveddata.SavedData {
        private static final Factory<Souls> FACTORY = new Factory<>(Souls::new, (t, r) -> { var s = new Souls(); s.data.merge(t); return s; });
        final CompoundTag data = new CompoundTag();
        static Souls get(ServerLevel level) { return level.getServer().overworld().getDataStorage().computeIfAbsent(FACTORY, "tpirateswg_almas"); }
        @Override public CompoundTag save(CompoundTag t, net.minecraft.core.HolderLookup.Provider r) { return t.merge(data); }
    }

    private static CompoundTag soul(ServerPlayer p) { return Souls.get(p.serverLevel()).data.getCompound(p.getUUID().toString()); }

    static void leave(ServerPlayer p) {
        var level = p.serverLevel();
        var body = FbEntities.BODY.get().create(level);
        if (body == null) return;
        double y = Math.max(p.getY(), level.getMinBuildHeight() + 2);
        body.moveTo(p.getX(), y, p.getZ(), p.getYRot(), 0);
        body.setYBodyRot(p.getYRot());
        body.entityData.set(OWNER, Optional.of(p.getUUID()));
        body.entityData.set(NAME, p.getGameProfile().getName());
        level.addFreshEntity(body);
        var log = Souls.get(level);
        log.data.put(p.getUUID().toString(), FbNet.tag("corpo", body.getUUID(), "pos", body.blockPosition().asLong(), "dim", level.dimension().location().toString()));
        log.setDirty();
    }

    private static ServerLevel dim(ServerPlayer p, CompoundTag s) {
        var level = p.server.getLevel(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, net.minecraft.resources.ResourceLocation.parse(s.getString("dim"))));
        return level == null ? p.server.overworld() : level;
    }

    /** O fantasma acorda ao lado do proprio corpo. */
    static void follow(ServerPlayer p) {
        var s = soul(p);
        if (s.isEmpty()) return;
        var at = BlockPos.of(s.getLong("pos"));
        p.setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
        p.teleportTo(dim(p, s), at.getX() + .5, at.getY() + 2, at.getZ() + .5, p.getYRot(), 20);
    }

    static void leash(ServerPlayer p) {
        var s = soul(p);
        if (s.isEmpty()) return;
        var at = BlockPos.of(s.getLong("pos"));
        double d = Math.sqrt(at.distToCenterSqr(p.position()));
        if (dim(p, s) != p.level() || d > 60) follow(p);
        else if (d > 32) { var pull = at.getCenter().subtract(p.position()).normalize().scale(.9); p.setDeltaMovement(pull); p.hurtMarked = true; }
    }

    /** Levanta no lugar do corpo. */
    static void return_(ServerPlayer p) {
        var s = soul(p);
        if (s.isEmpty()) return;
        var at = BlockPos.of(s.getLong("pos"));
        var level = dim(p, s);
        var body = level.getEntity(s.getUUID("corpo"));
        if (body != null) { p.teleportTo(level, body.getX(), body.getY(), body.getZ(), body.getYRot(), 0); FbFall.free(body); body.discard(); }
        else p.teleportTo(level, at.getX() + .5, at.getY(), at.getZ() + .5, 0, 0);
        var log = Souls.get(level);
        log.data.remove(p.getUUID().toString());
        log.setDirty();
    }

    static void recall(ServerPlayer who, FbBody body) {
        var ghost = who.server.getPlayerList().getPlayer(body.owner());
        if (ghost == null) { FbRoles.tell(who, body.ownerName() + " precisa estar no mar com vocês."); return; }
        if (!who.isCreative()) who.getMainHandItem().shrink(1);
        FbFall.alive(ghost, 3);
        FbHorizon.deed(who, FbPerson.Path.CACADOR, "alma/" + body.owner(), 40, "Trouxe " + body.ownerName() + " de volta do outro lado.");
        for (var q : who.server.getPlayerList().getPlayers()) FbNet.send(q, "aviso", FbNet.tag("t", ghost.getGameProfile().getName() + " voltou dos mortos."));
    }
}
