package com.antatis.borderzero.event;

import com.antatis.borderzero.enchantment.OriginLockingHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;
public class OriginLockingSlotGuardHandler {
    private static final long MAX_RECENT_GUARD_AGE = 40L;
    private final Map<GuardKey, RecentGuard> recentGuards = new HashMap<>();

    @SubscribeEvent
    public void onPlayerTick(@NotNull PlayerTickEvent.Post event) {
        if (event.getEntity().level().isClientSide) {
            return;
        }

        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        Inventory inventory = player.getInventory();
        long gameTime = player.serverLevel().getGameTime();
        Map<GuardKey, Integer> seenGuards = new HashMap<>();
        boolean changed = false;

        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            changed |= sanitizeInventoryGuard(player, inventory, slot, stack, gameTime, seenGuards);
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

    private boolean sanitizeInventoryGuard(@NotNull ServerPlayer player, @NotNull Inventory inventory, int slot,
                                           @NotNull ItemStack stack, long gameTime,
                                           @NotNull Map<GuardKey, Integer> seenGuards) {
        if (!OriginLockingHelper.shouldBind(stack)) {
            return OriginLockingHelper.clearGuard(stack);
        }

        UUID playerId = player.getUUID();
        OriginLockingHelper.GuardInfo guardInfo = OriginLockingHelper.readGuard(stack);
        if (guardInfo == null || !playerId.equals(guardInfo.owner()) || guardInfo.slot() != slot) {
            OriginLockingHelper.forceStampGuard(stack, playerId, slot);
            rememberGuard(stack, gameTime);
            rememberSeenGuard(stack, seenGuards, slot);
            return true;
        }

        GuardKey guardKey = new GuardKey(guardInfo.owner(), guardInfo.id());
        if (seenGuards.containsKey(guardKey)) {
            OriginLockingHelper.forceStampGuard(stack, playerId, slot);
            rememberGuard(stack, gameTime);
            rememberSeenGuard(stack, seenGuards, slot);
            return true;
        }

        seenGuards.put(guardKey, slot);
        rememberGuard(stack, gameTime);
        return false;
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

            if (displaceCurrentSlot(player, inventory, slot, current)) {
                putInSlot(player, inventory, slot, restored);
                stack.setCount(0);
                return true;
            }

            return false;
        }

        int freeSlot = inventory.getFreeSlot();
        if (freeSlot >= 0) {
            putInSlot(player, inventory, freeSlot, restored);
            stack.setCount(0);
            return true;
        }

        return false;
    }

    private static void putInSlot(@NotNull ServerPlayer player, @NotNull Inventory inventory, int slot, @NotNull ItemStack stack) {
        OriginLockingHelper.forceStampGuard(stack, player.getUUID(), slot);
        inventory.setItem(slot, stack);
        inventory.setChanged();
        player.containerMenu.broadcastChanges();
    }

    private static boolean displaceCurrentSlot(@NotNull ServerPlayer player, @NotNull Inventory inventory, int slot, @NotNull ItemStack current) {
        if (current.isEmpty()) {
            inventory.setItem(slot, ItemStack.EMPTY);
            return true;
        }

        ItemStack displaced = current.copy();
        OriginLockingHelper.clearGuard(displaced);
        ItemEntity itemEntity = player.drop(displaced, false);
        if (itemEntity == null) {
            return false;
        }

        itemEntity.setPickUpDelay(20);
        inventory.setItem(slot, ItemStack.EMPTY);
        return true;
    }

    private boolean isRecent(@NotNull ServerLevel level, @NotNull OriginLockingHelper.GuardInfo guardInfo) {
        RecentGuard recentGuard = recentGuards.get(new GuardKey(guardInfo.owner(), guardInfo.id()));
        if (recentGuard == null
                || recentGuard.slot() != guardInfo.slot()) {
            return false;
        }

        long age = level.getGameTime() - recentGuard.gameTime();
        return age >= 0L && age <= MAX_RECENT_GUARD_AGE;
    }

    private void rememberGuard(@NotNull ItemStack stack, long gameTime) {
        OriginLockingHelper.GuardInfo guardInfo = OriginLockingHelper.readGuard(stack);
        if (guardInfo != null) {
            recentGuards.put(new GuardKey(guardInfo.owner(), guardInfo.id()), new RecentGuard(guardInfo.slot(), gameTime));
        }
    }

    private void forgetExpiredGuards(long gameTime) {
        Iterator<Map.Entry<GuardKey, RecentGuard>> iterator = recentGuards.entrySet().iterator();
        while (iterator.hasNext()) {
            RecentGuard recentGuard = iterator.next().getValue();
            if (gameTime - recentGuard.gameTime() > MAX_RECENT_GUARD_AGE) {
                iterator.remove();
            }
        }
    }

    private static void rememberSeenGuard(@NotNull ItemStack stack, @NotNull Map<GuardKey, Integer> seenGuards, int slot) {
        OriginLockingHelper.GuardInfo guardInfo = OriginLockingHelper.readGuard(stack);
        if (guardInfo != null) {
            seenGuards.put(new GuardKey(guardInfo.owner(), guardInfo.id()), slot);
        }
    }

    private record GuardKey(@NotNull UUID owner, @NotNull UUID id) {
    }

    private record RecentGuard(int slot, long gameTime) {
    }
}


