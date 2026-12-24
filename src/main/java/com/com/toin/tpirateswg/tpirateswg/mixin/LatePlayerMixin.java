package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbDisk;
import java.io.File;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.PlayerDataStorage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** O mesmo para o arquivo do jogador. */
@Mixin(PlayerDataStorage.class)
public abstract class LatePlayerMixin {
    @Shadow @Final private File playerDir;

    @Inject(method = "save", at = @At("HEAD"), cancellable = true)
    private void tpirateswg$later(Player player, CallbackInfo ci) {
        var folder = playerDir.toPath(); var id = player.getStringUUID();
        if (!FbDisk.later(player.saveWithoutId(new CompoundTag()), folder, id + "-", folder.resolve(id + ".dat"), folder.resolve(id + ".dat_old"))) return;
        net.neoforged.neoforge.event.EventHooks.firePlayerSavingEvent(player, playerDir, id);
        ci.cancel();
    }

    @Inject(method = "load(Lnet/minecraft/world/entity/player/Player;Ljava/lang/String;)Ljava/util/Optional;", at = @At("HEAD"))
    private void tpirateswg$drain(CallbackInfoReturnable<?> cir) { FbDisk.drain(); }
}
