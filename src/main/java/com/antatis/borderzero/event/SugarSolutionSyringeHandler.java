package com.antatis.borderzero.event;

import com.antatis.borderzero.item.syringe.SugarSolutionSyringeItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class SugarSolutionSyringeHandler {
    private static final int TICKS_PER_RESTORE = 5 * 20;
    private static final int VALUE_COST_PER_RESTORE = 2;
    private static final int FOOD_RESTORE_AMOUNT = 2;
    private static final float SATURATION_MODIFIER = 0.1F;

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Player player = event.player;
        if (!(player instanceof ServerPlayer)) {
            return;
        }

        CompoundTag persistentData = player.getPersistentData();
        int value = persistentData.getInt(SugarSolutionSyringeItem.SUGAR_SOLUTION_VALUE_TAG);
        if (value <= 0) {
            persistentData.remove(SugarSolutionSyringeItem.SUGAR_SOLUTION_TICK_TAG);
            return;
        }

        int ticks = persistentData.getInt(SugarSolutionSyringeItem.SUGAR_SOLUTION_TICK_TAG) + 1;
        if (ticks < TICKS_PER_RESTORE) {
            persistentData.putInt(SugarSolutionSyringeItem.SUGAR_SOLUTION_TICK_TAG, ticks);
            return;
        }

        persistentData.putInt(SugarSolutionSyringeItem.SUGAR_SOLUTION_TICK_TAG, 0);
        persistentData.putInt(
                SugarSolutionSyringeItem.SUGAR_SOLUTION_VALUE_TAG,
                Math.max(0, value - VALUE_COST_PER_RESTORE)
        );

        FoodData foodData = player.getFoodData();
        foodData.eat(FOOD_RESTORE_AMOUNT, SATURATION_MODIFIER);
    }
}
