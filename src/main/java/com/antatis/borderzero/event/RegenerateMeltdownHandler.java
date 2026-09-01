package com.antatis.borderzero.event;

import com.antatis.borderzero.registry.ModEffects;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.LivingUseTotemEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;

import org.jetbrains.annotations.NotNull;
public class RegenerateMeltdownHandler {
    private static final ThreadLocal<LivingEntity> ALLOWED_REMOVAL_ENTITY = new ThreadLocal<>();

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onLivingHeal(@NotNull LivingHealEvent event) {
        if (!hasRegenerateMeltdown(event.getEntity())) {
            return;
        }

        event.setAmount(0.0F);
        event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onLivingUseTotem(@NotNull LivingUseTotemEvent event) {
        if (hasRegenerateMeltdown(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onMobEffectRemove(@NotNull MobEffectEvent.Remove event) {
        if (event.getEffect().value() == ModEffects.REGENERATE_MELTDOWN.get()
                && event.getEntity() != ALLOWED_REMOVAL_ENTITY.get()
                && !EffectClearCommandRemoval.isEffectClearCommandRemoval()) {
            event.setCanceled(true);
        }
    }

    public static void allowRegenerateMeltdownRemoval(@NotNull LivingEntity entity, @NotNull Runnable action) {
        ALLOWED_REMOVAL_ENTITY.set(entity);
        try {
            action.run();
        } finally {
            ALLOWED_REMOVAL_ENTITY.remove();
        }
    }

    public static boolean hasRegenerateMeltdown(@NotNull LivingEntity entity) {
        return entity.hasEffect(ModEffects.REGENERATE_MELTDOWN);
    }
}


