package com.antatis.borderzero.event;

import com.antatis.borderzero.item.PrototypeShieldProjectorItem;
import com.antatis.borderzero.item.syringe.SyringeItem;
import com.antatis.borderzero.registry.ModSoundEvents;
import com.antatis.borderzero.shield.SelfConsumedEffectAllowlist;
import com.antatis.borderzero.shield.LyraPrototypeShieldStatus;
import com.antatis.borderzero.shield.NanoShieldStatus;
import com.antatis.borderzero.shield.PrototypeShieldLogic;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingBreatheEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

import java.util.List;

import org.jetbrains.annotations.NotNull;
public class PrototypeShieldProjectorDamageHandler {
    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onLivingAttack(@NotNull LivingAttackEvent event) {
        if (event.isCanceled() || event.getAmount() <= 0.0F) {
            return;
        }

        LivingEntity entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        if (LyraPrototypeShieldStatus.isLyra(entity) || NanoShieldStatus.isNanoMachine(entity)) {
            return;
        }

        if (entity.isDamageSourceBlocked(event.getSource())) {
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

            if (PrototypeShieldLogic.shouldDrowningBypassShield(entity, event.getSource())) {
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
            PrototypeShieldLogic.knockbackBlockedAttacker(entity, event.getSource());
            event.setCanceled(true);
        });
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onLivingBreathe(@NotNull LivingBreatheEvent event) {
        if (event.canBreathe() || event.getConsumeAirAmount() <= 0) {
            return;
        }

        LivingEntity entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel)) {
            return;
        }

        if (LyraPrototypeShieldStatus.isLyra(entity)) {
            return;
        }

        CuriosApi.getCuriosInventory(entity).ifPresent(handler -> {
            List<SlotResult> projectors = handler.findCurios(
                    stack -> stack.getItem() instanceof PrototypeShieldProjectorItem
            );

            if (projectors.isEmpty()
                    || PrototypeShieldProjectorItem.getShieldValue(projectors.get(0).stack()) <= 0.0F) {
                return;
            }

            if (entity.getRandom().nextInt(2) > 0) {
                event.setConsumeAirAmount(0);
            }
        });
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onMobEffectApplicable(@NotNull MobEffectEvent.Applicable event) {
        if (event.getEffectInstance().getEffect().getCategory() != MobEffectCategory.HARMFUL) {
            return;
        }

        LivingEntity entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel)) {
            return;
        }

        if (LyraPrototypeShieldStatus.isLyra(entity)) {
            return;
        }

        if (SelfConsumedEffectAllowlist.consume(entity, event.getEffectInstance())
                || SyringeItem.isApplyingSyringeEffect()) {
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
}
