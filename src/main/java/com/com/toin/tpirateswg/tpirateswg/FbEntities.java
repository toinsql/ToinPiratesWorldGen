package com.com.toin.tpirateswg.tpirateswg;

import java.util.function.Supplier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

/** Entidades do FLOODBORN. */
final class FbEntities {
    static final Supplier<EntityType<FbBody>> BODY = ModRegistries.ENTITIES.register("corpo",
            () -> EntityType.Builder.<FbBody>of(FbBody::new, MobCategory.MISC).sized(.9f, .5f).clientTrackingRange(10).fireImmune().build("corpo"));
    static final Supplier<EntityType<FbGuard>> GUARD = ModRegistries.ENTITIES.register("guarda",
            () -> EntityType.Builder.<FbGuard>of(FbGuard::new, MobCategory.MISC).sized(.6f, 1.95f).clientTrackingRange(10).build("guarda"));

    static final Supplier<EntityType<FbDivinity>> DIVINITY = ModRegistries.ENTITIES.register("divindade",
            () -> EntityType.Builder.<FbDivinity>of(FbDivinity::new, MobCategory.MISC).sized(5.4f, 15.5f).eyeHeight(13).clientTrackingRange(16).updateInterval(1).fireImmune().build("divindade"));

    static final Supplier<EntityType<FbSeal>> SEAL = ModRegistries.ENTITIES.register("selo_da_divindade",
            () -> EntityType.Builder.<FbSeal>of(FbSeal::new, MobCategory.MISC).sized(2.4f, 3.4f).clientTrackingRange(16).updateInterval(1).fireImmune().noSave().build("selo_da_divindade"));

    private FbEntities() {}

    static void init() {}
    static void attributes(EntityAttributeCreationEvent event) {
        event.put(BODY.get(), FbBody.attributes().build());
        event.put(GUARD.get(), FbGuard.attributes().build());
        event.put(DIVINITY.get(), FbDivinity.attributes().build());
    }
}
