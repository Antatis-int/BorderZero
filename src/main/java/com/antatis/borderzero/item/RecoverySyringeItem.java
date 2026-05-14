package com.antatis.borderzero.item;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public interface RecoverySyringeItem {
    float getHealingRatio();

    MobEffectInstance getRecoveryEffect();

    int getCooldownDuration();

    SoundEvent getUseSound();

    default InteractionResultHolder<ItemStack> useRecoverySyringe(Level level, Player player, InteractionHand hand, Item item) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide) {
            player.heal(player.getMaxHealth() * getHealingRatio());

            MobEffectInstance recoveryEffect = getRecoveryEffect();
            if (recoveryEffect != null) {
                player.addEffect(recoveryEffect);
            }

            player.getCooldowns().addCooldown(item, getCooldownDuration());
            level.playSound(null, player.blockPosition(), getUseSound(), SoundSource.PLAYERS, 1.0F, 1.0F);

            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
