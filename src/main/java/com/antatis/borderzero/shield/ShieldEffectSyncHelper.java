package com.antatis.borderzero.shield;

import com.antatis.borderzero.network.ModNetworking;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public final class ShieldEffectSyncHelper {
    private static final int SYNC_INTERVAL_TICKS = 20;
    private static final String LAST_AGGREGATE_ACTIVE_TAG = "BorderZeroShieldEffectSyncLastActive";
    private static final String LAST_SYNC_TICK_TAG = "BorderZeroShieldEffectSyncLastTick";

    private ShieldEffectSyncHelper() {
    }

    public static void updateSourceState(@NotNull ServerPlayer player, @NotNull String stateTag, boolean active) {
        player.getPersistentData().putBoolean(stateTag, active);
    }

    public static void syncShieldEffects(@NotNull ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        boolean active = isAnyShieldSourceActive(data);
        boolean lastActive = data.getBoolean(LAST_AGGREGATE_ACTIVE_TAG);
        long gameTime = player.level().getGameTime();
        boolean intervalElapsed = active
                && (!data.contains(LAST_SYNC_TICK_TAG, Tag.TAG_LONG)
                || gameTime - data.getLong(LAST_SYNC_TICK_TAG) >= SYNC_INTERVAL_TICKS);

        if (!active && !lastActive) {
            return;
        }

        if (!active && lastActive) {
            ModNetworking.sendShieldEffectSync(player, false, captureActiveEffects(player));
            data.putBoolean(LAST_AGGREGATE_ACTIVE_TAG, false);
            data.putLong(LAST_SYNC_TICK_TAG, gameTime);
            return;
        }

        if (!lastActive || intervalElapsed) {
            ModNetworking.sendShieldEffectSync(player, true, captureActiveEffects(player));
            data.putBoolean(LAST_AGGREGATE_ACTIVE_TAG, true);
            data.putLong(LAST_SYNC_TICK_TAG, gameTime);
        }
    }

    private static @NotNull List<MobEffectInstance> captureActiveEffects(@NotNull ServerPlayer player) {
        List<MobEffectInstance> effects = new ArrayList<>(player.getActiveEffects());
        effects.sort(null);
        return effects;
    }

    private static boolean isAnyShieldSourceActive(@NotNull CompoundTag data) {
        return data.getBoolean(ShieldEffectSyncState.PROJECTOR_ACTIVE_TAG)
                || data.getBoolean(ShieldEffectSyncState.LYRA_ACTIVE_TAG)
                || data.getBoolean(ShieldEffectSyncState.NANO_ACTIVE_TAG);
    }
}
