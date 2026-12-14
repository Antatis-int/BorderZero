package com.antatis.borderzero.client;

import com.antatis.borderzero.event.BlackWhiteningHandler;
import com.antatis.borderzero.event.EnderMeltdownHandler;
import com.antatis.borderzero.event.NanoRiftCorrosionHandler;
import com.antatis.borderzero.event.RegenerateMeltdownHandler;
import com.antatis.borderzero.shield.ShieldEffectSyncState;
import com.antatis.borderzero.shield.SelfConsumedEffectAllowlist;
import com.antatis.borderzero.registry.ModEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class ShieldEffectSyncClient {
    private ShieldEffectSyncClient() {
    }

    public static void applySnapshot(boolean active, @NotNull List<MobEffectInstance> effects) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null) {
            return;
        }

        ShieldEffectSyncState.runWithServerEffectSync(() -> reconcile(player, effects));
    }

    private static void reconcile(@NotNull Player player, @NotNull List<MobEffectInstance> effects) {
        Set<Holder<MobEffect>> synchronizedEffects = new HashSet<>();
        List<MobEffectInstance> snapshot = new ArrayList<>(effects);

        for (MobEffectInstance effect : snapshot) {
            synchronizedEffects.add(effect.getEffect());

            MobEffectInstance existing = player.getEffect(effect.getEffect());
            if (existing == null) {
                player.addEffect(new MobEffectInstance(effect));
                continue;
            }

            if (!matchesPublicState(existing, effect)) {
                removeEffect(player, existing);
                player.addEffect(new MobEffectInstance(effect));
            }
        }

        List<MobEffectInstance> currentEffects = new ArrayList<>(player.getActiveEffects());
        for (MobEffectInstance current : currentEffects) {
            if (synchronizedEffects.contains(current.getEffect())) {
                continue;
            }

            if (SelfConsumedEffectAllowlist.consume(player, current)) {
                continue;
            }

            removeEffect(player, current);
        }
    }

    private static boolean matchesPublicState(@NotNull MobEffectInstance left, @NotNull MobEffectInstance right) {
        return left.getEffect().value() == right.getEffect().value()
                && left.getDuration() == right.getDuration()
                && left.getAmplifier() == right.getAmplifier()
                && left.isAmbient() == right.isAmbient()
                && left.isVisible() == right.isVisible()
                && left.showIcon() == right.showIcon();
    }

    private static void removeEffect(@NotNull LivingEntity entity, @NotNull MobEffectInstance effect) {
        if (effect.getEffect().value() == ModEffects.BLACK_WHITENING.get()) {
            BlackWhiteningHandler.allowBlackWhiteningRemoval(entity, () -> entity.removeEffect(effect.getEffect()));
            return;
        }

        if (effect.getEffect().value() == ModEffects.ENDER_MELTDOWN.get()) {
            EnderMeltdownHandler.allowEnderMeltdownRemoval(entity, () -> entity.removeEffect(effect.getEffect()));
            return;
        }

        if (effect.getEffect().value() == ModEffects.REGENERATE_MELTDOWN.get()) {
            RegenerateMeltdownHandler.allowRegenerateMeltdownRemoval(entity, () -> entity.removeEffect(effect.getEffect()));
            return;
        }

        if (effect.getEffect().value() == ModEffects.NANO_RIFT_CORROSION.get()) {
            NanoRiftCorrosionHandler.allowNanoRiftCorrosionRemoval(entity, () -> entity.removeEffect(effect.getEffect()));
            return;
        }

        entity.removeEffect(effect.getEffect());
    }
}
