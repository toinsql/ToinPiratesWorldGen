package com.com.toin.tpirateswg.tpirateswg;

import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import net.minecraft.client.Minecraft;

final class SmpHullClient {
    static void apply(SmpHullSync jump) {
        var level = Minecraft.getInstance().level;
        if (level == null || !Double.isFinite(jump.x()) || !Double.isFinite(jump.y()) || !Double.isFinite(jump.z())) return;
        var container = SubLevelContainer.getContainer(level);
        if (container == null || !(container.getSubLevel(jump.id()) instanceof ClientSubLevel ship) || ship.isRemoved()) return;
        var interpolation = ship.getInterpolator();
        // The normal delay is useful for waves, but replaying pre-jump samples drags riders twice.
        synchronized (interpolation.buffer) {
            interpolation.buffer.clear();
            var pose = ship.logicalPose();
            pose.position().set(jump.x(), jump.y(), jump.z());
            interpolation.setFirstPoses(pose, pose);
            ship.updateLastPose();
            ship.forceUpdateBounds();
        }
    }
}
