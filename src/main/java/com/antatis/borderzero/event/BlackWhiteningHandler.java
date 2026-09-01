package com.antatis.borderzero.event;

import com.antatis.borderzero.registry.ModEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.NotNull;
public class BlackWhiteningHandler {
    private static final ThreadLocal<LivingEntity> ALLOWED_REMOVAL_ENTITY = new ThreadLocal<>();

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onMobEffectRemove(@NotNull MobEffectEvent.Remove event) {
        if (!ModEffects.isBlackWhiteningRegistered()) {
            return;
        }

        if (event.getEffect().value() == ModEffects.BLACK_WHITENING.get()
                && event.getEntity() != ALLOWED_REMOVAL_ENTITY.get()
                && !EffectClearCommandRemoval.isEffectClearCommandRemoval()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onLivingChangeTarget(@NotNull LivingChangeTargetEvent event) {
        LivingEntity entity = event.getEntity();
        if (!(entity instanceof Mob mob)) {
            return;
        }

        if (!hasBlackWhitening(mob)) {
            return;
        }

        LivingEntity originalTarget = event.getNewAboutToBeSetTarget();
        if (originalTarget == null) {
            return;
        }

        List<LivingEntity> candidates = new ArrayList<>();
        for (LivingEntity candidate : mob.level().getEntitiesOfClass(
                LivingEntity.class,
                mob.getBoundingBox().inflate(16.0D, 8.0D, 16.0D),
                target -> target != mob
                        && target.isAlive()
                        && TargetingConditions.forCombat().test(mob, target)
        )) {
            candidates.add(candidate);
        }

        if (candidates.isEmpty()) {
            return;
        }

        event.setNewAboutToBeSetTarget(candidates.get(mob.getRandom().nextInt(candidates.size())));
    }

    public static void allowBlackWhiteningRemoval(@NotNull LivingEntity entity, @NotNull Runnable action) {
        ALLOWED_REMOVAL_ENTITY.set(entity);
        try {
            action.run();
        } finally {
            ALLOWED_REMOVAL_ENTITY.remove();
        }
    }

    public static boolean hasBlackWhitening(@NotNull LivingEntity entity) {
        return ModEffects.hasBlackWhitening(entity);
    }
}


