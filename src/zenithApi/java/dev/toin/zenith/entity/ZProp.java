package dev.toin.zenith.entity;

public abstract class ZProp extends net.minecraft.world.entity.Entity {
    public ZProp(net.minecraft.world.entity.EntityType<? extends ZProp> type, net.minecraft.world.level.Level level) { super(type, level); }
    public int kind() { throw new AssertionError(); }
}
