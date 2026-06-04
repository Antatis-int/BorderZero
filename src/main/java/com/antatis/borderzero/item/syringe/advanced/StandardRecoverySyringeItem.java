package com.antatis.borderzero.item.syringe.advanced;

import org.jetbrains.annotations.NotNull;

import com.antatis.borderzero.item.syringe.RecoverySyringeItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class StandardRecoverySyringeItem extends Item implements RecoverySyringeItem {
    private static final float HEALING_RATIO = 0.5F;
    private static final int COOLDOWN_DURATION = 5 * 20;

    public StandardRecoverySyringeItem(@NotNull Properties properties) {
        super(properties.stacksTo(64));
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        return useRecoverySyringe(level, player, hand, this);
    }

    @Override
    public float getHealingRatio() {
        return HEALING_RATIO;
    }

    @Override
    public MobEffectInstance getRecoveryEffect() {
        return null;
    }

    @Override
    public int getCooldownDuration() {
        return COOLDOWN_DURATION;
    }

    @Override
    public @NotNull CooldownGroup getCooldownGroup() {
        return CooldownGroup.RECOVERY;
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        return super.getName(stack).copy().withStyle(ChatFormatting.AQUA);
    }
}
