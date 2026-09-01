package com.antatis.borderzero.client;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.item.PrototypeShieldProjectorItem;
import com.antatis.borderzero.item.syringe.SyringeItem;
import com.antatis.borderzero.shield.LyraPrototypeShieldStatus;
import com.antatis.borderzero.shield.SelfConsumedEffectAllowlist;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import top.theillusivec4.curios.api.CuriosApi;

import org.jetbrains.annotations.NotNull;
@EventBusSubscriber(
        modid = BorderZero.MOD_ID,
        value = Dist.CLIENT
)
public final class ClientShieldMobEffectBlocker {
    private static ItemStack lastAuthorizedUseStack = ItemStack.EMPTY;

    private ClientShieldMobEffectBlocker() {
    }

    @SubscribeEvent
    public static void onClientTick(@NotNull ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || !player.isUsingItem()) {
            lastAuthorizedUseStack = ItemStack.EMPTY;
            return;
        }

        ItemStack stack = player.getUseItem();
        if (ItemStack.matches(stack, lastAuthorizedUseStack)) {
            return;
        }

        allowSelfConsumedEffects(player, stack);
        lastAuthorizedUseStack = stack.copy();
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onMobEffectApplicable(@NotNull MobEffectEvent.Applicable event) {
        if (event.getEffectInstance().getEffect().value().getCategory() != MobEffectCategory.HARMFUL) {
            return;
        }

        LivingEntity entity = event.getEntity();
        Minecraft minecraft = Minecraft.getInstance();
        Player localPlayer = minecraft.player;
        if (localPlayer == null || entity != localPlayer) {
            return;
        }

        if (SelfConsumedEffectAllowlist.consume(entity, event.getEffectInstance())
                || SyringeItem.isApplyingSyringeEffect()) {
            return;
        }

        if (hasClientShield(localPlayer)) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    private static boolean hasClientShield(@NotNull Player player) {
        if (LyraPrototypeShieldStatus.isClientEnabled()
                && LyraPrototypeShieldStatus.getClientShieldValue() > 0.0F) {
            return true;
        }

        return CuriosApi.getCuriosInventory(player)
                .flatMap(handler -> handler.findFirstCurio(
                        stack -> stack.getItem() instanceof PrototypeShieldProjectorItem
                ))
                .map(slotResult -> PrototypeShieldProjectorItem.getShieldValue(slotResult.stack()) > 0.0F)
                .orElse(false);
    }

    private static void allowSelfConsumedEffects(@NotNull Player player, @NotNull ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }

        allowFoodEffects(player, stack);
        allowPotionEffects(player, stack);
    }

    private static void allowFoodEffects(@NotNull Player player, @NotNull ItemStack stack) {
        if (!stack.has(DataComponents.FOOD)) {
            return;
        }

        FoodProperties foodProperties = stack.getFoodProperties(player);
        if (foodProperties == null) {
            return;
        }

        for (FoodProperties.PossibleEffect possibleEffect : foodProperties.effects()) {
            MobEffectInstance effect = possibleEffect.effect();
            if (effect != null) {
                SelfConsumedEffectAllowlist.allow(player, effect);
            }
        }
    }

    private static void allowPotionEffects(@NotNull Player player, @NotNull ItemStack stack) {
        if (!(stack.getItem() instanceof PotionItem)) {
            return;
        }

        PotionContents potionContents = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
        for (MobEffectInstance effect : potionContents.getAllEffects()) {
            if (!effect.getEffect().value().isInstantenous()) {
                SelfConsumedEffectAllowlist.allow(player, effect);
            }
        }
    }
}


