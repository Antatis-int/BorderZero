package com.antatis.borderzero.event;

import com.antatis.borderzero.BorderZero;
import com.cyberday1.neoorigins.attachment.OriginAttachments;
import com.cyberday1.neoorigins.attachment.PlayerOriginData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Abilities;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.bus.api.SubscribeEvent;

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
    private static final ResourceLocation ORIGIN_LAYER = ResourceLocation.fromNamespaceAndPath("neoorigins", "origin");
    private static final ResourceLocation NORTHERN_STAR_ORIGIN =
            ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID + "_origins", "northern_star");

    private final Map<UUID, Integer> lastPulseTicks = new HashMap<>();
    private final Map<UUID, Integer> resyncTicks = new HashMap<>();
    private final Set<UUID> bridgeGrantedFlight = new HashSet<>();
    private final Set<UUID> pendingAbilitySync = new HashSet<>();

    @SubscribeEvent
    public void onPlayerTick(@NotNull PlayerTickEvent.Post event) {
        if (event.getEntity().level().isClientSide) {
            return;
        }

        if (!(event.getEntity() instanceof ServerPlayer player)) {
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
        PlayerOriginData originData = player.getData(OriginAttachments.originData());
        if (originData == null) {
            return false;
        }

        ResourceLocation origin = originData.getOrigin(ORIGIN_LAYER);
        return origin != null && NORTHERN_STAR_ORIGIN.equals(origin);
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


