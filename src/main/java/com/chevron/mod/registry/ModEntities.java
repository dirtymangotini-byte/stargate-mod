package com.chevron.mod.registry;

import com.chevron.mod.Chevron;
import com.chevron.mod.entity.AsgardEntity;
import com.chevron.mod.entity.BulletEntity;
import com.chevron.mod.entity.FirstPrimeEntity;
import com.chevron.mod.entity.GrenadeEntity;
import com.chevron.mod.entity.JaffaEntity;
import com.chevron.mod.entity.MalpEntity;
import com.chevron.mod.entity.OriPriorEntity;
import com.chevron.mod.entity.ReplicatorEntity;
import com.chevron.mod.entity.ShipEntity;
import com.chevron.mod.entity.SystemLordEntity;
import com.chevron.mod.entity.TokraEntity;
import com.chevron.mod.entity.WraithEntity;
import com.chevron.mod.entity.WraithQueenEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, Chevron.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<GrenadeEntity>> GRENADE =
            ENTITY_TYPES.register("grenade", () -> EntityType.Builder
                    .<GrenadeEntity>of(GrenadeEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("chevron:grenade"));

    public static final DeferredHolder<EntityType<?>, EntityType<MalpEntity>> MALP =
            ENTITY_TYPES.register("malp", () -> EntityType.Builder
                    .of(MalpEntity::new, MobCategory.CREATURE)
                    .sized(1.6F, 1.1F)
                    .clientTrackingRange(8)
                    .build("chevron:malp"));

    public static final DeferredHolder<EntityType<?>, EntityType<JaffaEntity>> JAFFA =
            ENTITY_TYPES.register("jaffa", () -> EntityType.Builder
                    .of(JaffaEntity::new, MobCategory.MONSTER)
                    .sized(0.7F, 1.95F)
                    .clientTrackingRange(8)
                    .build("chevron:jaffa"));

    public static final DeferredHolder<EntityType<?>, EntityType<FirstPrimeEntity>> FIRST_PRIME =
            ENTITY_TYPES.register("first_prime", () -> EntityType.Builder
                    .of(FirstPrimeEntity::new, MobCategory.MONSTER)
                    .sized(0.75F, 2.0F)
                    .clientTrackingRange(8)
                    .build("chevron:first_prime"));

    public static final DeferredHolder<EntityType<?>, EntityType<SystemLordEntity>> SYSTEM_LORD =
            ENTITY_TYPES.register("system_lord", () -> EntityType.Builder
                    .of(SystemLordEntity::new, MobCategory.MONSTER)
                    .sized(0.8F, 2.1F)
                    .clientTrackingRange(10)
                    .build("chevron:system_lord"));

    public static final DeferredHolder<EntityType<?>, EntityType<AsgardEntity>> ASGARD =
            ENTITY_TYPES.register("asgard", () -> EntityType.Builder
                    .of(AsgardEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.5F)
                    .clientTrackingRange(8)
                    .build("chevron:asgard"));

    public static final DeferredHolder<EntityType<?>, EntityType<OriPriorEntity>> ORI_PRIOR =
            ENTITY_TYPES.register("ori_prior", () -> EntityType.Builder
                    .of(OriPriorEntity::new, MobCategory.MONSTER)
                    .sized(0.78F, 2.15F)
                    .clientTrackingRange(10)
                    .build("chevron:ori_prior"));

    public static final DeferredHolder<EntityType<?>, EntityType<WraithEntity>> WRAITH =
            ENTITY_TYPES.register("wraith", () -> EntityType.Builder
                    .of(WraithEntity::new, MobCategory.MONSTER)
                    .sized(0.72F, 1.98F)
                    .clientTrackingRange(8)
                    .build("chevron:wraith"));

    public static final DeferredHolder<EntityType<?>, EntityType<WraithQueenEntity>> WRAITH_QUEEN =
            ENTITY_TYPES.register("wraith_queen", () -> EntityType.Builder
                    .of(WraithQueenEntity::new, MobCategory.MONSTER)
                    .sized(0.85F, 2.2F)
                    .clientTrackingRange(10)
                    .build("chevron:wraith_queen"));

    public static final DeferredHolder<EntityType<?>, EntityType<TokraEntity>> TOKRA =
            ENTITY_TYPES.register("tokra", () -> EntityType.Builder
                    .of(TokraEntity::new, MobCategory.CREATURE)
                    .sized(0.65F, 1.9F)
                    .clientTrackingRange(8)
                    .build("chevron:tokra"));

    public static final DeferredHolder<EntityType<?>, EntityType<ReplicatorEntity>> REPLICATOR =
            ENTITY_TYPES.register("replicator", () -> EntityType.Builder
                    .of(ReplicatorEntity::new, MobCategory.MONSTER)
                    .sized(1.0F, 0.8F)
                    .clientTrackingRange(8)
                    .build("chevron:replicator"));

    public static final DeferredHolder<EntityType<?>, EntityType<ShipEntity>> SHIP =
            ENTITY_TYPES.register("ship", () -> EntityType.Builder
                    .of(ShipEntity::new, MobCategory.MISC)
                    .sized(2.4F, 1.3F)
                    .clientTrackingRange(10)
                    .build("chevron:ship"));

    public static final DeferredHolder<EntityType<?>, EntityType<BulletEntity>> BULLET =
            ENTITY_TYPES.register("bullet", () -> EntityType.Builder
                    .<BulletEntity>of(BulletEntity::new, MobCategory.MISC)
                    .sized(0.15F, 0.15F)
                    .clientTrackingRange(4)
                    .build("chevron:bullet"));

    // ---- v0.25.0: worlds and life ----
    public static final DeferredHolder<EntityType<?>, EntityType<com.chevron.mod.entity.PackBeastEntity>> PACK_BEAST =
            ENTITY_TYPES.register("pack_beast", () -> EntityType.Builder
                    .of(com.chevron.mod.entity.PackBeastEntity::new, MobCategory.CREATURE)
                    .sized(1.1F, 2.1F)
                    .clientTrackingRange(8)
                    .build("chevron:pack_beast"));

    public static final DeferredHolder<EntityType<?>, EntityType<com.chevron.mod.entity.SandLizardEntity>> SAND_LIZARD =
            ENTITY_TYPES.register("sand_lizard", () -> EntityType.Builder
                    .of(com.chevron.mod.entity.SandLizardEntity::new, MobCategory.CREATURE)
                    .sized(0.8F, 0.4F)
                    .clientTrackingRange(8)
                    .build("chevron:sand_lizard"));

    public static final DeferredHolder<EntityType<?>, EntityType<com.chevron.mod.entity.PyramidWardenEntity>> PYRAMID_WARDEN =
            ENTITY_TYPES.register("pyramid_warden", () -> EntityType.Builder
                    .of(com.chevron.mod.entity.PyramidWardenEntity::new, MobCategory.MONSTER)
                    .sized(0.85F, 2.3F)
                    .clientTrackingRange(10)
                    .build("chevron:pyramid_warden"));

    public static final DeferredHolder<EntityType<?>, EntityType<com.chevron.mod.entity.ArenaBossEntity>> ARENA_BOSS =
            ENTITY_TYPES.register("arena_boss", () -> EntityType.Builder
                    .of(com.chevron.mod.entity.ArenaBossEntity::new, MobCategory.MONSTER)
                    .sized(0.95F, 2.4F)
                    .clientTrackingRange(10)
                    .build("chevron:arena_boss"));

    /** Dormant ship site entity. Uses the ship class with the dormant flag set. */
    public static final DeferredHolder<EntityType<?>, EntityType<ShipEntity>> DORMANT_SHIP =
            ENTITY_TYPES.register("dormant_ship", () -> EntityType.Builder
                    .of(ShipEntity::new, MobCategory.MISC)
                    .sized(2.4F, 1.3F)
                    .clientTrackingRange(10)
                    .build("chevron:dormant_ship"));

    private ModEntities() {
    }
}
