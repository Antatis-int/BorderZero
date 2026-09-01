package com.antatis.borderzero.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

public final class ItemStackDataHelper {
    private ItemStackDataHelper() {
    }

    public static boolean hasCustomData(@NotNull ItemStack stack) {
        return stack.has(DataComponents.CUSTOM_DATA);
    }

    public static boolean contains(@NotNull ItemStack stack, @NotNull String key) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).contains(key);
    }

    public static boolean contains(@NotNull ItemStack stack, @NotNull String key, int tagType) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().contains(key, tagType);
    }

    public static @NotNull CompoundTag copyTag(@NotNull ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    public static int getInt(@NotNull ItemStack stack, @NotNull String key) {
        return copyTag(stack).getInt(key);
    }

    public static long getLong(@NotNull ItemStack stack, @NotNull String key) {
        return copyTag(stack).getLong(key);
    }

    public static float getFloat(@NotNull ItemStack stack, @NotNull String key) {
        return copyTag(stack).getFloat(key);
    }

    public static void putInt(@NotNull ItemStack stack, @NotNull String key, int value) {
        update(stack, tag -> tag.putInt(key, value));
    }

    public static void putLong(@NotNull ItemStack stack, @NotNull String key, long value) {
        update(stack, tag -> tag.putLong(key, value));
    }

    public static void putFloat(@NotNull ItemStack stack, @NotNull String key, float value) {
        update(stack, tag -> tag.putFloat(key, value));
    }

    public static void remove(@NotNull ItemStack stack, @NotNull String key) {
        update(stack, tag -> tag.remove(key));
    }

    public static void update(@NotNull ItemStack stack, @NotNull Consumer<CompoundTag> consumer) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, consumer);
    }
}
