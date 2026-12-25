package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Arrays;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** /floodborn: o que a administracao pode devolver ou ajustar para alguem. */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class FbCommands {
    private interface Act { String run(ServerPlayer p, CommandContext<CommandSourceStack> c) throws CommandSyntaxException; }

    private FbCommands() {}

    private static RequiredArgumentBuilder<CommandSourceStack, ?> who() { return Commands.argument("jogador", EntityArgument.player()); }

    private static com.mojang.brigadier.Command<CommandSourceStack> does(Act act) {
        return c -> {
            var p = EntityArgument.getPlayer(c, "jogador");
            String out = act.run(p, c);
            c.getSource().sendSuccess(() -> Component.literal(p.getGameProfile().getName() + ": " + out), true);
            return 1;
        };
    }

    @SubscribeEvent static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("floodborn").requires(s -> s.hasPermission(2))
                .then(Commands.literal("reviver").then(who().executes(does((p, c) -> { FbPrison.free(p); FbFall.alive(p, FbPerson.LIVES); return "de volta, com 5 vidas."; }))))
                .then(Commands.literal("funcao").then(who().executes(does((p, c) -> { FbRoles.reset(p); return "pode escolher as funções de novo."; }))))
                .then(Commands.literal("senha").then(who().executes(does((p, c) -> FbLogin.clear(p) ? "vai criar uma senha nova na próxima entrada." : "não tinha senha."))))
                .then(Commands.literal("soltar").then(who().executes(does((p, c) -> FbPrison.free(p) ? "solto da prisão." : "não estava preso."))))
                .then(Commands.literal("recompensa").then(who().then(Commands.argument("valor", LongArgumentType.longArg(0)).executes(does((p, c) -> { long n = LongArgumentType.getLong(c, "valor"); FbBounty.set(p, n); return "recompensa de " + FbMoney.text(n) + "."; })))))
                .then(Commands.literal("reri").then(who().then(Commands.argument("valor", LongArgumentType.longArg(1, 100_000_000)).executes(does((p, c) -> { long n = LongArgumentType.getLong(c, "valor"); FbMoney.pay(p, n, "Presente do mar"); return "recebeu " + FbMoney.text(n) + "."; })))))
                .then(Commands.literal("telas").executes(c -> { c.getSource().sendSuccess(() -> Component.literal(FbKings.said(c.getSource().getServer())), false); return 1; })
                        .then(Commands.literal("jogo").executes(c -> { FbKings.ingame(c.getSource().getServer(), true); c.getSource().sendSuccess(() -> Component.literal(FbKings.said(c.getSource().getServer())), true); return 1; }))
                        .then(Commands.literal("gravadas").executes(c -> { FbKings.ingame(c.getSource().getServer(), false); c.getSource().sendSuccess(() -> Component.literal(FbKings.said(c.getSource().getServer())), true); return 1; })))
                .then(Commands.literal("navios").executes(c -> { FbOwnShips.open(c.getSource().getPlayerOrException(), "", ""); return 1; }))
                .then(Commands.literal("frutas").executes(c -> {
                    var all = FbPowers.owned(c.getSource().getServer());
                    c.getSource().sendSuccess(() -> Component.literal(all.isEmpty() ? "Nenhuma fruta tem dono." : "Frutas com dono: " + String.join(", ", all)), false);
                    return all.size();
                }).then(Commands.literal("liberar").then(Commands.argument("fruta", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(FbPowers.owned(c.getSource().getServer()), b))
                        .executes(c -> {
                            String kind = StringArgumentType.getString(c, "fruta");
                            boolean ok = FbPowers.release(c.getSource().getServer(), kind);
                            c.getSource().sendSuccess(() -> Component.literal(ok ? "A fruta " + kind + " voltou para o mundo." : "Essa fruta não tem dono."), true);
                            return ok ? 1 : 0;
                        }))))
                .then(Commands.literal("caminho").then(who().then(Commands.argument("caminho", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(FbPerson.Path.values()).map(FbPerson.Path::key), b))
                        .then(Commands.argument("valor", DoubleArgumentType.doubleArg(-10_000, 10_000)).executes(does((p, c) -> {
                            for (var path : FbPerson.Path.values()) if (path.key().equals(StringArgumentType.getString(c, "caminho"))) { FbHorizon.add(p, path, DoubleArgumentType.getDouble(c, "valor")); return path.label + ", agora " + FbPerson.of(p).title().label + "."; }
                            return "caminho desconhecido.";
                        })))))));
    }
}
