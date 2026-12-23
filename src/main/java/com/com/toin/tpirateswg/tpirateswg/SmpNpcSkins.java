package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.JsonObject;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.Villager;

/** Rosto e nome de cada pessoa. Saem do id dela, entao sao os mesmos para todo mundo e para sempre. */
final class SmpNpcSkins {
    record Skin(ResourceLocation texture, boolean slim, boolean woman) {}
    record Title(String name, String job) {}

    private static final JsonObject DATA = SmpGrades.read("npc_skins");
    private static final Map<String, Skin> SKINS = new HashMap<>();

    private SmpNpcSkins() {}

    private static int seed(LivingEntity e) { return (int) (SmpClimate.mix(e.getUUID().getMostSignificantBits() ^ e.getUUID().getLeastSignificantBits()) >>> 33); }

    static Skin skin(LivingEntity e) {
        var roles = DATA.getAsJsonObject("papeis");
        String role = SmpNpcs.role(e);
        // Crianca usa a roupa de quem nao tem oficio.
        var list = roles.has(role) ? roles.getAsJsonArray(role) : roles.getAsJsonArray("none");
        return SKINS.computeIfAbsent(list.get(seed(e) % list.size()).getAsString(), id -> {
            var info = DATA.getAsJsonObject("skins").getAsJsonObject(id);
            return new Skin(ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "textures/entity/npc/" + id + ".png"), info.get("fina").getAsBoolean(), info.get("mulher").getAsBoolean());
        });
    }

    static Title title(LivingEntity e) {
        var names = DATA.getAsJsonObject("nomes").getAsJsonArray(skin(e).woman ? "f" : "m");
        String role = SmpNpcs.role(e), name = e.hasCustomName() ? e.getCustomName().getString() : names.get(seed(e) / 7 % names.size()).getAsString();
        var jobs = DATA.getAsJsonObject("oficios");
        String job = jobs.has(role) ? jobs.get(role).getAsString() : e instanceof Villager v && !v.getVillagerData().getProfession().name().equals("none")
                ? Component.translatable("entity.minecraft.villager." + v.getVillagerData().getProfession().name()).getString() : "";
        int slash = job.indexOf('/');
        return new Title(name, slash < 0 ? job : skin(e).woman ? job.substring(slash + 1) : job.substring(0, slash));
    }
}
