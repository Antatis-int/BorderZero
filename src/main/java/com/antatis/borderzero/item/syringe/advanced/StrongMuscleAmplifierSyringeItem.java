package com.antatis.borderzero.item.syringe.advanced;

import org.jetbrains.annotations.NotNull;

import com.antatis.borderzero.item.syringe.SyringeItem;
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

public class StrongMuscleAmplifierSyringeItem extends Item implements SyringeItem {
    private static final int STRENGTH_DURATION = 3 * 60 * 20, STRENGTH_AMPLIFIER = 1, COOLDOWN_DURATION = 10 * 20;
    public StrongMuscleAmplifierSyringeItem(@NotNull Properties properties) { super(properties.stacksTo(64)); }
    @Override public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) { ItemStack stack=player.getItemInHand(hand); if(!level.isClientSide){ applySyringeEffect(player, new MobEffectInstance(MobEffects.DAMAGE_BOOST,STRENGTH_DURATION,STRENGTH_AMPLIFIER)); LongMuscleAmplifierSyringeItem.addAll(player,COOLDOWN_DURATION); playUseSoundFromPlayer(level,player); stack=consumeAndReturnEmptySyringe(player,hand,stack);} return InteractionResultHolder.sidedSuccess(stack,level.isClientSide);}
    @Override public @NotNull Component getName(@NotNull ItemStack stack){return super.getName(stack).copy().withStyle(ChatFormatting.AQUA);}
}
