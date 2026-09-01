package com.antatis.borderzero.event;

import com.antatis.borderzero.shield.SelfConsumedEffectAllowlist;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.bus.api.SubscribeEvent;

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
        if (!stack.has(DataComponents.FOOD)) {
            return;
        }

        FoodProperties foodProperties = stack.getFoodProperties(entity);
        if (foodProperties == null) {
            return;
        }

        for (FoodProperties.PossibleEffect possibleEffect : foodProperties.effects()) {
            MobEffectInstance effect = possibleEffect.effect();
            if (effect != null) {
                SelfConsumedEffectAllowlist.allow(entity, effect);
            }
        }
    }

    private static void allowPotionEffects(@NotNull LivingEntity entity, @NotNull ItemStack stack) {
        if (!(stack.getItem() instanceof PotionItem)) {
            return;
        }

        PotionContents potionContents = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
        for (MobEffectInstance effect : potionContents.getAllEffects()) {
            if (!effect.getEffect().value().isInstantenous()) {
                SelfConsumedEffectAllowlist.allow(entity, effect);
            }
        }
    }
}


