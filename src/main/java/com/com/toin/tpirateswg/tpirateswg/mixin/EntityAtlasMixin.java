package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbAtlas;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.sources.DirectoryLister;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A folha de figuras dos blocos nao leva mais a pele de todos os bichos de todos os mods. */
@Mixin(DirectoryLister.class)
public class EntityAtlasMixin {
    @Shadow @Final private String sourcePath;
    @Shadow @Final private String idPrefix;

    @Inject(method = "run", at = @At("HEAD"), cancellable = true)
    private void tpirateswg$few(ResourceManager from, SpriteSource.Output out, CallbackInfo ci) { if (FbAtlas.entities(sourcePath, idPrefix, from, out)) ci.cancel(); }
}
