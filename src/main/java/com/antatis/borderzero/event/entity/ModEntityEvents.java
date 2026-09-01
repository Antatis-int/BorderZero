package com.antatis.borderzero.event.entity;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.entity.MicroVesparStarEntity;
import com.antatis.borderzero.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.bus.api.IEventBus;

import org.jetbrains.annotations.NotNull;
public class ModEntityEvents {

    public static void register(@NotNull IEventBus modEventBus) {
        modEventBus.addListener(ModEntityEvents::registerAttributes);
        modEventBus.addListener(ModEntityEvents::registerSpawnPlacements);
    }

    private static void registerAttributes(@NotNull EntityAttributeCreationEvent event) {
        event.put(
                ModEntities.MICRO_VESPAR_STAR.get(),
                MicroVesparStarEntity.createAttributes().build()
        );
    }

    private static void registerSpawnPlacements(@NotNull RegisterSpawnPlacementsEvent event) {
        event.register(
                ModEntities.MICRO_VESPAR_STAR.get(),
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                ModEntityEvents::checkMicroVesparStarSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE
        );
    }

    private static boolean checkMicroVesparStarSpawnRules(
            @NotNull EntityType<MicroVesparStarEntity> type,
            @NotNull ServerLevelAccessor level,
            @NotNull MobSpawnType spawnType,
            @NotNull BlockPos pos,
            @NotNull RandomSource random
    ) {
        ResourceKey<Level> targetDimension = ResourceKey.create(
                Registries.DIMENSION,
                ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID, "eternal_shining_star_plains")
        );

        /*
         * 第一层限制：
         * 只允许在永烁星原维度生成。
         */
        if (!level.getLevel().dimension().equals(targetDimension)) {
            return false;
        }

        /*
         * 自然刷怪系统更稳定的方式是先在地表生成，
         * 然后实体 finalizeSpawn() 里立刻抬升到 8~16 格高度。
         */
        if (!level.getBlockState(pos).isAir()) {
            return false;
        }

        BlockPos below = pos.below();

        return level.getBlockState(below).isFaceSturdy(level, below, Direction.UP);
    }
}

