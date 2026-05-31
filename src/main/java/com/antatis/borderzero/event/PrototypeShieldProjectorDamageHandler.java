package com.antatis.borderzero.event;

import com.antatis.borderzero.item.PrototypeShieldProjectorItem;
import com.antatis.borderzero.item.syringe.SyringeItem;
import com.antatis.borderzero.registry.ModSoundEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.UseAnim;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

import java.util.List;

public class PrototypeShieldProjectorDamageHandler {
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onLivingAttack(LivingAttackEvent event) {
        if (event.isCanceled() || event.getAmount() <= 0.0F) {
            return;
        }

        LivingEntity entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        CuriosApi.getCuriosInventory(entity).ifPresent(handler -> {
            List<SlotResult> projectors = handler.findCurios(
                    stack -> stack.getItem() instanceof PrototypeShieldProjectorItem
            );

            if (projectors.isEmpty()) {
                return;
            }

            SlotResult projector = projectors.get(0);
            if (PrototypeShieldProjectorItem.getShieldValue(projector.stack()) <= 0.0F) {
                return;
            }

            float shieldDamage = PrototypeShieldProjectorItem.estimateFinalShieldDamage(
                    entity,
                    event.getSource(),
                    event.getAmount()
            );
            if (shieldDamage <= 0.0F) {
                event.setCanceled(true);
                return;
            }

            boolean depleted = PrototypeShieldProjectorItem.absorbDamage(
                    projector.stack(),
                    shieldDamage,
                    serverLevel.getGameTime()
            );
            PrototypeShieldProjectorItem.playShieldSound(
                    entity,
                    depleted
                            ? ModSoundEvents.PROTOTYPE_SHIELD_PROJECTOR_OVERLOAD_POWERDOWN.get()
                            : ModSoundEvents.PROTOTYPE_SHIELD_PROJECTOR_HURT.get()
            );
            event.setCanceled(true);
        });
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onMobEffectApplicable(MobEffectEvent.Applicable event) {
        if (event.getEffectInstance().getEffect().getCategory() != MobEffectCategory.HARMFUL) {
            return;
        }

        LivingEntity entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel)) {
            return;
        }

        if (isSelfConsumedEffect(entity) || SyringeItem.isApplyingSyringeEffect()) {
            return;
        }

        CuriosApi.getCuriosInventory(entity).ifPresent(handler -> {
            List<SlotResult> projectors = handler.findCurios(
                    stack -> stack.getItem() instanceof PrototypeShieldProjectorItem
            );

            if (!projectors.isEmpty()
                    && PrototypeShieldProjectorItem.getShieldValue(projectors.get(0).stack()) > 0.0F) {
                event.setResult(Event.Result.DENY);
            }
        });
    }

    private static boolean isSelfConsumedEffect(LivingEntity entity) {
        if (!entity.isUsingItem()) {
            return false;
        }

        ItemStack stack = entity.getUseItem();
        if (stack.isEmpty()) {
            return false;
        }

        UseAnim useAnim = stack.getUseAnimation();
        return stack.isEdible()
                || stack.getItem() instanceof PotionItem
                || useAnim == UseAnim.EAT
                || useAnim == UseAnim.DRINK;
    }
}
