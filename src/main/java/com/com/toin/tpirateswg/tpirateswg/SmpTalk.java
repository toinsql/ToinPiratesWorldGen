package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

/** Conversa com os moradores: o servidor decide o que a pessoa diz e o que da para responder; o cliente faz a cena. */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class SmpTalk {
    record Choice(String id, String label, ItemStack icon) {}

    /** npc -1 encerra a cena. */
    record Say(int npc, String role, Component text, List<Choice> choices) implements CustomPacketPayload {
        static final Type<Say> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "talk_say"));
        static final StreamCodec<RegistryFriendlyByteBuf, Say> CODEC = StreamCodec.of((b, s) -> {
            b.writeInt(s.npc); b.writeUtf(s.role); ComponentSerialization.STREAM_CODEC.encode(b, s.text); b.writeVarInt(s.choices.size());
            for (var c : s.choices) { b.writeUtf(c.id); b.writeUtf(c.label); ItemStack.OPTIONAL_STREAM_CODEC.encode(b, c.icon); }
        }, b -> {
            int npc = b.readInt(); var role = b.readUtf(); var text = ComponentSerialization.STREAM_CODEC.decode(b); int n = Math.min(12, b.readVarInt());
            var list = new ArrayList<Choice>();
            for (int i = 0; i < n; i++) list.add(new Choice(b.readUtf(), b.readUtf(), ItemStack.OPTIONAL_STREAM_CODEC.decode(b)));
            return new Say(npc, role, text, list);
        });
        @Override public Type<Say> type() { return TYPE; }
    }

    record Pick(String id) implements CustomPacketPayload {
        static final Type<Pick> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "talk_pick"));
        static final StreamCodec<RegistryFriendlyByteBuf, Pick> CODEC = StreamCodec.of((b, p) -> b.writeUtf(p.id, 32), b -> new Pick(b.readUtf(32)));
        @Override public Type<Pick> type() { return TYPE; }
    }

    private static final class Talk {
        final LivingEntity npc;
        final int began;
        String last = "";
        Talk(LivingEntity npc, int began) { this.npc = npc; this.began = began; }
    }

    private static final Map<UUID, Talk> TALKS = new HashMap<>();
    private static final Map<UUID, Long> SONGS = new HashMap<>();
    private static final JsonObject WORDS = SmpGrades.read("npc_falas");

    private SmpTalk() {}

    static void register(RegisterPayloadHandlersEvent event) {
        var r = event.registrar("1").optional();
        r.playToClient(Say.TYPE, Say.CODEC, (p, c) -> c.enqueueWork(() -> SmpTalkClient.say(p)));
        r.playToServer(Pick.TYPE, Pick.CODEC, (p, c) -> c.enqueueWork(() -> { if (c.player() instanceof ServerPlayer player) pick(player, p.id); }));
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST) static void interact(PlayerInteractEvent.EntityInteract event) {
        var player = event.getEntity();
        // Agachado, a troca abre direto, como sempre foi.
        if (!SmpNpcs.person(event.getTarget()) || !SmpClimate.rules(player.level()) || player.isSpectator() || player.isSecondaryUseActive()
                || !(event.getTarget() instanceof LivingEntity npc) || !npc.isAlive() || npc.isSleeping()) return;
        var held = event.getItemStack();
        if (held.is(Items.NAME_TAG) || held.is(Items.LEAD) || held.getItem() instanceof SpawnEggItem) return;
        if (player instanceof ServerPlayer sp && !NetworkRegistry.hasChannel(sp.connection, Say.TYPE.id())) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(player.level().isClientSide));
        if (event.getHand() == InteractionHand.MAIN_HAND && player instanceof ServerPlayer sp && !TALKS.containsKey(sp.getUUID())) begin(sp, npc);
    }

    static void begin(ServerPlayer player, LivingEntity npc) {
        TALKS.put(player.getUUID(), new Talk(npc, player.tickCount));
        var quest = SmpPurpose.quest(player);
        String role = SmpNpcs.role(npc);
        long time = Math.floorMod(player.level().getDayTime(), 24000L);
        boolean thanks = quest != null && quest.state() == SmpPurpose.State.FEITA && player.getRandom().nextInt(2) == 0;
        String text = thanks ? line(player, "geral", "gratidao") : SmpClimate.SERVER.eclipse(npc.getX(), npc.getZ(), player.level().getGameTime(), player.level().getDayTime()) > .3f ? line(player, "geral", "eclipse")
                : SmpClimate.wet(player.level(), npc.blockPosition()) && player.getRandom().nextInt(3) == 0 ? line(player, "geral", "chuva")
                : time > 13000 && time < 23000 && player.getRandom().nextInt(3) == 0 ? line(player, "geral", "noite") : line(player, role, "oi");
        npc.level().playSound(null, npc.blockPosition(), SoundEvents.VILLAGER_AMBIENT, SoundSource.NEUTRAL, .7f, pitch(npc));
        say(player, Component.literal(text), menu(player, npc));
    }

    static float pitch(LivingEntity npc) { return (npc.isBaby() ? 1.4f : .82f + .36f * (Math.floorMod(npc.getUUID().hashCode(), 100) / 100f)); }

    private static Choice choice(String id, String label, net.minecraft.world.item.Item icon) { return new Choice(id, label, new ItemStack(icon)); }

    private static List<Choice> menu(ServerPlayer player, LivingEntity npc) {
        var out = new ArrayList<Choice>();
        String role = SmpNpcs.role(npc);
        if (npc.isBaby() && SmpErrands.ready(player, npc.getUUID(), npc.blockPosition()) == null) return List.of(choice("conversar", "Brincar um pouco", Items.WIND_CHARGE), choice("", "Até mais", Items.OAK_DOOR));
        if (role.equals("pequenino")) out.add(SmpTiny.small(player) ? choice("crescer", "Voltar ao meu tamanho", Items.GLASS_BOTTLE) : choice("encolher", "Provar o chá de encolher", Items.HONEY_BOTTLE));
        if (role.equals("garcom")) {
            if (!SmpRestaurant.waiting(player, npc)) return List.of(choice("garcom", "Quero comer", Items.BOWL), choice("conversar", "Conversar", Items.CAMPFIRE), choice("", "Até mais", Items.OAK_DOOR));
            for (int i = 0; i < SmpRestaurant.MENU.size(); i++) { var d = SmpRestaurant.MENU.get(i); out.add(choice("prato_" + i, d.name() + ": " + FbMoney.text(d.price()), net.minecraft.core.registries.BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(d.item())).orElse(Items.BREAD))); }
            if (SmpRestaurant.catching(player)) out.add(choice("prato_peixe", "Prepare o peixe que eu trouxe", Items.COD));
            out.add(choice("", "Só estou olhando", Items.OAK_DOOR));
            return out;
        }
        if (npc instanceof AbstractVillager v && !v.getOffers().isEmpty()) out.add(choice("negociar", "Ver o que tem para trocar", Items.EMERALD));
        if (role.equals("armador")) out.add(choice("navios", "Ver os navios", Items.OAK_BOAT));
        if (role.equals("carpinteiro")) {
            String dock = FbPort.quote(player);
            if (dock.equals("desce")) out.add(choice("doca_desce", "Pode baixar o navio", Items.WATER_BUCKET));
            else if (!dock.isEmpty()) {
                var v = dock.split(";");
                out.add(choice("doca_sobe", "Erguer: " + FbMoney.text(Long.parseLong(v[0])), Items.CHAIN));
                out.add(choice("doca_conserto", "Consertar: " + FbMoney.text(Long.parseLong(v[1])), Items.IRON_AXE));
            }
        }
        if (role.equals("fisherman") && FISH != null) out.add(choice("peixe", "Vender meus peixes", Items.COD));
        var quest = SmpPurpose.quest(player);
        if (quest != null && quest.state() == SmpPurpose.State.ESCONDIDA) out.add(choice("trabalho", "Precisa de ajuda com algo?", Items.WRITABLE_BOOK));
        else if (quest != null && quest.state() == SmpPurpose.State.ATIVA) out.add(choice("trabalho", "Sobre aquele pedido...", Items.WRITABLE_BOOK));
        var mine = SmpErrands.ready(player, npc.getUUID(), npc.blockPosition());
        if (mine != null) out.addFirst(choice("recado_pronto", mine.getString("t").equals("C") ? "Trouxe uma carta" : mine.getString("t").equals("E") ? "Aqui está o que pediu" : "Está feito", Items.LIME_DYE));
        else if (SmpErrands.open(player, npc.getUUID()) != null) out.add(choice("recado_largar", "Não vou conseguir ajudar", Items.BARRIER));
        else if (SmpErrands.offer(player, npc.getUUID(), role, npc.blockPosition()) != null) out.add(choice("recado", "Tem algum serviço para mim?", Items.PAPER));
        if (role.equals("bardo")) out.add(choice("musica", "Toque alguma coisa", Items.NOTE_BLOCK));
        if (role.equals("vigia") || role.equals("capitao")) out.add(choice("tempo", "Como vai ficar o tempo?", Items.SPYGLASS));
        out.add(choice("conversar", "Conversar", Items.CAMPFIRE));
        out.add(choice("", "Até mais", Items.OAK_DOOR));
        return out;
    }

    private static void say(ServerPlayer player, Component text, List<Choice> choices) {
        var talk = TALKS.get(player.getUUID());
        if (talk != null) PacketDistributor.sendToPlayer(player, new Say(talk.npc.getId(), SmpNpcs.role(talk.npc), text, choices));
    }

    private static void end(ServerPlayer player, boolean tell) {
        var talk = TALKS.remove(player.getUUID());
        if (talk != null && tell) PacketDistributor.sendToPlayer(player, new Say(-1, "", Component.empty(), List.of()));
    }

    static void pick(ServerPlayer player, String id) {
        var talk = TALKS.get(player.getUUID());
        if (talk == null || !talk.npc.isAlive()) return;
        var npc = talk.npc;
        if (id.equals("encolher") || id.equals("crescer")) {
            if (id.equals("encolher")) SmpTiny.shrink(player); else SmpTiny.grow(player);
            say(player, Component.literal(id.equals("encolher") ? "Pronto! Agora você cabe nas nossas casas. Só passa quando sair da ilha, ou daqui a pouco." : "Ei! Cuidado onde pisa agora."), List.of(choice("", "Obrigado", Items.OAK_DOOR)));
            return;
        }
        if (id.startsWith("prato_") || id.equals("garcom")) {
            String no = SmpRestaurant.choose(player, npc, id);
            if (!no.isEmpty()) { say(player, Component.literal(no), menu(player, npc)); return; }
            player.serverLevel().playSound(null, npc.blockPosition(), SoundEvents.VILLAGER_YES, SoundSource.NEUTRAL, .8f, pitch(npc));
            say(player, Component.literal("Anotado! Sai em um minuto. Não saia da mesa."), List.of(choice("", "Obrigado", Items.OAK_DOOR)));
            return;
        }
        switch (id) {
            case "negociar" -> {
                // Quem mora na capital nao tem bancada propria: repoe o estoque na hora em que reporia trabalhando.
                if (npc instanceof Villager w && w.getBrain().getMemory(MemoryModuleType.JOB_SITE).isEmpty() && w.shouldRestock()) w.restock();
                if (npc instanceof AbstractVillager v && v.getTradingPlayer() != null && v.getTradingPlayer() != player) say(player, Component.literal(line(player, "geral", "ocupado")), menu(player, npc));
                else if (npc instanceof Mob m) m.interact(player, InteractionHand.MAIN_HAND);
            }
            case "navios" -> { end(player, true); FbPort.open(player); }
            case "doca_sobe", "doca_desce", "doca_conserto" -> { String out = FbPort.work(player, id); say(player, Component.literal(out), menu(player, npc)); }
            case "volta" -> say(player, Component.literal(line(player, "geral", "volta")), menu(player, npc));
            case "peixe" -> {
                end(player, true);
                try { FISH.invoke(null, player, npc.getId()); } catch (ReflectiveOperationException e) { LogUtils.getLogger().warn("SMP: peixaria nao abriu", e); }
            }
            case "trabalho" -> {
                var q = SmpPurpose.quest(player);
                if (q == null || q.state() == SmpPurpose.State.FEITA) { say(player, Component.literal(line(player, "geral", "gratidao")), menu(player, npc)); return; }
                boolean open = q.state() == SmpPurpose.State.ATIVA;
                var text = Component.literal(open ? line(player, "geral", "lembrete") + " " : q.trial().motivo() + " " + line(player, "pedidos", q.trial().tipo()) + " ").append(capital(SmpPurpose.goal(q.trial()))).append(".");
                say(player, text, open ? List.of(choice("volta", "Certo", Items.LIME_DYE), choice("", "Vou cuidar disso", Items.OAK_DOOR))
                        : List.of(choice("aceitar", "Pode contar comigo", Items.LIME_DYE), choice("volta", "Agora não", Items.GRAY_DYE)));
            }
            case "aceitar" -> {
                SmpPurpose.tell(player);
                player.serverLevel().playSound(null, npc.blockPosition(), SoundEvents.VILLAGER_YES, SoundSource.NEUTRAL, .8f, pitch(npc));
                say(player, Component.literal(line(player, "geral", "aceito")), List.of(choice("", "Já volto", Items.OAK_DOOR), choice("volta", "Mais uma coisa", Items.CAMPFIRE)));
            }
            case "recado" -> {
                var o = SmpErrands.offer(player, npc.getUUID(), SmpNpcs.role(npc), npc.blockPosition());
                if (o == null) { say(player, Component.literal(line(player, "geral", "volta")), menu(player, npc)); return; }
                say(player, Component.literal(o.e().x() + " ").append(capital(SmpErrands.goal(o, "outra ilha"))).append(". Pago ").append(Component.literal(FbMoney.text(SmpErrands.pay(player.serverLevel(), npc.blockPosition(), o.e().t(), o.e().n()))).withStyle(net.minecraft.ChatFormatting.GREEN)).append("."),
                        List.of(choice("recado_sim", "Eu cuido disso", Items.LIME_DYE), choice("volta", "Agora não", Items.GRAY_DYE)));
            }
            case "recado_sim" -> {
                String no = SmpErrands.accept(player, SmpErrands.offer(player, npc.getUUID(), SmpNpcs.role(npc), npc.blockPosition()), npc.getUUID(), npc.getDisplayName().getString(), npc.blockPosition(), false);
                player.serverLevel().playSound(null, npc.blockPosition(), no == null ? SoundEvents.VILLAGER_YES : SoundEvents.VILLAGER_NO, SoundSource.NEUTRAL, .8f, pitch(npc));
                say(player, Component.literal(no == null ? line(player, "geral", "aceito") : no), List.of(choice("", "Já volto", Items.OAK_DOOR), choice("volta", "Mais uma coisa", Items.CAMPFIRE)));
            }
            case "recado_pronto" -> {
                var a = SmpErrands.ready(player, npc.getUUID(), npc.blockPosition());
                String no = a == null ? "Ainda não." : SmpErrands.finish(player, a);
                if (no == null) player.serverLevel().playSound(null, npc.blockPosition(), SoundEvents.VILLAGER_CELEBRATE, SoundSource.NEUTRAL, .8f, pitch(npc));
                if (no == null) FbShow.at(player.serverLevel(), net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER, npc.getX(), npc.getY() + 1.6, npc.getZ(), 10, .4, .4, .4, 0);
                say(player, Component.literal(no == null ? line(player, "geral", "gratidao") : no), menu(player, npc));
            }
            case "recado_largar" -> {
                var a = SmpErrands.open(player, npc.getUUID());
                if (a != null) SmpErrands.drop(player, a);
                say(player, Component.literal("Entendo. Eu dou um jeito."), menu(player, npc));
            }
            case "musica" -> {
                long now = player.level().getGameTime();
                if (SONGS.getOrDefault(npc.getUUID(), -9999L) + 3600 > now) { say(player, Component.literal("Calma, os dedos ainda estão quentes da última."), menu(player, npc)); return; }
                SONGS.put(npc.getUUID(), now);
                var songs = List.of(SoundEvents.MUSIC_DISC_WAIT, SoundEvents.MUSIC_DISC_CAT, SoundEvents.MUSIC_DISC_FAR, SoundEvents.MUSIC_DISC_CREATOR_MUSIC_BOX, SoundEvents.MUSIC_DISC_RELIC);
                npc.level().playSound(null, npc.blockPosition(), songs.get(player.getRandom().nextInt(songs.size())).value(), SoundSource.RECORDS, 1.6f, 1);
                say(player, Component.literal(line(player, "bardo", "musica")), menu(player, npc));
            }
            case "tempo" -> say(player, Component.literal(forecast(player, npc)), menu(player, npc));
            case "conversar" -> say(player, Component.literal(chat(player, npc)), menu(player, npc));
            default -> {
                player.serverLevel().playSound(null, npc.blockPosition(), SoundEvents.VILLAGER_NO, SoundSource.NEUTRAL, .35f, pitch(npc) * 1.1f);
                end(player, true);
            }
        }
    }

    private static Component capital(Component goal) { return Component.empty().append(goal).withStyle(net.minecraft.ChatFormatting.GOLD); }

    /** O que a pessoa conta: coisa dela, da ilha, do vizinho ou do mar. */
    private static String chat(ServerPlayer player, LivingEntity npc) {
        var talk = TALKS.get(player.getUUID());
        String role = SmpNpcs.role(npc);
        for (int n = 0; n < 6; n++) {
            int roll = npc.isBaby() ? 9 : player.getRandom().nextInt(10);
            String text = roll < 2 ? neighbor(player) : roll < 3 ? forecast(player, npc) : roll < 4 ? line(player, "geral", "segredos") : line(player, role, "papo");
            if (text != null && !text.equals(talk.last)) { talk.last = text; return text; }
        }
        return line(player, role, "papo");
    }

    private static final String[] COURSE = {"leste", "sudeste", "sul", "sudoeste", "oeste", "noroeste", "norte", "nordeste"};

    /** Uma ilha com nome que a pessoa ainda pode nao conhecer, com rumo e distancia de verdade. */
    private static String neighbor(ServerPlayer player) {
        if (!(player.serverLevel().getChunkSource().getGenerator() instanceof NaturalChunkGenerator g) || g.naturalBiomes().chart() == null) return null;
        var chart = g.naturalBiomes().chart();
        if (chart.atlas.realm(player.getBlockX()) == 0 && player.getRandom().nextInt(6) == 0) {
            var at = FbJets.spot(player.serverLevel());
            if (at != null) { double dx = at.getX() - player.getX(), dz = at.getZ() - player.getZ(); return "Dizem que dá para subir ao céu de navio. A " + COURSE[Math.floorMod(Math.round((float) (Math.atan2(dz, dx) / (Math.PI / 4))), 8)] + ", a uns " + Math.round(Math.hypot(dx, dz) / 100) * 100 + " blocos, o mar cospe pilares de água. Pare em cima quando a espuma clarear."; }
        }
        var near = chart.sites().filter(s -> !s.definition().repeatable() && chart.atlas.realm(s.island().x()) == chart.atlas.realm(player.getBlockX()) && SmpPurpose.trial(s.definition().id()) != null
                && Math.hypot(s.island().x() - player.getX(), s.island().z() - player.getZ()) > s.island().radius() + 200)
                .sorted(java.util.Comparator.comparingDouble(s -> Math.hypot(s.island().x() - player.getX(), s.island().z() - player.getZ()))).limit(6).toList();
        if (near.isEmpty()) return null;
        var s = near.get(player.getRandom().nextInt(near.size()));
        double dx = s.island().x() - player.getX(), dz = s.island().z() - player.getZ();
        return "Já foi à " + s.definition().name() + "? Fica a " + COURSE[Math.floorMod(Math.round((float) (Math.atan2(dz, dx) / (Math.PI / 4))), 8)] + ", a uns " + Math.round(Math.hypot(dx, dz) / 100) * 100 + " blocos. "
                + SmpPurpose.trial(s.definition().id()).motivo();
    }

    /** Previsao verdadeira: olha a propria frente que vem vindo. */
    private static String forecast(ServerPlayer player, LivingEntity npc) {
        var c = SmpClimate.SERVER;
        long now = player.level().getGameTime(), day = player.level().getDayTime();
        double x = npc.getX(), z = npc.getZ();
        boolean wet = c.rain(x, z, now) > .4f;
        for (int k = 1; k <= 30; k++) {
            long t = now + k * 600L;
            if (c.eclipse(x, z, t, day + k * 600L) > .3f) return "Guarde o que eu digo: o sol vai sumir em pleno dia, daqui a uns " + Math.max(1, k / 2) + " minutos.";
            if (!wet && c.thunder(x, z, t) > .5f) return "Vem tempestade das grandes em uns " + Math.max(1, k / 2) + " minutos. Se tiver barco lá fora, traga para o abrigo.";
            if (!wet && c.rain(x, z, t) > .4f) return "Sinto no joelho: chove aqui em uns " + Math.max(1, k / 2) + " minutos.";
            if (wet && c.rain(x, z, t) < .2f) return "Essa chuva passa em uns " + Math.max(1, k / 2) + " minutos. Depois costuma abrir um arco-íris.";
            if (c.aurora(x, z, t, day + k * 600L) > .4f) return "Fique acordado hoje. O céu vai acender em uns " + Math.max(1, k / 2) + " minutos.";
        }
        return wet ? "Essa chuva ainda demora. Arrume um teto." : "Tempo firme por um bom pedaço. Dia bom para içar vela.";
    }

    private static String line(ServerPlayer player, String who, String what) {
        var group = WORDS.has(who) ? WORDS.getAsJsonObject(who) : WORDS.getAsJsonObject("none");
        JsonArray list = group.has(what) ? group.getAsJsonArray(what) : WORDS.getAsJsonObject("none").getAsJsonArray(what);
        return list.get(player.getRandom().nextInt(list.size())).getAsString().replace("{jogador}", player.getGameProfile().getName());
    }

    @SubscribeEvent static void hold(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        var talk = TALKS.get(player.getUUID());
        if (talk == null) return;
        var npc = talk.npc;
        if (npc.isRemoved() || !npc.isAlive() || npc.level() != player.level() || npc.distanceToSqr(player) > 64 || !player.isAlive() || player.hurtTime > 0 && player.tickCount - talk.began > 5 || npc.isSleeping()) {
            if (player.containerMenu instanceof MerchantMenu) player.closeContainer();
            end(player, true);
            return;
        }
        // Pedido anotado: o garcom vai para a cozinha mesmo com a conversa ainda na tela.
        if (SmpRestaurant.busy(player, npc)) return;
        if (npc instanceof Mob mob) {
            mob.getNavigation().stop();
            mob.getLookControl().setLookAt(player, 40, 40);
            if (npc instanceof Villager v) { v.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET); v.getBrain().eraseMemory(MemoryModuleType.PATH); }
            float yaw = (float) Math.toDegrees(Math.atan2(player.getZ() - npc.getZ(), player.getX() - npc.getX())) - 90;
            npc.setYRot(Mth.rotLerp(.3f, npc.getYRot(), yaw));
            npc.yBodyRot = npc.getYRot();
        }
    }

    @SubscribeEvent static void quit(PlayerEvent.PlayerLoggedOutEvent event) { TALKS.remove(event.getEntity().getUUID()); }

    private static final java.lang.reflect.Method FISH = fish();

    private static java.lang.reflect.Method fish() {
        try { return Class.forName("br.com.toin.reelandripple.entity.FishmongerEntity").getMethod("openShopFor", ServerPlayer.class, int.class); }
        catch (ReflectiveOperationException e) { return null; }
    }
}
