package com.antatis.borderzero.event;

import com.antatis.borderzero.enchantment.OriginLockingHelper;
import com.antatis.borderzero.world.storage.OriginLockingSavedData;
import com.mojang.logging.LogUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;
public class OriginLockingDeathHandler {
    private static final Logger LOGGER = LogUtils.getLogger();

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onLivingDeath(@NotNull LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }

        if (player.isSpectator() || level.getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) {
            return;
        }

        List<OriginLockingSavedData.Entry> capturedEntries = captureEntries(player, level);
        if (capturedEntries.isEmpty()) {
            return;
        }

        UUID playerId = player.getUUID();
        MinecraftServer server = level.getServer();
        OriginLockingSavedData savedData = OriginLockingSavedData.get(level);
        List<OriginLockingSavedData.Entry> allEntries = OriginLockingSavedData.mergeEntries(
                savedData.getPending(playerId),
                OriginLockingSavedData.readSidecar(server, playerId)
        );
        allEntries = OriginLockingSavedData.mergeEntries(allEntries, capturedEntries);

        if (!OriginLockingSavedData.writeSidecar(server, playerId, allEntries)) {
            LOGGER.error("Origin Locking capture aborted for {} because the recovery file could not be written", playerId);
            return;
        }

        savedData.mergePending(playerId, allEntries);
        server.overworld().getDataStorage().save();
        removeCapturedItems(player, capturedEntries);
    }

    @SubscribeEvent
    public void onPlayerRespawn(@NotNull PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            restorePendingItems(player);
        }
    }

    @SubscribeEvent
    public void onPlayerLoggedIn(@NotNull PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            restorePendingItems(player);
        }
    }

    private static List<OriginLockingSavedData.Entry> captureEntries(ServerPlayer player, ServerLevel level) {
        Inventory inventory = player.getInventory();
        UUID transactionId = UUID.randomUUID();
        long gameTime = level.getGameTime();
        long realTime = System.currentTimeMillis();
        List<OriginLockingSavedData.Entry> entries = new ArrayList<>();

        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (OriginLockingHelper.shouldBind(stack)) {
                entries.add(new OriginLockingSavedData.Entry(
                        transactionId,
                        slot,
                        stack.copy(),
                        level.registryAccess(),
                        gameTime,
                        realTime
                ));
            }
        }

        return entries;
    }

    private static void removeCapturedItems(@NotNull ServerPlayer player, @NotNull List<OriginLockingSavedData.Entry> entries) {
        Inventory inventory = player.getInventory();

        for (OriginLockingSavedData.Entry entry : entries) {
            int slot = entry.slot();
            if (slot >= 0 && slot < inventory.getContainerSize() && OriginLockingHelper.shouldBind(inventory.getItem(slot))) {
                inventory.setItem(slot, ItemStack.EMPTY);
            }
        }

        inventory.setChanged();
    }

    private static void restorePendingItems(@NotNull ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        UUID playerId = player.getUUID();
        MinecraftServer server = level.getServer();
        OriginLockingSavedData savedData = OriginLockingSavedData.get(level);
        List<OriginLockingSavedData.Entry> entries = OriginLockingSavedData.mergeEntries(
                savedData.getPending(playerId),
                OriginLockingSavedData.readSidecar(server, playerId)
        );

        if (entries.isEmpty()) {
            return;
        }

        for (OriginLockingSavedData.Entry entry : entries) {
            ItemStack stack = entry.stack(level.registryAccess());
            if (stack.isEmpty()) {
                continue;
            }

            restoreStack(player, entry.slot(), stack);
        }

        player.getInventory().setChanged();
        savedData.clearPending(playerId);
        server.overworld().getDataStorage().save();
        server.getPlayerList().saveAll();
        OriginLockingSavedData.deleteSidecar(server, playerId);
    }

    private static void restoreStack(@NotNull ServerPlayer player, int preferredSlot, @NotNull ItemStack stack) {
        Inventory inventory = player.getInventory();

        if (preferredSlot >= 0
                && preferredSlot < inventory.getContainerSize()
                && inventory.getItem(preferredSlot).isEmpty()) {
            inventory.setItem(preferredSlot, stack.copy());
            stack.setCount(0);
            return;
        }

        inventory.add(stack);
        if (!stack.isEmpty()) {
            player.drop(stack, false);
            stack.setCount(0);
        }
    }
}


