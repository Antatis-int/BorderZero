package com.antatis.borderzero.event;

import com.antatis.borderzero.BorderZero;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;

import java.util.Set;

import org.jetbrains.annotations.NotNull;
public class EternalShiningStarPlainsSpawnFilterHandler {
    private static final ResourceKey<Level> TARGET_DIMENSION = ResourceKey.create(
            Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID, "eternal_shining_star_plains")
    );

    private static final Set<ResourceLocation> ALLOWED_MOBS = Set.of(
            ResourceLocation.fromNamespaceAndPath("minecraft", "rabbit"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "cow"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "sheep"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "chicken"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "pig"),
            ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID, "micro_vespar_star")
    );

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onSpawnPlacementCheck(@NotNull MobSpawnEvent.SpawnPlacementCheck event) {
        if (shouldBlockSpawn(event.getLevel(), event.getSpawnType(), event.getEntityType())) {
            event.setResult(MobSpawnEvent.SpawnPlacementCheck.Result.FAIL);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onPositionCheck(@NotNull MobSpawnEvent.PositionCheck event) {
        if (shouldBlockSpawn(event.getLevel(), event.getSpawnType(), event.getEntity().getType())) {
            event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onFinalizeSpawn(@NotNull FinalizeSpawnEvent event) {
        if (shouldBlockSpawn(event.getLevel(), event.getSpawnType(), event.getEntity().getType())) {
            event.setSpawnCancelled(true);
        }
    }

    private static boolean isInTargetDimension(@NotNull ServerLevelAccessor level) {
        return level.getLevel().dimension().equals(TARGET_DIMENSION);
    }

    private static boolean shouldBlockSpawn(@NotNull ServerLevelAccessor level, @NotNull MobSpawnType spawnType, @NotNull EntityType<?> entityType) {
        return isInTargetDimension(level) && isNaturalSpawn(spawnType) && !isAllowedMob(entityType);
    }

    private static boolean isNaturalSpawn(@NotNull MobSpawnType spawnType) {
        return spawnType == MobSpawnType.NATURAL || spawnType == MobSpawnType.CHUNK_GENERATION;
    }

    private static boolean isAllowedMob(@NotNull EntityType<?> entityType) {
        ResourceLocation entityId = BuiltInRegistries.ENTITY_TYPE.getKey(entityType);
        return entityId != null && ALLOWED_MOBS.contains(entityId);
    }
}



