package com.antatis.borderzero.client;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.item.PrototypeShieldProjectorItem;
import com.antatis.borderzero.item.syringe.SyringeItem;
import com.antatis.borderzero.shield.LyraPrototypeShieldStatus;
import com.antatis.borderzero.shield.ShieldEffectSyncState;
import com.antatis.borderzero.shield.SelfConsumedEffectAllowlist;
import com.mojang.datafixers.util.Pair;
import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import top.theillusivec4.curios.api.CuriosApi;

import org.jetbrains.annotations.NotNull;
@Mod.EventBusSubscriber(
        modid = BorderZero.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE,
        value = Dist.CLIENT
)
public final class ClientShieldMobEffectBlocker {
    private static ItemStack lastAuthorizedUseStack = ItemStack.EMPTY;

    private ClientShieldMobEffectBlocker() {
    }

    @SubscribeEvent
    public static void onClientTick(@NotNull TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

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
        if (ShieldEffectSyncState.isApplyingServerEffectSync()) {
            return;
        }

        if (event.getEffectInstance().getEffect().getCategory() != MobEffectCategory.HARMFUL) {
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

        // Harmful effects are authorized by the server; shield snapshots reconcile the display.
    }

    private static boolean hasClientShield(@NotNull Player player) {
        if (LyraPrototypeShieldStatus.isClientEnabled()
                && LyraPrototypeShieldStatus.getClientShieldValue() > 0.0F) {
            return true;
        }

        return CuriosApi.getCuriosInventory(player)
                .resolve()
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
        if (!stack.isEdible()) {
            return;
        }

        FoodProperties foodProperties = stack.getFoodProperties(player);
        if (foodProperties == null) {
            return;
        }

        for (Pair<MobEffectInstance, Float> pair : foodProperties.getEffects()) {
            MobEffectInstance effect = pair.getFirst();
            if (effect != null) {
                SelfConsumedEffectAllowlist.allow(player, effect);
            }
        }
    }

    private static void allowPotionEffects(@NotNull Player player, @NotNull ItemStack stack) {
        if (!(stack.getItem() instanceof PotionItem)) {
            return;
        }

        for (MobEffectInstance effect : PotionUtils.getMobEffects(stack)) {
            if (!effect.getEffect().isInstantenous()) {
                SelfConsumedEffectAllowlist.allow(player, effect);
            }
        }
    }
}
