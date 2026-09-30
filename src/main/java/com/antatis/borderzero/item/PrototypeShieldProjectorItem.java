package com.antatis.borderzero.item;

import com.antatis.borderzero.shield.ItemStackPrototypeShieldState;
import com.antatis.borderzero.shield.PrototypeShieldLogic;
import com.antatis.borderzero.shield.PrototypeShieldState;
import com.antatis.borderzero.shield.ShieldEffectSyncHelper;
import com.antatis.borderzero.shield.ShieldEffectSyncState;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import top.theillusivec4.curios.api.SlotContext;

public class PrototypeShieldProjectorItem extends CuriosItem {
    public static final String SHIELD_VALUE_TAG = "BorderZeroPrototypeShieldValue";
    public static final String LAST_DAMAGE_TICK_TAG = "BorderZeroPrototypeShieldLastDamageTick";
    public static final String LAST_REGEN_TICK_TAG = "BorderZeroPrototypeShieldLastRegenTick";
    public static final String DEPLETED_UNTIL_TAG = "BorderZeroPrototypeShieldDepletedUntil";

    public static final float MAX_SHIELD = PrototypeShieldLogic.MAX_SHIELD;
    public static final int REGEN_DELAY_TICKS = PrototypeShieldLogic.REGEN_DELAY_TICKS;
    public static final int REGEN_INTERVAL_TICKS = PrototypeShieldLogic.REGEN_INTERVAL_TICKS;
    public static final int DEPLETED_RECOVERY_TICKS = PrototypeShieldLogic.DEPLETED_RECOVERY_TICKS;

    public PrototypeShieldProjectorItem(@NotNull Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    protected void equipmentTick(@NotNull LivingEntity livingEntity) {
    }

    @Override
    public void curioTick(@NotNull SlotContext slotContext, @NotNull ItemStack stack) {
        LivingEntity entity = slotContext.entity();
        if (entity.level().isClientSide) {
            return;
        }

        PrototypeShieldState state = state(stack);
        PrototypeShieldLogic.tickShieldRecovery(state, entity);
        PrototypeShieldLogic.extinguishIfShielded(state, entity);

        if (entity instanceof ServerPlayer player) {
            ShieldEffectSyncHelper.updateSourceState(
                    player,
                    ShieldEffectSyncState.PROJECTOR_ACTIVE_TAG,
                    PrototypeShieldProjectorItem.hasActiveShield(stack)
            );
        }
    }

    public static float getShieldValue(@NotNull ItemStack stack) {
        return PrototypeShieldLogic.getShieldValue(state(stack));
    }

    public static boolean hasActiveShield(@NotNull ItemStack stack) {
        return PrototypeShieldLogic.hasActiveShield(state(stack));
    }

    public static void extinguishIfShielded(@NotNull ItemStack stack, @NotNull LivingEntity entity) {
        PrototypeShieldLogic.extinguishIfShielded(state(stack), entity);
    }

    public static boolean absorbDamage(@NotNull ItemStack stack, float damage, long gameTime) {
        return PrototypeShieldLogic.absorbDamage(state(stack), damage, gameTime).depleted();
    }

    public static float estimateFinalShieldDamage(@NotNull LivingEntity entity, @NotNull DamageSource source, float amount) {
        return PrototypeShieldLogic.estimateFinalShieldDamage(entity, source, amount);
    }

    public static void playShieldSound(@NotNull LivingEntity entity, @NotNull SoundEvent soundEvent) {
        PrototypeShieldLogic.playShieldSound(entity, soundEvent);
    }

    public static @NotNull PrototypeShieldState state(@NotNull ItemStack stack) {
        return new ItemStackPrototypeShieldState(
                stack,
                SHIELD_VALUE_TAG,
                LAST_DAMAGE_TICK_TAG,
                LAST_REGEN_TICK_TAG,
                DEPLETED_UNTIL_TAG
        );
    }
}
