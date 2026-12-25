package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbPixels;
import java.util.List;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.SpriteLoader;
import net.minecraft.client.renderer.texture.TextureAtlas;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Folha no video: as figuras soltas dela ja podem descansar comprimidas. */
@Mixin(TextureAtlas.class)
public class AtlasDoneMixin {
    @Shadow private List<SpriteContents> sprites;

    @Inject(method = "upload", at = @At("TAIL"))
    private void tpirateswg$done(SpriteLoader.Preparations all, CallbackInfo ci) { FbPixels.uploaded(sprites); }
}
