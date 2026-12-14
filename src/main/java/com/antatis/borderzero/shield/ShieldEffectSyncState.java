package com.antatis.borderzero.shield;

import net.minecraft.world.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

public final class ShieldEffectSyncState {
    public static final String PROJECTOR_ACTIVE_TAG = "BorderZeroShieldEffectSyncProjectorActive";
    public static final String LYRA_ACTIVE_TAG = "BorderZeroShieldEffectSyncLyraActive";
    public static final String NANO_ACTIVE_TAG = "BorderZeroShieldEffectSyncNanoActive";

    private static final ThreadLocal<Boolean> APPLYING_SERVER_EFFECT_SYNC = ThreadLocal.withInitial(() -> false);

    private ShieldEffectSyncState() {
    }

    public static boolean isApplyingServerEffectSync() {
        return APPLYING_SERVER_EFFECT_SYNC.get();
    }

    public static void runWithServerEffectSync(@NotNull Runnable action) {
        APPLYING_SERVER_EFFECT_SYNC.set(true);
        try {
            action.run();
        } finally {
            APPLYING_SERVER_EFFECT_SYNC.remove();
        }
    }

    public static void clearSyncState(@NotNull LivingEntity entity, @NotNull String tag) {
        entity.getPersistentData().remove(tag);
    }
}
