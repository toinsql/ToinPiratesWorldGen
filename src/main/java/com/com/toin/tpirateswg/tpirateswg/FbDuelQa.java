package com.com.toin.tpirateswg.tpirateswg;

import java.util.List;
import java.util.Locale;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** So no roteiro de testes: a pessoa luta com um estilo do Fighting Arts e o diario conta os golpes dos dois lados. */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
final class FbDuelQa {
    private static int left, all, beat;
    private static String how = "";
    private static volatile String mine = "";
    private static float taken, given;
    private static int hits, denied, blows;

    private FbDuelQa() {}

    static void kit(ServerPlayer p, String style) {
        mine = style;
        // No teste a mesma pessoa passa por todos os estilos.
        FbPerson.of(p).d.remove("estilo");
        var kit = fightingarts.StyleWeapons.of(p);
        kit.clearContent();
        p.getInventory().selected = 8;
        p.getInventory().setItem(8, ItemStack.EMPTY);
        p.getInventory().offhand.set(0, ItemStack.EMPTY);
        String[] items = switch (style) {
            case "santoryu" -> new String[]{"minecraft:iron_sword", "minecraft:iron_sword", "minecraft:iron_sword"};
            case "enxada" -> new String[]{"minecraft:iron_hoe"};
            case "materia" -> new String[]{"fightingarts:matter_blade", "fightingarts:matter_blade"};
            case "kungfu" -> new String[]{"fightingarts:kungfu_scroll"};
            case "esgrima" -> new String[]{"fightingarts:cane_sword"};
            case "highwood" -> new String[]{"minecraft:bow", "fightingarts:highwood_quiver"};
            default -> new String[0];
        };
        for (int i = 0; i < items.length; i++) kit.setItem(i, new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(items[i]))));
        if (style.equals("highwood")) kit.getItem(1).set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(new ItemStack(net.minecraft.world.item.Items.ARROW, 64), new ItemStack(net.minecraft.world.item.Items.ARROW, 64))));
        FbRemoteQa.log("estilo " + style);
    }

    /** luta 400 golpes, luta 200 parado, luta 200 alt */
    static void start(int ticks, String way) {
        left = all = ticks; how = way; taken = given = 0; hits = denied = blows = 0;
    }
    static boolean over() { return left <= 0; }

    private static boolean foe(Entity e) { return e instanceof LivingEntity && !(e instanceof net.minecraft.world.entity.player.Player); }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true) static void coming(LivingIncomingDamageEvent e) {
        if (left > 0 && e.isCanceled() && e.getEntity() instanceof ServerPlayer && foe(e.getSource().getEntity())) denied++;
    }
    @SubscribeEvent static void landed(LivingDamageEvent.Post e) {
        if (left <= 0) return;
        if (e.getEntity() instanceof ServerPlayer p && foe(e.getSource().getEntity())) { taken += e.getNewDamage(); hits++; p.setHealth(p.getMaxHealth()); }
        else if (e.getSource().getEntity() instanceof ServerPlayer && foe(e.getEntity())) { given += e.getNewDamage(); blows++; }
    }

    @SubscribeEvent static void tick(ClientTickEvent.Pre e) {
        var mc = Minecraft.getInstance();
        if (left <= 0 || mc.level == null || mc.player == null) return;
        beat++;
        for (KeyMapping k : List.of(mc.options.keyAttack, mc.options.keyUp)) k.setDown(false);
        if (--left == 0) {
            FbRemoteQa.log(String.format(Locale.ROOT, "luta %s em %d ticks: perdeu %.1f em %d golpes, %d golpes anulados, deu %.1f em %d golpes, fps %d", how, all, taken, hits, denied, given, blows, mc.getFps()));
            return;
        }
        Vec3 eye = mc.player.getEyePosition(), at = null;
        double near = 60 * 60;
        for (var x : mc.level.entitiesForRendering()) {
            if (!foe(x) || !x.isAlive() || !BuiltInRegistries.ENTITY_TYPE.getKey(x.getType()).getNamespace().matches("zenith|sableseas|tpirateswg")) continue;
            var boxes = x.isMultipartEntity() ? x.getParts() : new Entity[]{x};
            for (var b : boxes) { var c = b.getBoundingBox().getCenter(); double d = b.getBoundingBox().distanceToSqr(eye); if (d < near) { near = d; at = c; } }
        }
        if (at == null) return;
        Vec3 d = at.subtract(eye);
        mc.player.setYRot((float) Math.toDegrees(Math.atan2(-d.x, d.z)));
        mc.player.setXRot((float) -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance())));
        if (how.equals("parado")) return;
        if (near > 5) mc.options.keyUp.setDown(true);
        if (how.equals("alt")) { if (beat % 5 == 0) for (KeyMapping k : mc.options.keyMappings) if (k.getKey().getValue() == org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT_ALT) { KeyMapping.click(k.getKey()); break; } return; }
        if (mine.equals("highwood")) mc.options.keyAttack.setDown(beat % 26 < 22);
        else if (beat % 4 == 0) KeyMapping.click(mc.options.keyAttack.getKey());
        if (beat % 24 == 0) KeyMapping.click(mc.options.keyHotbarSlots[beat / 24 % 7].getKey());
    }
}
