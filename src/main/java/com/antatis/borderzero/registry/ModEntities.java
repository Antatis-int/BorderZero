package com.antatis.borderzero.registry;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.entity.ChargedShiningCrystalArrowEntity;
import com.antatis.borderzero.entity.MicroVesparStarEntity;
import com.antatis.borderzero.entity.NorthernStarBeamArrowEntity;
import com.antatis.borderzero.entity.ShiningCrystalArrowEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import org.jetbrains.annotations.NotNull;
public class ModEntities {

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, BorderZero.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<MicroVesparStarEntity>> MICRO_VESPAR_STAR =
            ENTITIES.register("micro_vespar_star", () ->
                    EntityType.Builder.of(MicroVesparStarEntity::new, MobCategory.CREATURE)
                            .sized(2.0F, 2.0F)
                            .clientTrackingRange(8)
                            .updateInterval(3)
                            .build("micro_vespar_star")
            );

    public static final DeferredHolder<EntityType<?>, EntityType<ShiningCrystalArrowEntity>> SHINING_CRYSTAL_ARROW =
            ENTITIES.register("shining_crystal_arrow", () ->
                    EntityType.Builder.<ShiningCrystalArrowEntity>of(ShiningCrystalArrowEntity::new, MobCategory.MISC)
                            .sized(0.5F, 0.5F)
                            .clientTrackingRange(4)
                            .updateInterval(20)
                            .build("shining_crystal_arrow")
            );

    public static final DeferredHolder<EntityType<?>, EntityType<ChargedShiningCrystalArrowEntity>> CHARGED_SHINING_CRYSTAL_ARROW =
            ENTITIES.register("shining_crystal_arrow_mk2", () ->
                    EntityType.Builder.<ChargedShiningCrystalArrowEntity>of(ChargedShiningCrystalArrowEntity::new, MobCategory.MISC)
                            .sized(0.5F, 0.5F)
                            .clientTrackingRange(4)
                            .updateInterval(20)
                            .build("shining_crystal_arrow_mk2")
            );

    public static final DeferredHolder<EntityType<?>, EntityType<NorthernStarBeamArrowEntity>> NORTHERN_STAR_BEAM_ARROW =
            ENTITIES.register("northern_star_beam_arrow", () ->
                    EntityType.Builder.<NorthernStarBeamArrowEntity>of(NorthernStarBeamArrowEntity::new, MobCategory.MISC)
                            .sized(0.5F, 0.5F)
                            .clientTrackingRange(8)
                            .updateInterval(2)
                            .build("northern_star_beam_arrow")
            );

    public static void register(@NotNull IEventBus eventBus) {
        ENTITIES.register(eventBus);
    }
}



