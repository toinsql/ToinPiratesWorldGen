package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbDisk;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** O servidor nao espera o disco confirmar o level.dat. */
@Mixin(LevelStorageSource.LevelStorageAccess.class)
public abstract class LateSaveMixin {
    @Shadow @Final LevelStorageSource.LevelDirectory levelDirectory;

    @Inject(method = "saveLevelData", at = @At("HEAD"), cancellable = true)
    private void tpirateswg$later(CompoundTag tag, CallbackInfo ci) {
        if (FbDisk.later(tag, levelDirectory.path(), "level", levelDirectory.dataFile(), levelDirectory.oldDataFile())) ci.cancel();
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void tpirateswg$drain(CallbackInfo ci) { FbDisk.drain(); }
}
