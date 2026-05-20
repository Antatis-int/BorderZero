package com.antatis.borderzero.event;

import com.antatis.borderzero.BorderZero;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Set;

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
    public void onSpawnPlacementCheck(MobSpawnEvent.SpawnPlacementCheck event) {
        if (isInTargetDimension(event.getLevel()) && !isAllowedMob(event.getEntityType())) {
            event.setResult(Event.Result.DENY);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onPositionCheck(MobSpawnEvent.PositionCheck event) {
        if (isInTargetDimension(event.getLevel()) && !isAllowedMob(event.getEntity().getType())) {
            event.setResult(Event.Result.DENY);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onFinalizeSpawn(MobSpawnEvent.FinalizeSpawn event) {
        if (isInTargetDimension(event.getLevel()) && !isAllowedMob(event.getEntity().getType())) {
            event.setSpawnCancelled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.loadedFromDisk() || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }

        if (!level.dimension().equals(TARGET_DIMENSION) || !(event.getEntity() instanceof Mob mob)) {
            return;
        }

        if (!isAllowedMob(mob.getType())) {
            event.setCanceled(true);
            mob.discard();
        }
    }

    private static boolean isInTargetDimension(ServerLevelAccessor level) {
        return level.getLevel().dimension().equals(TARGET_DIMENSION);
    }

    private static boolean isAllowedMob(EntityType<?> entityType) {
        ResourceLocation entityId = ForgeRegistries.ENTITY_TYPES.getKey(entityType);
        return entityId != null && ALLOWED_MOBS.contains(entityId);
    }
}
