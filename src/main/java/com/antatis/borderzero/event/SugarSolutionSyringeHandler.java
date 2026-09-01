package com.antatis.borderzero.event;

import com.antatis.borderzero.item.syringe.normal.SugarSolutionSyringeItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.bus.api.SubscribeEvent;

import org.jetbrains.annotations.NotNull;
public class SugarSolutionSyringeHandler {
    private static final int TICKS_PER_RESTORE = 5 * 20;
    private static final int TICKS_PER_SATURATION_ONLY_RESTORE = 15 * 20;
    private static final int VALUE_COST_PER_RESTORE = 2;
    private static final int FOOD_RESTORE_AMOUNT = 2;
    private static final float FOOD_RESTORE_SATURATION_MODIFIER = 0.25F;
    private static final float SATURATION_ONLY_RESTORE_AMOUNT = 3.0F;

    @SubscribeEvent
    public void onPlayerTick(@NotNull PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!(player instanceof ServerPlayer)) {
            return;
        }

        CompoundTag persistentData = player.getPersistentData();
        int value = persistentData.getInt(SugarSolutionSyringeItem.SUGAR_SOLUTION_VALUE_TAG);
        if (value <= 0) {
            persistentData.remove(SugarSolutionSyringeItem.SUGAR_SOLUTION_TICK_TAG);
            return;
        }

        FoodData foodData = player.getFoodData();
        if (!canRestoreFoodOrSaturation(foodData)) {
            persistentData.putInt(SugarSolutionSyringeItem.SUGAR_SOLUTION_TICK_TAG, TICKS_PER_RESTORE);
            return;
        }

        int ticksPerRestore = getTicksPerRestore(foodData);
        int ticks = persistentData.getInt(SugarSolutionSyringeItem.SUGAR_SOLUTION_TICK_TAG) + 1;
        if (ticks < ticksPerRestore) {
            persistentData.putInt(SugarSolutionSyringeItem.SUGAR_SOLUTION_TICK_TAG, ticks);
            return;
        }

        persistentData.putInt(SugarSolutionSyringeItem.SUGAR_SOLUTION_TICK_TAG, 0);
        persistentData.putInt(
                SugarSolutionSyringeItem.SUGAR_SOLUTION_VALUE_TAG,
                Math.max(0, value - VALUE_COST_PER_RESTORE)
        );

        restoreFoodOrSaturation(foodData);
    }

    private boolean canRestoreFoodOrSaturation(@NotNull FoodData foodData) {
        return foodData.getFoodLevel() < 20 || foodData.getSaturationLevel() < foodData.getFoodLevel();
    }

    private int getTicksPerRestore(@NotNull FoodData foodData) {
        if (foodData.getFoodLevel() < 20) {
            return TICKS_PER_RESTORE;
        }

        return TICKS_PER_SATURATION_ONLY_RESTORE;
    }

    private void restoreFoodOrSaturation(@NotNull FoodData foodData) {
        if (foodData.getFoodLevel() < 20) {
            foodData.eat(FOOD_RESTORE_AMOUNT, FOOD_RESTORE_SATURATION_MODIFIER);
            return;
        }

        float newSaturation = Math.min(
                foodData.getFoodLevel(),
                foodData.getSaturationLevel() + SATURATION_ONLY_RESTORE_AMOUNT
        );
        foodData.setSaturation(newSaturation);
    }
}


