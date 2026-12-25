package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.List;

/** Patio de testes: um cais no meio do nada onde cada placa leva a um lugar ou monta uma cena. So quem administra entra. */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class FbPatio {
    /** Entre a superficie e o Inferno, longe de qualquer ilha. */
    private static final int X = -40_000, Y = 64, Z = 0, ARENA = 130;

    private record Plate(String title, String line, String order) {}
    private record Stall(String name, Block roof, Plate... plates) {}
    private record Later(long at, Runnable what) {}
    private static final List<Later> LATER = new ArrayList<>();

    private static final Stall[] STALLS = {
            new Stall("Passeio", Blocks.LIGHT_BLUE_WOOL, go("Reino Central", "a capital", "reino_central"), go("Pequeninos", "a sua favorita", "ilha_dos_pequeninos"), go("Real Dominada", "a que travava", "ilha_real_dominada"), go("Cidade de Ouro", "guardas e ouro", "cidade_de_ouro"), go("Ilha do Vulcão", "por fora", "ilha_do_vulcao"), go("Porto Celeste", "o céu", "porto_celeste")),
            new Stall("Mais ilhas", Blocks.LIME_WOOL, go("Baratiê", "restaurante", "baratie"), go("Japão", "", "ilha_do_japao"), go("Pilares do Céu", "jatos de água", "pilares"), go("Árvore da Vida", "", "ilha_da_arvore_da_vida"), go("Porto Quebra-gelo", "", "porto_dos_quebra_gelos"), go("Warden", "à noite", "ilha_do_warden")),
            new Stall("Inferno", Blocks.RED_WOOL, new Plate("Descer de barco", "Garganta do Vulcão", "descida"), go("Primeiro anel", "a chegada", "inferno"), go("Cemitério", "", "cemiterio"), go("Flegetonte", "", "flegetonte"), go("Limbo", "", "limbo"), go("Ignis", "chefe", "ignis")),
            new Stall("A Divindade", Blocks.CYAN_WOOL, new Plate("Começar a luta", "aqui no mar", "divindade"), new Plate("Pular a", "abertura", "ato corpo"), new Plate("Ir para", "as quatro asas", "ato asas"), new Plate("Ir para", "o dilúvio", "ato diluvio"), new Plate("Ir para", "o fundo do mar", "ato abismo"), new Plate("Parar", "a luta", "ato parar")),
            new Stall("Divindade: fim", Blocks.BLACK_WOOL, new Plate("Terceira fase", "o Fim e o dragão", "ato fim_do_mundo"), new Plate("Correntes", "soltar o dragão", "ato correntes"), new Plate("Última fase", "o espaço", "ato espaco"), new Plate("Estrela", "a que cai", "ato estrela"), new Plate("Todos juntos", "o último golpe", "ato juntos"), new Plate("Vencer", "e ver a tela final", "ato vence")),
            new Stall("Vida de pirata", Blocks.ORANGE_WOOL, new Plate("Ladrão", "gazuas e máscara", "kit ladrao"), new Plate("Bardo", "violão", "kit bardo"), new Plate("Navegador", "bússola e mapa", "kit navegador"), new Plate("Baú trancado", "para arrombar", "bau"), new Plate("Bater carteira", "um morador", "morador"), new Plate("100 mil Reri", "", "reri")),
            new Stall("Quedas", Blocks.PURPLE_WOOL, new Plate("Agonizar", "perto da morte", "cair"), new Plate("Ser preso", "abra a cela", "prender"), new Plate("Levantar", "e soltar", "levantar"), new Plate("Guerreiro", "ferro e comida", "kit guerreiro"), new Plate("Chefe", "da trilha épica", "chefe"), new Plate("Limpar", "o que surgiu aqui", "limpar")),
            new Stall("Frutas", Blocks.MAGENTA_WOOL, new Plate("Uma fruta", "sorteada", "fruta"), new Plate("Sem fruta", "números livres", "sem_fruta"), new Plate("Menu do poder", "R liga e desliga", "ajuda_fruta"), new Plate("Navios", "seus .nbt", "navios"), new Plate("Jangada", "empurre com o corpo", "jangada"), new Plate("Escolher função", "de novo", "funcao")),
            new Stall("Tempo", Blocks.YELLOW_WOOL, new Plate("Sol", "só aqui", "clima limpo"), new Plate("Chuva", "mar mexido", "clima chuva"), new Plate("Tempestade", "mar bravo", "clima tempestade"), new Plate("Pôr do sol", "", "hora 12300"), new Plate("Noite", "moradores em casa", "hora 14000"), new Plate("Subir às nuvens", "atravesse voando", "nuvem")),
    };

    private FbPatio() {}

    private static Plate go(String name, String line, String to) { return new Plate(name, line, "ir " + to); }

    @SubscribeEvent static void register(RegisterCommandsEvent e) {
        // Com ou sem o s, da no mesmo.
        for (var name : List.of("teste", "testes")) e.getDispatcher().register(Commands.literal(name).requires(s -> s.hasPermission(2))
                .executes(c -> run(c.getSource(), ""))
                .then(Commands.argument("o_que", StringArgumentType.greedyString()).suggests((c, b) -> {
                    var all = new ArrayList<String>(List.of("voltar"));
                    for (var s : STALLS) for (var p : s.plates) all.add(p.order);
                    return SharedSuggestionProvider.suggest(all, b);
                }).executes(c -> run(c.getSource(), StringArgumentType.getString(c, "o_que")))));
    }

    @SubscribeEvent static void tick(ServerTickEvent.Post e) {
        if (!WAITS.isEmpty() && e.getServer().getTickCount() % 5 == 0) {
            var done = WAITS.stream().filter(w -> loaded(w) || w.l.getGameTime() - w.born > 600).toList();
            WAITS.removeAll(done);
            done.forEach(w -> w.then.run());
        }
        if (LATER.isEmpty()) return;
        long now = e.getServer().overworld().getGameTime();
        var due = LATER.stream().filter(l -> l.at <= now).toList();
        LATER.removeAll(due);
        due.forEach(l -> l.what.run());
    }

    private record Wait(ServerLevel l, int cx, int cz, int r, long born, Runnable then) {}
    private static final List<Wait> WAITS = new ArrayList<>();
    private static final net.minecraft.server.level.TicketType<net.minecraft.world.level.ChunkPos> HOLD = net.minecraft.server.level.TicketType.create("tpirateswg_patio", java.util.Comparator.comparingLong(net.minecraft.world.level.ChunkPos::toLong), 600);

    /** Pede o lugar ao servidor e so segue quando ele estiver pronto: ninguem fica com o jogo parado esperando. */
    private static void ready(ServerPlayer p, ServerLevel l, int x, int z, int r, Runnable then) {
        int cx = x >> 4, cz = z >> 4;
        l.getChunkSource().addRegionTicket(HOLD, new net.minecraft.world.level.ChunkPos(cx, cz), r + 1, new net.minecraft.world.level.ChunkPos(cx, cz));
        var w = new Wait(l, cx, cz, r, l.getGameTime(), then);
        if (loaded(w)) { then.run(); return; }
        FbRoles.tell(p, "Arrumando o lugar. Só um instante.");
        WAITS.add(w);
    }

    private static boolean loaded(Wait w) {
        for (int x = -w.r; x <= w.r; x++) for (int z = -w.r; z <= w.r; z++) if (w.l.getChunkSource().getChunkNow(w.cx + x, w.cz + z) == null) return false;
        return true;
    }

    /** No patio so existe o que a pessoa chamar. */
    static boolean near(double x, double z) { return Math.abs(x - X) < 260 && Math.abs(z - Z - 60) < 320; }

    private static void later(ServerLevel l, int ticks, Runnable what) { LATER.add(new Later(l.getGameTime() + ticks, what)); }

    private static int run(CommandSourceStack source, String order) {
        ServerPlayer p;
        try { p = source.getPlayerOrException(); } catch (com.mojang.brigadier.exceptions.CommandSyntaxException x) { return 0; }
        var l = p.server.overworld();
        var w = order.trim().split(" ");
        String arg = w.length > 1 ? w[1] : "";
        String say = switch (w[0]) {
            case "" -> { enter(p, l); yield "Clique com o botão direito nas placas. /teste traz você de volta aqui e /teste voltar leva para onde você estava."; }
            case "voltar" -> back(p);
            case "ir" -> { remember(p); order(p, "pirates tp " + arg); yield null; }
            case "descida" -> { descend(p, l); yield "Segure para a frente. O canal puxa o barco para dentro. Madeira queima lá embaixo, e a viagem continua sem ela."; }
            case "divindade" -> fight(p, l);
            case "ato" -> act(p, l, arg);
            case "kit" -> kit(p, arg);
            case "bau" -> chest(p, l);
            case "morador" -> { var v = EntityType.VILLAGER.spawn(l, ahead(p), MobSpawnType.COMMAND); if (v != null) v.setYRot(p.getYRot()); yield "Mãos vazias, agachado e pelas costas."; }
            case "reri" -> { FbMoney.pay(p, 100_000, "Pátio de testes"); yield null; }
            case "cair" -> { p.setHealth(1); p.hurt(l.damageSources().magic(), 40); yield null; }
            case "levantar" -> { FbPrison.free(p); FbFall.alive(p, FbPerson.LIVES); p.setHealth(p.getMaxHealth()); yield "Inteiro de novo, com 5 vidas."; }
            case "prender" -> { remember(p); var from = p.position(); order(p, "pirates tp ilha_dos_campos"); arrive(p, from, 0); yield "Aguarde: a guarda está procurando um lugar para a sua cela."; }
            case "chefe" -> { var m = EntityType.RAVAGER.spawn(l, ahead(p), MobSpawnType.COMMAND); if (m != null) { var hp = m.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH); if (hp != null) hp.setBaseValue(220); m.setHealth(220); } yield "Sobreviva. A trilha entra quando ele olhar para você."; }
            case "limpar" -> { int n = 0; for (var x : l.getEntitiesOfClass(LivingEntity.class, new AABB(p.blockPosition()).inflate(90), x -> !(x instanceof ServerPlayer))) { x.discard(); n++; } yield n + " removidos."; }
            case "fruta" -> { var s = FbPowers.loose(p, 1); if (!s.isEmpty()) FbTheft.give(p, s); yield s.isEmpty() ? "Nenhuma fruta livre neste mundo." : "Coma para ganhar o poder."; }
            case "sem_fruta" -> { FbPowers.lose(p); yield "Sem fruta. As teclas numéricas trocam só a mão."; }
            case "ajuda_fruta" -> "Com a fruta ligada, os números usam os golpes. Com ela desligada, voltam a trocar o item da mão.";
            case "navios" -> { order(p, "floodborn navios"); yield null; }
            case "funcao" -> { FbRoles.reset(p); FbArrival.greet(p); yield null; }
            case "jangada" -> { remember(p); var at = l.getSharedSpawnPos(); p.teleportTo(l, at.getX() + .5, at.getY() + 1, at.getZ() + .5, 0, 0); yield "Ande contra a jangada com as mãos vazias."; }
            case "clima" -> { order(p, "pirates clima " + arg + " 10"); yield null; }
            case "hora" -> { l.setDayTime(l.getDayTime() - l.getDayTime() % 24000 + Integer.parseInt(arg)); yield null; }
            case "nuvem" -> { p.getAbilities().mayfly = true; p.getAbilities().flying = true; p.onUpdateAbilities(); p.teleportTo(l, p.getX(), 205, p.getZ(), p.getYRot(), -10); yield "Voe para dentro de uma nuvem."; }
            default -> "Não conheço \"" + order + "\". Use /teste e escolha uma placa.";
        };
        if (say != null) FbRoles.tell(p, say);
        return 1;
    }

    private static void order(ServerPlayer p, String c) { p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(2), c); }
    private static BlockPos ahead(ServerPlayer p) { return BlockPos.containing(p.position().add(p.getLookAngle().multiply(1, 0, 1).normalize().scale(4)).add(0, .2, 0)); }

    // ---- Ida e volta ----------------------------------------------------------------------------------------------------

    private static boolean here(ServerPlayer p) { return Math.abs(p.getX() - X) < 220 && Math.abs(p.getZ() - Z) < 320; }

    private static void remember(ServerPlayer p) {
        if (here(p) || FbPerson.of(p).d.contains("teste_volta")) return;
        FbPerson.of(p).d.put("teste_volta", FbNet.tag("x", p.getX(), "y", p.getY(), "z", p.getZ()));
    }

    private static String back(ServerPlayer p) {
        var t = FbPerson.of(p).d.getCompound("teste_volta");
        if (t.isEmpty()) return "Você ainda não saiu do lugar.";
        FbPerson.of(p).d.remove("teste_volta");
        p.stopRiding();
        p.teleportTo(p.server.overworld(), t.getDouble("x"), t.getDouble("y"), t.getDouble("z"), p.getYRot(), 0);
        return "De volta para onde você estava.";
    }

    private static void enter(ServerPlayer p, ServerLevel l) {
        remember(p);
        p.stopRiding();
        ready(p, l, X, Z, 3, () -> { build(l); p.teleportTo(l, X + .5, Y + 1, Z + 17.5, 180, 0); });
    }

    // ---- O cais ---------------------------------------------------------------------------------------------------------

    private static void put(ServerLevel l, int x, int y, int z, net.minecraft.world.level.block.state.BlockState s) { l.setBlock(new BlockPos(X + x, Y + y, Z + z), s, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE); }

    /** Refeito a cada visita: o que alguem quebrou volta, e placas novas aparecem. */
    private static void build(ServerLevel l) {
        for (int x = -9; x <= 9; x++) for (int z = -23; z <= 21; z++) {
            boolean edge = Math.abs(x) == 9 || z == -23 || z == 21;
            put(l, x, 0, z, (edge ? Blocks.STRIPPED_SPRUCE_LOG : Math.abs(x) <= 1 ? Blocks.DARK_OAK_PLANKS : (x * 5 + z * 3 & 7) == 0 ? Blocks.STRIPPED_OAK_WOOD : Blocks.SPRUCE_PLANKS).defaultBlockState());
            for (int y = 1; y < 6; y++) put(l, x, y, z, Blocks.AIR.defaultBlockState());
            if (edge && (x + z) % 6 == 0) for (int y = -1; y > -12; y--) put(l, x, y, z, Blocks.SPRUCE_LOG.defaultBlockState());
        }
        for (int i = 0; i < STALLS.length; i++) stall(l, STALLS[i], i % 2 == 0 ? -1 : 1, -17 + i / 2 * 9);
        for (int[] c : new int[][]{{-8, 20}, {8, 20}, {-8, -22}, {8, -22}}) { for (int y = 1; y < 4; y++) put(l, c[0], y, c[1], Blocks.SPRUCE_FENCE.defaultBlockState()); put(l, c[0], 4, c[1], Blocks.LANTERN.defaultBlockState()); }
        // Escada para quem cair na agua.
        for (int y = 0; y > -4; y--) put(l, 10, y, 8, Blocks.LADDER.defaultBlockState().setValue(net.minecraft.world.level.block.LadderBlock.FACING, Direction.EAST));
    }

    private static void stall(ServerLevel l, Stall s, int side, int z) {
        int wall = side * 7;
        var face = side < 0 ? Direction.EAST : Direction.WEST;
        for (int d = -3; d <= 3; d++) {
            boolean post = Math.abs(d) == 3;
            for (int y = 1; y <= 4; y++) put(l, wall, y, z + d, (post ? Blocks.STRIPPED_DARK_OAK_LOG : y == 4 ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS).defaultBlockState());
            put(l, wall, 5, z + d, s.roof.defaultBlockState());
            put(l, wall - side, 5, z + d, ((d & 1) == 0 ? s.roof : Blocks.WHITE_WOOL).defaultBlockState());
        }
        sign(l, wall - side, 4, z, face, true, s.name, "", null);
        for (int d : new int[]{-3, 3}) put(l, wall - side, 4, z + d, Blocks.LANTERN.defaultBlockState().setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true));
        for (int i = 0; i < s.plates.length; i++) {
            // Sempre lido da esquerda para a direita por quem olha a barraca.
            int column = i % 3 * 2 - 2;
            sign(l, wall - side, 3 - i / 3, z + (side < 0 ? -column : column), face, false, s.plates[i].title, s.plates[i].line, s.plates[i].order);
        }
    }

    private static void sign(ServerLevel l, int x, int y, int z, Direction face, boolean head, String title, String line, String order) {
        put(l, x, y, z, (head ? Blocks.DARK_OAK_WALL_SIGN : Blocks.SPRUCE_WALL_SIGN).defaultBlockState().setValue(WallSignBlock.FACING, face));
        if (!(l.getBlockEntity(new BlockPos(X + x, Y + y, Z + z)) instanceof SignBlockEntity be)) return;
        var click = order == null ? Style.EMPTY : Style.EMPTY.withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/teste " + order));
        var text = new SignText().setHasGlowingText(true).setColor(head ? net.minecraft.world.item.DyeColor.YELLOW : net.minecraft.world.item.DyeColor.WHITE)
                .setMessage(head ? 1 : 0, Component.literal(title).setStyle(click.withBold(head)))
                .setMessage(head ? 2 : 1, Component.literal(line).setStyle(click.applyFormat(ChatFormatting.GRAY)));
        be.setText(text, true);
        be.setWaxed(true);
        l.sendBlockUpdated(be.getBlockPos(), be.getBlockState(), be.getBlockState(), 3);
    }

    // ---- Cenas ----------------------------------------------------------------------------------------------------------

    private static void descend(ServerPlayer p, ServerLevel l) {
        if (!(l.getChunkSource().getGenerator() instanceof NaturalChunkGenerator g) || g.naturalBiomes().chart() == null) return;
        remember(p);
        var at = SmpVolcanoGate.a0(g.naturalBiomes().chart());
        p.teleportTo(l, at.x, at.y + 1, at.z + 20, 180, 0);
        var boat = new Boat(l, at.x, at.y, at.z + 20);
        boat.setYRot(180);
        l.addFreshEntity(boat);
        p.startRiding(boat, true);
    }

    private static FbDivinity boss(ServerPlayer p, ServerLevel l) { return l.getEntitiesOfClass(FbDivinity.class, new AABB(p.blockPosition()).inflate(160)).stream().findFirst().orElse(null); }

    /** Um piso redondo no mar, com os quatro postos das asas, para lutar sem mexer na prisao do ceu. */
    private static String fight(ServerPlayer p, ServerLevel l) {
        remember(p);
        int cz = Z + ARENA + 60;
        ready(p, l, X, cz, 3, () -> arena(p, l, cz));
        return "Esta luta é só um ensaio: não dá prêmio nem conta para o mundo.";
    }

    private static void arena(ServerPlayer p, ServerLevel l, int cz) {
        for (int x = -46; x <= 46; x++) for (int z = -46; z <= 46; z++) {
            double r = Math.sqrt(x * x + z * z);
            if (r > 45) continue;
            var at = new BlockPos(X + x, Y - 1, cz + z);
            boolean ring = Math.abs(r % 11 - 5) < .8, ray = x == 0 || z == 0;
            l.setBlock(at, (r > 43.5 ? Blocks.DARK_PRISMARINE : ring ? Blocks.PRISMARINE_BRICKS : ray ? Blocks.SEA_LANTERN : (x * 7 + z * 13 & 7) == 0 ? Blocks.CRACKED_DEEPSLATE_TILES : Blocks.DEEPSLATE_TILES).defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            for (int y = 1; y < 5; y++) if (!l.getBlockState(at.above(y)).isAir()) l.setBlock(at.above(y), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
        var heart = new BlockPos(X, Y, cz);
        var glow = new Block[]{Blocks.BLUE_ICE, Blocks.EMERALD_BLOCK, Blocks.AMETHYST_BLOCK, Blocks.MAGMA_BLOCK};
        for (int i = 0; i < 4; i++) {
            var top = FbDivinity.post(heart, i);
            for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) for (int y = heart.getY(); y <= top.getY(); y++) if (Math.max(Math.abs(x), Math.abs(z)) <= 2 - (y - heart.getY()) / 2) l.setBlock(new BlockPos(top.getX() + x, y, top.getZ() + z), (x == 0 && z == 0 && y == top.getY() ? glow[i] : Blocks.PRISMARINE_BRICKS).defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
        p.teleportTo(l, X + .5, Y + .1, cz - 20, 0, -12);
        // Da tempo de o lugar aparecer para quem acabou de ser trazido: a entrada filma o grupo.
        later(l, 50, () -> FbDivinity.trial(l, heart));
    }

    private static String act(ServerPlayer p, ServerLevel l, String name) {
        l = p.serverLevel();
        var b = boss(p, l);
        if (b == null && FbZenith.trying(p.server)) {
            if (name.equals("parar")) { FbZenith.stop(p.server); return "A luta parou."; }
            FbZenith.skip(p, name);
            return null;
        }
        if (b == null) return "Ela não está por perto. Comece a luta primeiro.";
        if (name.equals("parar")) { b.stop(); return "A luta parou."; }
        b.skip(l, name);
        return null;
    }

    private static String kit(ServerPlayer p, String what) {
        String list = switch (what) {
            case "ladrao" -> "tpirateswg:gazua*8 tpirateswg:mascara_de_raposa tpirateswg:cadeado_de_ferro*2 tpirateswg:cadeado_de_diamante minecraft:gold_block*4";
            case "bardo" -> "tpirateswg:violao";
            case "navegador" -> "tpirateswg:triple_logue_pose_salmoura tpirateswg:triple_logue_pose_larimar tpirateswg:triple_logue_pose_heliotropio pirate_maps:pirate_map minecraft:spyglass";
            case "guerreiro" -> "minecraft:netherite_sword minecraft:shield minecraft:bow minecraft:arrow*64 minecraft:cooked_beef*32 minecraft:golden_apple*12 minecraft:netherite_helmet minecraft:netherite_chestplate minecraft:netherite_leggings minecraft:netherite_boots";
            default -> "";
        };
        int n = 0;
        for (var id : list.split(" ")) {
            var q = id.split("\\*");
            var item = BuiltInRegistries.ITEM.getOptional(ResourceLocation.tryParse(q[0]));
            if (item.isEmpty() || q[0].isEmpty()) continue;
            var s = new ItemStack(item.get(), q.length > 1 ? Integer.parseInt(q[1]) : 1);
            var slot = p.getEquipmentSlotForItem(s);
            if (slot.isArmor() && p.getItemBySlot(slot).isEmpty() && s.getItem() instanceof net.minecraft.world.item.ArmorItem) p.setItemSlot(slot, s); else FbTheft.give(p, s);
            n++;
        }
        return n == 0 ? "Não existe esse conjunto." : null;
    }

    private static String chest(ServerPlayer p, ServerLevel l) {
        var at = ahead(p);
        l.setBlockAndUpdate(at, Blocks.CHEST.defaultBlockState());
        if (l.getBlockEntity(at) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity c) for (int i = 0; i < 5; i++) c.setItem(9 + i * 2, new ItemStack(net.minecraft.world.item.Items.EMERALD, 3 + i));
        FbLocks.trial(l, at);
        FbTheft.give(p, new ItemStack(FbItems.PICK.get(), 4));
        return "Segure a gazua e use no baú.";
    }

    /** Espera a ilha carregar e tenta algumas vezes achar chao plano para a cela. */
    /** A viagem termina quando a ilha esta pronta; so entao vale procurar lugar para a cela. */
    private static void arrive(ServerPlayer p, net.minecraft.world.phys.Vec3 from, int n) {
        later(p.serverLevel(), 20, () -> {
            if (p.hasDisconnected()) return;
            if (p.position().distanceTo(from) > 200) jail(p, 0); else if (n < 180) arrive(p, from, n + 1);
        });
    }

    private static void jail(ServerPlayer p, int n) {
        later(p.serverLevel(), 60, () -> {
            if (p.hasDisconnected()) return;
            String why = FbPrison.arrest(p);
            if (why == null) return;
            if (n < 12) jail(p, n + 1); else FbRoles.tell(p, why);
        });
    }
}
