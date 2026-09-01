package com.antatis.borderzero.event;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.item.DustLightThrusterItem;
import com.antatis.borderzero.registry.ModEnchantments;
import com.antatis.borderzero.registry.ModItems;
import com.antatis.borderzero.util.ItemStackDataHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import top.theillusivec4.curios.api.CuriosApi;

import org.jetbrains.annotations.NotNull;
public class DustLightThrusterSelfChargingHandler {
    private static final ResourceKey<Level> ETERNAL_SHINING_STAR_PLAINS = ResourceKey.create(
            Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID, "eternal_shining_star_plains")
    );

    private static final String SELF_CHARGING_TICKS_TAG = "BorderZeroDustLightThrusterSelfChargingTicks";
    private static final int ETERNAL_SHINING_STAR_PLAINS_CHARGE_TICKS = 40;
    private static final int OTHER_DIMENSION_CHARGE_TICKS = 100;
    private static final int FUEL_PER_CHARGE = 1;

    @SubscribeEvent
    public void onPlayerTick(@NotNull PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) {
            return;
        }

        CuriosApi.getCuriosInventory(player).ifPresent(handler -> handler.findFirstCurio(ModItems.DUST_LIGHT_THRUSTER.get())
                .map(slotResult -> slotResult.stack())
                .ifPresent(stack -> tickSelfCharging(player, stack)));
    }

    private static void tickSelfCharging(@NotNull Player player, @NotNull ItemStack stack) {
        if (ModEnchantments.getLevel(stack, ModEnchantments.SELF_CHARGING) <= 0) {
            resetSelfChargingTicks(stack);
            return;
        }

        if (DustLightThrusterItem.getFuel(stack) >= DustLightThrusterItem.getMaxFuel(stack)) {
            resetSelfChargingTicks(stack);
            return;
        }

        int chargeTicks = player.level().dimension().equals(ETERNAL_SHINING_STAR_PLAINS)
                ? ETERNAL_SHINING_STAR_PLAINS_CHARGE_TICKS
                : OTHER_DIMENSION_CHARGE_TICKS;
        int ticks = ItemStackDataHelper.getInt(stack, SELF_CHARGING_TICKS_TAG) + 1;

        if (ticks < chargeTicks) {
            ItemStackDataHelper.putInt(stack, SELF_CHARGING_TICKS_TAG, ticks);
            return;
        }

        if (DustLightThrusterItem.addFuel(stack, FUEL_PER_CHARGE)) {
            ItemStackDataHelper.putInt(stack, SELF_CHARGING_TICKS_TAG, ticks - chargeTicks);
            return;
        }

        resetSelfChargingTicks(stack);
    }

    private static void resetSelfChargingTicks(@NotNull ItemStack stack) {
        if (ItemStackDataHelper.hasCustomData(stack)) {
            ItemStackDataHelper.putInt(stack, SELF_CHARGING_TICKS_TAG, 0);
        }
    }
}


