package com.antatis.borderzero.item.syringe;

import com.antatis.borderzero.shield.SelfConsumedEffectAllowlist;
import com.antatis.borderzero.registry.ModItems;
import com.antatis.borderzero.registry.ModSoundEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.NotNull;
public interface SyringeItem {
    ThreadLocal<Boolean> APPLYING_SYRINGE_EFFECT = ThreadLocal.withInitial(() -> false);

    static boolean isApplyingSyringeEffect() {
        return APPLYING_SYRINGE_EFFECT.get();
    }

    default boolean applySyringeEffect(@NotNull Player player, @NotNull MobEffectInstance effect) {
        APPLYING_SYRINGE_EFFECT.set(true);
        try {
            SelfConsumedEffectAllowlist.allow(player, effect);
            return player.addEffect(effect);
        } finally {
            APPLYING_SYRINGE_EFFECT.set(false);
        }
    }

    default @NotNull SoundEvent getUseSound() {
        return ModSoundEvents.SYRINGE_USE.get();
    }

    default float getUseSoundVolume() {
        return 0.5F;
    }

    default float getUseSoundPitch() {
        return 1.0F;
    }

    default void consumeAndReturnEmptySyringe(@NotNull Player player, @NotNull ItemStack stack) {
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
            returnEmptySyringe(player);
        }
    }

    default @NotNull ItemStack consumeAndReturnEmptySyringe(@NotNull Player player, @NotNull InteractionHand hand, @NotNull ItemStack stack) {
        if (player.getAbilities().instabuild) {
            return stack;
        }

        stack.shrink(1);
        ItemStack emptySyringe = new ItemStack(ModItems.EMPTY_SYRINGE.get());

        if (stack.isEmpty()) {
            player.setItemInHand(hand, emptySyringe);
            return emptySyringe;
        }

        if (!player.getInventory().add(emptySyringe)) {
            player.drop(emptySyringe, false);
        }

        return stack;
    }

    default void returnEmptySyringe(@NotNull Player player) {
        ItemStack emptySyringe = new ItemStack(ModItems.EMPTY_SYRINGE.get());
        if (!player.getInventory().add(emptySyringe)) {
            player.drop(emptySyringe, false);
        }
    }

    default void playUseSoundFromPlayer(@NotNull Level level, @NotNull Player player) {
        if (level instanceof ServerLevel serverLevel) {
            ClientboundSoundEntityPacket packet = new ClientboundSoundEntityPacket(
                    BuiltInRegistries.SOUND_EVENT.wrapAsHolder(getUseSound()),
                    SoundSource.PLAYERS,
                    player,
                    getUseSoundVolume(),
                    getUseSoundPitch(),
                    level.random.nextLong()
            );

            serverLevel.getChunkSource().broadcastAndSend(player, packet);
        }
    }
}
