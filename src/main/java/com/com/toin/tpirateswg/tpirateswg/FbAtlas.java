package com.com.toin.tpirateswg.tpirateswg;

import java.util.Set;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * O gancho de escalada pede a pasta de texturas de bichos inteira na folha de figuras dos blocos, e como a pasta tem o mesmo nome em todos os
 * mods vinham junto as peles de todos os bichos: a folha passava de 680 MB de video. Os bichos usam a propria textura, fora da folha. Ficam as
 * do gancho, as pequenas e as que algum modelo de bloco ou item cita.
 */
public final class FbAtlas {
    private static final Set<String> WHOLE = Set.of("grapplemod", "create", "simulated", "createbigcannons", "comforts", "naturalist", "minecraft");
    private static final Set<String> NAMED = Set.of("mowziesmobs:entity/grottol", "mowziesmobs:entity/umvuthi_2", "artifacts:entity/mimic");
    private static final int SMALL = 32 * 32;

    private FbAtlas() {}

    public static boolean entities(String folder, String prefix, ResourceManager from, SpriteSource.Output out) {
        if (!folder.equals("entity") || !prefix.equals("entity/")) return false;
        var names = new FileToIdConverter("textures/entity", ".png");
        int kept = 0, gone = 0;
        long area = 0;
        for (var e : names.listMatchingResources(from).entrySet()) {
            var id = names.fileToId(e.getKey()).withPrefix(prefix);
            if (!WHOLE.contains(id.getNamespace()) && !NAMED.contains(id.toString()) && !id.getPath().startsWith("entity/block/")) {
                int size = size(e.getValue());
                if (size > SMALL) { gone++; area += size; continue; }
            }
            out.add(id, e.getValue());
            kept++;
        }
        com.mojang.logging.LogUtils.getLogger().info("Folha dos blocos: {} peles de bicho ficam, {} saem ({} milhoes de pontos)", kept, gone, area / 1_000_000);
        return true;
    }

    /** Largura e altura estao no comeco do arquivo. */
    private static int size(net.minecraft.server.packs.resources.Resource r) {
        try (var in = new java.io.DataInputStream(r.open())) { in.skipNBytes(16); return in.readInt() * in.readInt(); }
        catch (Exception e) { return 0; }
    }
}
