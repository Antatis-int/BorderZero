package com.antatis.borderzero.item.syringe;

import com.antatis.borderzero.registry.ModItems;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public interface RecoverySyringeItem {
    float getHealingRatio();

    MobEffectInstance getRecoveryEffect();

    int getCooldownDuration();

    SoundEvent getUseSound();

    default InteractionResultHolder<ItemStack> useRecoverySyringe(Level level, Player player, InteractionHand hand, Item item) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide) {
            player.heal(player.getMaxHealth() * getHealingRatio());

            MobEffectInstance recoveryEffect = getRecoveryEffect();
            if (recoveryEffect != null) {
                player.addEffect(recoveryEffect);
            }

            player.getCooldowns().addCooldown(item, getCooldownDuration());
            playUseSoundFromPlayer(level, player);

            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
                returnEmptySyringe(player);
            }
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private void returnEmptySyringe(Player player) {
        ItemStack emptySyringe = new ItemStack(ModItems.EMPTY_SYRINGE.get());
        if (!player.getInventory().add(emptySyringe)) {
            player.drop(emptySyringe, false);
        }
    }

    private void playUseSoundFromPlayer(Level level, Player player) {
        if (level instanceof ServerLevel serverLevel) {
            ClientboundSoundEntityPacket packet = new ClientboundSoundEntityPacket(
                    BuiltInRegistries.SOUND_EVENT.wrapAsHolder(getUseSound()),
                    SoundSource.PLAYERS,
                    player,
                    1.0F,
                    1.0F,
                    level.random.nextLong()
            );

            serverLevel.getChunkSource().broadcastAndSend(player, packet);
        }
    }
}
