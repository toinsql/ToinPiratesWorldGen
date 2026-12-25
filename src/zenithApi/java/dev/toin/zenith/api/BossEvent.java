package dev.toin.zenith.api;

import dev.toin.zenith.entity.ZBoss;

public class BossEvent extends net.neoforged.bus.api.Event {
    public enum Moment { AWAKEN, PHASE, LEAVE, DEFEATED, WINGS, WINGS_FALLEN, SEALS, SEALS_BROKEN, SEALS_LOST, FURY, CHAINS, DRAGON_FREE, STAR, STAR_BROKEN, STAR_LOST, HEART, LAST_TOUCH, LAST_TOUCH_LOST, NEW_ERA }
    public final ZBoss boss;
    public final Moment moment;
    public BossEvent(ZBoss boss, Moment moment) { this.boss = boss; this.moment = moment; }
}
