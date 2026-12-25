package com.com.toin.tpirateswg.tpirateswg;

import java.nio.file.Files;
import java.util.Locale;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.raid.Raider;
import net.neoforged.fml.ModList;

/** Economias de desempenho. Cada uma tem chave propria para medir com e sem, na mesma cena (ordem "troca" dos testes). */
public final class FbTune {
    public static volatile boolean far = true, light = true, menu = true, fruits = true;
    private static final int NEAR = 48, AWAY = 96;

    private FbTune() {}

    static String set(String name, boolean on) {
        switch (name) { case "longe" -> far = on; case "luz" -> light = on; case "menu" -> menu = on; case "frutas" -> fruits = on; default -> { return "chave desconhecida " + name; } }
        return "troca " + name + " " + (on ? "ligada" : "desligada");
    }

    /**
     * Bicho ou item parado longe de todo jogador vive em passo lento: um tique em cada quatro depois de 48 blocos e um por segundo depois de 96.
     * Quem luta, cai, queima, tem dono, leva alguem ou e chefe continua inteiro. Idade, sumico e ovos seguem o relogio normal.
     */
    public static boolean rest(ServerLevel level, Entity e) {
        if (!far) return false;
        boolean item = e instanceof ItemEntity;
        if (!item && !(e instanceof Mob) || e.isVehicle() || e.isOnFire() || e.isCurrentlyGlowing() || Math.abs(e.getX()) > 1_000_000) return false;
        double best = Double.MAX_VALUE;
        for (var p : level.players()) best = Math.min(best, p.distanceToSqr(e));
        if (best < NEAR * NEAR || best == Double.MAX_VALUE) return false;
        int step = best < AWAY * AWAY ? 4 : 20;
        if ((level.getGameTime() + e.getId()) % step == 0) return false;
        if (item) {
            var it = (ItemEntity) e;
            if (!it.onGround() || it.getAge() < 40 || it.getDeltaMovement().horizontalDistanceSqr() > 1e-4) return false;
            if (it.getAge() != Short.MIN_VALUE) it.lifespan--;
            return true;
        }
        var m = (Mob) e;
        if (m.getTarget() != null || m.getLastHurtByMob() != null || m.isLeashed() || m.isDeadOrDying() || m.hurtTime > 0 || m.getMaxHealth() >= 150) return false;
        if (m instanceof OwnableEntity o && o.getOwnerUUID() != null || m instanceof Raider r && r.hasActiveRaid() || m instanceof FbDivinity || m instanceof FbGuard || FbZenith.ours(m)) return false;
        if (!m.onGround() && !m.isInWater() && !m.isNoGravity() && !(m instanceof FlyingMob) && !(m instanceof FlyingAnimal)) return false;
        m.setNoActionTime(m.getNoActionTime() + 1);
        if (m instanceof AgeableMob a && a.getAge() != 0) a.setAge(a.getAge() + (a.getAge() < 0 ? 1 : -1));
        if (m instanceof Chicken c && c.eggTime > 1) c.eggTime--;
        return true;
    }

    /**
     * AzureLib e GeckoLib leem as animacoes de todos os mods, cada uma a sua copia. A AzureLib so serve ao Cataclysm Spellbooks e a GeckoLib
     * nao serve ao Fighting Arts, que tem 36 MB de animacoes em outro formato: cada biblioteca passa a ler so o que usa.
     */
    @SuppressWarnings("unchecked") static void libraries() {
        if (ModList.get().isLoaded("cataclysm_spellbooks") && ModList.get().isLoaded("azurelib")) try {
            var skip = (Set<String>) Class.forName("mod.azure.azurelib.common.cache.AzResourceCache").getField("EXCLUDED_NAMESPACES").get(null);
            for (var file : ModList.get().getModFiles()) {
                if (file.getMods().stream().anyMatch(m -> m.getModId().equals("cataclysm_spellbooks") || m.getModId().equals("azurelib"))) continue;
                // So os mods que dependem da AzureLib precisam dela.
                if (file.getMods().stream().flatMap(m -> m.getDependencies().stream()).anyMatch(d -> d.getModId().equals("azurelib"))) continue;
                var assets = file.getFile().findResource("assets");
                if (!Files.isDirectory(assets)) continue;
                try (var dirs = Files.list(assets)) { dirs.map(p -> p.getFileName().toString().replace("/", "").toLowerCase(Locale.ROOT)).filter(n -> !n.equals("cataclysm_spellbooks") && !n.equals("azurelib")).forEach(skip::add); }
            }
        } catch (Throwable e) { com.mojang.logging.LogUtils.getLogger().warn("Animacoes da AzureLib sem corte: {}", e.toString()); }
        if (ModList.get().isLoaded("geckolib")) try { Class.forName("software.bernie.geckolib.cache.GeckoLibCache").getMethod("registerNamespaceExclusion", String.class).invoke(null, "fightingarts"); }
        catch (Throwable e) { com.mojang.logging.LogUtils.getLogger().warn("Animacoes da GeckoLib sem corte: {}", e.toString()); }
    }
}
