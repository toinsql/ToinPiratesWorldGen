package com.com.toin.tpirateswg.tpirateswg.mixin;

import net.minecraft.commands.arguments.selector.options.EntitySelectorOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** "@e[type=item,nbt=...]" transformava cada item solto do mundo em texto, todo tick. Item de outro tipo, ou sem o dado pedido, sai antes. */
@Mixin(EntitySelectorOptions.class)
public class SelectorNbtMixin {
    @Inject(method = "lambda$bootStrap$49", at = @At("HEAD"), cancellable = true, require = 0)
    private static void tpirateswg$quick(CompoundTag want, boolean inverted, Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (!(entity instanceof ItemEntity drop) || !want.contains("Item", Tag.TAG_COMPOUND)) return;
        var item = want.getCompound("Item");
        var stack = drop.getItem();
        boolean no = item.contains("id", Tag.TAG_STRING) && !BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals(item.getString("id"));
        if (!no && item.contains("components", Tag.TAG_COMPOUND)) for (var k : item.getCompound("components").getAllKeys()) {
            var id = ResourceLocation.tryParse(k);
            var type = id == null ? null : BuiltInRegistries.DATA_COMPONENT_TYPE.get(id);
            if (type != null && !stack.has(type)) { no = true; break; }
        }
        if (no) cir.setReturnValue(inverted);
    }
}
