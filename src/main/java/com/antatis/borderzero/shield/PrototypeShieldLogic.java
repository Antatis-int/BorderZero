package com.antatis.borderzero.shield;

import com.antatis.borderzero.event.BasicForceEliminatorHurtHandler;
import com.antatis.borderzero.item.BasicForceEliminatorItem;
import com.antatis.borderzero.registry.ModSoundEvents;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import top.theillusivec4.curios.api.CuriosApi;

import org.jetbrains.annotations.NotNull;
public final class PrototypeShieldLogic {
    public static final float MAX_SHIELD = 10.0F;
    public static final int REGEN_DELAY_TICKS = 5 * 20;
    public static final int REGEN_INTERVAL_TICKS = 2 * 20;
    public static final int DEPLETED_RECOVERY_TICKS = 20 * 20;

    private PrototypeShieldLogic() {
    }

    public static float getShieldValue(@NotNull PrototypeShieldState state) {
        return state.getShieldValue();
    }

    public static boolean hasActiveShield(@NotNull PrototypeShieldState state) {
        return getShieldValue(state) > 0.0F;
    }

    public static void tickShieldRecovery(@NotNull PrototypeShieldState state, @NotNull LivingEntity entity) {
        tickShieldRecovery(state, entity, REGEN_DELAY_TICKS, REGEN_INTERVAL_TICKS, DEPLETED_RECOVERY_TICKS);
    }

    public static void tickShieldRecovery(
            @NotNull PrototypeShieldState state,
            @NotNull LivingEntity entity,
            int regenDelayTicks,
            int regenIntervalTicks,
            int depletedRecoveryTicks
    ) {
        long gameTime = entity.level().getGameTime();
        ensureInitialized(state, gameTime);

        float shieldValue = getShieldValue(state);
        if (shieldValue <= 0.0F) {
            recoverDepletedShield(state, entity, gameTime, depletedRecoveryTicks);
            return;
        }

        if (shieldValue >= MAX_SHIELD) {
            return;
        }

        if (gameTime - state.getLastDamageTick() < regenDelayTicks) {
            return;
        }

        if (gameTime - state.getLastRegenTick() < regenIntervalTicks) {
            return;
        }

        state.setShieldValue(Math.min(MAX_SHIELD, shieldValue + 1.0F));
        state.setLastRegenTick(gameTime);
    }

    public static void extinguishIfShielded(@NotNull PrototypeShieldState state, @NotNull LivingEntity entity) {
        if (hasActiveShield(state) && entity.isOnFire()) {
            entity.clearFire();
        }
    }

    public static @NotNull AbsorbResult absorbDamage(@NotNull PrototypeShieldState state, float damage, long gameTime) {
        return absorbDamage(state, damage, gameTime, DEPLETED_RECOVERY_TICKS);
    }

    public static boolean restoreShield(
            @NotNull PrototypeShieldState state,
            float amount,
            float maxShieldValue,
            long gameTime
    ) {
        if (amount <= 0.0F) {
            return false;
        }

        if (state.getDepletedUntil() > gameTime) {
            return false;
        }

        float shieldValue = state.getShieldValue();
        if (shieldValue >= maxShieldValue) {
            return false;
        }

        state.setShieldValue(Math.min(maxShieldValue, shieldValue + amount));
        state.setLastRegenTick(gameTime);
        if (state.getShieldValue() > 0.0F) {
            state.removeDepletedUntil();
        }
        return true;
    }

    public static @NotNull AbsorbResult absorbDamage(
            @NotNull PrototypeShieldState state,
            float damage,
            long gameTime,
            int depletedRecoveryTicks
    ) {
        if (damage <= 0.0F) {
            return new AbsorbResult(damage, false, false);
        }

        float shieldValue = getShieldValue(state);
        if (shieldValue <= 0.0F) {
            return new AbsorbResult(damage, false, false);
        }

        float remainingShield = Math.max(0.0F, shieldValue - damage);
        float remainingDamage = Math.max(0.0F, damage - shieldValue);
        state.setShieldValue(remainingShield);
        state.setLastDamageTick(gameTime);

        boolean depleted = remainingShield <= 0.0F;
        if (depleted) {
            state.setDepletedUntil(gameTime + depletedRecoveryTicks);
        }

        return new AbsorbResult(remainingDamage, depleted, true);
    }

    public static boolean meltShield(@NotNull PrototypeShieldState state, @NotNull LivingEntity entity, float amount, long gameTime) {
        return meltShield(state, entity, amount, gameTime, DEPLETED_RECOVERY_TICKS);
    }

    public static boolean meltShield(
            @NotNull PrototypeShieldState state,
            @NotNull LivingEntity entity,
            float amount,
            long gameTime,
            int depletedRecoveryTicks
    ) {
        ensureInitialized(state, gameTime);

        float shieldValue = getShieldValue(state);
        if (shieldValue <= 0.0F || amount <= 0.0F) {
            return false;
        }

        float remainingShield = Math.max(0.0F, shieldValue - amount);
        state.setShieldValue(remainingShield);
        state.setLastDamageTick(gameTime);

        if (remainingShield <= 0.0F) {
            state.setDepletedUntil(gameTime + depletedRecoveryTicks);
            playShieldSound(entity, ModSoundEvents.PROTOTYPE_SHIELD_PROJECTOR_OVERLOAD_POWERDOWN.get());
            return true;
        }

        return false;
    }

    public static void forceDeplete(@NotNull PrototypeShieldState state, long gameTime) {
        forceDeplete(state, gameTime, DEPLETED_RECOVERY_TICKS);
    }

    public static void forceDeplete(@NotNull PrototypeShieldState state, long gameTime, int depletedRecoveryTicks) {
        state.setShieldValue(0.0F);
        state.setLastDamageTick(gameTime);
        state.setDepletedUntil(gameTime + depletedRecoveryTicks);
    }

    public static float estimateFinalShieldDamage(@NotNull LivingEntity entity, @NotNull DamageSource source, float amount) {
        float damage = amount;
        if (damage <= 0.0F || entity.isInvulnerableTo(source)) {
            return 0.0F;
        }

        damage = applyBasicForceEliminator(entity, damage);
        if (damage <= 0.0F) {
            return 0.0F;
        }

        damage = applyArmor(entity, source, damage);
        damage = applyResistanceAndEnchantments(entity, source, damage);
        return Math.max(0.0F, damage);
    }

    public static boolean shouldDrowningBypassShield(@NotNull LivingEntity entity, @NotNull DamageSource source) {
        return source.is(DamageTypes.DROWN)
                && (entity.isEyeInFluid(FluidTags.WATER) || entity.isInFluidType());
    }

    public static void playShieldSound(@NotNull LivingEntity entity, @NotNull SoundEvent soundEvent) {
        if (!(entity.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        serverLevel.playSound(
                null,
                entity.getX(),
                entity.getY(),
                entity.getZ(),
                soundEvent,
                SoundSource.PLAYERS,
                1.0F,
                1.0F
        );
    }

    public static void knockbackBlockedAttacker(@NotNull LivingEntity defender, @NotNull DamageSource source) {
        if (source.is(DamageTypeTags.IS_PROJECTILE)) {
            return;
        }

        Entity directEntity = source.getDirectEntity();
        if (!(directEntity instanceof LivingEntity attacker) || attacker == defender || !attacker.isAlive()) {
            return;
        }

        attacker.knockback(
                1.0D,
                defender.getX() - attacker.getX(),
                defender.getZ() - attacker.getZ()
        );

        if (attacker instanceof ServerPlayer serverPlayer) {
            serverPlayer.connection.send(new ClientboundSetEntityMotionPacket(serverPlayer));
        }
    }

    private static void ensureInitialized(@NotNull PrototypeShieldState state, long gameTime) {
        if (state.hasShieldValue()) {
            return;
        }

        state.setShieldValue(MAX_SHIELD);
        state.setLastRegenTick(gameTime);
    }

    private static void recoverDepletedShield(
            @NotNull PrototypeShieldState state,
            @NotNull LivingEntity entity,
            long gameTime,
            int depletedRecoveryTicks
    ) {
        long depletedUntil = state.getDepletedUntil();
        if (depletedUntil <= 0L) {
            state.setDepletedUntil(gameTime + depletedRecoveryTicks);
            return;
        }

        if (gameTime < depletedUntil) {
            return;
        }

        state.setShieldValue(MAX_SHIELD);
        state.setLastRegenTick(gameTime);
        state.removeDepletedUntil();
        playShieldSound(entity, ModSoundEvents.PROTOTYPE_SHIELD_PROJECTOR_RECHARGE.get());
    }

    private static float applyBasicForceEliminator(@NotNull LivingEntity entity, float damage) {
        if (isEquippedWithBasicForceEliminator(entity)) {
            return BasicForceEliminatorHurtHandler.applyReduction(damage);
        }

        return damage;
    }

    private static boolean isEquippedWithBasicForceEliminator(@NotNull LivingEntity entity) {
        final boolean[] equipped = {false};
        CuriosApi.getCuriosInventory(entity).ifPresent(handler ->
                equipped[0] = !handler.findCurios(stack -> stack.getItem() instanceof BasicForceEliminatorItem).isEmpty()
        );
        return equipped[0];
    }

    private static float applyArmor(@NotNull LivingEntity entity, @NotNull DamageSource source, float damage) {
        if (source.is(DamageTypeTags.BYPASSES_ARMOR)) {
            return damage;
        }

        return CombatRules.getDamageAfterAbsorb(
                entity,
                damage,
                source,
                (float) entity.getArmorValue(),
                (float) entity.getAttributeValue(Attributes.ARMOR_TOUGHNESS)
        );
    }

    private static float applyResistanceAndEnchantments(@NotNull LivingEntity entity, @NotNull DamageSource source, float damage) {
        if (source.is(DamageTypeTags.BYPASSES_EFFECTS)) {
            return damage;
        }

        float result = damage;
        if (entity.hasEffect(MobEffects.DAMAGE_RESISTANCE) && !source.is(DamageTypeTags.BYPASSES_RESISTANCE)) {
            int resistanceReduction = (entity.getEffect(MobEffects.DAMAGE_RESISTANCE).getAmplifier() + 1) * 5;
            int remainingPercent = 25 - resistanceReduction;
            result = Math.max(result * (float) remainingPercent / 25.0F, 0.0F);
        }

        if (!source.is(DamageTypeTags.BYPASSES_ENCHANTMENTS) && entity.level() instanceof ServerLevel serverLevel) {
            float protection = EnchantmentHelper.getDamageProtection(serverLevel, entity, source);
            if (protection > 0) {
                result = CombatRules.getDamageAfterMagicAbsorb(result, protection);
            }
        }

        return result;
    }

    public record AbsorbResult(float remainingDamage, boolean depleted, boolean consumed) {
    }
}
