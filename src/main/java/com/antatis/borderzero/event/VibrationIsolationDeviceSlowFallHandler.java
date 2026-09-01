package com.antatis.borderzero.event;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.bus.api.SubscribeEvent;

import org.jetbrains.annotations.NotNull;
public class VibrationIsolationDeviceSlowFallHandler {
    private static final String SLOW_FALL_TAG = "BorderZeroVibrationIsolationSlowFall";
    private static final int REFRESH_INTERVAL_TICKS = 5;
    private static final int SLOW_FALL_DURATION_TICKS = 40;

    public static void begin(@NotNull ServerPlayer player) {
        player.getPersistentData().putBoolean(SLOW_FALL_TAG, true);
        refreshSlowFalling(player);
    }

    @SubscribeEvent
    public void onPlayerTick(@NotNull PlayerTickEvent.Post event) {
        if (event.getEntity().level().isClientSide) {
            return;
        }

        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        if (!player.getPersistentData().getBoolean(SLOW_FALL_TAG)) {
            return;
        }

        if (hasReachedLiquidOrSolid(player)) {
            player.getPersistentData().remove(SLOW_FALL_TAG);
            return;
        }

        if (player.tickCount % REFRESH_INTERVAL_TICKS == 0) {
            refreshSlowFalling(player);
        }
    }

    private static void refreshSlowFalling(@NotNull ServerPlayer player) {
        player.addEffect(new MobEffectInstance(
                MobEffects.SLOW_FALLING,
                SLOW_FALL_DURATION_TICKS,
                0,
                false,
                false,
                true
        ));
    }

    private static boolean hasReachedLiquidOrSolid(@NotNull ServerPlayer player) {
        Level level = player.level();
        BlockPos feetPos = player.blockPosition();
        BlockPos belowPos = feetPos.below();

        if (player.onGround() || player.isInWater()) {
            return true;
        }

        if (!level.getFluidState(feetPos).isEmpty() || !level.getFluidState(belowPos).isEmpty()) {
            return true;
        }

        BlockState feetState = level.getBlockState(feetPos);
        BlockState belowState = level.getBlockState(belowPos);

        return !feetState.getCollisionShape(level, feetPos).isEmpty()
                || !belowState.getCollisionShape(level, belowPos).isEmpty();
    }
}


