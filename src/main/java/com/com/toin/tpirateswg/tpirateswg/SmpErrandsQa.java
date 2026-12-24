package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayDeque;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Teste dirigido: joga um pedido de cada tipo do comeco ao fim, com as acoes que a pessoa faria. So existe para o roteiro. */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class SmpErrandsQa {
    private static final ArrayDeque<String> TODO = new ArrayDeque<>();
    private static String type = "";
    private static int age;
    private static BlockPos home;
    static boolean busy;

    private SmpErrandsQa() {}

    static void run(ServerPlayer p, String types) { TODO.addAll(List.of(types.split(" "))); home = p.blockPosition(); busy = true; type = ""; }
    private static void log(String s) { FbRemoteQa.log("missao " + s); }

    @SubscribeEvent static void tick(ServerTickEvent.Post e) {
        if (!busy || e.getServer().getTickCount() % 10 != 0 || e.getServer().getPlayerList().getPlayers().isEmpty()) return;
        var p = e.getServer().getPlayerList().getPlayers().getFirst();
        var l = p.serverLevel();
        var active = SmpErrands.Log.get(e.getServer().overworld()).active(p.getUUID());
        if (type.isEmpty()) {
            if (TODO.isEmpty()) { busy = false; log("fim"); return; }
            type = TODO.poll(); age = 0;
            p.teleportTo(l, home.getX() + .5, home.getY(), home.getZ() + .5, 0, 0);
            while (!active.isEmpty()) SmpErrands.drop(p, active.getCompound(0));
            if (!SmpErrands.qa(p, type)) { log(type + " NAO ACEITOU"); type = ""; }
            return;
        }
        age += 10;
        if (active.isEmpty()) { log(type + " SUMIU em " + age); type = ""; return; }
        var a = active.getCompound(active.size() - 1);
        if (age > 2400) { log(type + " NAO TERMINOU " + a.getInt("v") + "/" + a.getInt("n") + " " + a); type = ""; return; }
        if (a.getBoolean("pronto") || type.equals("E") && age > 40 || type.equals("C") && age > 200) {
            String no = SmpErrands.finish(p, a);
            log(type + (no == null ? " PASSOU" : " RECUSOU " + no) + " em " + age + " ticks, " + a.getInt("v") + "/" + a.getInt("n") + " paga " + a.getInt("paga")); type = ""; return;
        }
        var item = ResourceLocation.tryParse(a.getString("alvo").split(",")[0]);
        switch (type) {
            case "E" -> { if (age == 20) for (int n = a.getInt("n"); n > 0; n -= 16) p.getInventory().add(new ItemStack(BuiltInRegistries.ITEM.get(item), Math.min(16, n))); }
            case "A" -> go(p, a.getLong("alvo_pos"));
            case "B" -> { if (age % 60 == 10) go(p, a.getLong("alvo_pos")); if (age > 120) kill(p, a); }
            case "R" -> { if (a.getBoolean("solto")) { if (age % 60 == 0) p.teleportTo(l, home.getX() + .5, home.getY(), home.getZ() + .5, 0, 0); } else { if (age % 60 == 10) go(p, a.getLong("alvo_pos")); if (age > 120) kill(p, a); } }
            case "V" -> { if (age % 30 == 0) for (var q : a.getList("marcos", 10)) if (!((CompoundTag) q).getBoolean("ok")) { go(p, ((CompoundTag) q).getLong("p")); break; } }
            case "D" -> kill(p, a);
            case "M" -> { var id = a.getString("alvo"); var t = id.isEmpty() || id.contains("monstros") ? net.minecraft.world.entity.EntityType.ZOMBIE : BuiltInRegistries.ENTITY_TYPE.get(item); var m = t.create(l); if (m != null) { m.moveTo(p.getX() + 2, p.getY(), p.getZ()); l.addFreshEntity(m); m.hurt(l.damageSources().playerAttack(p), 9999); } }
            case "N" -> { var at = p.blockPosition().above(2); l.setBlockAndUpdate(at, BuiltInRegistries.BLOCK.get(item).defaultBlockState()); p.getInventory().add(new ItemStack(net.minecraft.world.item.Items.NETHERITE_PICKAXE)); p.gameMode.destroyBlock(at); }
            default -> {}
        }
    }

    private static void go(ServerPlayer p, long at) { var b = BlockPos.of(at); p.teleportTo(p.serverLevel(), b.getX() + 1.3, b.getY() + .1, b.getZ() + .5, 0, 0); }
    private static void kill(ServerPlayer p, CompoundTag a) { for (var m : p.serverLevel().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(80), m -> a.getString("id").equals(m.getPersistentData().getString(SmpErrands.TAG)))) { m.invulnerableTime = 0; m.hurt(p.serverLevel().damageSources().playerAttack(p), 9999); } }
}
