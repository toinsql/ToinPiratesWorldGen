package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Efeitos proprios. */
final class FbEffects {
    static final DeferredRegister<MobEffect> TYPES = DeferredRegister.create(Registries.MOB_EFFECT, tpirateswg.MODID);
    /** Cancao de guerra do bardo: +50% de velocidade aqui; o dano sobe no golpe, em FbRoles. */
    static final DeferredHolder<MobEffect, MobEffect> WAR_SONG = TYPES.register("cancao_de_guerra", () -> new Plain(0xF2B84B)
            .addAttributeModifier(Attributes.MOVEMENT_SPEED, ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "cancao"), .5, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    /** Assombrado por um fantasma. */
    static final DeferredHolder<MobEffect, MobEffect> HAUNTED = TYPES.register("assombro", () -> new Plain(0x7FD6E8));

    private FbEffects() {}

    private static final class Plain extends MobEffect { Plain(int color) { super(color == 0x7FD6E8 ? MobEffectCategory.HARMFUL : MobEffectCategory.BENEFICIAL, color); } }
}
