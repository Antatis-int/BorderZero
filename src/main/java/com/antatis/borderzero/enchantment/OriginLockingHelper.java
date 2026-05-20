package com.antatis.borderzero.enchantment;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.registry.ModEnchantments;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;

import java.util.UUID;

public final class OriginLockingHelper {
    private static final String GUARD_TAG = BorderZero.MOD_ID + "_origin_locking_guard";
    private static final String OWNER_TAG = "Owner";
    private static final String SLOT_TAG = "Slot";
    private static final String GAME_TIME_TAG = "GameTime";
    private static final long GUARD_REFRESH_INTERVAL = 10L;

    private OriginLockingHelper() {
    }

    public static boolean shouldBind(ItemStack stack) {
        return !stack.isEmpty()
                && stack.getEnchantmentLevel(ModEnchantments.ORIGIN_LOCKING.get()) > 0
                && stack.getEnchantmentLevel(Enchantments.VANISHING_CURSE) <= 0;
    }

    public static boolean stampGuard(ItemStack stack, UUID owner, int slot, long gameTime) {
        if (!shouldBind(stack)) {
            return clearGuard(stack);
        }

        CompoundTag guardTag = stack.getOrCreateTagElement(GUARD_TAG);
        boolean changed = !guardTag.hasUUID(OWNER_TAG)
                || !owner.equals(guardTag.getUUID(OWNER_TAG))
                || guardTag.getInt(SLOT_TAG) != slot
                || shouldRefreshGameTime(guardTag.getLong(GAME_TIME_TAG), gameTime);

        if (changed) {
            guardTag.putUUID(OWNER_TAG, owner);
            guardTag.putInt(SLOT_TAG, slot);
            guardTag.putLong(GAME_TIME_TAG, gameTime);
        }

        return changed;
    }

    private static boolean shouldRefreshGameTime(long previousGameTime, long gameTime) {
        long age = gameTime - previousGameTime;
        return age < 0L || age >= GUARD_REFRESH_INTERVAL;
    }

    public static boolean clearGuard(ItemStack stack) {
        if (stack.isEmpty() || !stack.hasTag()) {
            return false;
        }

        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(GUARD_TAG)) {
            return false;
        }

        tag.remove(GUARD_TAG);
        if (tag.isEmpty()) {
            stack.setTag(null);
        }
        return true;
    }

    public static GuardInfo readGuard(ItemStack stack) {
        if (!shouldBind(stack) || !stack.hasTag()) {
            return null;
        }

        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(GUARD_TAG, CompoundTag.TAG_COMPOUND)) {
            return null;
        }

        CompoundTag guardTag = tag.getCompound(GUARD_TAG);
        if (!guardTag.hasUUID(OWNER_TAG)) {
            return null;
        }

        return new GuardInfo(guardTag.getUUID(OWNER_TAG), guardTag.getInt(SLOT_TAG), guardTag.getLong(GAME_TIME_TAG));
    }

    public static final class GuardInfo {
        private final UUID owner;
        private final int slot;
        private final long gameTime;

        private GuardInfo(UUID owner, int slot, long gameTime) {
            this.owner = owner;
            this.slot = slot;
            this.gameTime = gameTime;
        }

        public UUID owner() {
            return owner;
        }

        public int slot() {
            return slot;
        }

        public long gameTime() {
            return gameTime;
        }
    }
}
