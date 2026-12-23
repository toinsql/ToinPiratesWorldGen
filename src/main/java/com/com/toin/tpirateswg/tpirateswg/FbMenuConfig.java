package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import net.neoforged.fml.loading.FMLPaths;

/** O pedaco da configuracao que o servidor tambem le. */
final class FbMenuConfig {
    private static Boolean password;

    private FbMenuConfig() {}

    /** Com "senha": false o servidor nao pergunta nada. */
    static boolean password() {
        if (password != null) return password;
        var file = FMLPaths.CONFIGDIR.get().resolve(tpirateswg.MODID).resolve("floodborn.json");
        try {
            if (!Files.exists(file)) { Files.createDirectories(file.getParent()); Files.writeString(file, "{\n  \"servidor\": \"\",\n  \"senha\": true\n}\n"); }
            var o = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
            password = !o.has("senha") || o.get("senha").getAsBoolean();
        } catch (IOException | RuntimeException e) { password = true; }
        return password;
    }
}
