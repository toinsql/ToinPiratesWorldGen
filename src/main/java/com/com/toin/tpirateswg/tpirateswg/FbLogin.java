package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.logging.LogUtils;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.CommandEvent;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Senha simples para servidor que aceita conta pirata: sem ela, qualquer um entraria com o nome de outro.
 * A senha nunca sai do computador da pessoa. O servidor guarda um derivado dela e faz um desafio diferente a cada entrada.
 */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class FbLogin {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final class Wait { byte[] nonce; Vec3 at; float yaw, pitch; long until; int wrong; }
    private static final Map<UUID, Wait> WAIT = new HashMap<>();
    /** Quem errou demais espera, mesmo que entre de novo. */
    private static final Map<UUID, Long> SHUT = new HashMap<>();

    private FbLogin() {}

    static final class Book extends SavedData {
        CompoundTag data = new CompoundTag();
        @Override public CompoundTag save(CompoundTag t, HolderLookup.Provider r) { t.put("d", data); return t; }
        static Book get(MinecraftServer s) {
            return s.overworld().getDataStorage().computeIfAbsent(new Factory<>(Book::new, (t, r) -> { var b = new Book(); b.data = t.getCompound("d"); return b; }), "tpirateswg_senhas");
        }
    }

    static boolean needed(MinecraftServer s) { return s.isDedicatedServer() && !s.usesAuthentication() && FbMenuConfig.password(); }
    static boolean waiting(Player p) { return !WAIT.isEmpty() && WAIT.containsKey(p.getUUID()) && p instanceof ServerPlayer; }

    static byte[] derive(char[] password, byte[] salt) {
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(new PBEKeySpec(password, salt, 120_000, 256)).getEncoded(); }
        catch (GeneralSecurityException e) { throw new IllegalStateException(e); }
    }

    static byte[] answer(byte[] key, byte[] nonce) {
        try { var m = Mac.getInstance("HmacSHA256"); m.init(new SecretKeySpec(key, "HmacSHA256")); return m.doFinal(nonce); }
        catch (GeneralSecurityException e) { throw new IllegalStateException(e); }
    }

    private static byte[] bytes(int n) { var b = new byte[n]; RANDOM.nextBytes(b); return b; }

    static void init() {
        FbNet.onServer("senha", (p, t) -> {
            var w = WAIT.get(p.getUUID());
            if (w == null) return;
            var book = Book.get(p.server);
            String key = p.getUUID().toString();
            var mine = book.data.getCompound(key);
            if (!mine.contains("v")) {
                byte[] v = t.getByteArray("v");
                if (v.length != 32) return;
                mine.putByteArray("v", v);
                book.data.put(key, mine);
                book.setDirty();
                pass(p);
                return;
            }
            if (MessageDigest.isEqual(answer(mine.getByteArray("v"), w.nonce), t.getByteArray("r"))) { pass(p); return; }
            if (++w.wrong >= 5) {
                SHUT.put(p.getUUID(), System.currentTimeMillis() + 120_000);
                p.connection.disconnect(Component.literal("Senha errada cinco vezes. Espere dois minutos."));
                return;
            }
            challenge(p, w, true);
        });
    }

    /** Administrador apaga a senha de quem esqueceu. */
    static boolean clear(ServerPlayer p) {
        var book = Book.get(p.server);
        if (!book.data.contains(p.getUUID().toString())) return false;
        book.data.remove(p.getUUID().toString());
        book.setDirty();
        return true;
    }

    private static void challenge(ServerPlayer p, Wait w, boolean wrong) {
        var book = Book.get(p.server);
        String key = p.getUUID().toString();
        var mine = book.data.getCompound(key);
        if (!mine.contains("s")) { mine.putByteArray("s", bytes(16)); book.data.put(key, mine); book.setDirty(); }
        w.nonce = bytes(24);
        var t = FbNet.tag("novo", !mine.contains("v"), "errou", wrong);
        t.putByteArray("s", mine.getByteArray("s"));
        t.putByteArray("n", w.nonce);
        FbNet.send(p, "senha", t);
    }

    private static void pass(ServerPlayer p) {
        WAIT.remove(p.getUUID());
        FbNet.send(p, "senha_ok", new CompoundTag());
        FbArrival.greet(p);
        LogUtils.getLogger().info("{} entrou com senha", p.getGameProfile().getName());
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST) static void login(PlayerEvent.PlayerLoggedInEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !needed(p.server)) return;
        if (SHUT.getOrDefault(p.getUUID(), 0L) > System.currentTimeMillis()) { p.connection.disconnect(Component.literal("Senha errada cinco vezes. Espere dois minutos.")); return; }
        var w = new Wait();
        w.at = p.position(); w.yaw = p.getYRot(); w.pitch = p.getXRot(); w.until = System.currentTimeMillis() + 90_000;
        WAIT.put(p.getUUID(), w);
        challenge(p, w, false);
    }

    @SubscribeEvent static void logout(PlayerEvent.PlayerLoggedOutEvent e) { WAIT.remove(e.getEntity().getUUID()); }

    @SubscribeEvent static void hold(PlayerTickEvent.Pre e) {
        if (!waiting(e.getEntity())) return;
        var p = (ServerPlayer) e.getEntity();
        var w = WAIT.get(p.getUUID());
        if (System.currentTimeMillis() > w.until) { p.connection.disconnect(Component.literal("O tempo para digitar a senha acabou.")); return; }
        p.setDeltaMovement(Vec3.ZERO);
        p.fallDistance = 0;
        if (p.containerMenu != p.inventoryMenu) p.closeContainer();
        if (p.position().distanceToSqr(w.at) > .01) p.connection.teleport(w.at.x, w.at.y, w.at.z, w.yaw, w.pitch);
    }

    private static void stop(Player p, ICancellableEvent e) { if (waiting(p)) e.setCanceled(true); }

    @SubscribeEvent(priority = EventPriority.HIGHEST) static void hurt(LivingIncomingDamageEvent e) { if (e.getEntity() instanceof Player p) stop(p, e); if (e.getSource().getEntity() instanceof Player p) stop(p, e); }
    @SubscribeEvent(priority = EventPriority.HIGHEST) static void hit(AttackEntityEvent e) { stop(e.getEntity(), e); }
    @SubscribeEvent(priority = EventPriority.HIGHEST) static void block(PlayerInteractEvent.RightClickBlock e) { stop(e.getEntity(), e); }
    @SubscribeEvent(priority = EventPriority.HIGHEST) static void item(PlayerInteractEvent.RightClickItem e) { stop(e.getEntity(), e); }
    @SubscribeEvent(priority = EventPriority.HIGHEST) static void someone(PlayerInteractEvent.EntityInteract e) { stop(e.getEntity(), e); }
    @SubscribeEvent(priority = EventPriority.HIGHEST) static void there(PlayerInteractEvent.EntityInteractSpecific e) { stop(e.getEntity(), e); }
    @SubscribeEvent(priority = EventPriority.HIGHEST) static void dig(PlayerInteractEvent.LeftClickBlock e) { stop(e.getEntity(), e); }
    @SubscribeEvent(priority = EventPriority.HIGHEST) static void broke(BlockEvent.BreakEvent e) { stop(e.getPlayer(), e); }
    @SubscribeEvent(priority = EventPriority.HIGHEST) static void toss(ItemTossEvent e) { if (waiting(e.getPlayer())) { e.setCanceled(true); e.getPlayer().getInventory().add(e.getEntity().getItem()); } }
    @SubscribeEvent(priority = EventPriority.HIGHEST) static void chat(ServerChatEvent e) { stop(e.getPlayer(), e); }
    @SubscribeEvent(priority = EventPriority.HIGHEST) static void command(CommandEvent e) { if (e.getParseResults().getContext().getSource().getEntity() instanceof ServerPlayer p) stop(p, e); }
}
