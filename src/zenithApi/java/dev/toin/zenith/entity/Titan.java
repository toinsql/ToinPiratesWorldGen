package dev.toin.zenith.entity;

public class Titan extends ZBoss {
    public Titan(net.minecraft.world.entity.EntityType<? extends Titan> type, net.minecraft.world.level.Level level) { super(type, level); }
    public boolean open() { throw new AssertionError(); }
    public boolean dawn() { throw new AssertionError(); }
    public boolean untouchable() { throw new AssertionError(); }
}
