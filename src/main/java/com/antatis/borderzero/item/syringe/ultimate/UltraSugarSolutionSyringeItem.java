package com.antatis.borderzero.item.syringe.ultimate;

import org.jetbrains.annotations.NotNull;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.registry.ModSoundEvents;
import com.antatis.borderzero.item.syringe.SyringeItem;
import com.antatis.borderzero.item.syringe.normal.SugarSolutionSyringeItem;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class UltraSugarSolutionSyringeItem extends Item implements SyringeItem {
    public static final int COOLDOWN_DURATION = 20 * 20;
    private static final ResourceLocation SUGAR_FINISHED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(
            BorderZero.MOD_ID,
            "sugar_finished"
    );
    private static final int RESISTANCE_DURATION = 30 * 20;
    private static final int RESISTANCE_AMPLIFIER = 3;

    public UltraSugarSolutionSyringeItem(@NotNull Properties properties) {
        super(properties.stacksTo(64));
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide) {
            CompoundTag persistentData = player.getPersistentData();
            persistentData.putInt(
                    SugarSolutionSyringeItem.SUGAR_SOLUTION_VALUE_TAG,
                    SugarSolutionSyringeItem.MAX_VALUE
            );
            applySyringeEffect(player, new MobEffectInstance(
                    MobEffects.DAMAGE_RESISTANCE,
                    RESISTANCE_DURATION,
                    RESISTANCE_AMPLIFIER
            ));

            player.getCooldowns().addCooldown(this, COOLDOWN_DURATION);
            playUseSoundFromPlayer(level, player);
            stack = consumeAndReturnEmptySyringe(player, hand, stack);
            awardSugarFinishedAdvancement(player);
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public boolean isFoil(@NotNull ItemStack stack) {
        return true;
    }

    @Override
    public @NotNull SoundEvent getUseSound() {
        return ModSoundEvents.ULTRA_SUGAR_SOLUTION_SYRINGE_USE.get();
    }

    @Override
    public float getUseSoundVolume() {
        return 0.2F;
    }

    @Override
    public float getUseSoundPitch() {
        return 1.5F;
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        return super.getName(stack).copy().withStyle(ChatFormatting.LIGHT_PURPLE);
    }

    private void awardSugarFinishedAdvancement(@NotNull Player player) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }

        AdvancementHolder advancement = serverPlayer.server.getAdvancements().get(SUGAR_FINISHED_ADVANCEMENT);
        if (advancement != null) {
            serverPlayer.getAdvancements().award(advancement, "used_ultra_sugar_solution_syringe");
        }
    }
}
