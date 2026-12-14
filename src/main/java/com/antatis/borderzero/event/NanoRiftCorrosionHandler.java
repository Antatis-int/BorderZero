package com.antatis.borderzero.event;

import com.antatis.borderzero.network.ModNetworking;
import com.antatis.borderzero.registry.ModEffects;
import net.minecraft.network.protocol.game.ClientboundSetHealthPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.UUID;

public class NanoRiftCorrosionHandler {
    private static final ThreadLocal<LivingEntity> ALLOWED_REMOVAL_ENTITY = new ThreadLocal<>();
    private static final UUID MAX_HEALTH_MODIFIER_ID = UUID.fromString("8d0f4d61-7ac7-48e5-8c85-88e0215f3f47");
    private static final String MODIFIER_NAME = "Nano Rift Corrosion";
    private static final String ROOT_TAG = "BorderZeroNanoRiftCorrosion";
    private static final String CORRODED_AMOUNT_TAG = "CorrodedAmount";
    private static final String CORROSION_TICKS_TAG = "CorrosionTicks";
    private static final String RECOVERY_TICKS_TAG = "RecoveryTicks";
    private static final String LAST_ORIGINAL_MAX_HEALTH_TAG = "LastOriginalMaxHealth";
    private static final int CORROSION_INTERVAL_TICKS = 20;
    private static final int RECOVERY_INTERVAL_TICKS = 40;
    private static final double CORROSION_PER_LEVEL = 1.0D;
    private static final double RECOVERY_AMOUNT = 1.0D;
    private static final double MIN_MAX_HEALTH = 1.0D;
    private static final double MODIFIER_AMOUNT_EPSILON = 0.0001D;

    @SubscribeEvent
    public void onLivingTick(@NotNull LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide) {
            return;
        }

        AttributeInstance maxHealth = entity.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth == null) {
            return;
        }

        MobEffectInstance effect = entity.getEffect(ModEffects.NANO_RIFT_CORROSION.get());
        CompoundTag data = getData(entity);
        double corrodedAmount = data == null ? 0.0D : data.getDouble(CORRODED_AMOUNT_TAG);

        if (effect != null) {
            data = data == null ? getOrCreateData(entity) : data;
            tickCorrosion(entity, maxHealth, effect, data, corrodedAmount);
            return;
        }

        if (data != null && corrodedAmount > 0.0D) {
            tickRecovery(entity, maxHealth, data, corrodedAmount);
        } else if (hasModifier(maxHealth)) {
            clearCorrosion(entity);
        } else if (data != null) {
            removeData(entity);
        }
    }

    @SubscribeEvent
    public void onLivingDeath(@NotNull LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (!entity.level().isClientSide) {
            clearCorrosion(entity);
        }
    }

    @SubscribeEvent
    public void onPlayerLoggedOut(@NotNull PlayerEvent.PlayerLoggedOutEvent event) {
        if (!event.getEntity().level().isClientSide) {
            clearCorrosion(event.getEntity());
        }
    }

    @SubscribeEvent
    public void onPlayerClone(@NotNull PlayerEvent.Clone event) {
        if (event.isWasDeath()) {
            clearCorrosion(event.getOriginal());
            clearCorrosion(event.getEntity());
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onMobEffectRemove(@NotNull MobEffectEvent.Remove event) {
        if (event.getEffect() == ModEffects.NANO_RIFT_CORROSION.get()
                && event.getEntity() != ALLOWED_REMOVAL_ENTITY.get()
                && !EffectClearCommandRemoval.isEffectClearCommandRemoval()) {
            event.setCanceled(true);
        }
    }

    public static void allowNanoRiftCorrosionRemoval(@NotNull LivingEntity entity, @NotNull Runnable action) {
        ALLOWED_REMOVAL_ENTITY.set(entity);
        try {
            action.run();
        } finally {
            ALLOWED_REMOVAL_ENTITY.remove();
        }
    }

    public static boolean addNanoRiftCorrosion(
            @NotNull LivingEntity target,
            int addTicks,
            int maxTicks,
            boolean canUpgradeFromLevelOne
    ) {
        MobEffectInstance existing = target.getEffect(ModEffects.NANO_RIFT_CORROSION.get());
        int amplifier = 0;
        int duration = addTicks;

        if (existing != null) {
            amplifier = existing.getAmplifier();
            duration = existing.getDuration() + addTicks;
        }

        if (canUpgradeFromLevelOne && amplifier == 0 && duration >= maxTicks) {
            amplifier = 1;
            duration = maxTicks / 2;
        } else {
            duration = Math.min(maxTicks, duration);
        }

        return target.addEffect(new MobEffectInstance(
                ModEffects.NANO_RIFT_CORROSION.get(),
                duration,
                amplifier,
                false,
                true
        ));
    }

    public static boolean addNanoRiftCorrosionDuration(@NotNull LivingEntity target, int addTicks) {
        MobEffectInstance existing = target.getEffect(ModEffects.NANO_RIFT_CORROSION.get());
        int amplifier = existing == null ? 0 : existing.getAmplifier();
        int duration = addTicks;
        if (existing != null) {
            duration = (int) Math.min(Integer.MAX_VALUE, (long) existing.getDuration() + addTicks);
        }

        return target.addEffect(new MobEffectInstance(
                ModEffects.NANO_RIFT_CORROSION.get(),
                duration,
                amplifier,
                false,
                true
        ));
    }

    public static boolean setNanoRiftCorrosionAmplifierAtLeast(
            @NotNull LivingEntity target,
            int minimumAmplifier
    ) {
        MobEffectInstance existing = target.getEffect(ModEffects.NANO_RIFT_CORROSION.get());
        if (existing == null || existing.getAmplifier() >= minimumAmplifier) {
            return false;
        }

        return target.addEffect(new MobEffectInstance(
                ModEffects.NANO_RIFT_CORROSION.get(),
                existing.getDuration(),
                minimumAmplifier,
                false,
                true
        ));
    }

    private static void tickCorrosion(
            @NotNull LivingEntity entity,
            @NotNull AttributeInstance maxHealth,
            @NotNull MobEffectInstance effect,
            @NotNull CompoundTag data,
            double corrodedAmount
    ) {
        int ticks = data.getInt(CORROSION_TICKS_TAG) + 1;
        data.putInt(CORROSION_TICKS_TAG, ticks);
        data.putInt(RECOVERY_TICKS_TAG, 0);

        double originalMaxHealth = getOriginalMaxHealth(maxHealth);
        corrodedAmount = normalizeCorrodedAmountForOriginalMaxHealth(data, originalMaxHealth, corrodedAmount);
        data.putDouble(CORRODED_AMOUNT_TAG, corrodedAmount);

        if (ticks >= CORROSION_INTERVAL_TICKS) {
            data.putInt(CORROSION_TICKS_TAG, 0);

            int level = effect.getAmplifier() + 1;
            double maxCorrodedAmount = getMaxCorrodedAmount(originalMaxHealth, level);
            double corrosionAmount = CORROSION_PER_LEVEL * level;

            if (corrodedAmount < maxCorrodedAmount) {
                corrodedAmount = Math.min(corrodedAmount + corrosionAmount, maxCorrodedAmount);
                data.putDouble(CORRODED_AMOUNT_TAG, corrodedAmount);
            }
        }

        applyModifier(entity, maxHealth, corrodedAmount);
    }

    private static void tickRecovery(
            @NotNull LivingEntity entity,
            @NotNull AttributeInstance maxHealth,
            @NotNull CompoundTag data,
            double corrodedAmount
    ) {
        int ticks = data.getInt(RECOVERY_TICKS_TAG) + 1;
        data.putInt(RECOVERY_TICKS_TAG, ticks);
        data.putInt(CORROSION_TICKS_TAG, 0);

        double originalMaxHealth = getOriginalMaxHealth(maxHealth);
        corrodedAmount = normalizeCorrodedAmountForOriginalMaxHealth(data, originalMaxHealth, corrodedAmount);
        data.putDouble(CORRODED_AMOUNT_TAG, corrodedAmount);

        if (ticks >= RECOVERY_INTERVAL_TICKS) {
            data.putInt(RECOVERY_TICKS_TAG, 0);
            corrodedAmount = Math.max(0.0D, corrodedAmount - RECOVERY_AMOUNT);
            data.putDouble(CORRODED_AMOUNT_TAG, corrodedAmount);
        }

        applyModifier(entity, maxHealth, corrodedAmount);

        if (corrodedAmount <= 0.0D) {
            maxHealth.removeModifier(MAX_HEALTH_MODIFIER_ID);
            removeData(entity);
        }
    }

    private static void applyModifier(
            @NotNull LivingEntity entity,
            @NotNull AttributeInstance maxHealth,
            double corrodedAmount
    ) {
        AttributeModifier existingModifier = maxHealth.getModifier(MAX_HEALTH_MODIFIER_ID);
        boolean modifierChanged = false;
        if (corrodedAmount <= 0.0D) {
            if (existingModifier != null) {
                maxHealth.removeModifier(MAX_HEALTH_MODIFIER_ID);
                modifierChanged = true;
            }
            clampCurrentHealth(entity);
            syncPlayerHealthDisplay(entity, maxHealth, modifierChanged);
            return;
        }

        double modifierAmount = -corrodedAmount;
        if (existingModifier == null || Math.abs(existingModifier.getAmount() - modifierAmount) > MODIFIER_AMOUNT_EPSILON) {
            maxHealth.removeModifier(MAX_HEALTH_MODIFIER_ID);
            maxHealth.addTransientModifier(new AttributeModifier(
                    MAX_HEALTH_MODIFIER_ID,
                    MODIFIER_NAME,
                    modifierAmount,
                    AttributeModifier.Operation.ADDITION
            ));
            modifierChanged = true;
        }

        clampCurrentHealth(entity);
        syncPlayerHealthDisplay(entity, maxHealth, modifierChanged);
    }

    private static void clampCurrentHealth(@NotNull LivingEntity entity) {
        float currentMaxHealth = entity.getMaxHealth();
        if (entity.getHealth() > currentMaxHealth) {
            entity.setHealth(currentMaxHealth);
        }
    }

    private static void syncPlayerHealthDisplay(
            @NotNull LivingEntity entity,
            @NotNull AttributeInstance maxHealth,
            boolean modifierChanged
    ) {
        if (!modifierChanged || !(entity instanceof ServerPlayer player)) {
            return;
        }

        player.connection.send(new ClientboundUpdateAttributesPacket(player.getId(), List.of(maxHealth)));
        player.connection.send(new ClientboundSetHealthPacket(
                player.getHealth(),
                player.getFoodData().getFoodLevel(),
                player.getFoodData().getSaturationLevel()
        ));
        ModNetworking.sendNanoRiftHealthHudSync(player);
    }

    private static double getOriginalMaxHealth(@NotNull AttributeInstance maxHealth) {
        AttributeModifier modifier = maxHealth.getModifier(MAX_HEALTH_MODIFIER_ID);
        if (modifier == null) {
            return maxHealth.getValue();
        }

        return maxHealth.getValue() - modifier.getAmount();
    }

    private static double getMaxCorrodedAmount(double originalMaxHealth, int level) {
        double remainingRatio = 1.0D / Math.pow(2.0D, level);
        double minimumMaxHealth = Math.max(MIN_MAX_HEALTH, originalMaxHealth * remainingRatio);
        return Math.max(0.0D, originalMaxHealth - minimumMaxHealth);
    }

    private static double normalizeCorrodedAmountForOriginalMaxHealth(
            @NotNull CompoundTag data,
            double originalMaxHealth,
            double corrodedAmount
    ) {
        if (data.contains(LAST_ORIGINAL_MAX_HEALTH_TAG, Tag.TAG_DOUBLE)) {
            double lastOriginalMaxHealth = data.getDouble(LAST_ORIGINAL_MAX_HEALTH_TAG);
            if (originalMaxHealth > 0.0D && originalMaxHealth < lastOriginalMaxHealth) {
                corrodedAmount *= originalMaxHealth / lastOriginalMaxHealth;
            }
        }

        data.putDouble(LAST_ORIGINAL_MAX_HEALTH_TAG, originalMaxHealth);
        return clampToSafeCorrodedAmount(originalMaxHealth, corrodedAmount);
    }

    private static double clampToSafeCorrodedAmount(double originalMaxHealth, double corrodedAmount) {
        double maxSafeCorrodedAmount = Math.max(0.0D, originalMaxHealth - MIN_MAX_HEALTH);
        return Math.min(corrodedAmount, maxSafeCorrodedAmount);
    }

    private static boolean hasModifier(@NotNull AttributeInstance maxHealth) {
        return maxHealth.getModifier(MAX_HEALTH_MODIFIER_ID) != null;
    }

    private static CompoundTag getData(@NotNull LivingEntity entity) {
        CompoundTag persistentData = entity.getPersistentData();
        if (!persistentData.contains(ROOT_TAG, Tag.TAG_COMPOUND)) {
            return null;
        }

        return persistentData.getCompound(ROOT_TAG);
    }

    private static @NotNull CompoundTag getOrCreateData(@NotNull LivingEntity entity) {
        CompoundTag persistentData = entity.getPersistentData();
        if (!persistentData.contains(ROOT_TAG, Tag.TAG_COMPOUND)) {
            persistentData.put(ROOT_TAG, new CompoundTag());
        }

        return persistentData.getCompound(ROOT_TAG);
    }

    private static void removeData(@NotNull LivingEntity entity) {
        entity.getPersistentData().remove(ROOT_TAG);
    }

    private static void clearCorrosion(@NotNull LivingEntity entity) {
        AttributeInstance maxHealth = entity.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null) {
            boolean modifierChanged = maxHealth.getModifier(MAX_HEALTH_MODIFIER_ID) != null;
            maxHealth.removeModifier(MAX_HEALTH_MODIFIER_ID);
            syncPlayerHealthDisplay(entity, maxHealth, modifierChanged);
        }
        removeData(entity);
    }
}


