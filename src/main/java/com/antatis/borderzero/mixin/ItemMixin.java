package com.antatis.borderzero.mixin;

import com.antatis.borderzero.nano.NanoMetalConsumption;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public class ItemMixin {
    @Inject(method = {"use", "m_7203_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void borderZero$use(
            @NotNull Level level,
            @NotNull Player player,
            @NotNull InteractionHand hand,
            @NotNull CallbackInfoReturnable<InteractionResultHolder<ItemStack>> callback
    ) {
        ItemStack stack = player.getItemInHand(hand);
        if (NanoMetalConsumption.isNanoMetal(stack)
                && player.getPersistentData().getBoolean(NanoMetalConsumption.getUsePermissionKey(stack))) {
            player.startUsingItem(hand);
            callback.setReturnValue(InteractionResultHolder.consume(stack));
        }
    }

    @Inject(method = {"getUseAnimation", "m_6164_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void borderZero$getUseAnimation(@NotNull ItemStack stack, @NotNull CallbackInfoReturnable<UseAnim> callback) {
        if (NanoMetalConsumption.isNanoMetal(stack)) {
            callback.setReturnValue(UseAnim.EAT);
        }
    }

    @Inject(method = {"getUseDuration", "m_8105_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void borderZero$getUseDuration(
            @NotNull ItemStack stack,
            @NotNull LivingEntity livingEntity,
            @NotNull CallbackInfoReturnable<Integer> callback
    ) {
        int duration = NanoMetalConsumption.getUseDuration(stack);
        if (duration > 0) {
            callback.setReturnValue(duration);
        }
    }

    @Inject(method = {"finishUsingItem", "m_5922_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void borderZero$finishUsingItem(
            @NotNull ItemStack stack,
            @NotNull Level level,
            @NotNull LivingEntity livingEntity,
            @NotNull CallbackInfoReturnable<ItemStack> callback
    ) {
        if (!NanoMetalConsumption.isNanoMetal(stack)
                || !(livingEntity instanceof Player player)
                || !player.getPersistentData().getBoolean(NanoMetalConsumption.getUsePermissionKey(stack))) {
            return;
        }

        level.playSound(null, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(),
                livingEntity.getEatingSound(stack), SoundSource.NEUTRAL, 1.0F,
                1.0F + (level.random.nextFloat() - level.random.nextFloat()) * 0.4F);
        livingEntity.gameEvent(GameEvent.EAT);
        callback.setReturnValue(stack);
    }
}
