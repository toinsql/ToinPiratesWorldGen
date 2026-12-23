package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Missao achada ou concluida. Porta de entrada para o mostrador de missoes. */
public final class SmpQuestEvent extends PlayerEvent {
    public enum Stage { STARTED, COMPLETED }
    private final String quest;
    private final Stage stage;

    SmpQuestEvent(ServerPlayer player, String quest, Stage stage) { super(player); this.quest = quest; this.stage = stage; }

    public String quest() { return quest; }
    public Stage stage() { return stage; }
}
