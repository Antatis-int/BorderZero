package com.antatis.borderzero.item.syringe;

import com.antatis.borderzero.registry.ModItems;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.NotNull;
public interface RecoverySyringeItem extends SyringeItem {
    enum CooldownGroup {
        RECOVERY,
        HEALING
    }

    float getHealingRatio();

    MobEffectInstance getRecoveryEffect();

    int getCooldownDuration();

    CooldownGroup getCooldownGroup();

    default @NotNull InteractionResultHolder<ItemStack> useRecoverySyringe(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand, @NotNull Item item) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide) {
            player.heal(player.getMaxHealth() * getHealingRatio());

            MobEffectInstance recoveryEffect = getRecoveryEffect();
            if (recoveryEffect != null) {
                applySyringeEffect(player, recoveryEffect);
            }

            addGroupCooldown(player);
            playUseSoundFromPlayer(level, player);

            stack = consumeAndReturnEmptySyringe(player, hand, stack);
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    default void addGroupCooldown(@NotNull Player player) {
        int cooldownDuration = getCooldownDuration();

        switch (getCooldownGroup()) {
            case RECOVERY:
                player.getCooldowns().addCooldown(ModItems.SIMPLE_RECOVERY_SYRINGE.get(), cooldownDuration);
                player.getCooldowns().addCooldown(ModItems.STANDARD_RECOVERY_SYRINGE.get(), cooldownDuration);
                player.getCooldowns().addCooldown(ModItems.STRONG_RECOVERY_SYRINGE.get(), cooldownDuration);
                player.getCooldowns().addCooldown(ModItems.SPECIAL_RECOVERY_SYRINGE.get(), cooldownDuration);
                break;
            case HEALING:
                player.getCooldowns().addCooldown(ModItems.LAST_HEALING_SYRINGE.get(), cooldownDuration);
                player.getCooldowns().addCooldown(ModItems.LONG_HEALING_SYRINGE.get(), cooldownDuration);
                player.getCooldowns().addCooldown(ModItems.FAST_HEALING_SYRINGE.get(), cooldownDuration);
                player.getCooldowns().addCooldown(ModItems.PERSISTENT_HEALING_SYRINGE.get(), cooldownDuration);
                player.getCooldowns().addCooldown(ModItems.CONDENSED_HEALING_SYRINGE.get(), cooldownDuration);
                player.getCooldowns().addCooldown(ModItems.SPECIAL_HEALING_SYRINGE.get(), cooldownDuration);
                player.getCooldowns().addCooldown(ModItems.VIOLENT_HEALING_SYRINGE.get(), cooldownDuration);
                break;
        }
    }
}
