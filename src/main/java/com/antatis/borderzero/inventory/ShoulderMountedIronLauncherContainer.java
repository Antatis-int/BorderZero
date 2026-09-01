package com.antatis.borderzero.inventory;

import com.antatis.borderzero.item.ShoulderMountedIronLauncherItem;
import com.antatis.borderzero.util.ItemStackDataHelper;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ShoulderMountedIronLauncherContainer implements Container {
    private static final String AMMO_TAG = "Ammo";
    private static final String SLOT_TAG = "Slot";
    private static final int SLOT_COUNT = 6;

    private final ItemStack launcherStack;
    private final HolderLookup.Provider registries;
    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);

    public ShoulderMountedIronLauncherContainer(@NotNull ItemStack launcherStack, @NotNull HolderLookup.Provider registries) {
        this.launcherStack = launcherStack;
        this.registries = registries;
        load();
    }

    @Override
    public int getContainerSize() {
        return SLOT_COUNT;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : this.items) {
            if (!stack.isEmpty()) {
                return false;
            }
        }

        return true;
    }

    @Override
    public @NotNull ItemStack getItem(int slot) {
        return slot >= 0 && slot < this.items.size() ? this.items.get(slot) : ItemStack.EMPTY;
    }

    @Override
    public @NotNull ItemStack removeItem(int slot, int amount) {
        ItemStack removed = ContainerHelper.removeItem(this.items, slot, amount);
        if (!removed.isEmpty()) {
            setChanged();
        }

        return removed;
    }

    @Override
    public @NotNull ItemStack removeItemNoUpdate(int slot) {
        if (slot < 0 || slot >= this.items.size()) {
            return ItemStack.EMPTY;
        }

        ItemStack removed = this.items.get(slot);
        this.items.set(slot, ItemStack.EMPTY);
        setChanged();
        return removed;
    }

    @Override
    public void setItem(int slot, @NotNull ItemStack stack) {
        if (slot < 0 || slot >= this.items.size()) {
            return;
        }

        ItemStack stored = stack;
        if (!stored.isEmpty() && stored.getCount() > getMaxStackSize()) {
            stored = stored.copy();
            stored.setCount(getMaxStackSize());
        }

        this.items.set(slot, stored);
        setChanged();
    }

    @Override
    public void setChanged() {
        save();
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return true;
    }

    @Override
    public boolean canPlaceItem(int slot, @NotNull ItemStack stack) {
        return ShoulderMountedIronLauncherItem.isSupportedAmmo(stack);
    }

    @Override
    public void clearContent() {
        this.items.clear();
        setChanged();
    }

    public int findFirstAmmoSlot() {
        for (int slot = 0; slot < this.items.size(); slot++) {
            if (ShoulderMountedIronLauncherItem.isSupportedAmmo(this.items.get(slot))) {
                return slot;
            }
        }

        return -1;
    }

    private void load() {
        this.items.clear();
        CompoundTag tag = ItemStackDataHelper.copyTag(this.launcherStack);
        if (!tag.contains(AMMO_TAG, Tag.TAG_LIST)) {
            return;
        }

        ListTag list = tag.getList(AMMO_TAG, CompoundTag.TAG_COMPOUND);
        for (int index = 0; index < list.size(); index++) {
            CompoundTag stackTag = list.getCompound(index);
            int slot = stackTag.getByte(SLOT_TAG) & 255;
            if (slot >= 0 && slot < this.items.size()) {
                ItemStack stack = ItemStack.parse(this.registries, stackTag).orElse(ItemStack.EMPTY);
                if (ShoulderMountedIronLauncherItem.isSupportedAmmo(stack)) {
                    this.items.set(slot, stack);
                }
            }
        }
    }

    private void save() {
        ListTag list = new ListTag();

        for (int slot = 0; slot < this.items.size(); slot++) {
            ItemStack stack = this.items.get(slot);
            if (!stack.isEmpty()) {
                CompoundTag stackTag = (CompoundTag) stack.save(this.registries, new CompoundTag());
                stackTag.putByte(SLOT_TAG, (byte) slot);
                list.add(stackTag);
            }
        }

        if (list.isEmpty()) {
            ItemStackDataHelper.remove(this.launcherStack, AMMO_TAG);
        } else {
            ItemStackDataHelper.update(this.launcherStack, tag -> tag.put(AMMO_TAG, list));
        }
    }
}
