package com.antatis.borderzero.event;

import com.antatis.borderzero.shield.SelfConsumedEffectAllowlist;
import com.mojang.datafixers.util.Pair;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import org.jetbrains.annotations.NotNull;
public class SelfConsumedEffectAllowlistHandler {
    @SubscribeEvent
    public void onItemUseStart(@NotNull LivingEntityUseItemEvent.Start event) {
        LivingEntity entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel)) {
            return;
        }

        ItemStack stack = event.getItem();
        if (stack.isEmpty()) {
            return;
        }

        allowFoodEffects(entity, stack);
        allowPotionEffects(entity, stack);
    }

    @SubscribeEvent
    public void onItemUseFinish(@NotNull LivingEntityUseItemEvent.Finish event) {
        LivingEntity entity = event.getEntity();
        if (entity.level() instanceof ServerLevel) {
            SelfConsumedEffectAllowlist.clear(entity);
        }
    }

    private static void allowFoodEffects(@NotNull LivingEntity entity, @NotNull ItemStack stack) {
        if (!stack.isEdible()) {
            return;
        }

        FoodProperties foodProperties = stack.getFoodProperties(entity);
        if (foodProperties == null) {
            return;
        }

        for (Pair<MobEffectInstance, Float> pair : foodProperties.getEffects()) {
            MobEffectInstance effect = pair.getFirst();
            if (effect != null) {
                SelfConsumedEffectAllowlist.allow(entity, effect);
            }
        }
    }

    private static void allowPotionEffects(@NotNull LivingEntity entity, @NotNull ItemStack stack) {
        if (!(stack.getItem() instanceof PotionItem)) {
            return;
        }

        for (MobEffectInstance effect : PotionUtils.getMobEffects(stack)) {
            if (!effect.getEffect().isInstantenous()) {
                SelfConsumedEffectAllowlist.allow(entity, effect);
            }
        }
    }
}
