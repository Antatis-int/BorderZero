package com.antatis.borderzero.item.syringe;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public interface RecoverySyringeItem extends SyringeItem {
    float getHealingRatio();

    MobEffectInstance getRecoveryEffect();

    int getCooldownDuration();

    default InteractionResultHolder<ItemStack> useRecoverySyringe(Level level, Player player, InteractionHand hand, Item item) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide) {
            player.heal(player.getMaxHealth() * getHealingRatio());

            MobEffectInstance recoveryEffect = getRecoveryEffect();
            if (recoveryEffect != null) {
                player.addEffect(recoveryEffect);
            }

            player.getCooldowns().addCooldown(item, getCooldownDuration());
            playUseSoundFromPlayer(level, player);

            consumeAndReturnEmptySyringe(player, stack);
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
