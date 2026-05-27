package com.antatis.borderzero.event;

import com.antatis.borderzero.registry.ModItems;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class DustLightThrusterElytraProtectionHandler {
    private final Map<UUID, List<ProtectedStackSnapshot>> damageBeforeTick = new HashMap<>();

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        Player player = event.player;
        if (player.level().isClientSide) {
            return;
        }

        UUID playerId = player.getUUID();
        if (event.phase == TickEvent.Phase.START) {
            recordProtectedStackDamage(playerId, player);
            return;
        }

        restoreProtectedStackDamage(playerId, player);
    }

    private void recordProtectedStackDamage(UUID playerId, Player player) {
        if (!canProtect(player)) {
            damageBeforeTick.remove(playerId);
            return;
        }

        List<ProtectedStackSnapshot> snapshots = collectProtectedSnapshots(player);
        if (snapshots.isEmpty()) {
            damageBeforeTick.remove(playerId);
            return;
        }

        damageBeforeTick.put(playerId, snapshots);
    }

    private void restoreProtectedStackDamage(UUID playerId, Player player) {
        List<ProtectedStackSnapshot> snapshots = damageBeforeTick.remove(playerId);
        if (snapshots == null || snapshots.isEmpty() || !canProtect(player)) {
            return;
        }

        for (ProtectedStackSnapshot snapshot : snapshots) {
            ItemStack currentStack = snapshot.location().resolve(player);
            if (!isSameProtectedStack(player, currentStack, snapshot)) {
                continue;
            }

            if (currentStack.getDamageValue() > snapshot.damageBefore()) {
                currentStack.setDamageValue(snapshot.damageBefore());
            }
        }
    }

    private static List<ProtectedStackSnapshot> collectProtectedSnapshots(Player player) {
        List<ProtectedStackSnapshot> snapshots = new ArrayList<>();

        ItemStack chestStack = player.getItemBySlot(EquipmentSlot.CHEST);
        addSnapshotIfElytraLike(player, snapshots, StackLocation.chestSlot(), chestStack);

        CuriosApi.getCuriosInventory(player).ifPresent(handler -> {
            for (Map.Entry<String, ICurioStacksHandler> entry : handler.getCurios().entrySet()) {
                IDynamicStackHandler stacks = entry.getValue().getStacks();
                for (int slot = 0; slot < stacks.getSlots(); slot++) {
                    addSnapshotIfElytraLike(
                            player,
                            snapshots,
                            StackLocation.curio(entry.getKey(), slot),
                            stacks.getStackInSlot(slot)
                    );
                }
            }
        });

        return snapshots;
    }

    private static void addSnapshotIfElytraLike(
            Player player,
            List<ProtectedStackSnapshot> snapshots,
            StackLocation location,
            ItemStack stack
    ) {
        if (isProtectableElytraLikeStack(player, stack)) {
            snapshots.add(new ProtectedStackSnapshot(location, stack.getItem().builtInRegistryHolder().key().location().toString(), stack.getDamageValue()));
        }
    }

    private static boolean canProtect(Player player) {
        return player.isFallFlying()
                && hasDustLightThrusterEquipped(player);
    }

    private static boolean isSameProtectedStack(Player player, ItemStack stack, ProtectedStackSnapshot snapshot) {
        return isProtectableElytraLikeStack(player, stack)
                && Objects.equals(stack.getItem().builtInRegistryHolder().key().location().toString(), snapshot.itemId());
    }

    private static boolean isProtectableElytraLikeStack(Player player, ItemStack stack) {
        return !stack.isEmpty()
                && !stack.is(ModItems.DUST_LIGHT_THRUSTER.get())
                && stack.isDamageableItem()
                && stack.canElytraFly(player);
    }

    private static boolean hasDustLightThrusterEquipped(Player player) {
        return CuriosApi.getCuriosInventory(player)
                .map(curiosInventory -> curiosInventory.isEquipped(ModItems.DUST_LIGHT_THRUSTER.get()))
                .orElse(false);
    }

    private record ProtectedStackSnapshot(StackLocation location, String itemId, int damageBefore) {
    }

    private record StackLocation(String curioIdentifier, int curioSlot, boolean chest) {
        private static StackLocation chestSlot() {
            return new StackLocation("", -1, true);
        }

        private static StackLocation curio(String identifier, int slot) {
            return new StackLocation(identifier, slot, false);
        }

        private ItemStack resolve(Player player) {
            if (chest) {
                return player.getItemBySlot(EquipmentSlot.CHEST);
            }

            ItemStack[] resolvedStack = new ItemStack[] {ItemStack.EMPTY};
            CuriosApi.getCuriosInventory(player).ifPresent(handler -> handler.getStacksHandler(curioIdentifier)
                    .ifPresent(stacksHandler -> {
                        IDynamicStackHandler stacks = stacksHandler.getStacks();
                        if (curioSlot >= 0 && curioSlot < stacks.getSlots()) {
                            resolvedStack[0] = stacks.getStackInSlot(curioSlot);
                        }
                    }));
            return resolvedStack[0];
        }
    }
}
