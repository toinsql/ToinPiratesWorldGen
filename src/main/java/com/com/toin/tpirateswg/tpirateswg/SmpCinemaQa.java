package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.logging.LogUtils;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;

/** QA: ceu, mares, gente, missoes, mapas, pesca, colheita e sons, com foto de cada um. Grupos em PIRATES_QA_SURVIVE=cena_<grupo>_... */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
final class SmpCinemaQa {
    static final boolean ON = System.getenv().getOrDefault("PIRATES_QA_SURVIVE", "").startsWith("cena");
    /** Um passo: espera (ou condicao com limite) e depois acao no cliente. */
    private record Step(int time, BooleanSupplier until, Runnable run) {}
    private static final ArrayDeque<Step> STEPS = new ArrayDeque<>();
    private static final Map<String, Integer> SOUNDS = new ConcurrentSkipListMap<>();
    private static CompletableFuture<?> job;
    private static boolean ready;
    private static int ticks;
    static float yaw, pitch;
    static boolean hold = true;
    static net.minecraft.world.phys.Vec3 stay;
    static NaturalChunkGenerator gen;
    static Minecraft mc;
    static IntegratedServer server;
    private static volatile BlockPos mark = BlockPos.ZERO;
    private static volatile int who = -1;

    private SmpCinemaQa() {}

    static void log(String s, Object... a) { LogUtils.getLogger().warn("SMP cena " + s, a); }

    @SubscribeEvent static void heard(PlaySoundEvent e) {
        if (ON && ready && e.getOriginalSound() != null) SOUNDS.merge(e.getOriginalSound().getSource().getName() + ":" + e.getOriginalSound().getLocation(), 1, Integer::sum);
    }

    static void step(int wait, Runnable run) { STEPS.add(new Step(wait, null, run)); }
    static void until(int limit, BooleanSupplier when, Runnable run) { STEPS.add(new Step(limit, when, run)); }
    static void at(Consumer<ServerPlayer> run) { job = server.submit(() -> run.accept(server.getPlayerList().getPlayer(mc.player.getUUID()))); }
    static void shot(String name) {
        if (System.getenv("PIRATES_SHADER_QA") != null && mc.screen != null)
            log("captura obstruida {} por {}", name, mc.screen.getClass().getName());
        Screenshot.grab(mc.gameDirectory, "cena_" + name + ".png", mc.getMainRenderTarget(), m -> {}); log("foto {}", name); }
    static NaturalIslands.Island island(String id) { return gen.naturalBiomes().chart().findSite(id).island(); }

    static boolean loaded() {
        int r = Math.min(4, mc.options.renderDistance().get() - 1);
        for (int a = -r; a <= r; a++) for (int b = -r; b <= r; b++) if (!SmpLodClient.loaded(mc.level, mc.player.chunkPosition().x + a, mc.player.chunkPosition().z + b)) return false;
        return ticks > 60;
    }

    /** Leva a camera, espera carregar e fica olhando para o angulo pedido. */
    static void go(double x, double z, double y, float look, float tilt) {
        step(1, () -> {
            hold = true; yaw = look; pitch = tilt;
            at(p -> {
                p.setGameMode(GameType.CREATIVE); p.getAbilities().flying = true; p.onUpdateAbilities();
                double g = gen.getBaseHeight((int) x, (int) z, Heightmap.Types.WORLD_SURFACE_WG, p.serverLevel(), p.serverLevel().getChunkSource().randomState());
                stay = new net.minecraft.world.phys.Vec3(x, Math.max(y, g + 6), z);
                p.teleportTo(p.serverLevel(), x, Math.max(y, g + 6), z, look, tilt);
            });
        });
        until(1500, SmpCinemaQa::loaded, () -> log("carregado em {} {} {} apos {}", (int) mc.player.getX(), (int) mc.player.getY(), (int) mc.player.getZ(), ticks));
    }

    static void time(int t) { step(1, () -> server.execute(() -> server.overworld().setDayTime(t))); }

    static void sky(SmpClimate.Kind kind, int seconds) {
        step(1, () -> { var p = mc.player.blockPosition(); server.execute(() -> SmpClimate.force(server.overworld(), kind, p.getX(), p.getZ(), 900, seconds * 20)); });
    }

    private static void report(String name) {
        step(1, () -> { double x = mc.player.getX(), z = mc.player.getZ(); server.execute(() -> log("RESULTADO {} | {} | fps {}", name, SmpClimate.report(server.overworld(), x, z), mc.getFps())); });
    }

    private static void weather() {
        var i = island("ilha_dos_campos");
        double x = i.x() - 60, z = i.z() + 1250;
        go(x, z, 76, 180, -8);
        time(6000);
        step(40, () -> shot("limpo"));
        sky(SmpClimate.Kind.TEMPESTADE, 40); step(320, () -> shot("tempestade")); report("tempestade");
        // De fora: a chuva cai la e nao aqui.
        step(1, () -> { var p = mc.player.blockPosition(); server.execute(() -> { SmpClimate.force(server.overworld(), SmpClimate.Kind.LIMPO, p.getX(), p.getZ(), 5000, 1); SmpClimate.force(server.overworld(), SmpClimate.Kind.CHUVA, p.getX(), p.getZ() - 520, 300, 900); }); });
        step(420, () -> shot("chuva_la_longe")); report("chuva_la_longe");
        sky(SmpClimate.Kind.LIMPO, 2); step(60, () -> {});
        sky(SmpClimate.Kind.NEVOEIRO, 30); step(260, () -> shot("nevoeiro"));
        sky(SmpClimate.Kind.LIMPO, 2); time(1200); step(60, () -> {});
        sky(SmpClimate.Kind.ARCO_IRIS, 30); step(1, () -> { yaw = 90; pitch = -14; }); step(260, () -> shot("arco_iris"));
        time(18000); sky(SmpClimate.Kind.LIMPO, 2); step(60, () -> { yaw = 180; pitch = -24; });
        step(30, () -> shot("noite"));
        sky(SmpClimate.Kind.AURORA, 50); step(420, () -> shot("aurora")); step(60, () -> { yaw = 0; pitch = -40; }); step(40, () -> shot("aurora_norte")); report("aurora");
        sky(SmpClimate.Kind.LIMPO, 2); step(60, () -> {});
        sky(SmpClimate.Kind.ESTRELAS, 40); step(300, () -> { yaw = 180; pitch = -35; }); for (int n = 0; n < 4; n++) { int k = n; step(35, () -> shot("estrelas_" + k)); } report("estrelas");
        sky(SmpClimate.Kind.LIMPO, 2); step(60, () -> {});
        sky(SmpClimate.Kind.MARE_DE_LUZ, 40); step(300, () -> { yaw = 180; pitch = 18; }); step(60, () -> shot("mare_de_luz")); report("mare_de_luz");
        sky(SmpClimate.Kind.LIMPO, 2); step(60, () -> {});
        time(6000); sky(SmpClimate.Kind.ECLIPSE, 60); step(1, () -> { yaw = -90; pitch = -80; });
        for (int n = 0; n < 6; n++) { int k = n; step(110, () -> shot("eclipse_" + k)); }
        step(1, () -> { yaw = 180; pitch = -6; }); step(10, () -> shot("eclipse_paisagem")); report("eclipse");
        sky(SmpClimate.Kind.LIMPO, 2); step(80, () -> {});
    }

    /** So o que mudou depois da primeira conferencia do ceu. */
    private static void again() {
        var i = island("ilha_dos_campos");
        go(i.x() - 60, i.z() + 1250, 76, 180, -8);
        time(6000);
        step(1, () -> { var p = mc.player.blockPosition(); server.execute(() -> { SmpClimate.force(server.overworld(), SmpClimate.Kind.LIMPO, p.getX(), p.getZ(), 5000, 1); SmpClimate.force(server.overworld(), SmpClimate.Kind.CHUVA, p.getX(), p.getZ() - 520, 300, 900); }); });
        step(420, () -> shot("chuva_la_longe")); report("chuva_la_longe");
        sky(SmpClimate.Kind.LIMPO, 2); step(120, () -> shot("limpo_carregado"));
        sky(SmpClimate.Kind.NEVOEIRO, 30); step(260, () -> shot("nevoeiro"));
        sky(SmpClimate.Kind.LIMPO, 2); step(60, () -> {});
        sky(SmpClimate.Kind.ECLIPSE, 40); step(1, () -> { yaw = -90; pitch = -80; });
        for (int n = 0; n < 7; n++) { int k = n; step(14, () -> shot("eclipse_" + k)); }
        step(120, () -> shot("eclipse_total")); step(1, () -> { yaw = 180; pitch = -8; });
        time(18000); sky(SmpClimate.Kind.LIMPO, 2); step(60, () -> {});
        sky(SmpClimate.Kind.MARE_DE_LUZ, 40); step(300, () -> { yaw = 180; pitch = 18; }); step(60, () -> shot("mare_de_luz")); sky(SmpClimate.Kind.LIMPO, 2); step(60, () -> {});
        sky(SmpClimate.Kind.ESTRELAS, 40); step(300, () -> { yaw = 180; pitch = -35; }); for (int n = 0; n < 4; n++) { int k = n; step(35, () -> shot("estrelas_" + k)); }
    }

    private static void seas() {
        var r = gen.naturalBiomes().chart();
        double b = SmpClimate.SERVER.rules.barrier(), polar = SmpClimate.SERVER.rules.polar();
        var spots = Map.of("salmoura", new double[]{900, b * .55}, "larimar", new double[]{900, -(b + polar) / 2}, "heliotropio", new double[]{900, (b + polar) / 2}, "polo_norte", new double[]{900, -polar - 900}, "polo_sul", new double[]{900, polar + 900});
        time(5000);
        spots.forEach((name, at) -> {
            go(at[0], at[1], 71, 90, 4);
            sky(SmpClimate.Kind.LIMPO, 60);
            step(260, () -> shot("mar_" + name)); report("mar_" + name);
            if (name.startsWith("polo") || name.equals("salmoura")) { sky(SmpClimate.Kind.TEMPESTADE, 30); step(330, () -> shot("mar_" + name + "_tempestade")); report("mar_" + name + "_tempestade"); }
        });
    }

    private static void people() {
        var hub = gen.naturalBiomes().chart().sites().filter(s -> s.definition().hub()).findFirst().orElseThrow().island();
        go(hub.x(), hub.z(), 90, 0, 30);
        time(3000);
        step(1, () -> at(p -> { var l = p.serverLevel(); stay = null; p.teleportTo(l, p.getX() + 24, l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p.getBlockX() + 24, p.getBlockZ()) + .1, p.getZ(), 0, 0); p.setGameMode(GameType.SURVIVAL); }));
        step(700, () -> { hold = false; shot("capital"); });
        until(900, () -> { if (ticks % 40 == 0) at(p -> {
            var found = p.serverLevel().getEntitiesOfClass(Villager.class, p.getBoundingBox().inflate(120, 60, 120), v -> !v.isBaby() && v.onGround());
            who = found.isEmpty() ? -1 : found.getFirst().getId();
            if (!found.isEmpty()) mark = found.getFirst().blockPosition();
        }); return who >= 0; }, () -> log("aldeao {} em {}", who, mark));
        step(1, () -> at(p -> p.teleportTo(p.serverLevel(), mark.getX() + 2.5, mark.getY() + .1, mark.getZ() + 2.5, 0, 0)));
        step(200, () -> at(p -> {
            var l = p.serverLevel();
            var all = l.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(70), SmpNpcs::person);
            var count = new java.util.TreeMap<String, Integer>();
            all.forEach(e -> count.merge(SmpNpcs.role(e), 1, Integer::sum));
            log("RESULTADO gente | {}", count);
        }));
        step(10, () -> { mc.player.setYRot(0); shot("rua_1"); mc.player.setYRot(120); }); step(5, () -> { shot("rua_2"); mc.player.setYRot(240); }); step(5, () -> { shot("rua_3"); hold = true; });
        // Desfile: um de cada papel, lado a lado, para conferir a roupa.
        step(1, () -> at(p -> {
            p.setGameMode(GameType.CREATIVE); p.getAbilities().flying = true; p.onUpdateAbilities();
            var l = p.serverLevel();
            int n = 0;
            var base = BlockPos.containing(p.getX(), 250, p.getZ());
            for (int x = -9; x <= 9; x++) for (int z = -3; z <= 8; z++) l.setBlock(base.offset(x, -1, z), Blocks.SMOOTH_SANDSTONE.defaultBlockState(), 2);
            for (var role : SmpNpcEntity.Role.values()) {
                var npc = ModRegistries.NPC.get().create(l);
                npc.moveTo(base.getX() - 7.5 + n * 2, base.getY(), base.getZ() + 5.5, 180, 0);
                npc.settle(role, npc.blockPosition()); npc.setNoAi(true); npc.setYHeadRot(180); npc.setYBodyRot(180); l.addFreshEntity(npc); n++;
            }
            n = 0;
            for (var job : BuiltInRegistries.VILLAGER_PROFESSION) {
                if (!BuiltInRegistries.VILLAGER_PROFESSION.getKey(job).getNamespace().equals("minecraft")) continue;
                var v = net.minecraft.world.entity.EntityType.VILLAGER.create(l);
                v.setVillagerData(v.getVillagerData().setProfession(job).setLevel(2));
                v.moveTo(base.getX() - 8 + n * 1.15, base.getY(), base.getZ() + 2.5, 180, 0); v.setNoAi(true); v.setYHeadRot(180); v.setYBodyRot(180); l.addFreshEntity(v); n++;
            }
            p.teleportTo(l, base.getX() + .5, base.getY() + .6, base.getZ() - 3.5, 0, 8);
        }));
        step(1, () -> { yaw = 0; pitch = 6; }); step(60, () -> shot("desfile"));
        talk(SmpNpcEntity.class, "capitao", true);
        talk(Villager.class, "aldeao", false);
    }

    private static void talk(Class<? extends LivingEntity> type, String name, boolean quest) {
        step(5, () -> {
            var e = mc.level.getEntitiesOfClass(type, mc.player.getBoundingBox().inflate(16), v -> quest ? SmpNpcs.role(v).equals("capitao") : SmpNpcs.role(v).equals("farmer") || SmpNpcs.role(v).equals("librarian")).stream()
                    .min(java.util.Comparator.comparingDouble(v -> v.distanceToSqr(mc.player))).orElse(null);
            if (e == null) { log("RESULTADO conversa_{} | FALHOU sem pessoa", name); return; }
            who = e.getId();
            var spot = e.position().add(0, 0, -2.4);
            at(p -> p.teleportTo(p.serverLevel(), spot.x, spot.y, spot.z, 0, 0));
        });
        step(20, () -> { hold = false; var e = mc.level.getEntity(who); if (e != null) mc.gameMode.interact(mc.player, e, InteractionHand.MAIN_HAND); });
        step(12, () -> shot("conversa_" + name + "_entrada"));
        step(70, () -> { shot("conversa_" + name); log("RESULTADO conversa_{} | tela {} opcoes {}", name, mc.screen == null ? "nenhuma" : mc.screen.getClass().getSimpleName(), SmpTalkClient.last == null ? List.of() : SmpTalkClient.last.choices().stream().map(SmpTalk.Choice::id).toList()); });
        if (quest) { step(1, () -> SmpTalkClient.send("trabalho")); step(60, () -> shot("conversa_" + name + "_trabalho")); step(1, () -> SmpTalkClient.send("aceitar")); step(50, () -> shot("conversa_" + name + "_aceitou")); step(1, () -> SmpTalkClient.send("tempo")); step(60, () -> shot("conversa_" + name + "_tempo")); }
        step(1, () -> SmpTalkClient.send("negociar"));
        step(40, () -> { shot("troca_" + name); log("RESULTADO troca_{} | tela {}", name, mc.screen == null ? "nenhuma" : mc.screen.getClass().getSimpleName()); if (mc.screen != null) mc.screen.onClose(); });
        step(15, () -> { shot("volta_" + name); if (mc.screen != null) mc.screen.onClose(); SmpTalkClient.close(true); });
        step(40, () -> { log("RESULTADO saida_{} | cena ativa {} tela {}", name, SmpTalkClient.active(), mc.screen); hold = true; });
    }

    private static void quests() {
        var i = island("ilha_dos_campos");
        go(i.x(), i.z(), 80, 0, 10);
        time(4000);
        step(1, () -> at(p -> { stay = null; var l = p.serverLevel(); p.teleportTo(l, p.getX(), l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p.getBlockX(), p.getBlockZ()) + .1, p.getZ(), 0, 0); p.setGameMode(GameType.SURVIVAL); }));
        step(60, () -> shot("missao_lugar"));
        step(1, () -> at(p -> { var q = SmpPurpose.quest(p); log("missao {} {} estado {}", q.toString().hashCode(), q.trial().tipo(), q.state()); SmpPurpose.tell(p); }));
        step(10, () -> shot("missao_inicio_1")); step(30, () -> shot("missao_inicio_2")); step(55, () -> shot("missao_voo")); step(40, () -> shot("missao_cartao"));
        step(1, () -> at(p -> SmpPurpose.qa(p, 1))); step(8, () -> shot("missao_avanco"));
        step(60, () -> at(p -> SmpPurpose.qa(p, 100000))); step(18, () -> shot("missao_fim_1")); step(40, () -> shot("missao_fim_2")); step(50, () -> shot("missao_fim_3"));
        step(60, () -> at(p -> log("RESULTADO missao | {} | mochila {}", SmpPurpose.quest(p).state(), p.getInventory().items.stream().filter(s -> !s.isEmpty()).toList())));
        // Folha perdida, da propria ilha e de outra.
        step(1, () -> at(p -> {
            p.getInventory().clearContent();
            var rng = new java.util.SplittableRandom(5);
            p.getInventory().add(SmpLostMaps.find(gen.naturalBiomes(), p.getBlockX(), p.getBlockZ(), rng, 1));
            p.getInventory().add(SmpLostMaps.find(gen.naturalBiomes(), p.getBlockX(), p.getBlockZ(), rng, 0));
            p.getInventory().selected = 0;
        }));
        step(160, () -> { mc.player.getInventory().selected = 0; pitch = 40; log("RESULTADO mapa | {}", mc.player.getInventory().items.stream().filter(s -> !s.isEmpty()).map(s -> s.getHoverName().getString() + " " + s.getComponents().size()).toList()); });
        step(30, () -> shot("mapa_mao"));
        step(1, () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND)); step(40, () -> { shot("mapa_aberto"); log("mapa tela {}", mc.screen); if (mc.screen != null) mc.screen.onClose(); });
        step(20, () -> pitch = 10);
    }

    private static void farm() {
        step(1, () -> at(p -> {
            var l = p.serverLevel();
            p.setGameMode(GameType.SURVIVAL);
            var b = BlockPos.containing(p.getX(), 170, p.getZ());
            for (int x = -6; x <= 6; x++) for (int z = -3; z <= 9; z++) { l.setBlock(b.offset(x, -2, z), Blocks.STONE.defaultBlockState(), 2); l.setBlock(b.offset(x, -1, z), z > 0 && z < 8 ? Blocks.FARMLAND.defaultBlockState().setValue(net.minecraft.world.level.block.FarmBlock.MOISTURE, 7) : Blocks.GRASS_BLOCK.defaultBlockState(), 2); if (z > 0 && z < 8) l.setBlock(b.offset(x, 0, z), ((CropBlock) Blocks.WHEAT).getStateForAge(7), 2); }
            mark = b;
            p.getInventory().clearContent();
            p.getInventory().add(new ItemStack(Items.DIAMOND_HOE));
            p.getInventory().selected = 0;
            p.teleportTo(l, b.getX() + .5, b.getY(), b.getZ() - .5, 0, 30);
        }));
        // O pacote completo entrega um kit inicial depois da entrada.
        until(900, () -> mc.screen == null, () -> at(p -> { p.getInventory().clearContent(); p.getInventory().setItem(0, new ItemStack(Items.DIAMOND_HOE)); }));
        step(60, () -> { yaw = 0; pitch = 28; shot("colheita_antes"); });
        step(20, () -> { var c = mark.offset(0, 0, 3); mc.player.getInventory().selected = 0; mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(c), net.minecraft.core.Direction.UP, c, false)); });
        step(4, () -> shot("colheita_onda_1")); step(4, () -> shot("colheita_onda_2"));
        step(50, () -> at(p -> { int young = 0; for (int x = -6; x <= 6; x++) for (int z = 1; z < 8; z++) { var s = p.serverLevel().getBlockState(mark.offset(x, 0, z)); if (s.is(Blocks.WHEAT) && !((CropBlock) Blocks.WHEAT).isMaxAge(s)) young++; } log("RESULTADO colheita | replantados {} | mochila {} | enxada {}", young, p.getInventory().items.stream().filter(s -> !s.isEmpty()).toList(), p.getInventory().getItem(0).getDamageValue()); }));
        step(1, () -> at(p -> {
            int n = 0;
            for (var s : List.of(new ItemStack(Items.COBBLESTONE, 5), new ItemStack(Items.EXPERIENCE_BOTTLE, 3), new ItemStack(Items.GOLDEN_APPLE), new ItemStack(Items.ENCHANTED_GOLDEN_APPLE), new ItemStack(Items.NETHER_STAR), new ItemStack(ModRegistries.FRAGMENTO_ESTELAR.get()))) {
                var e = new ItemEntity(p.serverLevel(), mark.getX() - 2.5 + n, mark.getY() + .3, mark.getZ() - 2.4, s); e.setDeltaMovement(Vec3.ZERO); e.setPickUpDelay(400); p.serverLevel().addFreshEntity(e); n++;
            }
            p.teleportTo(p.serverLevel(), mark.getX() + .5, mark.getY(), mark.getZ() + .3, 180, 25);
        }));
        step(1, () -> { yaw = 180; pitch = 30; }); step(60, () -> shot("itens_chao"));
        step(1, () -> at(p -> { for (var s : List.of(new ItemStack(Items.COBBLESTONE, 5), new ItemStack(Items.GOLDEN_APPLE), new ItemStack(Items.NETHER_STAR), new ItemStack(Items.SPYGLASS))) p.getInventory().add(s); }));
        step(5, () -> shot("barra_brilho")); step(20, () -> mc.setScreen(new InventoryScreen(mc.player))); step(15, () -> { shot("mochila_novos"); mc.setScreen(null); });
    }

    private static void fishing() {
        double b = SmpClimate.SERVER.rules.barrier(), polar = SmpClimate.SERVER.rules.polar();
        var spots = Map.of("salmoura", new double[]{300, 900}, "larimar", new double[]{900, -(b + polar) / 2}, "polo", new double[]{900, -polar - 900}, "heliotropio", new double[]{900, (b + polar) / 2});
        spots.forEach((name, at) -> {
            go(at[0], at[1], 70, 90, 25);
            step(20, () -> at(p -> {
                var type = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse("reel_and_ripple:fishing_hotspot")).orElse(null);
                if (type == null) { log("RESULTADO pesca_{} | mod ausente", name); return; }
                var kinds = new java.util.TreeMap<String, Integer>();
                var species = new java.util.TreeSet<String>();
                var pos = new BlockPos(p.getBlockX(), 62, p.getBlockZ());
                try {
                    for (int n = 0; n < 120; n++) {
                        var e = type.create(p.serverLevel());
                        e.setPos(Vec3.atCenterOf(pos));
                        for (var m : e.getClass().getMethods()) if (m.getName().equals("populateForBiome")) m.invoke(e, p.serverLevel(), pos, null);
                        kinds.merge(e.getClass().getMethod("getTier").invoke(e).toString(), 1, Integer::sum);
                        for (var m : e.getClass().getMethods()) if (m.getName().equals("getPreviewSpecies")) species.add(m.invoke(e).toString());
                    }
                } catch (ReflectiveOperationException ex) { log("RESULTADO pesca_{} | FALHOU {}", name, ex.toString()); return; }
                log("RESULTADO pesca_{} | bioma {} | {} | {}", name, p.serverLevel().getBiome(pos).unwrapKey().map(k -> k.location().toString()).orElse("?"), kinds, species.stream().limit(6).toList());
            }));
        });
    }

    /** Uma floresta de dia e de noite, uma gruta, uma vila e o mar aberto: conta o que tocou em cada um. */
    private static void sounds() {
        String[][] all = {{"floresta", "ilha_da_arvore_da_vida", "6000"}, {"floresta_noite", "ilha_da_arvore_da_vida", "18000"}, {"campos", "ilha_dos_campos", "6000"}};
        step(1, () -> server.execute(() -> SmpClimate.force(server.overworld(), SmpClimate.Kind.LIMPO, 0, 0, 200000, 1000000)));
        for (var a : all) {
            var i = island(a[1]);
            go(i.x() + 70, i.z() + 40, 70, 0, 0);
            time(Integer.parseInt(a[2]));
            step(1, () -> at(p -> { stay = null; var l = p.serverLevel(); p.teleportTo(l, p.getX(), l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p.getBlockX(), p.getBlockZ()) + .1, p.getZ(), 0, 0); }));
            step(60, () -> { mc.options.getSoundSourceOptionInstance(net.minecraft.sounds.SoundSource.MASTER).set(.01); SOUNDS.clear(); mc.getMusicManager().stopPlaying(); });
            step(40, () -> { var m = net.neoforged.neoforge.client.ClientHooks.selectMusic(mc.getSituationalMusic(), null); log("RESULTADO musica_{} | {}", a[0], m == null ? "nenhuma" : m.getEvent().value().getLocation()); if (m != null) mc.getMusicManager().startPlaying(m); });
            step(460, () -> { log("RESULTADO som_{} | {} | {}", a[0], SmpAmbience.Client.state(), SOUNDS); shot("som_" + a[0]); });
        }
    }

    static void tick(Minecraft client, IntegratedServer s) {
        mc = client;
        server = s;
        if (job != null && !job.isDone()) return;
        if (job != null && job.isCompletedExceptionally()) try { job.join(); } catch (RuntimeException e) { LogUtils.getLogger().error("SMP cena erro", e); }
        job = null;
        if (!ready) {
            gen = (NaturalChunkGenerator) s.overworld().getChunkSource().getGenerator();
            if (!SmpClimate.SERVER.on()) return;
            ready = true;
            mc.options.renderDistance().set(8);
            mc.options.hideGui = false;
            server.execute(() -> {
                var r = server.getGameRules();
                r.getRule(GameRules.RULE_DAYLIGHT).set(false, server);
                r.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, server);
                r.getRule(GameRules.RULE_SENDCOMMANDFEEDBACK).set(false, server);
            });
            for (var g : System.getenv("PIRATES_QA_SURVIVE").split("_")) switch (g) {
                case "ceu" -> weather();
                case "mar" -> seas();
                case "revisar" -> again();
                case "gente" -> people();
                case "missao" -> quests();
                case "colheita" -> farm();
                case "pesca" -> fishing();
                case "som" -> sounds();
                default -> FbQa.scene(g);
            }
            log("passos={}", STEPS.size());
        }
        if (hold && !(mc.screen instanceof InventoryScreen)) {
            if (mc.player.isCreative() && !mc.player.getAbilities().flying) { mc.player.getAbilities().flying = true; mc.player.onUpdateAbilities(); }
            if (stay != null && mc.player.isCreative() && mc.player.position().distanceToSqr(stay) > .25 && mc.player.position().distanceToSqr(stay) < 10000) mc.player.setPos(stay);
            mc.player.setYRot(yaw); mc.player.setXRot(pitch);
            if (mc.player.getAbilities().flying) mc.player.setDeltaMovement(0, 0, 0);
            if (mc.screen instanceof net.minecraft.client.gui.screens.PauseScreen) mc.setScreen(null);
        }
        var step = STEPS.peek();
        if (step == null) { LogUtils.getLogger().warn("SMP coast completed"); mc.stop(); return; }
        ticks++;
        boolean go = step.until == null ? ticks >= step.time : step.until.getAsBoolean() || ticks >= step.time;
        if (!go) return;
        STEPS.poll();
        try { step.run.run(); } catch (RuntimeException e) { LogUtils.getLogger().error("SMP cena erro no passo", e); }
        ticks = 0;
    }
}
