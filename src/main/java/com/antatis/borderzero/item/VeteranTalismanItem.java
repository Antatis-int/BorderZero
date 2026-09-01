package com.antatis.borderzero.item;

import com.antatis.borderzero.util.ItemStackDataHelper;
import org.jetbrains.annotations.NotNull;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.SlotContext;

import java.util.List;

public class VeteranTalismanItem extends CuriosItem {
    public static final String COOLDOWN_UNTIL_TAG = "BorderZeroVeteranTalismanCooldownUntil";
    public static final int COOLDOWN_TICKS = 10 * 60 * 20;
    public static final int RESISTANCE_DURATION_TICKS = 3 * 20;
    public static final int RESISTANCE_AMPLIFIER = 4;
    public static final float RECOVERY_HEALTH_RATIO = 0.10F;

    public VeteranTalismanItem(@NotNull Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    protected void equipmentTick(@NotNull LivingEntity livingEntity) {

    }

    @Override
    public void curioTick(@NotNull SlotContext slotContext, @NotNull ItemStack stack) {
        super.curioTick(slotContext, stack);
        syncCooldownTag(slotContext.entity(), stack);
    }

    @Override
    public void inventoryTick(@NotNull ItemStack stack, @NotNull Level level, @NotNull Entity entity, int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        if (entity instanceof LivingEntity livingEntity) {
            syncCooldownTag(livingEntity, stack);
        }
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.border_zero.veteran_talisman.lore_1")
                .withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.translatable("tooltip.border_zero.veteran_talisman.lore_2")
                .withStyle(ChatFormatting.YELLOW));

        Level level = context.level();
        if (level == null || !ItemStackDataHelper.hasCustomData(stack)) {
            return;
        }

        long cooldownUntil = ItemStackDataHelper.getLong(stack, COOLDOWN_UNTIL_TAG);
        long remainingTicks = cooldownUntil - level.getGameTime();

        if (remainingTicks <= 0) {
            return;
        }

        long remainingSeconds = (remainingTicks + 19) / 20;
        long minutes = remainingSeconds / 60;
        long seconds = remainingSeconds % 60;

        tooltip.add(Component.translatable(
                "tooltip.border_zero.veteran_talisman.cooldown",
                minutes,
                seconds
        ).withStyle(ChatFormatting.GRAY));
    }

    public static void clearCooldownTag(@NotNull ItemStack stack) {
        if (ItemStackDataHelper.hasCustomData(stack)) {
            ItemStackDataHelper.remove(stack, COOLDOWN_UNTIL_TAG);
        }
    }

    private static void syncCooldownTag(@NotNull LivingEntity livingEntity, @NotNull ItemStack stack) {
        if (livingEntity.level().isClientSide) {
            return;
        }

        long cooldownUntil = livingEntity.getPersistentData().getLong(COOLDOWN_UNTIL_TAG);
        if (cooldownUntil > livingEntity.level().getGameTime()) {
            ItemStackDataHelper.putLong(stack, COOLDOWN_UNTIL_TAG, cooldownUntil);
            return;
        }

        livingEntity.getPersistentData().remove(COOLDOWN_UNTIL_TAG);
        clearCooldownTag(stack);
    }
}
