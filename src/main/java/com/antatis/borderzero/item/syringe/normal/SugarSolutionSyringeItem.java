package com.antatis.borderzero.item.syringe.normal;

import org.jetbrains.annotations.NotNull;

import com.antatis.borderzero.item.syringe.SyringeItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class SugarSolutionSyringeItem extends Item implements SyringeItem {
    public static final String SUGAR_SOLUTION_VALUE_TAG = "BorderZeroSugarSolutionValue";
    public static final String SUGAR_SOLUTION_TICK_TAG = "BorderZeroSugarSolutionTicks";
    public static final int MAX_VALUE = 40;
    public static final int VALUE_PER_USE = 10;
    public static final int COOLDOWN_DURATION = 20 * 20;

    public SugarSolutionSyringeItem(@NotNull Properties properties) {
        super(properties.stacksTo(64));
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide) {
            CompoundTag persistentData = player.getPersistentData();
            int value = persistentData.getInt(SUGAR_SOLUTION_VALUE_TAG);
            persistentData.putInt(SUGAR_SOLUTION_VALUE_TAG, Math.min(MAX_VALUE, value + VALUE_PER_USE));

            player.getCooldowns().addCooldown(this, COOLDOWN_DURATION);
            playUseSoundFromPlayer(level, player);
            stack = consumeAndReturnEmptySyringe(player, hand, stack);
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
