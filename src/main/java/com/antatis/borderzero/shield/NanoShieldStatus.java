package com.antatis.borderzero.shield;

import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class NanoShieldStatus {
    public static final float MAX_SHIELD = 10.0F;

    private static final Set<UUID> NANO_MACHINE_PLAYERS = new HashSet<>();

    private static boolean clientEnabled;
    private static float clientShieldValue;
    private static long clientDepletedUntil;

    private NanoShieldStatus() {
    }

    public static boolean isNanoMachine(@NotNull LivingEntity entity) {
        return NANO_MACHINE_PLAYERS.contains(entity.getUUID());
    }

    public static void setNanoMachine(@NotNull UUID playerId, boolean nanoMachine) {
        if (nanoMachine) {
            NANO_MACHINE_PLAYERS.add(playerId);
        } else {
            NANO_MACHINE_PLAYERS.remove(playerId);
        }
    }

    public static void remove(@NotNull UUID playerId) {
        NANO_MACHINE_PLAYERS.remove(playerId);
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
