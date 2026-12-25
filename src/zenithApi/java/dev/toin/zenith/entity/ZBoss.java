package dev.toin.zenith.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public abstract class ZBoss extends net.minecraft.world.entity.monster.Monster {
    public final dev.toin.zenith.rig.Animator animator = null;
    protected ZBoss(EntityType<? extends ZBoss> type, Level level) { super(type, level); }
    public int phase() { throw new AssertionError(); }
    public boolean dormant() { throw new AssertionError(); }
    public boolean isCopy() { throw new AssertionError(); }
    public void forceAttack(String a) { throw new AssertionError(); }
}
