package com.chevron.mod.registry;

import com.chevron.mod.Chevron;
import com.chevron.mod.entity.MalpEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, Chevron.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<MalpEntity>> MALP =
            ENTITY_TYPES.register("malp", () -> EntityType.Builder
                    .of(MalpEntity::new, MobCategory.CREATURE)
                    .sized(1.6F, 1.1F)
                    .clientTrackingRange(8)
                    .build("chevron:malp"));

    private ModEntities() {
    }
}
