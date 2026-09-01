package com.antatis.borderzero.shield;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.jetbrains.annotations.NotNull;
public final class SelfConsumedEffectAllowlist {
    private static final int MAX_ENTRIES_PER_ENTITY = 16;
    private static final Map<UUID, List<AllowedEffect>> ALLOWED_EFFECTS = new ConcurrentHashMap<>();

    private SelfConsumedEffectAllowlist() {
    }

    public static void allow(@NotNull LivingEntity entity, @NotNull MobEffectInstance effect) {
        if (entity == null || effect == null) {
            return;
        }

        List<AllowedEffect> effects = ALLOWED_EFFECTS.computeIfAbsent(entity.getUUID(), ignored -> new ArrayList<>());
        effects.add(AllowedEffect.from(effect));

        if (effects.size() > MAX_ENTRIES_PER_ENTITY) {
            effects.remove(0);
        }
    }

    public static boolean consume(@NotNull LivingEntity entity, @NotNull MobEffectInstance effect) {
        if (entity == null || effect == null) {
            return false;
        }

        List<AllowedEffect> effects = ALLOWED_EFFECTS.get(entity.getUUID());
        if (effects == null) {
            return false;
        }

        Iterator<AllowedEffect> iterator = effects.iterator();
        while (iterator.hasNext()) {
            AllowedEffect allowedEffect = iterator.next();
            if (allowedEffect.matches(effect)) {
                iterator.remove();
                if (effects.isEmpty()) {
                    ALLOWED_EFFECTS.remove(entity.getUUID());
                }
                return true;
            }
        }

        return false;
    }

    public static void clear(@NotNull LivingEntity entity) {
        if (entity != null) {
            ALLOWED_EFFECTS.remove(entity.getUUID());
        }
    }

    private static final class AllowedEffect {
        private final MobEffect effect;
        private final int duration;
        private final int amplifier;
        private final boolean ambient;
        private final boolean visible;
        private final boolean showIcon;

        private AllowedEffect(
                @NotNull MobEffect effect,
                int duration,
                int amplifier,
                boolean ambient,
                boolean visible,
                boolean showIcon
        ) {
            this.effect = effect;
            this.duration = duration;
            this.amplifier = amplifier;
            this.ambient = ambient;
            this.visible = visible;
            this.showIcon = showIcon;
        }

        private static @NotNull AllowedEffect from(@NotNull MobEffectInstance effect) {
            return new AllowedEffect(
                    effect.getEffect().value(),
                    effect.getDuration(),
                    effect.getAmplifier(),
                    effect.isAmbient(),
                    effect.isVisible(),
                    effect.showIcon()
            );
        }

        private boolean matches(@NotNull MobEffectInstance effect) {
            return this.effect == effect.getEffect().value()
                    && this.duration == effect.getDuration()
                    && this.amplifier == effect.getAmplifier()
                    && this.ambient == effect.isAmbient()
                    && this.visible == effect.isVisible()
                    && this.showIcon == effect.showIcon();
        }
    }
}
