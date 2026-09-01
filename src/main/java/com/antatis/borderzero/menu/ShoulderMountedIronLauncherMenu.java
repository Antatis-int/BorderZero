package com.antatis.borderzero.menu;

import com.antatis.borderzero.inventory.ShoulderMountedIronLauncherContainer;
import com.antatis.borderzero.item.ShoulderMountedIronLauncherItem;
import com.antatis.borderzero.registry.ModItems;
import com.antatis.borderzero.registry.ModMenuTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ShoulderMountedIronLauncherMenu extends AbstractContainerMenu {
    private static final int AMMO_SLOT_COUNT = ShoulderMountedIronLauncherItem.AMMO_SLOT_COUNT;
    private static final int PLAYER_INVENTORY_START = AMMO_SLOT_COUNT;
    private static final int PLAYER_INVENTORY_END = PLAYER_INVENTORY_START + 27;
    private static final int HOTBAR_START = PLAYER_INVENTORY_END;
    private static final int HOTBAR_END = HOTBAR_START + 9;

    private final InteractionHand hand;
    private final ShoulderMountedIronLauncherContainer launcherContainer;
    private final int lockedMenuSlot;

    public ShoulderMountedIronLauncherMenu(int containerId, @NotNull Inventory playerInventory, @NotNull RegistryFriendlyByteBuf buffer) {
        this(containerId, playerInventory, buffer.readEnum(InteractionHand.class));
    }

    public ShoulderMountedIronLauncherMenu(int containerId, @NotNull Inventory playerInventory, @NotNull InteractionHand hand) {
        super(ModMenuTypes.SHOULDER_MOUNTED_IRON_LAUNCHER.get(), containerId);
        this.hand = hand;
        this.launcherContainer = new ShoulderMountedIronLauncherContainer(playerInventory.player.getItemInHand(hand), playerInventory.player.registryAccess());
        this.lockedMenuSlot = hand == InteractionHand.MAIN_HAND ? HOTBAR_START + playerInventory.selected : -1;

        addAmmoSlots();
        addPlayerInventorySlots(playerInventory);
        addHotbarSlots(playerInventory);
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return player.getItemInHand(this.hand).is(ModItems.SHOULDER_MOUNTED_IRON_LAUNCHER.get());
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        if (index == this.lockedMenuSlot) {
            return ItemStack.EMPTY;
        }

        ItemStack moved = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot == null || !slot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getItem();
        moved = stack.copy();

        if (index < AMMO_SLOT_COUNT) {
            if (!this.moveItemStackTo(stack, PLAYER_INVENTORY_START, HOTBAR_END, true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (!ShoulderMountedIronLauncherItem.isSupportedAmmo(stack)
                    || !this.moveItemStackTo(stack, 0, AMMO_SLOT_COUNT, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }

        if (stack.getCount() == moved.getCount()) {
            return ItemStack.EMPTY;
        }

        slot.onTake(player, stack);
        return moved;
    }

    @Override
    public void removed(@NotNull Player player) {
        super.removed(player);
        this.launcherContainer.setChanged();
    }

    private void addAmmoSlots() {
        for (int row = 0; row < 2; row++) {
            for (int column = 0; column < 3; column++) {
                this.addSlot(new AmmoSlot(this.launcherContainer, column + row * 3, 62 + column * 18, 17 + row * 18));
            }
        }
    }

    private void addPlayerInventorySlots(@NotNull Inventory playerInventory) {
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                this.addSlot(new Slot(playerInventory, column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
            }
        }
    }

    private void addHotbarSlots(@NotNull Inventory playerInventory) {
        for (int slot = 0; slot < 9; slot++) {
            int menuSlot = HOTBAR_START + slot;
            Slot hotbarSlot = new Slot(playerInventory, slot, 8 + slot * 18, 142) {
                @Override
                public boolean mayPickup(@NotNull Player player) {
                    return menuSlot != lockedMenuSlot && super.mayPickup(player);
                }

                @Override
                public boolean mayPlace(@NotNull ItemStack stack) {
                    return menuSlot != lockedMenuSlot && super.mayPlace(stack);
                }
            };
            this.addSlot(hotbarSlot);
        }
    }

    private static class AmmoSlot extends Slot {
        private AmmoSlot(@NotNull ShoulderMountedIronLauncherContainer container, int slot, int x, int y) {
            super(container, slot, x, y);
        }

        @Override
        public boolean mayPlace(@NotNull ItemStack stack) {
            return ShoulderMountedIronLauncherItem.isSupportedAmmo(stack);
        }
    }
}
