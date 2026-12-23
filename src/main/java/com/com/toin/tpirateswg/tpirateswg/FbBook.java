package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;

/** Tudo o que o livro do horizonte mostra, montado no servidor quando a pessoa abre. */
final class FbBook {
    private FbBook() {}

    static void send(ServerPlayer p) {
        var t = new CompoundTag();
        var s = p.server;
        var data = FbCrew.Data.get(s);
        t.putInt("cap", data.story().getInt("cap"));
        var fronts = new ListTag();
        var c = FbCrew.chapter(s);
        if (c != null) for (int i = 0; i < c.frentes().size(); i++) fronts.add(FbNet.tag("v", FbCrew.progress(s, i), "por", data.story().getList("por" + i, Tag.TAG_STRING).copy()));
        t.put("frentes", fronts);
        String id = FbCrew.crew(p);
        if (!id.isEmpty()) { var crew = data.crews().getCompound(id).copy(); crew.remove("contratos"); t.put("bando", crew); }
        t.put("contrato", FbCrew.contract(p).copy());
        t.put("ofertas", FbCrew.offers(p));
        t.putString("mar", FbHorizon.sea(regional(p)));
        var here = FbHorizon.island(p);
        t.putString("ilha", here == null ? "" : here.name());
        var marks = FbPerson.of(p).d.getCompound("marcos");
        int islands = 0, places = 0, fish = 0, foes = 0, treasures = 0, made = 0;
        for (var k : marks.getAllKeys()) switch (k.substring(0, k.indexOf('/') < 0 ? k.length() : k.indexOf('/'))) {
            case "ilha" -> islands++; case "lugar" -> places++; case "peixe" -> fish++; case "mob" -> foes++; case "tesouro" -> treasures++; case "fiz" -> made++; default -> { }
        }
        t.putIntArray("contas", new int[]{islands, places, fish, foes, treasures, made});
        var on = new ListTag();
        for (var q : s.getPlayerList().getPlayers()) on.add(StringTag.valueOf(q.getGameProfile().getName()));
        t.put("gente", on);
        t.put("previsao", FbSense.forecast(p));
        FbNet.send(p, "livro", t);
    }

    private static String regional(ServerPlayer p) {
        if (!(p.serverLevel().getChunkSource().getGenerator() instanceof NaturalChunkGenerator g) || g.naturalBiomes().chart() == null) return "salmoura";
        return SmpAtlas.SEAS.get(Math.clamp(g.naturalBiomes().chart().regionAt(p.getBlockX(), p.getBlockZ()), 0, SmpAtlas.SEAS.size() - 1));
    }
}
