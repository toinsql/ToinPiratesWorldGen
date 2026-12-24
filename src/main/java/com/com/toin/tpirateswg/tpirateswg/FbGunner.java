package com.com.toin.tpirateswg.tpirateswg;

import com.com.toin.tpirateswg.tpirateswg.FbPerson.Role;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Canhoes: balas pesadas, mira do artilheiro, estouro maior e o tiro que procura o navio. */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class FbGunner {
    static final TagKey<Item> BALLS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "balas_de_canhao"));
    private static final boolean CANNONS = ModList.get().isLoaded("createbigcannons");
    /** Quem pediu o tiro guiado e o navio marcado. */
    private static final Map<UUID, UUID> MARKED = new HashMap<>();
    /** Tiro no ar -> {artilheiro, alvo ou null}. */
    private static final Map<UUID, UUID[]> SHOTS = new HashMap<>();

    private FbGunner() {}

    // ---- Uma bala por pessoa -----------------------------------------------------------

    static int limit(ServerPlayer p) { return FbPerson.is(p, Role.ARTILHEIRO) ? 2 : 1; }

    private static int balls(ServerPlayer p) { int n = 0; for (var s : p.getInventory().items) if (s.is(BALLS)) n += s.getCount(); return n + (p.getOffhandItem().is(BALLS) ? p.getOffhandItem().getCount() : 0); }

    @SubscribeEvent static void pickup(ItemEntityPickupEvent.Pre event) {
        if (!(event.getPlayer() instanceof ServerPlayer p) || p.isCreative() || !SmpNpcs.smp(p.level()) || !event.getItemEntity().getItem().is(BALLS)) return;
        int room = limit(p) - balls(p);
        if (room <= 0) { event.setCanPickup(TriState.FALSE); return; }
        var stack = event.getItemEntity().getItem();
        if (stack.getCount() <= room || event.getItemEntity().hasPickUpDelay()) return;
        event.setCanPickup(TriState.FALSE);
        p.getInventory().add(stack.split(room));
        p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.PLAYERS, .7f, .6f);
    }

    @SubscribeEvent static void weight(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p.tickCount % 10 != 3 || !SmpNpcs.smp(p.level())) return;
        int n = p.isCreative() ? 0 : balls(p), over = n - limit(p);
        for (int i = p.getInventory().getContainerSize() - 1; over > 0 && i >= 0; i--) {
            var s = p.getInventory().getItem(i);
            if (!s.is(BALLS)) continue;
            var out = s.split(Math.min(over, s.getCount()));
            over -= out.getCount();
            var e = p.drop(out, false, true);
            if (e != null) e.setPickUpDelay(60);
            FbRoles.tell(p, FbPerson.is(p, Role.ARTILHEIRO) ? "Duas balas é o máximo que você carrega." : "Pesada demais: uma bala por vez.");
        }
        n = Math.min(n, limit(p));
        FbHorizon.modify(p, Attributes.MOVEMENT_SPEED, "bala", n == 0 ? 0 : FbPerson.is(p, Role.ARTILHEIRO) ? -.18 * n : -.4, Operation.ADD_MULTIPLIED_TOTAL);
        if (CANNONS && FbPerson.is(p, Role.ARTILHEIRO)) FbCannon.trace(p);
    }

    // ---- Tiro guiado -----------------------------------------------------------------------

    static String aim(ServerPlayer p) {
        if (!ModList.get().isLoaded("sable")) return "Nenhum navio à vista.";
        var ship = FbShips.Hull.looked(p, 260, false);
        if (ship == null) return "Olhe para um navio a até 260 blocos.";
        MARKED.put(p.getUUID(), ship.getUniqueId());
        var c = FbShips.Hull.center(ship);
        FbNet.send(p, "alvo", FbNet.tag("x", c.x, "y", c.y, "z", c.z, "t", FbRoles.Active.ARTILHEIRO.time * 20));
        p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.CROSSBOW_LOADING_END.value(), SoundSource.PLAYERS, 1, .7f);
        return null;
    }

    private static boolean shot(Entity e) { return e instanceof Projectile && BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getNamespace().equals("createbigcannons"); }

    @SubscribeEvent static void fired(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !CANNONS || event.loadedFromDisk() || !shot(event.getEntity())) return;
        var e = event.getEntity();
        ServerPlayer by = null;
        double near = 14 * 14;
        for (var p : level.players()) if (p.distanceToSqr(e) < near && FbPerson.is(p, Role.ARTILHEIRO)) { near = p.distanceToSqr(e); by = p; }
        if (by == null) return;
        UUID target = FbRoles.active(by, FbRoles.Active.ARTILHEIRO) ? MARKED.remove(by.getUUID()) : null;
        SHOTS.put(e.getUUID(), new UUID[]{by.getUUID(), target});
        FbHorizon.deed(by, FbPerson.Path.COMBATENTE, "canhao", 8, "Disparei meu primeiro canhão.");
    }

    @SubscribeEvent static void steer(EntityTickEvent.Post event) {
        if (SHOTS.isEmpty() || !(event.getEntity().level() instanceof ServerLevel level)) return;
        var way = SHOTS.get(event.getEntity().getUUID());
        if (way == null || way[1] == null) return;
        var e = event.getEntity();
        var container = dev.ryanhcode.sable.api.sublevel.SubLevelContainer.getContainer(level);
        if (container == null) return;
        for (var s : container.getAllSubLevels()) if (s instanceof dev.ryanhcode.sable.sublevel.ServerSubLevel ship && ship.getUniqueId().equals(way[1])) {
            var to = FbShips.Hull.center(ship).subtract(e.position());
            var v = e.getDeltaMovement();
            double speed = Math.max(2.4, v.length());
            // Vira aos poucos, sempre mirando um pouco acima do casco para compensar a queda.
            var want = to.add(0, Math.min(6, to.horizontalDistance() * .02), 0).normalize();
            var dir = v.normalize().lerp(want, e.tickCount < 6 ? .04 : .2).normalize();
            e.setDeltaMovement(dir.scale(speed));
            e.hasImpulse = true;
            level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, e.getX(), e.getY(), e.getZ(), 1, 0, 0, 0, .01);
            level.sendParticles(ParticleTypes.FLAME, e.getX(), e.getY(), e.getZ(), 3, .1, .1, .1, .02);
            return;
        }
        way[1] = null;
    }

    @SubscribeEvent static void landed(EntityLeaveLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        var way = SHOTS.remove(event.getEntity().getUUID());
        var e = event.getEntity();
        if (way == null || e.getRemovalReason() == null || !e.getRemovalReason().shouldDestroy() || e.tickCount < 2) return;
        var at = e.position().add(e.getDeltaMovement().normalize().scale(.4));
        level.getServer().execute(() -> { level.explode(null, at.x, at.y, at.z, 2.6f, Level.ExplosionInteraction.TNT); if (level.getPlayerByUUID(way[0]) instanceof ServerPlayer by) FbKings.crater(level, at, by); });
    }

    // ---- Trajetoria -----------------------------------------------------------------------------

    /** Envia o arco calculado no servidor, com a carga que esta mesmo dentro do canhao. */
    static void send(ServerPlayer p, Vec3 from, Vec3 v, double gravity, double drag, boolean quadratic) {
        var level = p.serverLevel();
        var pts = new ArrayList<Long>();
        var at = from;
        CompoundTag out = new CompoundTag();
        for (int i = 0; i < 400; i++) {
            var next = at.add(v);
            if (i % 2 == 0) pts.add(pack(at));
            var chunk = level.getChunkSource().getChunkNow(((int) Math.floor(next.x)) >> 4, ((int) Math.floor(next.z)) >> 4);
            if (chunk == null) break;
            var hit = level.clip(new net.minecraft.world.level.ClipContext(at, next, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.ANY, p));
            if (hit.getType() != net.minecraft.world.phys.HitResult.Type.MISS) { pts.add(pack(hit.getLocation())); out.putBoolean("fim", true); break; }
            at = next;
            double d = quadratic ? drag * v.lengthSqr() : drag * v.length();
            v = v.add(v.normalize().scale(-Math.min(d, v.length()))).add(0, gravity, 0);
        }
        out.put("p", new LongArrayTag(pts));
        FbNet.send(p, "arco", out);
    }

    /** Um oitavo de bloco de precisao em cada eixo. */
    static long pack(Vec3 v) { return (Math.round(v.x * 8) & 0x3FFFFFL) << 42 | (Math.round(v.z * 8) & 0x3FFFFFL) << 20 | Math.round((v.y + 128) * 8) & 0xFFFFFL; }

    static boolean ball(ItemStack s) { return s.is(BALLS); }
}
