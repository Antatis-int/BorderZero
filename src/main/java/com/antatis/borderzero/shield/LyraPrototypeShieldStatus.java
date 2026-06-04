package com.antatis.borderzero.shield;

import net.minecraft.world.entity.LivingEntity;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;
public final class LyraPrototypeShieldStatus {
    private static final Set<UUID> LYRA_PLAYERS = new HashSet<>();

    private static boolean clientEnabled;
    private static float clientShieldValue;
    private static long clientDepletedUntil;

    private LyraPrototypeShieldStatus() {
    }

    public static boolean isLyra(@NotNull LivingEntity entity) {
        return LYRA_PLAYERS.contains(entity.getUUID());
    }

    public static void setLyra(@NotNull UUID playerId, boolean lyra) {
        if (lyra) {
            LYRA_PLAYERS.add(playerId);
        } else {
            LYRA_PLAYERS.remove(playerId);
        }
    }

    public static void remove(@NotNull UUID playerId) {
        LYRA_PLAYERS.remove(playerId);
    }

    public static boolean isClientEnabled() {
        return clientEnabled;
    }

    public static float getClientShieldValue() {
        return clientShieldValue;
    }

    public static long getClientDepletedUntil() {
        return clientDepletedUntil;
    }

    public static void setClientState(boolean enabled, float shieldValue, long depletedUntil) {
        clientEnabled = enabled;
        clientShieldValue = shieldValue;
        clientDepletedUntil = depletedUntil;
    }
}
