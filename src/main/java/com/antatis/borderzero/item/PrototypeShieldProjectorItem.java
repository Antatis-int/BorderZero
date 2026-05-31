package com.antatis.borderzero.item;

import com.antatis.borderzero.event.BasicForceEliminatorHurtHandler;
import com.antatis.borderzero.registry.ModSoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.jetbrains.annotations.NotNull;
import top.theillusivec4.curios.api.SlotContext;

public class PrototypeShieldProjectorItem extends CuriosItem {
    public static final String SHIELD_VALUE_TAG = "BorderZeroPrototypeShieldValue";
    public static final String LAST_DAMAGE_TICK_TAG = "BorderZeroPrototypeShieldLastDamageTick";
    public static final String LAST_REGEN_TICK_TAG = "BorderZeroPrototypeShieldLastRegenTick";
    public static final String DEPLETED_UNTIL_TAG = "BorderZeroPrototypeShieldDepletedUntil";

    public static final float MAX_SHIELD = 10.0F;
    public static final int REGEN_DELAY_TICKS = 5 * 20;
    public static final int REGEN_INTERVAL_TICKS = 2 * 20;
    public static final int DEPLETED_RECOVERY_TICKS = 20 * 20;

    public PrototypeShieldProjectorItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    protected void equipmentTick(LivingEntity livingEntity) {
    }

    @Override
    public void curioTick(@NotNull SlotContext slotContext, @NotNull ItemStack stack) {
        LivingEntity entity = slotContext.entity();
        if (entity.level().isClientSide) {
            return;
        }

        tickShieldRecovery(stack, entity);
        extinguishIfShielded(stack, entity);
    }

    public static float getShieldValue(ItemStack stack) {
        if (!stack.hasTag() || !stack.getTag().contains(SHIELD_VALUE_TAG)) {
            return MAX_SHIELD;
        }

        return Mth.clamp(stack.getTag().getFloat(SHIELD_VALUE_TAG), 0.0F, MAX_SHIELD);
    }

    public static boolean hasActiveShield(ItemStack stack) {
        return getShieldValue(stack) > 0.0F;
    }

    public static void extinguishIfShielded(ItemStack stack, LivingEntity entity) {
        if (hasActiveShield(stack) && entity.isOnFire()) {
            entity.clearFire();
        }
    }

    public static boolean absorbDamage(ItemStack stack, float damage, long gameTime) {
        if (damage <= 0.0F) {
            return false;
        }

        float shieldValue = getShieldValue(stack);
        if (shieldValue <= 0.0F) {
            return false;
        }

        CompoundTag tag = stack.getOrCreateTag();
        float remainingShield = Math.max(0.0F, shieldValue - damage);
        tag.putFloat(SHIELD_VALUE_TAG, remainingShield);
        tag.putLong(LAST_DAMAGE_TICK_TAG, gameTime);

        if (remainingShield <= 0.0F) {
            tag.putLong(DEPLETED_UNTIL_TAG, gameTime + DEPLETED_RECOVERY_TICKS);
        }

        return remainingShield <= 0.0F;
    }

    public static float estimateFinalShieldDamage(LivingEntity entity, DamageSource source, float amount) {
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

    private static void tickShieldRecovery(ItemStack stack, LivingEntity entity) {
        long gameTime = entity.level().getGameTime();
        CompoundTag tag = stack.getOrCreateTag();
        if (!tag.contains(SHIELD_VALUE_TAG)) {
            tag.putFloat(SHIELD_VALUE_TAG, MAX_SHIELD);
            tag.putLong(LAST_REGEN_TICK_TAG, gameTime);
            return;
        }

        float shieldValue = getShieldValue(stack);
        if (shieldValue <= 0.0F) {
            recoverDepletedShield(tag, entity, gameTime);
            return;
        }

        if (shieldValue >= MAX_SHIELD) {
            return;
        }

        long lastDamageTick = tag.getLong(LAST_DAMAGE_TICK_TAG);
        if (gameTime - lastDamageTick < REGEN_DELAY_TICKS) {
            return;
        }

        long lastRegenTick = tag.getLong(LAST_REGEN_TICK_TAG);
        if (gameTime - lastRegenTick < REGEN_INTERVAL_TICKS) {
            return;
        }

        tag.putFloat(SHIELD_VALUE_TAG, Math.min(MAX_SHIELD, shieldValue + 1.0F));
        tag.putLong(LAST_REGEN_TICK_TAG, gameTime);
    }

    private static void recoverDepletedShield(CompoundTag tag, LivingEntity entity, long gameTime) {
        long depletedUntil = tag.getLong(DEPLETED_UNTIL_TAG);
        if (depletedUntil <= 0L) {
            tag.putLong(DEPLETED_UNTIL_TAG, gameTime + DEPLETED_RECOVERY_TICKS);
            return;
        }

        if (gameTime < depletedUntil) {
            return;
        }

        tag.putFloat(SHIELD_VALUE_TAG, MAX_SHIELD);
        tag.putLong(LAST_REGEN_TICK_TAG, gameTime);
        tag.remove(DEPLETED_UNTIL_TAG);
        playShieldSound(entity, ModSoundEvents.PROTOTYPE_SHIELD_PROJECTOR_RECHARGE.get());
    }

    private static float applyBasicForceEliminator(LivingEntity entity, float damage) {
        if (isEquippedWithBasicForceEliminator(entity)) {
            return BasicForceEliminatorHurtHandler.applyReduction(damage);
        }

        return damage;
    }

    private static boolean isEquippedWithBasicForceEliminator(LivingEntity entity) {
        final boolean[] equipped = {false};
        top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(entity).ifPresent(handler ->
                equipped[0] = !handler.findCurios(stack -> stack.getItem() instanceof BasicForceEliminatorItem).isEmpty()
        );
        return equipped[0];
    }

    private static float applyArmor(LivingEntity entity, DamageSource source, float damage) {
        if (source.is(DamageTypeTags.BYPASSES_ARMOR)) {
            return damage;
        }

        return CombatRules.getDamageAfterAbsorb(
                damage,
                (float) entity.getArmorValue(),
                (float) entity.getAttributeValue(Attributes.ARMOR_TOUGHNESS)
        );
    }

    private static float applyResistanceAndEnchantments(LivingEntity entity, DamageSource source, float damage) {
        if (source.is(DamageTypeTags.BYPASSES_EFFECTS)) {
            return damage;
        }

        float result = damage;
        if (entity.hasEffect(MobEffects.DAMAGE_RESISTANCE) && !source.is(DamageTypeTags.BYPASSES_RESISTANCE)) {
            int resistanceReduction = (entity.getEffect(MobEffects.DAMAGE_RESISTANCE).getAmplifier() + 1) * 5;
            int remainingPercent = 25 - resistanceReduction;
            result = Math.max(result * (float) remainingPercent / 25.0F, 0.0F);
        }

        if (!source.is(DamageTypeTags.BYPASSES_ENCHANTMENTS)) {
            int protection = EnchantmentHelper.getDamageProtection(entity.getArmorSlots(), source);
            if (protection > 0) {
                result = CombatRules.getDamageAfterMagicAbsorb(result, (float) protection);
            }
        }

        return result;
    }

    public static void playShieldSound(LivingEntity entity, SoundEvent soundEvent) {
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
}
