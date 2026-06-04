package com.antatis.borderzero.event;

import com.antatis.borderzero.enchantment.OriginLockingHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;
public class OriginLockingSlotGuardHandler {
    private static final long MAX_RECENT_GUARD_AGE = 40L;
    private final Map<UUID, RecentGuard> recentGuards = new HashMap<>();

    @SubscribeEvent
    public void onPlayerTick(@NotNull TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) {
            return;
        }

        if (!(event.player instanceof ServerPlayer player)) {
            return;
        }

        Inventory inventory = player.getInventory();
        long gameTime = player.serverLevel().getGameTime();
        boolean changed = false;

        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            changed |= OriginLockingHelper.stampGuard(stack, player.getUUID(), slot);
            rememberGuard(stack, gameTime);
        }

        forgetExpiredGuards(gameTime);

        if (changed) {
            inventory.setChanged();
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onItemToss(@NotNull ItemTossEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) {
            return;
        }

        if (restoreRecentGuardedStack(player, event.getEntity().getItem())) {
            event.setCanceled(true);
            event.getEntity().discard();
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onEntityJoinLevel(@NotNull EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || event.loadedFromDisk()) {
            return;
        }

        if (!(event.getEntity() instanceof ItemEntity itemEntity)) {
            return;
        }

        OriginLockingHelper.GuardInfo guardInfo = OriginLockingHelper.readGuard(itemEntity.getItem());
        if (guardInfo == null || !isRecent(level, guardInfo)) {
            return;
        }

        ServerPlayer player = level.getServer().getPlayerList().getPlayer(guardInfo.owner());
        if (player != null && restoreGuardedStack(player, itemEntity.getItem(), guardInfo)) {
            event.setCanceled(true);
            itemEntity.discard();
        }
    }

    private boolean restoreRecentGuardedStack(@NotNull ServerPlayer player, @NotNull ItemStack stack) {
        OriginLockingHelper.GuardInfo guardInfo = OriginLockingHelper.readGuard(stack);
        if (guardInfo == null || !isRecent(player.serverLevel(), guardInfo)) {
            return false;
        }

        return restoreGuardedStack(player, stack, guardInfo);
    }

    private static boolean restoreGuardedStack(@NotNull ServerPlayer player, @NotNull ItemStack stack, @NotNull OriginLockingHelper.GuardInfo guardInfo) {
        if (!player.getUUID().equals(guardInfo.owner()) || stack.isEmpty()) {
            return false;
        }

        Inventory inventory = player.getInventory();
        int slot = guardInfo.slot();
        ItemStack restored = stack.copy();

        if (slot >= 0 && slot < inventory.getContainerSize()) {
            ItemStack current = inventory.getItem(slot);
            if (current.isEmpty()) {
                putInSlot(player, inventory, slot, restored);
                stack.setCount(0);
                return true;
            }

            if (ItemStack.isSameItemSameTags(current, restored)) {
                mergeBackIntoCurrentSlot(current, restored);
                inventory.setChanged();
                player.containerMenu.broadcastChanges();
                stack.setCount(0);
                return true;
            }
        }

        if (inventory.add(restored)) {
            inventory.setChanged();
            player.containerMenu.broadcastChanges();
            stack.setCount(0);
            return true;
        }

        return false;
    }

    private static void putInSlot(@NotNull ServerPlayer player, @NotNull Inventory inventory, int slot, @NotNull ItemStack stack) {
        OriginLockingHelper.stampGuard(stack, player.getUUID(), slot);
        inventory.setItem(slot, stack);
        inventory.setChanged();
        player.containerMenu.broadcastChanges();
    }

    private static void mergeBackIntoCurrentSlot(@NotNull ItemStack current, @NotNull ItemStack restored) {
        if (!current.isStackable()) {
            return;
        }

        int limit = current.getMaxStackSize();
        int moved = Math.min(restored.getCount(), limit - current.getCount());
        if (moved > 0) {
            current.grow(moved);
            restored.shrink(moved);
        }
    }

    private boolean isRecent(@NotNull ServerLevel level, @NotNull OriginLockingHelper.GuardInfo guardInfo) {
        RecentGuard recentGuard = recentGuards.get(guardInfo.id());
        if (recentGuard == null
                || !recentGuard.owner().equals(guardInfo.owner())
                || recentGuard.slot() != guardInfo.slot()) {
            return false;
        }

        long age = level.getGameTime() - recentGuard.gameTime();
        return age >= 0L && age <= MAX_RECENT_GUARD_AGE;
    }

    private void rememberGuard(@NotNull ItemStack stack, long gameTime) {
        OriginLockingHelper.GuardInfo guardInfo = OriginLockingHelper.readGuard(stack);
        if (guardInfo != null) {
            recentGuards.put(guardInfo.id(), new RecentGuard(guardInfo.owner(), guardInfo.slot(), gameTime));
        }
    }

    private void forgetExpiredGuards(long gameTime) {
        Iterator<Map.Entry<UUID, RecentGuard>> iterator = recentGuards.entrySet().iterator();
        while (iterator.hasNext()) {
            RecentGuard recentGuard = iterator.next().getValue();
            if (gameTime - recentGuard.gameTime() > MAX_RECENT_GUARD_AGE) {
                iterator.remove();
            }
        }
    }

    private record RecentGuard(@NotNull UUID owner, int slot, long gameTime) {
    }
}
