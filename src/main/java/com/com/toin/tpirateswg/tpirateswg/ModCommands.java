package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public class ModCommands {

    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(Commands.literal("logpose").requires(s -> s.hasPermission(2))
                .then(Commands.literal("info").executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    ItemStack stack = player.getMainHandItem();
                    if (!(stack.getItem() instanceof LoguePoseItem)) {
                        player.sendSystemMessage(Component.literal("§cVocê precisa segurar o Log Pose na mão principal!"));
                        return 0;
                    }
                    CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
                    CompoundTag tag = data.copyTag();

                    long[] visited = tag.contains("Visited") ? tag.getLongArray("Visited") : new long[0];

                    player.sendSystemMessage(Component.literal("§e--- Status do Log Pose ---"));
                    var destinations = tag.getList(LoguePoseItem.DESTINATIONS, net.minecraft.nbt.Tag.TAG_COMPOUND);
                    if (destinations.size() > 1) {
                        for (int i = 0; i < destinations.size(); i++) {
                            var target = destinations.getCompound(i);
                            var position = BlockPos.of(target.getLong("Position"));
                            player.sendSystemMessage(Component.literal("Agulha " + (i + 1) + " · X " + position.getX()
                                    + " · Z " + position.getZ() + " · Instabilidade " + target.getInt("Instability") + "/3"));
                        }
                    }

                    if (tag.contains("TargetCellX")) {
                        int targetCx = tag.getInt("TargetCellX");
                        int targetCz = tag.getInt("TargetCellZ");
                        var navigation = new IslandNavigation(player.serverLevel());
                        var targetIsland = navigation.island(targetCx, targetCz);
                        var tracker = stack.get(DataComponents.LODESTONE_TRACKER);
                        var destination = tracker == null ? null : tracker.target().orElse(null);
                        player.sendSystemMessage(Component.literal("Alvo Atual: Célula (" + targetCx + ", " + targetCz + ")"));
                        if (destination != null && destination.dimension().equals(player.level().dimension())) {
                            player.sendSystemMessage(Component.literal("§bCoordenadas do Alvo: X: " + destination.pos().getX()
                                    + " | Z: " + destination.pos().getZ()));
                        } else if (targetIsland != null) {
                            player.sendSystemMessage(Component.literal("§bCentro da ilha: X: " + targetIsland.x()
                                    + " | Z: " + targetIsland.z()));
                        }
                    } else {
                        player.sendSystemMessage(Component.literal("Alvo Atual: Nenhum (Buscando...)"));
                    }

                    if (tag.contains("RechargeStart")) {
                        long startTick = tag.getLong("RechargeStart");
                        long duration = tag.getLong("RechargeDuration");
                        long elapsed = player.level().getGameTime() - startTick;
                        long remainingTicks = duration - elapsed;
                        if (remainingTicks < 0) remainingTicks = 0;
                        long minutos = remainingTicks / 1200;
                        player.sendSystemMessage(Component.literal("Tempo Restante: " + remainingTicks + " ticks (" + minutos + " minutos)"));
                    } else if (tag.contains("RechargeDuration")) {
                        long duration = tag.getLong("RechargeDuration");
                        long minutos = duration / 1200;
                        player.sendSystemMessage(Component.literal("Pausado! Tempo Restante: " + duration + " ticks (" + minutos + " minutos)"));
                    } else {
                        player.sendSystemMessage(Component.literal("Status: Viajando..."));
                    }

                    player.sendSystemMessage(Component.literal("Ilhas já visitadas: " + visited.length));
                    player.sendSystemMessage(Component.literal(" "));

                    // ESCANEAMENTO DE ILHAS PRÓXIMAS
                    int px = player.getBlockX();
                    int pz = player.getBlockZ();
                    var navigation = new IslandNavigation(player.serverLevel());
                    int cellX = Math.floorDiv(px, navigation.cellSize());
                    int cellZ = Math.floorDiv(pz, navigation.cellSize());

                    player.sendSystemMessage(Component.literal("§6--- Ilhas Próximas à sua região ---"));
                    int count = 0;
                    for (int cx = cellX - 3; cx <= cellX + 3; cx++) {
                        for (int cz = cellZ - 3; cz <= cellZ + 3; cz++) {
                            var island = navigation.island(cx, cz);
                            if (island == null) continue;
                            int dist = (int) Math.hypot(px - island.x(), pz - island.z());
                            player.sendSystemMessage(Component.literal("Ilha " + cx + "," + cz + " -> §aX: "
                                    + island.x() + " | Z: " + island.z() + " §f(Dist: " + dist + " blocos)"));
                            count++;
                        }
                    }
                    player.sendSystemMessage(Component.literal("Total detectado: " + count + " ilhas na região."));

                    return 1;
                }))
                .then(Commands.literal("recharge").executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    ItemStack stack = player.getMainHandItem();
                    if (stack.getItem() instanceof LoguePoseItem) {
                        CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
                        CompoundTag tag = data.copyTag();

                        if (tag.contains("RechargeStart") || tag.contains("RechargeDuration")) {
                            tag.putLong("RechargeDuration", 0);
                            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
                            player.sendSystemMessage(Component.literal("§aLog Pose forçado a recarregar totalmente!"));
                        } else {
                            player.sendSystemMessage(Component.literal("O Log Pose não está recarregando no momento."));
                        }
                    }
                    return 1;
                }))
                .then(Commands.literal("clear").executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    ItemStack stack = player.getMainHandItem();
                    if (stack.getItem() instanceof LoguePoseItem) {
                        stack.set(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
                        stack.remove(DataComponents.LODESTONE_TRACKER);
                        player.sendSystemMessage(Component.literal("§cMemória do Log Pose apagada!"));
                    }
                    return 1;
                }))
                // ==========================================
                // NOVO COMANDO: /logpose settime <minutos>
                // ==========================================
                .then(Commands.literal("settime")
                        .then(Commands.argument("minutos", IntegerArgumentType.integer(0))
                                .executes(context -> {
                                    ServerPlayer player = context.getSource().getPlayerOrException();
                                    int minutos = IntegerArgumentType.getInteger(context, "minutos");
                                    ItemStack stack = player.getMainHandItem();

                                    if (stack.getItem() instanceof LoguePoseItem) {
                                        CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
                                        CompoundTag tag = data.copyTag();

                                        long novosTicks = minutos * 1200L;

                                        if (tag.contains("RechargeStart")) {
                                            // Se estiver gravando ativamente, a gente reinicia o cronômetro pra "agora"
                                            // e define a duração para ser exatamente o tempo novo solicitado.
                                            tag.putLong("RechargeStart", player.level().getGameTime());
                                            tag.putLong("RechargeDuration", novosTicks);

                                            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
                                            player.sendSystemMessage(Component.literal("§aTempo restante do Log Pose definido para " + minutos + " minuto(s)."));
                                        } else if (tag.contains("RechargeDuration")) {
                                            // Se estiver pausado, é só trocar a memória do tempo pausado
                                            tag.putLong("RechargeDuration", novosTicks);

                                            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
                                            player.sendSystemMessage(Component.literal("§aTempo do Log Pose pausado definido para " + minutos + " minuto(s)."));
                                        } else {
                                            player.sendSystemMessage(Component.literal("§cO Log Pose não está gravando nenhuma ilha no momento."));
                                        }
                                    } else {
                                        player.sendSystemMessage(Component.literal("§cVocê precisa segurar o Log Pose na mão principal!"));
                                    }
                                    return 1;
                                })
                        )
                )
        );

        // ==========================================
        // COMANDOS /pirates studio / gui E /tpirates studio / gui
        // ==========================================
        dispatcher.register(Commands.literal("pirates")
                .then(studioCommand())
                .then(Commands.literal("gui").requires(s -> s.hasPermission(2)).executes(ModCommands::openGui))
                // ==========================================
                // /pirates spawn <structure_id>
                // Spawns any vanilla or modded structure at your location with NO restrictions
                // Example: /pirates spawn dungeons_arise:undead_pirate_ship
                // ==========================================
                .then(Commands.literal("spawn").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("structure", StringArgumentType.greedyString())
                                .executes(context -> {
                                    String structId = StringArgumentType.getString(context, "structure");
                                    return spawnStructureCommand(context.getSource(), structId);
                                })
                        )
                )
                .then(Commands.literal("tp")
                        .requires(s -> s.hasPermission(2))
                        .then(Commands.argument("destino", StringArgumentType.word())
                                .executes(context -> tpDestination(context.getSource(), StringArgumentType.getString(context, "destino")))))
                .then(SmpPrepare.command())
                .then(Commands.literal("diario").executes(context -> diary(context.getSource())))
                .then(Commands.literal("tesouro").requires(s -> s.hasPermission(2)).executes(context -> treasure(context.getSource())))
                .then(Commands.literal("clima").requires(s -> s.hasPermission(2))
                        .executes(context -> {
                            var at = context.getSource().getPosition();
                            var text = SmpClimate.report(context.getSource().getLevel(), at.x, at.z);
                            context.getSource().sendSuccess(() -> Component.literal(text), false);
                            return 1;
                        })
                        .then(Commands.argument("tempo", StringArgumentType.word())
                                .suggests((c, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(java.util.Arrays.stream(SmpClimate.Kind.values()).map(k -> k.name().toLowerCase(java.util.Locale.ROOT)), b))
                                .executes(context -> climate(context.getSource(), StringArgumentType.getString(context, "tempo"), 5))
                                .then(Commands.argument("minutos", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 120))
                                        .executes(context -> climate(context.getSource(), StringArgumentType.getString(context, "tempo"), com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(context, "minutos"))))))
                .then(Commands.literal("angel")
                        .then(Commands.literal("status").executes(context -> angelStatus(context.getSource())))
                        .then(Commands.literal("locate").requires(s -> s.hasPermission(2)).executes(context -> angelLocate(context.getSource())))
                        .then(Commands.literal("reset").requires(s -> s.hasPermission(2)).executes(context -> {
                            SmpAngelPieces.Data.get(context.getSource().getLevel()).resetAll();
                            context.getSource().sendSuccess(() -> Component.literal("§eEstado das 4 Angel Pieces e da Bênção Celestial resetado."), true);
                            return 1;
                        }))
                        .then(Commands.literal("recover").requires(s -> s.hasPermission(2))
                                .then(Commands.argument("peca", StringArgumentType.word())
                                        .executes(context -> angelRecover(context.getSource(), StringArgumentType.getString(context, "peca"))))))
        );

        dispatcher.register(Commands.literal("tpirates").requires(s -> s.hasPermission(2))
                .then(studioCommand())
                .then(Commands.literal("gui").executes(ModCommands::openGui))
        );
    }

    /** Abre o diario de bordo na ilha onde o jogador esta: motivo, desafio e pista do tesouro. */
    private static int diary(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        var player = source.getPlayerOrException();
        if (player.serverLevel().getChunkSource().getGenerator() instanceof NaturalChunkGenerator g && g.naturalBiomes().chart() != null
                && SmpCartography.openDiary(player, g, g.naturalBiomes().layout().cellAt(player.getBlockX(), player.getBlockZ()))) return 1;
        source.sendFailure(Component.literal("O diário só abre em uma ilha."));
        return 0;
    }

    /** Muda o tempo so em volta de quem pediu. */
    private static int climate(CommandSourceStack source, String name, int minutes) {
        SmpClimate.Kind kind;
        try { kind = SmpClimate.kind(name); } catch (IllegalArgumentException e) { source.sendFailure(Component.literal("Tempo desconhecido: " + name)); return 0; }
        var at = net.minecraft.core.BlockPos.containing(source.getPosition());
        SmpClimate.force(source.getServer().overworld(), kind, at.getX(), at.getZ(), 700, minutes * 1200);
        source.sendSuccess(() -> Component.literal("Tempo daqui por " + minutes + " min: " + name), true);
        return 1;
    }

    private static int treasure(CommandSourceStack source) {
        var pos = net.minecraft.core.BlockPos.containing(source.getPosition());
        var spot = SmpTreasures.locate(source.getLevel(), pos.getX(), pos.getZ());
        if (spot.isEmpty()) { source.sendFailure(Component.literal("Esta ilha não guarda tesouro.")); return 0; }
        var chunk = source.getLevel().getChunkSource().getChunkNow(spot.get().getX() >> 4, spot.get().getZ() >> 4);
        var chest = chunk == null ? null : SmpTreasures.find(chunk);
        var at = chest == null ? spot.get() : chest;
        source.sendSuccess(() -> Component.literal("Tesouro em " + at.getX() + " " + (chest == null ? "~" : at.getY()) + " " + at.getZ()), false);
        return 1;
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> studioCommand() {
        return Commands.literal("studio").requires(s -> s.hasPermission(2))
                .executes(ModCommands::openStudio)
                .then(Commands.literal("gui").executes(ModCommands::openGui))
                .then(Commands.literal("livro")
                        .then(Commands.argument("bioma", StringArgumentType.greedyString())
                                .suggests((context, builder) -> {
                                    var player = context.getSource().getPlayer();
                                    if (player == null) return builder.buildFuture();
                                    var folder = StudioTransfers.draftFolder(player);
                                    if (!java.nio.file.Files.isDirectory(folder)) return builder.buildFuture();
                                    try (var files = java.nio.file.Files.list(folder)) {
                                        return net.minecraft.commands.SharedSuggestionProvider.suggest(
                                                files.map(path -> path.getFileName().toString())
                                                        .filter(name -> name.endsWith(".json"))
                                                        .map(name -> name.substring(0, name.length() - 5).replace('+', ':')), builder);
                                    } catch (java.io.IOException error) {
                                        return builder.buildFuture();
                                    }
                                })
                                .executes(context -> {
                                    var player = context.getSource().getPlayerOrException();
                                    try {
                                        StudioTransfers.recover(player, StringArgumentType.getString(context, "bioma"));
                                        context.getSource().sendSuccess(() -> Component.literal("Livro entregue no Minecraft."), false);
                                        return 1;
                                    } catch (java.io.IOException | RuntimeException error) {
                                        context.getSource().sendFailure(Component.literal(
                                                error.getMessage() == null ? "Não foi possível recuperar o rascunho." : error.getMessage()));
                                        return 0;
                                    }
                                })));
    }

    private static int openGui(com.mojang.brigadier.context.CommandContext<CommandSourceStack> context)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        return openStudioScreen(context.getSource().getPlayerOrException(), StudioTransfers.OPEN_GUI);
    }

    private static int openStudio(com.mojang.brigadier.context.CommandContext<CommandSourceStack> context) {
        var player = context.getSource().getPlayer();
        if (player != null) return openStudioScreen(player, StudioTransfers.OPEN_WEB);
        StudioHttpServer.startServer();
        context.getSource().sendSuccess(() -> Component.literal(StudioHttpServer.url()), false);
        return 1;
    }

    private static int openStudioScreen(ServerPlayer player, long screen) {
        if (StudioTransfers.openFor(player, screen)) return 1;
        player.sendSystemMessage(Component.literal("Atualize o Pirate Studio no cliente para abrir o editor."));
        return 0;
    }

    // ==========================================
    // /pirates spawn <structure_id>
    // Spawns any vanilla or modded structure at player position with NO restrictions
    // ==========================================
    private static int spawnStructureCommand(CommandSourceStack source, String structureId) {
        try {
            ServerPlayer player = source.getPlayerOrException();
            ServerLevel level = source.getLevel();

            ResourceLocation rl = ResourceLocation.tryParse(structureId);
            if (rl == null) {
                source.sendFailure(Component.literal("§cID de estrutura inválido: " + structureId));
                return 0;
            }

            var templateOpt = level.getStructureManager().get(rl);
            if (templateOpt.isEmpty()) {
                source.sendFailure(Component.literal("§cEstrutura não encontrada: " + structureId + "\n§7Verifique se o mod está instalado e o ID está correto."));
                return 0;
            }

            StructureTemplate template = templateOpt.get();
            BlockPos pos = player.blockPosition();

            // Find the surface Y at the player's position
            int surfaceY = pos.getY();
            for (int y = pos.getY(); y > level.getMinBuildHeight(); y--) {
                if (!level.getBlockState(new BlockPos(pos.getX(), y, pos.getZ())).isAir()) {
                    surfaceY = y + 1;
                    break;
                }
            }

            BlockPos placePos = new BlockPos(pos.getX(), surfaceY, pos.getZ());
            StructurePlaceSettings settings = new StructurePlaceSettings()
                    .setRotation(Rotation.NONE)
                    .setMirror(Mirror.NONE)
                    .setIgnoreEntities(false);

            template.placeInWorld(level, placePos, placePos, settings, level.getRandom(), net.minecraft.world.level.block.Block.UPDATE_CLIENTS);

            source.sendSuccess(() -> Component.literal("§a✔ Estrutura '§e" + structureId + "§a' colocada em §f" + placePos.getX() + ", " + placePos.getY() + ", " + placePos.getZ()), true);
            return 1;
        } catch (Exception e) {
            source.sendFailure(Component.literal("§cErro ao invocar estrutura: " + e.getMessage()));
            return 0;
        }
    }

    private static int tpDestination(CommandSourceStack source, String dest) {
        try {
            ServerPlayer player = source.getPlayerOrException();
            ServerLevel level = source.getServer().overworld();
            if (!(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator gen) || gen.naturalBiomes().chart() == null) {
                source.sendFailure(Component.literal("§cComando disponível apenas no preset SMP."));
                return 0;
            }
            var chart = gen.naturalBiomes().chart();
            String key = dest.toLowerCase(java.util.Locale.ROOT);
            int tx, ty, tz;
            switch (key) {
                case "vulcao", "ilha_do_vulcao" -> { tx = chart.volcanoX; ty = 135; tz = chart.volcanoZ; }
                case "cachoeira", "ilha_da_cachoeira" -> { tx = chart.waterfallX; ty = 95; tz = chart.waterfallZ; }
                case "pilares", "jatos" -> { var at = FbJets.spot(level); tx = at.getX() + 45; ty = 70; tz = at.getZ() + 60; }
                case "inferno", "rio", "luxuria", "anel_luxuria" -> { tx = chart.hellEntryX; ty = 0; tz = SmpVolcanoGate.riverStartZ(chart) - 60; }
                case "flegetonte", "anel_flegetonte" -> { tx = chart.hellCoreX + 120; ty = 85; tz = chart.hellCoreZ + SmpAtlas.HELL_RING * 3 + 600; }
                case "cemiterio", "anel_cemiterio" -> { tx = chart.hellCoreX + 120; ty = 85; tz = chart.hellCoreZ + SmpAtlas.HELL_RING * 2 + 600; }
                case "limbo", "anel_limbo" -> { tx = chart.hellCoreX + 120; ty = 85; tz = chart.hellCoreZ + SmpAtlas.HELL_RING + 600; }
                case "ignis" -> { tx = chart.hellCoreX; ty = 66 + SmpSkyHell.ARENA_FLOOR; tz = chart.hellCoreZ + 26; }
                case "nucleo", "trono_do_nucleo" -> { tx = chart.hellCoreX; ty = 67; tz = chart.hellCoreZ + 70; }
                case "ceu", "porto_celeste" -> { tx = chart.portoCelesteX; ty = 152; tz = chart.portoCelesteZ; }
                default -> {
                    String mapped = switch (key) {
                        case "lua" -> "ilha_da_lua";
                        case "baleias" -> "ilha_das_baleias_voadoras";
                        case "afrodite" -> "ilha_do_deus_de_afrodite";
                        case "prisao" -> "prisao_da_divindade";
                        default -> key;
                    };
                    var site = chart.findSite(mapped);
                    // "japao", "real dominada" ou "campos" tambem servem.
                    String bare = mapped.trim().replace(' ', '_').replaceFirst("^(ilha|bioma)_(d[aeo]s?_)?", "");
                    if (site == null) site = chart.sites().filter(s -> s.definition().id().replaceFirst("^(ilha|bioma)_(d[aeo]s?_)?", "").equals(bare)).findFirst()
                            .or(() -> chart.sites().filter(s -> bare.length() > 2 && s.definition().id().replace("_", "").contains(bare.replace("_", ""))).findFirst()).orElse(null);
                    if (site == null) {
                        source.sendFailure(Component.literal("§cDestino desconhecido: " + dest));
                        return 0;
                    }
                    tx = site.island().x();
                    tz = site.island().z();
                    ty = chart.atlas.realm(tx) == SmpAtlas.SKY ? 156 : 85;
                }
            }
            if (SmpHell.active(gen.naturalBiomes(), tx) && !key.contains("nucleo") && !key.equals("ignis")) {
                // Margem firme mais proxima, sob o teto: nunca dentro da rocha nem na lava.
                int bx = tx, bz = tz, by = 62;
                for (int r = 0; r <= 320 && by < 64; r += 8) for (int a = 0; a < 24 && by < 64; a++) {
                    bx = tx + (int) (r * Math.cos(a * Math.PI / 12));
                    bz = tz + (int) (r * Math.sin(a * Math.PI / 12));
                    by = SmpVolcanoGate.inHellGorge(chart, bx, bz) ? 62 : SmpHell.floor(gen.naturalBiomes(), bx, bz);
                    for (int[] s : new int[][]{{2, 0}, {-2, 0}, {0, 2}, {0, -2}})
                        if (by >= 64 && Math.abs(SmpHell.floor(gen.naturalBiomes(), bx + s[0], bz + s[1]) - by) > 2) by = 62;
                    // Longe dos moradores: nenhuma estrutura no ponto nem a 32 blocos (fosseis nao contam).
                    for (int[] s : new int[][]{{0, 0}, {32, 0}, {-32, 0}, {0, 32}, {0, -32}})
                        if (by >= 64 && level.structureManager().getAllStructuresAt(new net.minecraft.core.BlockPos(bx + s[0], by, bz + s[1])).keySet().stream()
                                .anyMatch(st -> !(st instanceof net.minecraft.world.level.levelgen.structure.structures.NetherFossilStructure))) by = 62;
                }
                tx = bx; tz = bz; ty = by + 1;
            }
            final int fx = tx, fy = ty, fz = tz;
            boolean open = !SmpHell.active(gen.naturalBiomes(), tx) && !key.contains("vulcao");
            SmpForesight.travel(player, level, fx, fz, () -> {
                // Na superficie os pes vao para o chao que existe de verdade, nunca para dentro do morro.
                int feet = open ? level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, fx, fz) : fy;
                player.teleportTo(level, fx + 0.5, feet <= level.getMinBuildHeight() + 1 ? fy : feet, fz + 0.5, player.getYRot(), player.getXRot());
            });
            source.sendSuccess(() -> Component.literal("§aTeleportado para §e" + dest + " §f(" + fx + ", " + fy + ", " + fz + ")"), false);
            return 1;
        } catch (Exception e) {
            source.sendFailure(Component.literal("§cErro no teleporte: " + e.getMessage()));
            return 0;
        }
    }

    private static int angelStatus(CommandSourceStack source) {
        var data = SmpAngelPieces.Data.get(source.getLevel());
        source.sendSuccess(() -> Component.literal("§6=== Status das 4 Angel Pieces (" + data.socketedCount() + "/4 encaixadas) ==="), false);
        for (var p : SmpAngelPieces.Piece.values()) {
            source.sendSuccess(() -> Component.literal("§e• " + p.label + " §7(" + p.origin + ") → §b" + data.status(p)), false);
        }
        source.sendSuccess(() -> Component.literal(data.isCelestialBlessingActive()
                ? "§6✦ BÊNÇÃO CELESTIAL ATIVADA! §aA Prisão da Divindade foi liberta."
                : "§7Prisão da Divindade aguardando as 4 peças nos pedestais."), false);
        return 1;
    }

    private static int angelLocate(CommandSourceStack source) {
        var level = source.getServer().overworld();
        source.sendSuccess(() -> Component.literal("§6=== Santuários das 4 Angel Pieces ==="), false);
        for (var p : SmpAngelPieces.Piece.values()) {
            var pos = SmpAngelPieces.locate(level, p);
            String coords = pos == null ? "indisponível" : (pos.getX() + ", " + pos.getY() + ", " + pos.getZ());
            source.sendSuccess(() -> Component.literal("§e• " + p.label + " §f→ " + coords), false);
        }
        return 1;
    }

    private static int angelRecover(CommandSourceStack source, String id) {
        var piece = SmpAngelPieces.Piece.byId(id);
        if (piece == null) {
            source.sendFailure(Component.literal("§cPeça inválida. Use: silencio, ruina, ascensao ou cinzas."));
            return 0;
        }
        var data = SmpAngelPieces.Data.get(source.getLevel());
        data.markReturned(piece);
        if (source.getPlayer() != null) {
            source.getPlayer().getInventory().add(new ItemStack(piece.item()));
            data.markClaimed(piece, "recuperada por " + source.getPlayer().getGameProfile().getName());
        }
        source.sendSuccess(() -> Component.literal("§aAngel Piece §e" + piece.label + " §arecuperada com auditoria."), true);
        return 1;
    }
}
