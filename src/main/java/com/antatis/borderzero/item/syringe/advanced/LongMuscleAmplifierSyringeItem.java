package com.antatis.borderzero.item.syringe.advanced;

import org.jetbrains.annotations.NotNull;

import com.antatis.borderzero.item.syringe.SyringeItem;
import com.antatis.borderzero.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class LongMuscleAmplifierSyringeItem extends Item implements SyringeItem {
    private static final int STRENGTH_DURATION = 12 * 60 * 20;
    private static final int STRENGTH_AMPLIFIER = 0;
    private static final int COOLDOWN_DURATION = 10 * 20;
    public LongMuscleAmplifierSyringeItem(@NotNull Properties properties) { super(properties.stacksTo(64)); }
    @Override public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) { return useSyringe(level, player, hand); }
    private InteractionResultHolder<ItemStack> useSyringe(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) { applySyringeEffect(player, new MobEffectInstance(MobEffects.DAMAGE_BOOST, STRENGTH_DURATION, STRENGTH_AMPLIFIER)); addGroupCooldown(player); playUseSoundFromPlayer(level, player); stack = consumeAndReturnEmptySyringe(player, hand, stack); }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
    @Override public @NotNull Component getName(@NotNull ItemStack stack) { return super.getName(stack).copy().withStyle(ChatFormatting.AQUA); }
    private static void addGroupCooldown(@NotNull Player player) { addAll(player, COOLDOWN_DURATION); }
    public static void addAll(@NotNull Player player, int cooldown) {
        player.getCooldowns().addCooldown(ModItems.MUSCLE_AMPLIFIER_SYRINGE.get(), cooldown); player.getCooldowns().addCooldown(ModItems.LONG_MUSCLE_AMPLIFIER_SYRINGE.get(), cooldown); player.getCooldowns().addCooldown(ModItems.PERSISTENT_MUSCLE_AMPLIFIER_SYRINGE.get(), cooldown); player.getCooldowns().addCooldown(ModItems.PERPETUAL_MUSCLE_AMPLIFIER_SYRINGE.get(), cooldown); player.getCooldowns().addCooldown(ModItems.STRONG_MUSCLE_AMPLIFIER_SYRINGE.get(), cooldown); player.getCooldowns().addCooldown(ModItems.CONDENSED_MUSCLE_AMPLIFIER_SYRINGE.get(), cooldown); player.getCooldowns().addCooldown(ModItems.VIOLENT_MUSCLE_AMPLIFIER_SYRINGE.get(), cooldown);
    }
}
