package com.com.toin.tpirateswg.tpirateswg.mixin;

import it.unimi.dsi.fastutil.longs.LongPredicate;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Guardar uma entidade pode carregar um chunk vizinho, e isso mexe na lista que o jogo esta percorrendo: o servidor caia
 * ao se afastar de um porto cheio de navios. Aqui a volta e feita sobre uma copia.
 */
@Mixin(PersistentEntitySectionManager.class)
public class EntityUnloadMixin {
    @Redirect(method = "processUnloads", at = @At(value = "INVOKE", target = "Lit/unimi/dsi/fastutil/longs/LongSet;removeIf(Lit/unimi/dsi/fastutil/longs/LongPredicate;)Z"))
    private boolean tpirateswg$copy(LongSet set, LongPredicate done) {
        boolean any = false;
        for (long at : set.toLongArray()) if (set.contains(at) && done.test(at)) any |= set.remove(at);
        return any;
    }
}
