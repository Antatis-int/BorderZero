package com.antatis.borderzero.nano;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;

public final class NanoMetalConsumption {
    public static final String USE_PERMISSION_PREFIX = "BorderZeroNanoMetalConsume.";
    public static final int IRON_INGOT_METER_RECOVERY = 100;
    public static final int GOLD_INGOT_METER_RECOVERY = 200;
    public static final int IRON_INGOT_USE_DURATION_TICKS = 64;
    public static final int GOLD_INGOT_USE_DURATION_TICKS = 128;

    private NanoMetalConsumption() {
    }

    public static boolean isNanoMetal(@NotNull ItemStack stack) {
        return stack.is(Items.IRON_INGOT) || stack.is(Items.GOLD_INGOT);
    }

    public static @NotNull String getUsePermissionKey(@NotNull ItemStack stack) {
        return USE_PERMISSION_PREFIX + getMetalKey(stack);
    }

    public static int getMeterRecovery(@NotNull ItemStack stack) {
        if (stack.is(Items.IRON_INGOT)) {
            return IRON_INGOT_METER_RECOVERY;
        }
        if (stack.is(Items.GOLD_INGOT)) {
            return GOLD_INGOT_METER_RECOVERY;
        }

        return 0;
    }

    public static int getUseDuration(@NotNull ItemStack stack) {
        if (stack.is(Items.IRON_INGOT)) {
            return IRON_INGOT_USE_DURATION_TICKS;
        }
        if (stack.is(Items.GOLD_INGOT)) {
            return GOLD_INGOT_USE_DURATION_TICKS;
        }

        return 0;
    }

    private static @NotNull String getMetalKey(@NotNull ItemStack stack) {
        if (stack.is(Items.IRON_INGOT)) {
            return "iron_ingot";
        }
        if (stack.is(Items.GOLD_INGOT)) {
            return "gold_ingot";
        }

        return "unknown";
    }
}
