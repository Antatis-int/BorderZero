package com.antatis.borderzero.event;

import com.antatis.borderzero.BorderZero;
import io.github.edwinmindcraft.origins.api.capabilities.IOriginContainer;
import io.github.edwinmindcraft.origins.api.origin.Origin;
import io.github.edwinmindcraft.origins.api.origin.OriginLayer;
import io.github.edwinmindcraft.origins.api.registry.OriginsDynamicRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Abilities;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;
public class NorthernStarFlightBridgeHandler {
    private static final String FLIGHT_PULSE_TAG = "bzo_northern_star_flight";
    private static final int PULSE_VALID_TICKS = 30;
    private static final int RESYNC_TICKS = 40;
    private static final ResourceKey<OriginLayer> ORIGIN_LAYER = ResourceKey.create(
            OriginsDynamicRegistries.LAYERS_REGISTRY,
            ResourceLocation.fromNamespaceAndPath("origins", "origin")
    );
    private static final ResourceKey<Origin> NORTHERN_STAR_ORIGIN = ResourceKey.create(
            OriginsDynamicRegistries.ORIGINS_REGISTRY,
            ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID + "_origins", "northern_star")
    );

    private final Map<UUID, Integer> lastPulseTicks = new HashMap<>();
    private final Map<UUID, Integer> resyncTicks = new HashMap<>();
    private final Set<UUID> bridgeGrantedFlight = new HashSet<>();
    private final Set<UUID> pendingAbilitySync = new HashSet<>();

    @SubscribeEvent
    public void onPlayerTick(@NotNull TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) {
            return;
        }

        if (!(event.player instanceof ServerPlayer player)) {
            return;
        }

        UUID playerId = player.getUUID();
        int serverTick = player.server.getTickCount();
        boolean isNorthernStar = isNorthernStar(player);

        if (player.getTags().contains(FLIGHT_PULSE_TAG)) {
            player.removeTag(FLIGHT_PULSE_TAG);

            if (isNorthernStar) {
                lastPulseTicks.put(playerId, serverTick);
            }
        }

        if (!isNorthernStar) {
            lastPulseTicks.remove(playerId);
            pendingAbilitySync.remove(playerId);
            revokeBridgeFlight(player);
            return;
        }

        int remainingResyncTicks = resyncTicks.getOrDefault(playerId, 0);
        boolean shouldCheckThisTick = remainingResyncTicks > 0 || player.tickCount % 10 == 0;

        if (remainingResyncTicks > 0) {
            resyncTicks.put(playerId, remainingResyncTicks - 1);
        }

        if (!shouldCheckThisTick) {
            return;
        }

        boolean forceSync = pendingAbilitySync.remove(playerId);
        boolean hasRecentPulse = serverTick - lastPulseTicks.getOrDefault(playerId, Integer.MIN_VALUE) <= PULSE_VALID_TICKS;

        if (hasRecentPulse || remainingResyncTicks > 0) {
            grantFlight(player, forceSync);
        } else {
            revokeBridgeFlight(player);
            lastPulseTicks.remove(playerId);
        }
    }

    @SubscribeEvent
    public void onPlayerChangedDimension(@NotNull PlayerEvent.PlayerChangedDimensionEvent event) {
        scheduleResync(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public void onPlayerLoggedIn(@NotNull PlayerEvent.PlayerLoggedInEvent event) {
        scheduleResync(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public void onPlayerRespawn(@NotNull PlayerEvent.PlayerRespawnEvent event) {
        scheduleResync(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public void onPlayerClone(@NotNull PlayerEvent.Clone event) {
        UUID originalId = event.getOriginal().getUUID();
        lastPulseTicks.remove(originalId);
        resyncTicks.remove(originalId);
        bridgeGrantedFlight.remove(originalId);
        pendingAbilitySync.remove(originalId);
        scheduleResync(event.getEntity().getUUID());
    }

    private void scheduleResync(@NotNull UUID playerId) {
        resyncTicks.put(playerId, RESYNC_TICKS);
        pendingAbilitySync.add(playerId);
    }

    private static boolean isNorthernStar(@NotNull ServerPlayer player) {
        return IOriginContainer.get(player)
                .map(container -> NORTHERN_STAR_ORIGIN.equals(container.getOrigin(ORIGIN_LAYER)))
                .orElse(false);
    }

    private void grantFlight(@NotNull ServerPlayer player, boolean forceSync) {
        Abilities abilities = player.getAbilities();
        boolean changed = false;

        if (!abilities.mayfly) {
            abilities.mayfly = true;
            changed = true;
        }

        if (changed || forceSync) {
            player.onUpdateAbilities();
        }

        bridgeGrantedFlight.add(player.getUUID());
    }

    private void revokeBridgeFlight(@NotNull ServerPlayer player) {
        UUID playerId = player.getUUID();

        if (!bridgeGrantedFlight.remove(playerId)) {
            return;
        }

        if (player.isCreative() || player.isSpectator()) {
            return;
        }

        Abilities abilities = player.getAbilities();
        boolean changed = false;

        if (abilities.mayfly) {
            abilities.mayfly = false;
            changed = true;
        }

        if (abilities.flying) {
            abilities.flying = false;
            changed = true;
        }

        if (changed) {
            player.onUpdateAbilities();
        }
    }
}
