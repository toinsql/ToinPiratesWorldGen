package com.com.toin.tpirateswg.tpirateswg;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Tudo o que o FLOODBORN sabe sobre uma pessoa. Vive no servidor; o dono recebe a copia inteira e os outros so o que se ve de fora. */
@EventBusSubscriber(modid = tpirateswg.MODID)
public final class FbPerson implements INBTSerializable<CompoundTag> {
    /** Os sete caminhos do horizonte. */
    enum Path {
        EXPLORADOR("Explorador", 0x6FC7B2, "Pisar onde ninguém pisou."), NAVEGADOR("Navegador", 0x5FA8E0, "Atravessar mar aberto e voltar para contar."),
        COMBATENTE("Combatente", 0xE0644F, "Vencer o que nunca foi vencido."), PESCADOR("Pescador", 0x74D0E8, "Conhecer o que vive embaixo d'água."),
        ARTIFICE("Artífice", 0xE3A44A, "Construir o que ainda não existe."), CACADOR("Caçador de tesouros", 0xF2D06B, "Achar o que alguém escondeu."),
        COMERCIANTE("Comerciante", 0xA7C957, "Fazer negócio em cada porto.");
        final String label, motto; final int color;
        Path(String label, int color, String motto) { this.label = label; this.color = color; this.motto = motto; }
        String key() { return name().toLowerCase(Locale.ROOT); }
    }

    /** No lugar de numeros. */
    enum Title {
        NAUFRAGO("Náufrago", 0, 0xB9B2A3), VIAJANTE("Viajante", 80, 0x9CC7A5), DESBRAVADOR("Desbravador", 320, 0x6FB7DE),
        RENOMADO("Renomado", 1000, 0xC79BE8), LENDARIO("Lendário", 2800, 0xF2B84B), ALEM("Além do Horizonte", 7000, 0xFFE9A8);
        final String label; final int need, color;
        Title(String label, int need, int color) { this.label = label; this.need = need; this.color = color; }
    }

    enum Role {
        ARTILHEIRO("Artilheiro"), LADRAO("Ladrão"), GUERREIRO("Guerreiro"), COZINHEIRO("Cozinheiro"), MEDICO("Médico"),
        TIMONEIRO("Timoneiro"), BARDO("Bardo"), NAVEGADOR("Navegador"), MERGULHADOR("Mergulhador"), CARPINTEIRO("Carpinteiro");
        final String label;
        Role(String label) { this.label = label; }
        String key() { return name().toLowerCase(Locale.ROOT); }
        static Role of(String key) { for (var r : values()) if (r.key().equals(key)) return r; return null; }
    }

    static final int LIVES = 5;
    static final DeferredRegister<AttachmentType<?>> TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, tpirateswg.MODID);
    static final Supplier<AttachmentType<FbPerson>> TYPE = TYPES.register("pessoa", () -> AttachmentType.serializable(FbPerson::new).copyOnDeath().build());

    /** Copias do cliente: a propria e o que se ve dos outros. */
    static FbPerson mine = new FbPerson();
    static final Map<UUID, CompoundTag> OTHERS = new HashMap<>();

    CompoundTag d = new CompoundTag();
    private boolean dirty, open;

    @Override public CompoundTag serializeNBT(HolderLookup.Provider r) { return d.copy(); }
    @Override public void deserializeNBT(HolderLookup.Provider r, CompoundTag tag) { d = tag.copy(); }

    static FbPerson of(Player player) { return player.level().isClientSide ? mine : player.getData(TYPE); }

    /** Marca para reenviar no proximo tick. publico = os outros tambem precisam saber. */
    void touch(boolean seen) { dirty = true; open |= seen; }

    // Funcoes no bando
    boolean chosen() { return d.getBoolean("escolheu"); }
    Role role(int slot) { return Role.of(d.getString("funcao" + slot)); }
    boolean is(Role r) { return role(0) == r || role(1) == r; }
    static boolean is(Player p, Role r) { return p != null && of(p).is(r); }

    // Horizonte
    double path(Path p) { return d.getCompound("caminhos").getDouble(p.key()); }
    double total() { double t = 0; for (var p : Path.values()) t += path(p); return t; }
    Title title() { return title(total()); }
    static Title title(double total) { var out = Title.NAUFRAGO; for (var t : Title.values()) if (total >= t.need) out = t; return out; }
    /** 0 a 1 dentro de cada caminho, para bonus e desenho. */
    double mastery(Path p) { return Math.min(1, FbHorizon.height(path(p)) * 1.25); }

    // Vida, morte e lei
    int lives() { return d.contains("vidas") ? d.getInt("vidas") : LIVES; }
    void lives(int n) { d.putInt("vidas", Math.clamp(n, 0, LIVES)); touch(true); }
    long bounty() { return d.getLong("recompensa"); }
    String state() { return d.getString("estado"); }
    boolean downed() { return state().equals("caido"); }
    boolean jailed() { return state().equals("preso"); }
    boolean ghost() { return state().equals("fantasma"); }
    void state(String s) { if (s.isEmpty()) d.remove("estado"); else d.putString("estado", s); touch(true); }

    CompoundTag seen() {
        return FbNet.tag("t", title().ordinal(), "r", bounty(), "e", state(), "f0", d.getString("funcao0"), "f1", d.getString("funcao1"), "b", d.getString("bando"), "m", d.getString("mascara"));
    }

    static CompoundTag other(Player p) {
        if (p == net.minecraft.client.Minecraft.getInstance().player) return mine.seen();
        return OTHERS.getOrDefault(p.getUUID(), new CompoundTag());
    }

    /** O estado visto de fora, nos dois lados. */
    static String stateOf(Player p) { return p.level().isClientSide ? other(p).getString("e") : of(p).state(); }

    private static void publish(ServerPlayer about, ServerPlayer to) { FbNet.send(to, "visto", FbNet.tag("id", about.getUUID(), "d", about.getData(TYPE).seen())); }

    @SubscribeEvent static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        p.getData(TYPE).touch(true);
        for (var q : p.server.getPlayerList().getPlayers()) publish(q, p);
    }

    @SubscribeEvent static void back(PlayerEvent.PlayerRespawnEvent event) { event.getEntity().getData(TYPE).touch(true); }
    @SubscribeEvent static void moved(PlayerEvent.PlayerChangedDimensionEvent event) { event.getEntity().getData(TYPE).touch(true); }

    @SubscribeEvent static void sync(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        var me = p.getData(TYPE);
        if (me.dirty) { me.dirty = false; FbNet.send(p, "eu", me.d); }
        if (me.open) { me.open = false; for (var q : p.server.getPlayerList().getPlayers()) publish(p, q); }
    }

    static void client() {
        FbNet.onClient("eu", t -> { mine.d = t; FbClient.changed(); });
        FbNet.onClient("visto", t -> OTHERS.put(t.getUUID("id"), t.getCompound("d")));
    }
}
