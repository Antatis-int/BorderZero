package com.antatis.borderzero.enchantment;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.registry.ModEnchantments;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;

import java.util.UUID;

public final class OriginLockingHelper {
    private static final String GUARD_TAG = BorderZero.MOD_ID + "_origin_locking_guard";
    private static final String ID_TAG = "Id";
    private static final String OWNER_TAG = "Owner";
    private static final String SLOT_TAG = "Slot";

    private OriginLockingHelper() {
    }

    public static boolean shouldBind(ItemStack stack) {
        return !stack.isEmpty()
                && stack.getEnchantmentLevel(ModEnchantments.ORIGIN_LOCKING.get()) > 0
                && stack.getEnchantmentLevel(Enchantments.VANISHING_CURSE) <= 0;
    }

    public static boolean stampGuard(ItemStack stack, UUID owner, int slot) {
        if (!shouldBind(stack)) {
            return clearGuard(stack);
        }

        CompoundTag guardTag = stack.getOrCreateTagElement(GUARD_TAG);
        boolean changed = false;

        if (!guardTag.hasUUID(ID_TAG)) {
            guardTag.putUUID(ID_TAG, UUID.randomUUID());
            changed = true;
        }

        if (!guardTag.hasUUID(OWNER_TAG) || !owner.equals(guardTag.getUUID(OWNER_TAG))) {
            guardTag.putUUID(OWNER_TAG, owner);
            changed = true;
        }

        if (!guardTag.contains(SLOT_TAG) || guardTag.getInt(SLOT_TAG) != slot) {
            guardTag.putInt(SLOT_TAG, slot);
            changed = true;
        }

        return changed;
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
        if (!guardTag.hasUUID(ID_TAG) || !guardTag.hasUUID(OWNER_TAG) || !guardTag.contains(SLOT_TAG)) {
            return null;
        }

        return new GuardInfo(guardTag.getUUID(ID_TAG), guardTag.getUUID(OWNER_TAG), guardTag.getInt(SLOT_TAG));
    }

    public static final class GuardInfo {
        private final UUID id;
        private final UUID owner;
        private final int slot;

        private GuardInfo(UUID id, UUID owner, int slot) {
            this.id = id;
            this.owner = owner;
            this.slot = slot;
        }

        public UUID id() {
            return id;
        }

        public UUID owner() {
            return owner;
        }

        public int slot() {
            return slot;
        }
    }
}
