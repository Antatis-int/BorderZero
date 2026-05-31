package com.antatis.borderzero.item.syringe.premium;

import org.jetbrains.annotations.NotNull;

import com.antatis.borderzero.item.syringe.SyringeItem;
import com.antatis.borderzero.item.syringe.advanced.LongMuscleAmplifierSyringeItem;
import net.minecraft.ChatFormatting; import net.minecraft.network.chat.Component; import net.minecraft.world.InteractionHand; import net.minecraft.world.InteractionResultHolder; import net.minecraft.world.effect.MobEffectInstance; import net.minecraft.world.effect.MobEffects; import net.minecraft.world.entity.player.Player; import net.minecraft.world.item.Item; import net.minecraft.world.item.ItemStack; import net.minecraft.world.level.Level;
public class PersistentMuscleAmplifierSyringeItem extends Item implements SyringeItem { private static final int STRENGTH_DURATION=24*60*20, STRENGTH_AMPLIFIER=0, COOLDOWN_DURATION=10*20; public PersistentMuscleAmplifierSyringeItem(Properties p){super(p.stacksTo(64));} @Override public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level l, @NotNull Player p, @NotNull InteractionHand h){ItemStack s=p.getItemInHand(h); if(!l.isClientSide){applySyringeEffect(p, new MobEffectInstance(MobEffects.DAMAGE_BOOST,STRENGTH_DURATION,STRENGTH_AMPLIFIER)); LongMuscleAmplifierSyringeItem.addAll(p,COOLDOWN_DURATION); playUseSoundFromPlayer(l,p); s=consumeAndReturnEmptySyringe(p,h,s);} return InteractionResultHolder.sidedSuccess(s,l.isClientSide);} @Override public @NotNull Component getName(@NotNull ItemStack s){return super.getName(s).copy().withStyle(ChatFormatting.YELLOW);} }
