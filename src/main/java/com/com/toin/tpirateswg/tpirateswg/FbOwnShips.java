package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** Menu de debug dos navios (/floodborn navios): recebe o .nbt em pedacos, guarda na pasta do porto, ajusta e testa. So administracao. */
final class FbOwnShips {
    /** O pacote do cliente para o servidor para em 32 KB. */
    static final int CHUNK = 24_000, MAX = 8_000_000;
    static final List<String> PLACES = List.of("pequeno", "medio", "grande", "especial", "guardado");

    private static final class Parcel { String name; byte[][] parts; int got; }
    private static final Map<UUID, Parcel> INBOX = new HashMap<>();

    private FbOwnShips() {}

    static void init() {
        on("navio_abre", (p, t) -> open(p, "", ""));
        on("navio_parte", FbOwnShips::receive);
        on("navio_casco", (p, t) -> {
            var own = FbPort.OWN.get(t.getString("id"));
            if (own == null || own.hull() == null) return;
            var out = FbPort.model(own.hull());
            out.putString("id", own.id());
            FbNet.send(p, "navio_casco", out);
        });
        on("navio_salva", (p, t) -> { String fail = save(p, t); open(p, t.getString("id"), fail == null ? "Salvo." : fail); });
        on("navio_apaga", (p, t) -> {
            var own = FbPort.OWN.get(t.getString("id"));
            if (own == null) return;
            // Vai para uma pasta ao lado em vez de sumir de vez.
            try {
                var bin = Files.createDirectories(FbPort.folder().resolve("apagados"));
                for (String end : new String[]{".nbt", ".json"}) {
                    var f = FbPort.folder().resolve(own.id() + end);
                    if (Files.exists(f)) Files.move(f, bin.resolve(System.currentTimeMillis() / 1000 + "_" + own.id() + end));
                }
                FbPort.reload(p.server);
                open(p, "", "Tirado do porto. O arquivo foi para a pasta apagados.");
            } catch (IOException e) { open(p, own.id(), "Não consegui mover o arquivo."); }
        });
        on("navio_testa", (p, t) -> {
            String fail = save(p, t);
            var own = FbPort.OWN.get(t.getString("id"));
            if (fail == null && (own == null || own.hull() == null)) fail = "Este navio não pôde ser lido.";
            java.util.Set<UUID> before = null;
            if (fail == null) { FbYard.clearTrial(p); before = FbYard.present(p.serverLevel()); fail = FbPort.trial(p, own.hull()); }
            if (fail != null) { open(p, t.getString("id"), fail); return; }
            FbYard.watch(p, own.hull(), before);
        });
    }

    private static void on(String id, java.util.function.BiConsumer<ServerPlayer, CompoundTag> run) {
        FbNet.onServer(id, (p, t) -> { if (p.hasPermissions(2) && FbPort.ready()) run.accept(p, t); });
    }

    static String clean(String name) {
        String s = Normalizer.normalize(name, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).replaceAll("\\.nbt$", "").replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");
        return s.isEmpty() ? "navio" : s.substring(0, Math.min(40, s.length()));
    }

    private static void receive(ServerPlayer p, CompoundTag t) {
        int i = t.getInt("i"), n = t.getInt("n");
        byte[] part = t.getByteArray("b");
        if (n < 1 || n > MAX / CHUNK + 1 || i < 0 || i >= n || part.length > CHUNK) return;
        if (i == 0) { var box = new Parcel(); box.name = clean(t.getString("nome")); box.parts = new byte[n][]; INBOX.put(p.getUUID(), box); }
        var box = INBOX.get(p.getUUID());
        if (box == null || box.parts.length != n || box.got != i) return;
        box.parts[box.got++] = part;
        if (box.got < n) return;
        INBOX.remove(p.getUUID());
        var all = new java.io.ByteArrayOutputStream();
        for (var b : box.parts) all.writeBytes(b);
        try {
            var file = FbPort.folder().resolve(box.name + ".nbt");
            var side = FbPort.folder().resolve(box.name + ".json");
            boolean known = Files.exists(side);
            var o = known ? com.google.gson.JsonParser.parseString(Files.readString(side)).getAsJsonObject() : new JsonObject();
            var hull = FbPort.read(p.server, box.name, o, all.toByteArray(), new ArrayList<>());
            Files.createDirectories(FbPort.folder());
            Files.write(file, all.toByteArray());
            if (!known) {
                String title = t.getString("nome").replaceAll("(?i)\\.nbt$", "").replace('_', ' ').trim();
                o.addProperty("titulo", title.isEmpty() ? "Navio" : title.substring(0, 1).toUpperCase(Locale.ROOT) + title.substring(1, Math.min(32, title.length())));
                o.addProperty("texto", "");
                o.addProperty("preco", Math.round(hull.price() / 1000f) * 1000);
                o.addProperty("proa", hull.bow().getName());
                o.addProperty("agua", hull.draft());
                o.addProperty("vaga", "guardado");
                write(box.name, o);
            }
            FbPort.reload(p.server);
            open(p, box.name, known ? "Navio atualizado." : "Chegou! Confira a proa e a linha d'água, depois teste.");
        } catch (Exception e) {
            LogUtils.getLogger().warn("Navio enviado por {} recusado", p.getGameProfile().getName(), e);
            open(p, "", e instanceof IllegalArgumentException && e.getMessage() != null ? e.getMessage() : "Não consegui ler este arquivo.");
        }
    }

    private static void write(String id, JsonObject o) throws IOException { Files.writeString(FbPort.folder().resolve(id + ".json"), new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(o)); }

    /** null = salvo. Um navio por vaga fixa: quem estava nela fica guardado. */
    private static String save(ServerPlayer p, CompoundTag t) {
        var own = FbPort.OWN.get(t.getString("id"));
        if (own == null) return "Esse navio não está mais na pasta.";
        String place = t.getString("vaga"), title = t.getString("titulo").strip();
        var bow = Direction.byName(t.getString("proa"));
        if (!PLACES.contains(place) || bow == null || bow.getAxis().isVertical()) return "Não entendi os dados.";
        var o = own.side().deepCopy();
        o.addProperty("titulo", title.isEmpty() ? "Navio" : title.substring(0, Math.min(32, title.length())));
        String text = t.getString("texto").strip();
        o.addProperty("texto", text.substring(0, Math.min(160, text.length())));
        o.addProperty("preco", Math.clamp(t.getInt("preco"), 0, 100_000_000));
        o.addProperty("proa", bow.getName());
        o.addProperty("agua", Math.clamp(t.getInt("agua"), 0, 60));
        o.remove("linha");
        o.addProperty("vaga", place);
        if (o.equals(own.side())) return null;
        try {
            write(own.id(), o);
            if (PLACES.indexOf(place) < 3) for (var other : FbPort.OWN.values()) if (other != own && other.slot().equals(place)) {
                var x = other.side().deepCopy();
                x.addProperty("vaga", "guardado");
                write(other.id(), x);
            }
        } catch (IOException e) { return "Não consegui gravar na pasta."; }
        FbPort.reload(p.server);
        return null;
    }

    static void open(ServerPlayer p, String pick, String say) {
        if (!FbPort.ready()) { p.sendSystemMessage(Component.literal("O porto precisa do Create, do Sable e do Sable Seas instalados.")); return; }
        var list = new ListTag();
        for (var own : FbPort.OWN.values()) {
            var h = own.hull();
            var row = FbNet.tag("id", own.id(), "vaga", own.slot(), "erro", own.error(), "n", own.side().has("titulo") ? own.side().get("titulo").getAsString() : own.id().replace('_', ' '));
            if (h != null) {
                int wheel = 0, rudder = 0, bearing = 0, anchor = 0;
                for (var b : h.blocks()) {
                    if (FbPort.is(b.state(), "sableseas:deck_wheel")) wheel++;
                    if (FbPort.is(b.state(), "sableseas:rudder")) rudder++;
                    if (FbPort.is(b.state(), "create:mechanical_bearing")) bearing++;
                    if (FbPort.is(b.state(), "sableseas:anchor")) anchor++;
                }
                row.merge(FbNet.tag("t", h.text(), "p", h.price(), "proa", h.bow().getName(), "agua", h.draft(), "b", h.blocks().size(), "v", h.sails(), "alto", h.max().getY() - h.min().getY() + 1,
                        "x", h.max().getX() - h.min().getX() + 1, "z", h.max().getZ() - h.min().getZ() + 1, "timao", wheel, "leme", rudder, "mancal", bearing, "ancora", anchor, "m", h.mark()));
            }
            row.putString("falta", String.join(", ", own.missing().subList(0, Math.min(6, own.missing().size()))));
            row.putInt("faltam", own.missing().size());
            list.add(row);
        }
        FbNet.send(p, "navios", FbNet.tag("l", list, "sel", pick, "diz", say));
    }

    /** Doze segundos depois do teste: conta como ele assentou e acerta a linha d'agua. */
    static void result(ServerPlayer p, FbPort.Hull h, int loose, double sank, double up, String all) {
        var own = FbPort.OWN.get(h.id());
        int real = h.draft() + (int) Math.round(sank);
        String how = up < .8 ? "tombou" : sank > 8 ? "afundou" : up < .97 ? "flutua adernado" : "flutua em pé";
        var line = new StringBuilder("Teste do navio " + h.title() + ": " + how + ".");
        if (own != null && up >= .8 && sank <= 8 && real != h.draft() && real >= 0 && real <= 60) try {
            var o = own.side().deepCopy();
            o.addProperty("agua", real);
            o.remove("linha");
            write(own.id(), o);
            FbPort.reload(p.server);
            line.append(" Ele assentou com ").append(real).append(real == 1 ? " bloco" : " blocos").append(" na água e já ajustei essa medida.");
        } catch (IOException e) { LogUtils.getLogger().warn("Linha d'agua nao gravada", e); }
        if (loose > 0) line.append(loose == 1 ? " Um pedaço se soltou: tem bloco sem encostar no resto." : " " + loose + " pedaços se soltaram: tem blocos sem encostar no resto.");
        p.sendSystemMessage(Component.literal(line.toString()).withColor(AMBER));
        p.sendSystemMessage(Component.literal(all).withColor(0xA9C3CB));
    }
    private static final int AMBER = 0xF2C75C;

}
