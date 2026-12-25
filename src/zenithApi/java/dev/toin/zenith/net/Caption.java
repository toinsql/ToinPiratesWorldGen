package dev.toin.zenith.net;

import net.minecraft.network.chat.Component;

public record Caption(Kind kind, Component text, Component more, int color, int life, int have, int of) implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public enum Kind { SAY, GOAL, CHAPTER, ERA }
    public static java.util.function.Consumer<Caption> handler;
    @Override public Type<Caption> type() { throw new AssertionError(); }
}
