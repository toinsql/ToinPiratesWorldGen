package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

/** Atores do trailer: jogadores do servidor sem ninguem no teclado, que obedecem ao roteiro. So existe na branch takes-trailer. */
final class FbAtor extends ServerPlayer {
    static final Map<String, FbAtor> CAST = new HashMap<>();
    final String called;
    private Vec3 goal; private double pace = 1; private boolean run, leap;
    private Vec3 look; private Entity stare; private String stareAt = "";
    private int bent, bites, bitesEach; private Entity foe;
    /** Preso a um ponto do convés de um navio: id do navio e lugar no plot. */
    private UUID deck; private org.joml.Vector3d plank; private float deckYaw;

    private FbAtor(MinecraftServer s, ServerLevel l, GameProfile g, String called) { super(s, l, g, ClientInformation.createDefault()); this.called = called; }

    private static final class Mute extends ServerGamePacketListenerImpl {
        Mute(MinecraftServer s, Connection c, ServerPlayer p, CommonListenerCookie k) { super(s, c, p, k); }
        @Override public void send(Packet<?> p) {}
        @Override public void send(Packet<?> p, PacketSendListener l) {}
        @Override public void tick() {}
    }

    static FbAtor of(String n) { var a = CAST.get(n); if (a == null) throw new IllegalArgumentException("ator " + n + " nao existe"); return a; }

    @SuppressWarnings("unchecked")
    static FbAtor born(MinecraftServer s, String name, Vec3 at, float yaw, String skin) throws Exception {
        var old = CAST.remove(name); if (old != null) old.gone();
        var l = s.overworld(); var me = s.getPlayerList().getPlayers().getFirst(); if (me != null) l = me.serverLevel();
        var profile = new GameProfile(UUID.nameUUIDFromBytes(("ator:" + name).getBytes()), name);
        var a = new FbAtor(s, l, profile, name);
        var line = new Connection(PacketFlow.SERVERBOUND); new EmbeddedChannel(line);
        new Mute(s, line, a, CommonListenerCookie.createInitial(profile, false));
        a.moveTo(at.x, at.y, at.z, yaw, 0); a.yHeadRot = a.yBodyRot = yaw;
        a.setGameMode(GameType.SURVIVAL);
        a.getEntityData().set(net.minecraft.world.entity.player.Player.DATA_PLAYER_MODE_CUSTOMISATION, (byte) 0x7f);
        var f = net.minecraft.server.players.PlayerList.class.getDeclaredField("players"); f.setAccessible(true); ((List<ServerPlayer>) f.get(s.getPlayerList())).add(a);
        f = net.minecraft.server.players.PlayerList.class.getDeclaredField("playersByUUID"); f.setAccessible(true); ((Map<UUID, ServerPlayer>) f.get(s.getPlayerList())).put(a.getUUID(), a);
        s.getPlayerList().broadcastAll(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(a)));
        l.addNewPlayer(a);
        a.getAttribute(Attributes.STEP_HEIGHT).setBaseValue(1.05);
        CAST.put(name, a);
        if (!skin.isEmpty()) try (var in = FbAtor.class.getResourceAsStream("/assets/tpirateswg/textures/entity/" + (skin.startsWith("guarda") ? "guarda/" + skin : "npc/laby_" + skin) + ".png")) {
            var t = FbNet.tag("id", a.getUUID(), "f", FINE.contains(skin)); t.putByteArray("b", in.readAllBytes()); FbNet.all(s, "pele", t);
        }
        FbPerson.of(a).d.putBoolean("escolheu", true); FbPerson.of(a).d.putBoolean("acordou", true);
        return a;
    }
    private static final java.util.Set<String> FINE = java.util.Set.of("061b192c", "1d7620a4", "38aac618", "71ff966e", "8b847525", "4d676447", "b7305759", "bd994672", "d136fd15", "e1a6d5aa", "536d7d9d", "17137256");

    void gone() {
        try {
            stopRiding(); ejectPassengers(); serverLevel().removePlayerImmediately(this, RemovalReason.DISCARDED);
            var f = net.minecraft.server.players.PlayerList.class.getDeclaredField("players"); f.setAccessible(true); ((List<?>) f.get(server.getPlayerList())).remove(this);
            f = net.minecraft.server.players.PlayerList.class.getDeclaredField("playersByUUID"); f.setAccessible(true); ((Map<?, ?>) f.get(server.getPlayerList())).remove(getUUID());
            server.getPlayerList().broadcastAll(new ClientboundPlayerInfoRemovePacket(List.of(getUUID())));
        } catch (ReflectiveOperationException e) { FbRemoteQa.log("ator " + e); }
    }

    @Override public void tick() {
        act();
        if (tickCount % 10 == 0) { connection.resetPosition(); serverLevel().getChunkSource().move(this); }
        try { super.tick(); doTick(); } catch (NullPointerException e) { if (tickCount % 100 == 0) FbRemoteQa.log("ator " + called + " " + e + " " + (e.getStackTrace().length > 0 ? e.getStackTrace()[0] : "")); }
        ride();
    }
    @Override public boolean isControlledByLocalInstance() { return true; }
    @Override public boolean hasDisconnected() { return false; }
    @Override public String getIpAddress() { return "127.0.0.1"; }

    private void face(Vec3 at, boolean body) {
        var d = at.subtract(getEyePosition()); float y = (float) Math.toDegrees(Math.atan2(d.z, d.x)) - 90, p = (float) -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance()));
        float turn = net.minecraft.util.Mth.approachDegrees(getYRot(), y, body ? 24 : 14);
        setYRot(turn); yHeadRot = turn; setXRot(net.minecraft.util.Mth.approach(getXRot(), p, 9));
    }

    private void act() {
        if (plank != null) return;
        if (bent > 0) bent--;
        float ahead = 0;
        if (goal != null) {
            var d = goal.subtract(position()); double flat = d.horizontalDistance();
            if (flat < .35) { goal = null; setSprinting(false); }
            else { face(new Vec3(goal.x, getEyeY(), goal.z), true); ahead = (float) pace; setSprinting(run); if (horizontalCollision && onGround()) leap = true; }
        }
        if (goal == null) { if (stare != null && stare.isAlive()) face(stare.getEyePosition(), true); else if (look != null) face(look, false); }
        zza = ahead; xxa = 0;
        setJumping(leap || isInWater() && ahead > 0); leap = false;
        if (bites > 0 && foe != null && tickCount % bitesEach == 0) { bites--; swing(InteractionHand.MAIN_HAND); if (distanceTo(foe) < 4) attack(foe); }
    }

    /** Colado no convés: o lugar vem do navio, nao da fisica de quem anda. */
    private void ride() {
        if (plank == null) return;
        var c = dev.ryanhcode.sable.api.sublevel.SubLevelContainer.getContainer(serverLevel()); if (c == null) return;
        for (var sub : c.getAllSubLevels()) if (sub.getUniqueId().equals(deck)) {
            var p = sub.logicalPose().transformPosition(new org.joml.Vector3d(plank)); var n = sub.logicalPose().orientation().transform(new org.joml.Vector3d(0, 0, 1));
            float y = (float) Math.toDegrees(Math.atan2(-n.x, n.z)) + deckYaw;
            setPos(p.x, p.y, p.z); setDeltaMovement(Vec3.ZERO); setYRot(y); yHeadRot = y; yBodyRot = y; fallDistance = 0;
        }
    }

    // ---- Ordens ---------------------------------------------------------------------------------------------------------------

    private static double n(String s) { return Double.parseDouble(s); }
    static ItemStack item(String id) { return new ItemStack(BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(id)).orElseThrow(() -> new IllegalArgumentException("item " + id))); }

    static LivingEntity who(MinecraftServer s, String name) {
        if (name.equals("eu")) return s.getPlayerList().getPlayers().getFirst();
        if (CAST.containsKey(name)) return CAST.get(name);
        var me = s.getPlayerList().getPlayers().getFirst(); LivingEntity best = null; double far = 1e12;
        for (var e : me.serverLevel().getAllEntities()) if (e instanceof LivingEntity v && BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString().contains(name) && e.distanceToSqr(me) < far) { far = e.distanceToSqr(me); best = v; }
        return best;
    }

    /** ator <nome> <ordem> ... Roda no servidor. */
    static void order(MinecraftServer s, String v) throws Exception {
        var a = v.trim().split("\\s+");
        if (a[0].equals("todos") && a[1].equals("some")) { for (var x : List.copyOf(CAST.values())) x.gone(); CAST.clear(); return; }
        if (a[1].equals("nasce")) {
            Vec3 at = null; int i = 2;
            if (a[2].equals("eu")) { at = s.getPlayerList().getPlayers().getFirst().position(); i = 3; } else { at = new Vec3(n(a[2]), 0, n(a[4])); if (!a[3].equals("chao")) at = at.add(0, n(a[3]), 0); else at = at.add(0, floor(s.getPlayerList().getPlayers().getFirst().serverLevel(), at.x, at.z), 0); i = 5; }
            float yaw = a.length > i ? (float) n(a[i]) : 0; var b = born(s, a[0], at, yaw, a.length > i + 1 ? a[i + 1] : "");
            FbRemoteQa.log("ator " + a[0] + " em " + b.position()); return;
        }
        ServerPlayer p = a[0].equals("eu") ? s.getPlayerList().getPlayers().getFirst() : of(a[0]);
        var me = p instanceof FbAtor x ? x : null;
        switch (a[1]) {
            case "pele" -> { String skin = a[2]; try (var in = FbAtor.class.getResourceAsStream("/assets/tpirateswg/textures/entity/" + (skin.startsWith("guarda") ? "guarda/" + skin : "npc/laby_" + skin) + ".png")) {
                var t = FbNet.tag("id", p.getUUID(), "f", FINE.contains(skin)); t.putByteArray("b", in.readAllBytes()); FbNet.all(s, "pele", t); } }
            case "some" -> { me.gone(); CAST.remove(a[0]); }
            case "vai", "corre" -> { me.goal = new Vec3(n(a[2]), p.getY(), n(a[3])); me.run = a[1].equals("corre"); me.pace = a.length > 4 ? n(a[4]) : 1; me.plank = null; }
            case "frente" -> { var f = Vec3.directionFromRotation(0, p.getYRot()).scale(n(a[2])); me.goal = p.position().add(f); me.run = a.length > 3 && a[3].equals("corre"); me.pace = a.length > 4 ? n(a[4]) : 1; }
            case "para" -> { me.goal = null; p.setSprinting(false); }
            case "pula" -> me.leap = true;
            case "agacha" -> p.setShiftKeyDown(a[2].equals("1"));
            case "olha" -> { me.stare = null; me.look = null; if (a.length == 5) me.look = new Vec3(n(a[2]), n(a[3]), n(a[4])); else if (!a[2].equals("nada")) me.stare = who(s, a[2]); }
            case "gira" -> { float y = (float) n(a[2]), x = a.length > 3 ? (float) n(a[3]) : 0; if (me != null) { me.look = null; me.stare = null; me.goal = null; } p.setYRot(y); p.yHeadRot = y; p.yBodyRot = y; p.setXRot(x); }
            case "lugar" -> { if (me != null) { me.plank = null; me.goal = null; } double y = a[3].equals("chao") ? floor(p.serverLevel(), n(a[2]), n(a[4])) : n(a[3]); p.teleportTo(p.serverLevel(), n(a[2]), y, n(a[4]), a.length > 5 ? (float) n(a[5]) : p.getYRot(), 0); }
            case "mao" -> p.setItemInHand(InteractionHand.MAIN_HAND, a[2].equals("nada") ? ItemStack.EMPTY : item(a[2]));
            case "mao2" -> p.setItemInHand(InteractionHand.OFF_HAND, a[2].equals("nada") ? ItemStack.EMPTY : item(a[2]));
            case "veste" -> { for (int i = 2; i < a.length; i++) { var t = item(a[i]); p.setItemSlot(p.getEquipmentSlotForItem(t), t); } }
            case "despe" -> { for (var e : EquipmentSlot.values()) if (e.isArmor()) p.setItemSlot(e, ItemStack.EMPTY); }
            case "bate" -> p.swing(InteractionHand.MAIN_HAND, true);
            case "ataca" -> { me.foe = who(s, a[2]); me.bites = a.length > 3 ? Integer.parseInt(a[3]) : 1; me.bitesEach = a.length > 4 ? Integer.parseInt(a[4]) : 11; }
            case "usa" -> { p.startUsingItem(InteractionHand.MAIN_HAND); }
            case "clica" -> p.gameMode.useItem(p, p.level(), p.getMainHandItem(), InteractionHand.MAIN_HAND);
            case "solta" -> p.releaseUsingItem();
            case "modo" -> p.setGameMode(GameType.byName(a[2]));
            case "imortal" -> p.getAbilities().invulnerable = a[2].equals("1");
            case "impulso" -> { p.setDeltaMovement(n(a[2]), n(a[3]), n(a[4])); p.hurtMarked = true; }
            case "gesto" -> FbNet.all(s, "gesto", FbNet.tag("id", p.getUUID(), "g", a[2].equals("nada") ? "" : a[2], "t", a.length > 3 ? Integer.parseInt(a[3]) : 200));
            case "cai" -> { p.invulnerableTime = 0; p.hurt(p.damageSources().generic(), 9999); }
            case "levanta" -> FbFall.rise(p, p.getMaxHealth(), false);
            case "carrega" -> { FbFall.carry(p, who(s, a[2])); s.getPlayerList().broadcastAll(new net.minecraft.network.protocol.game.ClientboundSetPassengersPacket(p)); }
            case "larga" -> FbFall.letGo(p);
            case "monta" -> p.startRiding(who(s, a[2]), true);
            case "desce" -> p.stopRiding();
            case "fama" -> FbBounty.set(p, Long.parseLong(a[2]));
            case "conves" -> { // conves <navio|maior> x y z rumo : cantos do navio, como na camera
                var c = dev.ryanhcode.sable.api.sublevel.SubLevelContainer.getContainer(p.serverLevel()); dev.ryanhcode.sable.sublevel.SubLevel best = null; double big = 0;
                for (var sub : c.getAllSubLevels()) { var z = sub.getPlot().getBoundingBox(); double q = (z.maxX() - z.minX() + 1.0) * (z.maxY() - z.minY() + 1) * (z.maxZ() - z.minZ() + 1); if (a[2].equals("maior") ? q > big : sub.getUniqueId().toString().startsWith(a[2])) { big = q; best = sub; } }
                best = FbTake.served(p.serverLevel(), a[2]); var b = best.getPlot().getBoundingBox(); me.deck = best.getUniqueId(); me.plank = new org.joml.Vector3d(b.minX() + n(a[3]), b.minY() + n(a[4]), b.minZ() + n(a[5])); me.deckYaw = (float) n(a[6]);
            }
            case "cmd" -> s.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4), v.split("\\s+", 3)[2]);
            case "kit", "estilo", "golpe", "basico", "guarda", "tecla", "avanca" -> art(p, a);
            default -> throw new IllegalArgumentException("ator nao sabe " + a[1]);
        }
    }

    static double floor(ServerLevel l, double x, double z) { l.getChunk((int) Math.floor(x) >> 4, (int) Math.floor(z) >> 4); return l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z)); }

    // ---- Fighting Arts, sem compilar contra ele ---------------------------------------------------------------------------------

    private static Class<?> fa(String n) throws ClassNotFoundException { return Class.forName("fightingarts." + n); }
    @SuppressWarnings({"unchecked", "rawtypes"}) private static Object pick(String type, String n) throws Exception { return Enum.valueOf((Class) fa(type), n.toUpperCase(java.util.Locale.ROOT)); }
    private static Object call(String type, String name, Object... args) throws Exception {
        for (Method m : fa(type).getDeclaredMethods()) if (m.getName().equals(name) && m.getParameterCount() == args.length) {
            boolean fits = true; var t = m.getParameterTypes(); for (int i = 0; i < t.length; i++) if (!t[i].isPrimitive() && !t[i].isInstance(args[i])) fits = false;
            if (fits) { m.setAccessible(true); return m.invoke(null, args); }
        }
        throw new NoSuchMethodException(type + "." + name);
    }

    private static void art(ServerPlayer p, String[] a) throws Exception {
        switch (a[1]) {
            case "kit" -> {
                var kit = (net.minecraft.world.Container) call("StyleWeapons", "of", p); kit.clearContent();
                p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY); p.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY); p.getInventory().selected = 8;
                switch (a[2]) {
                    case "santoryu" -> { for (int i = 0; i < 3; i++) kit.setItem(i, item(i == 2 ? "minecraft:diamond_sword" : "minecraft:iron_sword")); }
                    case "enxada" -> kit.setItem(0, item("minecraft:iron_hoe"));
                    case "materia" -> { for (int i = 0; i < 2; i++) kit.setItem(i, new ItemStack((net.minecraft.world.level.ItemLike) ((java.util.function.Supplier<?>) fa("MatterItems").getField("BLADE").get(null)).get())); }
                    case "kungfu" -> { var f = fa("KungFu").getDeclaredField("SCROLL"); f.setAccessible(true); kit.setItem(0, new ItemStack((net.minecraft.world.level.ItemLike) ((java.util.function.Supplier<?>) f.get(null)).get())); }
                    case "highwood" -> { kit.setItem(0, item("minecraft:bow")); var f = fa("Highwood").getDeclaredField("QUIVER"); f.setAccessible(true); var bag = new ItemStack((net.minecraft.world.level.ItemLike) ((java.util.function.Supplier<?>) f.get(null)).get());
                        bag.set(net.minecraft.core.component.DataComponents.CONTAINER, net.minecraft.world.item.component.ItemContainerContents.fromItems(List.of(new ItemStack(net.minecraft.world.item.Items.ARROW, 64), new ItemStack(net.minecraft.world.item.Items.ARROW, 64)))); kit.setItem(1, bag); }
                    default -> throw new IllegalArgumentException("estilo " + a[2]);
                }
            }
            case "estilo" -> { if (a[2].equals("awakened")) call("SantoryuSkills", "debugFillAwakening", p); call("StyleService", "toggle", p, pick("StyleMode", a[2])); }
            case "basico" -> call("StyleService", "attack", p, false);
            case "guarda" -> call("StyleDefense", "setHeld", p, a[2].equals("1"));
            case "avanca" -> call("CombatDash", "request", p, Integer.parseInt(a[2]), a.length > 3 ? Integer.parseInt(a[3]) : 0);
            // golpe <estilo> <tecla> [valor]
            case "golpe" -> { int k = Integer.parseInt(a[3]); switch (a[2]) {
                case "santoryu" -> call("SantoryuSkills", "use", p, k, a.length > 4 ? Float.parseFloat(a[4]) : 8f);
                case "enxada" -> call("EnxadaSkills", "use", p, k);
                case "materia" -> call("MatterSkills", "input", p, k, a.length > 4 ? Integer.parseInt(a[4]) : 1);
                case "kungfu" -> call("KungFuSkills", "input", p, k);
                case "highwood" -> call("HighwoodSkills", "input", p, k);
                default -> throw new IllegalArgumentException(a[2]); } }
            default -> {}
        }
    }
}
