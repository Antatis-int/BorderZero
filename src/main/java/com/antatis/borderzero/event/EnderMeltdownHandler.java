package com.antatis.borderzero.event;

import com.antatis.borderzero.registry.ModEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.EntityTeleportEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import org.jetbrains.annotations.NotNull;
public class EnderMeltdownHandler {
    private static final ThreadLocal<LivingEntity> ALLOWED_REMOVAL_ENTITY = new ThreadLocal<>();

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onEntityTeleport(@NotNull EntityTeleportEvent event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof LivingEntity livingEntity)) {
            return;
        }

        MobEffectInstance effect = livingEntity.getEffect(ModEffects.ENDER_MELTDOWN.get());
        if (effect == null) {
            return;
        }

        if (effect.getAmplifier() >= 1 && !(event instanceof EntityTeleportEvent.TeleportCommand)) {
            event.setCanceled(true);
            return;
        }

        if (event instanceof EntityTeleportEvent.ChorusFruit
                || event instanceof EntityTeleportEvent.EnderPearl
                || event instanceof EntityTeleportEvent.EnderEntity) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onMobEffectRemove(@NotNull MobEffectEvent.Remove event) {
        if (event.getEffect() == ModEffects.ENDER_MELTDOWN.get()
                && event.getEntity() != ALLOWED_REMOVAL_ENTITY.get()
                && !EffectClearCommandRemoval.isEffectClearCommandRemoval()) {
            event.setCanceled(true);
        }
    }

    public static void allowEnderMeltdownRemoval(@NotNull LivingEntity entity, @NotNull Runnable action) {
        ALLOWED_REMOVAL_ENTITY.set(entity);
        try {
            action.run();
        } finally {
            ALLOWED_REMOVAL_ENTITY.remove();
        }
    }

    public static boolean hasEnderMeltdown(@NotNull LivingEntity entity) {
        return entity.hasEffect(ModEffects.ENDER_MELTDOWN.get());
    }
}
