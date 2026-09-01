package com.antatis.borderzero.enchantment;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.registry.ModEnchantments;
import com.antatis.borderzero.util.ItemStackDataHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;

import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
public final class OriginLockingHelper {
    private static final String GUARD_TAG = BorderZero.MOD_ID + "_origin_locking_guard";
    private static final String ID_TAG = "Id";
    private static final String OWNER_TAG = "Owner";
    private static final String SLOT_TAG = "Slot";

    private OriginLockingHelper() {
    }

    public static boolean shouldBind(@NotNull ItemStack stack) {
        return !stack.isEmpty()
                && ModEnchantments.getLevel(stack, ModEnchantments.ORIGIN_LOCKING) > 0
                && ModEnchantments.getLevel(stack, Enchantments.VANISHING_CURSE) <= 0;
    }

    public static boolean stampGuard(@NotNull ItemStack stack, @NotNull UUID owner, int slot) {
        if (!shouldBind(stack)) {
            return clearGuard(stack);
        }

        CompoundTag tag = ItemStackDataHelper.copyTag(stack);
        CompoundTag guardTag = tag.contains(GUARD_TAG, Tag.TAG_COMPOUND) ? tag.getCompound(GUARD_TAG) : new CompoundTag();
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

        if (changed) {
            CompoundTag updatedGuardTag = guardTag.copy();
            ItemStackDataHelper.update(stack, customData -> customData.put(GUARD_TAG, updatedGuardTag));
        }

        return changed;
    }

    public static boolean forceStampGuard(@NotNull ItemStack stack, @NotNull UUID owner, int slot) {
        if (!shouldBind(stack)) {
            return clearGuard(stack);
        }

        CompoundTag guardTag = new CompoundTag();
        guardTag.putUUID(ID_TAG, UUID.randomUUID());
        guardTag.putUUID(OWNER_TAG, owner);
        guardTag.putInt(SLOT_TAG, slot);
        ItemStackDataHelper.update(stack, customData -> customData.put(GUARD_TAG, guardTag.copy()));
        return true;
    }

    public static boolean clearGuard(@NotNull ItemStack stack) {
        if (stack.isEmpty() || !ItemStackDataHelper.hasCustomData(stack)) {
            return false;
        }

        if (!ItemStackDataHelper.contains(stack, GUARD_TAG)) {
            return false;
        }

        ItemStackDataHelper.remove(stack, GUARD_TAG);
        return true;
    }

    public static @Nullable GuardInfo readGuard(@NotNull ItemStack stack) {
        if (!shouldBind(stack) || !ItemStackDataHelper.hasCustomData(stack)) {
            return null;
        }

        CompoundTag tag = ItemStackDataHelper.copyTag(stack);
        if (!tag.contains(GUARD_TAG, Tag.TAG_COMPOUND)) {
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

        private GuardInfo(@NotNull UUID id, @NotNull UUID owner, int slot) {
            this.id = id;
            this.owner = owner;
            this.slot = slot;
        }

        public @NotNull UUID id() {
            return id;
        }

        public @NotNull UUID owner() {
            return owner;
        }

        public int slot() {
            return slot;
        }
    }
}
