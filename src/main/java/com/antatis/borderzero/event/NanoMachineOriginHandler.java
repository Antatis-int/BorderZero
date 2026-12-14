package com.antatis.borderzero.event;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.item.PrototypeShieldProjectorItem;
import com.antatis.borderzero.item.syringe.SyringeItem;
import com.antatis.borderzero.nano.NanoMetalConsumption;
import com.antatis.borderzero.network.ModNetworking;
import com.antatis.borderzero.registry.ModDamageTypes;
import com.antatis.borderzero.registry.ModEffects;
import com.antatis.borderzero.registry.ModSoundEvents;
import com.antatis.borderzero.shield.EntityPrototypeShieldState;
import com.antatis.borderzero.shield.NanoShieldStatus;
import com.antatis.borderzero.shield.PrototypeShieldLogic;
import com.antatis.borderzero.shield.PrototypeShieldState;
import com.antatis.borderzero.shield.ShieldEffectSyncHelper;
import com.antatis.borderzero.shield.ShieldEffectSyncState;
import com.antatis.borderzero.shield.SelfConsumedEffectAllowlist;
import com.mojang.brigadier.CommandDispatcher;
import com.cyberday1.neoorigins.attachment.OriginAttachments;
import com.cyberday1.neoorigins.attachment.PlayerOriginData;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;

public class NanoMachineOriginHandler {
    private static final ResourceLocation ORIGIN_LAYER = ResourceLocation.fromNamespaceAndPath("neoorigins", "origin");
    private static final ResourceLocation NANO_MACHINE_ORIGIN =
            ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID + "_origins", "nano_machine");
    private static final SimpleParticleType NANO_PARTICLE = ParticleTypes.WHITE_ASH;

    private static final String ROOT_TAG = "BorderZeroNanoMachine";
    private static final String METER_TAG = "Meter";
    private static final String STORM_ENABLED_TAG = "StormEnabled";
    private static final String STORM_RECOVERIES_TAG = "StormRecoveries";
    private static final String LAST_SYNCED_METER_TAG = "LastSyncedMeter";
    private static final String FOOD_BEFORE_TAG = "FoodBefore";
    private static final String SATURATION_BEFORE_TAG = "SaturationBefore";
    private static final String NANO_SHIELD_TAG_PREFIX = "BorderZeroNanoShield";
    private static final String NANO_SHIELD_LAST_STORM_ENABLED_TAG = "NanoShieldLastStormEnabled";
    private static final String NANO_SHIELD_LAST_SYNCED_ENABLED_TAG = "NanoShieldLastSyncedEnabled";
    private static final String NANO_SHIELD_LAST_SYNCED_VALUE_TAG = "NanoShieldLastSyncedValue";
    private static final String NANO_SHIELD_LAST_SYNCED_DEPLETED_UNTIL_TAG = "NanoShieldLastSyncedDepletedUntil";
    private static final String NANO_BEAM_COOLDOWN_UNTIL_TAG = "NanoBeamCooldownUntil";
    private static final String NANO_BEAM_EXTINCTION_REFRACTION_COOLDOWN_UNTIL_TAG =
            "BorderZeroNanoBeamExtinctionRefractionCooldownUntil";
    private static final int NANO_METER_MAX = 2500;
    private static final int STORM_COST_PER_SECOND = 20;
    private static final int STORM_METER_RECOVERY = 10;
    private static final int STORM_METER_RECOVERY_LIMIT = 150;
    private static final int STORM_METER_RECOVERY_COOLDOWN_TICKS = 10 * 20;
    private static final float STORM_SHIELD_RECOVERY = 0.5F;
    private static final int METER_RESTORE_PER_NUTRITION = 25;
    private static final int METER_TICK_INTERVAL = 20;
    private static final float NANO_SHIELD_MAX = NanoShieldStatus.MAX_SHIELD;
    private static final float NANO_SHIELD_REGEN_AMOUNT = 1.0F;
    private static final int NANO_SHIELD_REGEN_COST = 10;
    private static final int NANO_SHIELD_REGEN_DELAY_TICKS = 0;
    private static final int NANO_SHIELD_REGEN_INTERVAL_TICKS = 2 * 20;
    private static final int NANO_SHIELD_DEPLETED_RECOVERY_TICKS = 10 * 20;
    private static final int NANO_SHIELD_STORM_END_EMPTY_RECOVERY_TICKS = 20 * 20;
    private static final int NANO_SHIELD_BREAK_PULSE_RADIUS = 8;
    private static final int NANO_SHIELD_BREAK_PULSE_TICKS = 10 * 20;
    private static final int NANO_SHIELD_BREAK_KNOCKBACK_RADIUS = 6;
    private static final double NANO_SHIELD_BREAK_KNOCKBACK_STRENGTH = 2.0D;
    private static final int STORM_ALLY_SHIELD_REPAIR_INTERVAL_TICKS = 2 * 20;
    private static final int STORM_ALLY_SHIELD_REPAIR_COST = 15;
    private static final float STORM_ALLY_SHIELD_REPAIR_AMOUNT = 1.0F;
    private static final float STORM_ENEMY_SHIELD_DRAIN_PER_SECOND = 2.0F;
    private static final int STORM_RADIUS = 32;
    private static final int STORM_EFFECT_ADD_TICKS = 6 * 20;
    private static final int STORM_EFFECT_MAX_TICKS = 70 * 20;
    private static final int ATTACK_NANO_RIFT_ADD_TICKS = 5 * 20;
    private static final int ATTACK_NANO_RIFT_MAX_TICKS = 2 * 60 * 20;
    private static final int ATTACK_NANO_RIFT_BONUS_DAMAGE_THRESHOLD_TICKS = 110 * 20;
    private static final float ATTACK_NANO_RIFT_BONUS_DAMAGE = 8.0F;
    private static final int NANO_BEAM_COST = 50;
    private static final int NANO_BEAM_COOLDOWN_TICKS = 2 * 20;
    private static final int NANO_BEAM_CORROSION_APPLY_TICKS = 10 * 20;
    private static final int NANO_BEAM_CORROSION_EXTEND_TICKS = 5 * 20;
    private static final int NANO_BEAM_EXTINCTION_THRESHOLD_TICKS = 30 * 20;
    private static final int NANO_BEAM_EXTINCTION_COOLDOWN_TICKS = 1 * 20;
    private static final int NANO_BEAM_REFRACTION_COUNT = 5;
    private static final int NANO_BEAM_PARTICLE_COUNT = 24;
    private static final int NANO_BEAM_MAX_CHAIN_HITS = 64;
    private static final int NANO_BEAM_MAX_HITS_PER_TARGET = 5;
    private static final double NANO_BEAM_RANGE = 50.0D;
    private static final double NANO_BEAM_REFRACTION_RANGE = 15.0D;
    private static final double NANO_BEAM_TARGET_INFLATE = 1.0D;
    private static final float NANO_BEAM_DAMAGE = 5.0F;
    private static final float NANO_BEAM_EXTINCTION_DAMAGE = 10.0F;
    private static final int LOW_FOOD_THRESHOLD = 6;
    private static final int METER_RECOVERY_FOOD_FLOOR = 16;
    private static final int STORM_PARTICLE_COUNT_HIGH = 360;
    private static final int STORM_PARTICLE_COUNT_NORMAL = 240;
    private static final int STORM_PARTICLE_COUNT_LOW = 120;
    private static final int FLIGHT_PARTICLE_INTERVAL_TICKS = 2;
    private static final int FLIGHT_PARTICLE_COUNT = 6;
    private static final int METER_STATUS_PARTICLE_INTERVAL_TICKS = 20;
    private static final int HIGH_METER_PARTICLE_THRESHOLD = 750;
    private static final int LOW_METER_PARTICLE_THRESHOLD = 250;
    private static final int HIGH_METER_PARTICLE_COUNT = 3;
    private static final int LOW_METER_PARTICLE_COUNT = 2;
    private static final int NANO_REPAIR_COST = 10;
    private static final int NANO_REPAIR_DISABLE_METER_THRESHOLD = NANO_METER_MAX / 10;
    private static final int NANO_PURIFICATION_INTERVAL_TICKS = 30 * 20;
    private static final int NANO_PURIFICATION_COST_PER_EFFECT = 10;
    private static final int FAST_CONSUME_DIVISOR = 4;
    private static final int NANO_FLIGHT_RESYNC_TICKS = 40;
    private static final double FLIGHT_PARTICLE_HORIZONTAL_RADIUS = 0.9D;
    private static final double FLIGHT_PARTICLE_VERTICAL_RADIUS = 1.1D;
    private static final float HUNGER_DAMAGE_MULTIPLIER = 2.0F;
    private static final float NANO_REPAIR_HEALTH = 2.0F;
    private static final float NANO_REPAIR_HEALTH_THRESHOLD = 0.5F;
    private static final Set<Holder<MobEffect>> IMMUNE_EFFECTS = Set.of(
            MobEffects.BLINDNESS,
            MobEffects.DARKNESS,
            MobEffects.POISON,
            MobEffects.HUNGER,
            MobEffects.CONFUSION,
            MobEffects.WITHER
    );

    private final Map<UUID, Boolean> grantedFlight = new HashMap<>();
    private final Map<UUID, Integer> flightResyncTicks = new HashMap<>();
    private final Set<UUID> pendingFlightAbilitySync = new HashSet<>();
    private static final ThreadLocal<Boolean> APPLYING_NANO_RIFT_BONUS_DAMAGE =
            ThreadLocal.withInitial(() -> false);

    @SubscribeEvent
    public void registerCommands(@NotNull RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(
                Commands.literal("borderzero_nano_storm_toggle")
                        .requires(source -> source.hasPermission(2))
                        .executes(context -> toggleNanoStorm(context.getSource()))
        );
        dispatcher.register(
                Commands.literal("borderzero_nano_beam")
                        .requires(source -> source.hasPermission(2))
                        .executes(context -> fireNanoBeam(context.getSource()))
        );
    }

    @SubscribeEvent
    public void onPlayerTick(@NotNull PlayerTickEvent.Post event) {
        if (event.getEntity().level().isClientSide) {
            return;
        }

        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        if (!isNanoMachine(player)) {
            syncNanoShieldDisabled(player);
            NanoShieldStatus.setNanoMachine(player.getUUID(), false);
            ShieldEffectSyncHelper.updateSourceState(player, ShieldEffectSyncState.NANO_ACTIVE_TAG, false);
            disableStorm(player);
            clearFlightResync(player.getUUID());
            revokeFlight(player);
            return;
        }

        NanoShieldStatus.setNanoMachine(player.getUUID(), true);
        initializeMeter(player);
        tickMeter(player);
        tickNanoPurification(player);
        tickNanoRepair(player);
        tickNanoShield(player);
        tickNanoAggregate(player);
        tickFlight(player);
        tickLowFoodPenalty(player);
        tickMeterStatusParticles(player);
        syncNanoMeterResource(player);
        ShieldEffectSyncHelper.updateSourceState(
                player,
                ShieldEffectSyncState.NANO_ACTIVE_TAG,
                getNanoShieldValue(nanoShieldState(player)) > 0.0F
        );
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onLivingDamage(@NotNull LivingDamageEvent.Pre event) {
        if (event.getNewDamage() <= 0.0F) {
            return;
        }

        LivingEntity target = event.getEntity();
        if (!(target.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        if (target instanceof ServerPlayer player && isNanoMachine(player)) {
            float amount = event.getNewDamage();
            if (event.getSource().is(DamageTypes.STARVE)) {
                amount *= HUNGER_DAMAGE_MULTIPLIER;
            }
            event.setNewDamage(applyCriticalFuseCap(player, amount));
        }

        if (event.getSource().getEntity() instanceof ServerPlayer attacker
                && isNanoMachine(attacker)
                && target != attacker) {
            applyNanoRiftBonusDamage(serverLevel, attacker, target);

            if (!event.getSource().is(ModDamageTypes.NANO_EROSION)) {
                NanoRiftCorrosionHandler.addNanoRiftCorrosion(
                        target,
                        ATTACK_NANO_RIFT_ADD_TICKS,
                        ATTACK_NANO_RIFT_MAX_TICKS,
                        true
                );
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onLivingFall(@NotNull LivingFallEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && isNanoMachine(player)) {
            event.setCanceled(true);
            player.fallDistance = 0.0F;
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onMobEffectApplicable(@NotNull MobEffectEvent.Applicable event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide) {
            return;
        }

        if (!isNanoMachine(player)) {
            return;
        }

        MobEffectInstance effectInstance = event.getEffectInstance();
        Holder<MobEffect> effect = effectInstance.getEffect();

        if (isImmuneEffect(effect)) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
            return;
        }

        if (effect.value().getCategory() != MobEffectCategory.HARMFUL
                || SelfConsumedEffectAllowlist.consume(player, effectInstance)
                || SyringeItem.isApplyingSyringeEffect()) {
            return;
        }

        PrototypeShieldState nanoShield = nanoShieldState(player);
        ensureNanoShieldInitialized(nanoShield, player.level().getGameTime());
        if (getNanoShieldValue(nanoShield) > 0.0F) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onLivingAttack(@NotNull LivingIncomingDamageEvent event) {
        if (event.isCanceled() || event.getAmount() <= 0.0F) {
            return;
        }

        if (!(event.getEntity() instanceof ServerPlayer player)
                || !(player.level() instanceof ServerLevel serverLevel)
                || !isNanoMachine(player)) {
            return;
        }

        if (player.isDamageSourceBlocked(event.getSource())) {
            return;
        }

        if (PrototypeShieldLogic.shouldDrowningBypassShield(player, event.getSource())) {
            return;
        }

        Optional<SlotResult> projector = findProjector(player);
        PrototypeShieldState nanoShield = nanoShieldState(player);
        ensureNanoShieldInitialized(nanoShield, serverLevel.getGameTime());
        if (!hasAnyNanoMachineShield(projector, nanoShield)) {
            return;
        }

        float shieldDamage = PrototypeShieldLogic.estimateFinalShieldDamage(player, event.getSource(), event.getAmount());
        if (shieldDamage <= 0.0F) {
            event.setCanceled(true);
            return;
        }

        boolean shieldConsumed = false;
        if (projector.isPresent() && PrototypeShieldProjectorItem.getShieldValue(projector.get().stack()) > 0.0F) {
            PrototypeShieldLogic.AbsorbResult projectorResult = PrototypeShieldLogic.absorbDamage(
                    PrototypeShieldProjectorItem.state(projector.get().stack()),
                    shieldDamage,
                    serverLevel.getGameTime()
            );
            shieldConsumed = projectorResult.consumed();
            playShieldLayerSound(player, projectorResult);
        } else if (getNanoShieldValue(nanoShield) > 0.0F) {
            PrototypeShieldLogic.AbsorbResult nanoResult = absorbNanoShield(
                    player,
                    nanoShield,
                    shieldDamage,
                    serverLevel.getGameTime(),
                    isStormEnabled(player)
            );
            shieldConsumed = nanoResult.consumed();
            playShieldLayerSound(player, nanoResult);
        }

        if (shieldConsumed) {
            PrototypeShieldLogic.knockbackBlockedAttacker(player, event.getSource());
            syncNanoShield(player, nanoShield);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onLivingBreathe(@NotNull LivingBreatheEvent event) {
        if (event.canBreathe() || event.getConsumeAirAmount() <= 0) {
            return;
        }

        if (!(event.getEntity() instanceof ServerPlayer player)
                || !(player.level() instanceof ServerLevel)
                || !isNanoMachine(player)) {
            return;
        }

        PrototypeShieldState nanoShield = nanoShieldState(player);
        ensureNanoShieldInitialized(nanoShield, player.level().getGameTime());
        if (getNanoShieldValue(nanoShield) <= 0.0F) {
            return;
        }

        if (player.getRandom().nextInt(2) > 0) {
            event.setConsumeAirAmount(0);
        }
    }

    @SubscribeEvent
    public void onRightClickItem(@NotNull PlayerInteractEvent.RightClickItem event) {
        ItemStack stack = event.getItemStack();
        if (!NanoMetalConsumption.isNanoMetal(stack)) {
            return;
        }

        Player player = event.getEntity();
        if (player.level().isClientSide) {
            player.startUsingItem(event.getHand());
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.CONSUME);
            return;
        }

        if (!(player instanceof ServerPlayer serverPlayer) || !canUseNanoMetal(serverPlayer, stack)) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.FAIL);
            return;
        }

        updateNanoMetalUsePermission(serverPlayer, stack);
        serverPlayer.startUsingItem(event.getHand());
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.CONSUME);
    }

    @SubscribeEvent
    public void onItemUseStart(@NotNull net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Start event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !isNanoMachine(player)) {
            return;
        }

        ItemStack stack = event.getItem();
        if (NanoMetalConsumption.isNanoMetal(stack)) {
            return;
        }

        if (!isFastConsumable(stack)) {
            return;
        }

        event.setDuration(Math.max(1, event.getDuration() / FAST_CONSUME_DIVISOR));

        FoodProperties foodProperties = stack.getFoodProperties(player);
        if (foodProperties == null) {
            return;
        }

        CompoundTag data = getOrCreateData(player);
        FoodData foodData = player.getFoodData();
        data.putInt(FOOD_BEFORE_TAG, foodData.getFoodLevel());
        data.putFloat(SATURATION_BEFORE_TAG, foodData.getSaturationLevel());
    }

    @SubscribeEvent
    public void onPlayerTickStart(@NotNull PlayerTickEvent.Pre event) {
        if (event.getEntity().level().isClientSide) {
            return;
        }

        ItemStack mainHand = event.getEntity().getMainHandItem();
        updateNanoMetalUsePermission(event.getEntity(), mainHand);

        ItemStack offHand = event.getEntity().getOffhandItem();
        if (offHand != mainHand) {
            updateNanoMetalUsePermission(event.getEntity(), offHand);
        }
    }

    @SubscribeEvent
    public void onItemUseFinish(@NotNull net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !isNanoMachine(player)) {
            return;
        }

        ItemStack stack = event.getItem();
        if (NanoMetalConsumption.isNanoMetal(stack)) {
            int recovery = NanoMetalConsumption.getMeterRecovery(stack);
            if (recovery <= 0) {
                return;
            }

            if (getOrCreateData(player).getInt(METER_TAG) >= NANO_METER_MAX) {
                return;
            }

            addMeter(player, recovery);
            if (!player.getAbilities().instabuild) {
                ItemStack resultStack = event.getResultStack();
                resultStack.shrink(1);
                event.setResultStack(resultStack);
            }
            return;
        }

        FoodProperties foodProperties = stack.getFoodProperties(player);
        if (foodProperties == null) {
            return;
        }

        CompoundTag data = getData(player);
        if (data == null
                || !data.contains(FOOD_BEFORE_TAG, Tag.TAG_INT)
                || !data.contains(SATURATION_BEFORE_TAG, Tag.TAG_FLOAT)) {
            return;
        }

        FoodData foodData = player.getFoodData();
        int beforeFood = data.getInt(FOOD_BEFORE_TAG);
        float beforeSaturation = data.getFloat(SATURATION_BEFORE_TAG);
        int halfFoodGain = foodProperties.nutrition() / 2;
        float halfSaturationGain = foodProperties.saturation() / 2.0F;
        int targetFood = Math.min(20, beforeFood + halfFoodGain);
        foodData.setFoodLevel(targetFood);
        foodData.setSaturation(Math.min(targetFood, beforeSaturation + halfSaturationGain));

        data.remove(FOOD_BEFORE_TAG);
        data.remove(SATURATION_BEFORE_TAG);
    }

    @SubscribeEvent
    public void onPlayerLoggedOut(@NotNull PlayerEvent.PlayerLoggedOutEvent event) {
        UUID playerId = event.getEntity().getUUID();
        NanoShieldStatus.remove(playerId);
        grantedFlight.remove(playerId);
        clearFlightResync(playerId);
        if (event.getEntity() instanceof ServerPlayer player) {
            ShieldEffectSyncHelper.updateSourceState(player, ShieldEffectSyncState.NANO_ACTIVE_TAG, false);
        }
    }

    @SubscribeEvent
    public void onPlayerChangedDimension(@NotNull PlayerEvent.PlayerChangedDimensionEvent event) {
        scheduleFlightResync(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public void onPlayerLoggedIn(@NotNull PlayerEvent.PlayerLoggedInEvent event) {
        scheduleFlightResync(event.getEntity().getUUID());
        CompoundTag data = getData(event.getEntity());
        if (data != null) {
            data.remove(LAST_SYNCED_METER_TAG);
        }
    }

    @SubscribeEvent
    public void onPlayerRespawn(@NotNull PlayerEvent.PlayerRespawnEvent event) {
        scheduleFlightResync(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public void onPlayerClone(@NotNull PlayerEvent.Clone event) {
        UUID originalId = event.getOriginal().getUUID();
        grantedFlight.remove(originalId);
        clearFlightResync(originalId);
        scheduleFlightResync(event.getEntity().getUUID());

        CompoundTag originalData = getData(event.getOriginal());
        if (originalData == null) {
            return;
        }

        CompoundTag newData = getOrCreateData(event.getEntity());
        newData.putInt(METER_TAG, Math.clamp(originalData.getInt(METER_TAG), 0, NANO_METER_MAX));
        newData.putBoolean(STORM_ENABLED_TAG, false);
        if (originalData.contains(STORM_RECOVERIES_TAG, Tag.TAG_COMPOUND)) {
            newData.put(STORM_RECOVERIES_TAG, originalData.getCompound(STORM_RECOVERIES_TAG).copy());
        }

        PrototypeShieldState originalShield = nanoShieldState(event.getOriginal());
        PrototypeShieldState newShield = nanoShieldState(event.getEntity());
        if (originalShield.hasShieldValue()) {
            newShield.setShieldValue(originalShield.getShieldValue());
            newShield.setLastDamageTick(originalShield.getLastDamageTick());
            newShield.setLastRegenTick(originalShield.getLastRegenTick());
            newShield.setDepletedUntil(originalShield.getDepletedUntil());
        }
        if (event.getEntity() instanceof ServerPlayer player) {
            ShieldEffectSyncHelper.updateSourceState(player, ShieldEffectSyncState.NANO_ACTIVE_TAG, false);
        }
    }

    public static int toggleNanoStorm(@NotNull ServerPlayer player) {
        if (!isNanoMachine(player)) {
            return 0;
        }

        CompoundTag data = initializeMeter(player);
        boolean nextEnabled = !data.getBoolean(STORM_ENABLED_TAG);
        if (nextEnabled && data.getInt(METER_TAG) < STORM_COST_PER_SECOND) {
            return 0;
        }

        data.putBoolean(STORM_ENABLED_TAG, nextEnabled);
        data.remove(LAST_SYNCED_METER_TAG);
        syncNanoMeterResource(player);
        return 1;
    }

    private static int toggleNanoStorm(@NotNull CommandSourceStack source) {
        ServerPlayer player;
        try {
            player = source.getPlayerOrException();
        } catch (Exception ignored) {
            return 0;
        }

        return toggleNanoStorm(player);
    }

    public static int fireNanoBeam(@NotNull ServerPlayer player) {
        if (!isNanoMachine(player) || !(player.level() instanceof ServerLevel serverLevel)) {
            return 0;
        }

        CompoundTag data = initializeMeter(player);
        long gameTime = serverLevel.getGameTime();
        if (data.getLong(NANO_BEAM_COOLDOWN_UNTIL_TAG) > gameTime
                || data.getInt(METER_TAG) < NANO_BEAM_COST) {
            return 0;
        }

        Optional<LivingEntity> target = findNanoBeamTarget(player, serverLevel);
        if (target.isEmpty() || !consumeMeter(player, NANO_BEAM_COST)) {
            return 0;
        }

        data.putLong(NANO_BEAM_COOLDOWN_UNTIL_TAG, gameTime + NANO_BEAM_COOLDOWN_TICKS);
        data.remove(LAST_SYNCED_METER_TAG);
        syncNanoMeterResource(player);
        hitNanoBeam(serverLevel, player, player.getEyePosition(), target.get(), new NanoBeamChain());
        return 1;
    }

    private static int fireNanoBeam(@NotNull CommandSourceStack source) {
        ServerPlayer player;
        try {
            player = source.getPlayerOrException();
        } catch (Exception ignored) {
            return 0;
        }

        return fireNanoBeam(player);
    }

    private static @NotNull Optional<LivingEntity> findNanoBeamTarget(
            @NotNull ServerPlayer player,
            @NotNull ServerLevel level
    ) {
        Vec3 start = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 end = start.add(look.scale(NANO_BEAM_RANGE));
        BlockHitResult blockHit = level.clip(new ClipContext(
                start,
                end,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                player
        ));
        if (blockHit.getType() != HitResult.Type.MISS) {
            end = blockHit.getLocation();
        }

        AABB searchArea = player.getBoundingBox()
                .expandTowards(look.scale(start.distanceTo(end)))
                .inflate(NANO_BEAM_TARGET_INFLATE);
        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(
                level,
                player,
                start,
                end,
                searchArea,
                entity -> entity instanceof LivingEntity target && isValidNanoBeamTarget(player, target)
        );
        if (entityHit != null && entityHit.getEntity() instanceof LivingEntity target) {
            return Optional.of(target);
        }

        return Optional.empty();
    }

    private static final class NanoBeamChain {
        private final Map<UUID, Integer> hitsByTarget = new HashMap<>();
        private int remainingHits = NANO_BEAM_MAX_CHAIN_HITS;

        private boolean tryHit(UUID target) {
            int hits = hitsByTarget.getOrDefault(target, 0);
            if (remainingHits <= 0 || hits >= NANO_BEAM_MAX_HITS_PER_TARGET) {
                return false;
            }
            hitsByTarget.put(target, hits + 1);
            remainingHits--;
            return true;
        }
    }

    private static boolean hitNanoBeam(
            @NotNull ServerLevel level,
            @NotNull ServerPlayer caster,
            @NotNull Vec3 start,
            @NotNull LivingEntity target,
            @NotNull NanoBeamChain chain
    ) {
        if (!isValidNanoBeamTarget(caster, target) || !chain.tryHit(target.getUUID())) {
            return false;
        }

        long gameTime = level.getGameTime();
        MobEffectInstance existingCorrosion = target.getEffect(ModEffects.NANO_RIFT_CORROSION);
        boolean hadCorrosion = existingCorrosion != null;
        boolean shouldTriggerExtinction = hadCorrosion
                && (existingCorrosion.getAmplifier() >= 1
                || existingCorrosion.getDuration() > NANO_BEAM_EXTINCTION_THRESHOLD_TICKS)
                && canTriggerNanoBeamExtinction(target, gameTime);

        target.hurt(nanoErosionDamageSource(level, caster), NANO_BEAM_DAMAGE);
        applyNanoBeamCorrosion(target, hadCorrosion);
        spawnNanoBeamParticles(level, start, target.getEyePosition());

        if (shouldTriggerExtinction) {
            triggerNanoBeamExtinction(level, caster, target, chain);
        }
        return true;
    }

    private static void triggerNanoBeamExtinction(
            @NotNull ServerLevel level,
            @NotNull ServerPlayer caster,
            @NotNull LivingEntity source,
            @NotNull NanoBeamChain chain
    ) {
        long gameTime = level.getGameTime();
        markNanoBeamExtinctionCooldown(source, gameTime);
        NanoRiftCorrosionHandler.setNanoRiftCorrosionAmplifierAtLeast(source, 1);
        source.hurt(nanoErosionDamageSource(level, caster), NANO_BEAM_EXTINCTION_DAMAGE);
        spawnNanoBeamExtinctionParticles(level, source);

        if (chain.remainingHits == 0) {
            return;
        }
        Vec3 start = source.getEyePosition();
        List<LivingEntity> targets = findNanoBeamRefractionTargets(level, caster, source, start);
        int beamCount = 0;
        for (LivingEntity target : targets) {
            if (chain.remainingHits == 0 || beamCount >= NANO_BEAM_REFRACTION_COUNT) {
                break;
            }
            if (hitNanoBeam(level, caster, start, target, chain)) {
                beamCount++;
            }
        }
    }

    private static @NotNull List<LivingEntity> findNanoBeamRefractionTargets(
            @NotNull ServerLevel level,
            @NotNull ServerPlayer caster,
            @NotNull LivingEntity source,
            @NotNull Vec3 start
    ) {
        double rangeSqr = NANO_BEAM_REFRACTION_RANGE * NANO_BEAM_REFRACTION_RANGE;
        List<LivingEntity> targets = new ArrayList<>();
        for (LivingEntity candidate : level.getEntitiesOfClass(
                LivingEntity.class,
                source.getBoundingBox().inflate(NANO_BEAM_REFRACTION_RANGE)
        )) {
            if (candidate.getUUID().equals(source.getUUID())
                    || !isValidNanoBeamTarget(caster, candidate)
                    || candidate.distanceToSqr(source) > rangeSqr
                    || !hasClearNanoBeamPath(level, start, candidate.getEyePosition(), source)) {
                continue;
            }

            targets.add(candidate);
        }

        targets.sort(Comparator.comparingDouble(source::distanceToSqr));
        return targets;
    }

    private static boolean hasClearNanoBeamPath(
            @NotNull ServerLevel level,
            @NotNull Vec3 start,
            @NotNull Vec3 end,
            @NotNull LivingEntity source
    ) {
        BlockHitResult blockHit = level.clip(new ClipContext(
                start,
                end,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                source
        ));
        return blockHit.getType() == HitResult.Type.MISS
                || blockHit.getLocation().distanceToSqr(end) <= NANO_BEAM_TARGET_INFLATE;
    }

    private static boolean isValidNanoBeamTarget(@NotNull ServerPlayer caster, @NotNull LivingEntity target) {
        return target.isAlive()
                && !target.isSpectator()
                && !isSelf(caster, target)
                && !isFriendly(caster, target);
    }

    private static void applyNanoBeamCorrosion(@NotNull LivingEntity target, boolean hadCorrosion) {
        if (hadCorrosion) {
            NanoRiftCorrosionHandler.addNanoRiftCorrosionDuration(target, NANO_BEAM_CORROSION_EXTEND_TICKS);
            return;
        }

        target.addEffect(new MobEffectInstance(
                ModEffects.NANO_RIFT_CORROSION,
                NANO_BEAM_CORROSION_APPLY_TICKS,
                0,
                false,
                true
        ));
    }

    private static boolean canTriggerNanoBeamExtinction(@NotNull LivingEntity target, long gameTime) {
        return target.getPersistentData().getLong(NANO_BEAM_EXTINCTION_REFRACTION_COOLDOWN_UNTIL_TAG) <= gameTime;
    }

    private static void markNanoBeamExtinctionCooldown(@NotNull LivingEntity target, long gameTime) {
        target.getPersistentData().putLong(
                NANO_BEAM_EXTINCTION_REFRACTION_COOLDOWN_UNTIL_TAG,
                gameTime + NANO_BEAM_EXTINCTION_COOLDOWN_TICKS
        );
    }

    private static @NotNull DamageSource nanoErosionDamageSource(
            @NotNull ServerLevel level,
            @NotNull ServerPlayer caster
    ) {
        return new DamageSource(
                level.registryAccess()
                        .registryOrThrow(Registries.DAMAGE_TYPE)
                        .getHolderOrThrow(ModDamageTypes.NANO_EROSION),
                caster,
                caster
        );
    }

    private static void applyNanoRiftBonusDamage(
            @NotNull ServerLevel level,
            @NotNull ServerPlayer attacker,
            @NotNull LivingEntity target
    ) {
        if (APPLYING_NANO_RIFT_BONUS_DAMAGE.get()) {
            return;
        }

        MobEffectInstance nanoRift = target.getEffect(ModEffects.NANO_RIFT_CORROSION);
        if (nanoRift == null
                || nanoRift.getAmplifier() < 1
                || nanoRift.getDuration() < ATTACK_NANO_RIFT_BONUS_DAMAGE_THRESHOLD_TICKS) {
            return;
        }

        APPLYING_NANO_RIFT_BONUS_DAMAGE.set(true);
        try {
            target.hurt(nanoErosionDamageSource(level, attacker), ATTACK_NANO_RIFT_BONUS_DAMAGE);
        } finally {
            APPLYING_NANO_RIFT_BONUS_DAMAGE.set(false);
        }
    }

    private static void tickMeter(@NotNull ServerPlayer player) {
        if (player.tickCount % METER_TICK_INTERVAL != 0) {
            return;
        }

        CompoundTag data = getOrCreateData(player);
        int meter = data.getInt(METER_TAG);
        boolean stormEnabled = data.getBoolean(STORM_ENABLED_TAG);
        if (stormEnabled) {
            if (meter < STORM_COST_PER_SECOND) {
                data.putInt(METER_TAG, 0);
                disableStorm(player);
                return;
            }

            meter -= STORM_COST_PER_SECOND;
            data.putInt(METER_TAG, meter);
            applyNanoStorm(player);
            return;
        }

        restoreMeterFromNutrition(player, data, meter);
    }

    private static void tickNanoShield(@NotNull ServerPlayer player) {
        PrototypeShieldState state = nanoShieldState(player);
        long gameTime = player.level().getGameTime();
        ensureNanoShieldInitialized(state, gameTime);

        if (getNanoShieldValue(state) > 0.0F && player.isOnFire()) {
            player.clearFire();
        }

        CompoundTag data = getOrCreateData(player);
        boolean stormEnabled = data.getBoolean(STORM_ENABLED_TAG);
        boolean lastStormEnabled = data.getBoolean(NANO_SHIELD_LAST_STORM_ENABLED_TAG);
        if (lastStormEnabled && !stormEnabled && getNanoShieldValue(state) <= 0.0F) {
            state.setLastDamageTick(gameTime);
            state.setDepletedUntil(gameTime + NANO_SHIELD_STORM_END_EMPTY_RECOVERY_TICKS);
        }
        data.putBoolean(NANO_SHIELD_LAST_STORM_ENABLED_TAG, stormEnabled);

        if (stormEnabled) {
            slowNanoShieldCooldownDuringStorm(player, state);
            syncNanoShield(player, state);
            return;
        }

        tickNanoShieldNaturalRecovery(player, state, gameTime);
        syncNanoShield(player, state);
    }

    private static void tickNanoShieldNaturalRecovery(
            @NotNull ServerPlayer player,
            @NotNull PrototypeShieldState state,
            long gameTime
    ) {
        float shieldValue = getNanoShieldValue(state);
        if (shieldValue >= NANO_SHIELD_MAX) {
            return;
        }

        if (shieldValue <= 0.0F) {
            long depletedUntil = state.getDepletedUntil();
            if (depletedUntil <= 0L) {
                state.setDepletedUntil(gameTime + NANO_SHIELD_DEPLETED_RECOVERY_TICKS);
                return;
            }

            if (gameTime < depletedUntil) {
                return;
            }
        } else if (gameTime - state.getLastDamageTick() < NANO_SHIELD_REGEN_DELAY_TICKS) {
            return;
        }

        if (gameTime - state.getLastRegenTick() < NANO_SHIELD_REGEN_INTERVAL_TICKS) {
            return;
        }

        if (!consumeMeter(player, NANO_SHIELD_REGEN_COST)) {
            return;
        }

        setNanoShieldValue(state, shieldValue + NANO_SHIELD_REGEN_AMOUNT);
        state.setLastRegenTick(gameTime);
        if (getNanoShieldValue(state) > 0.0F) {
            state.removeDepletedUntil();
        }
    }

    private static void slowNanoShieldCooldownDuringStorm(@NotNull ServerPlayer player, @NotNull PrototypeShieldState state) {
        if (getNanoShieldValue(state) > 0.0F || state.getDepletedUntil() <= player.level().getGameTime()) {
            return;
        }

        if (player.tickCount % 2 == 0) {
            state.setDepletedUntil(state.getDepletedUntil() + 1L);
        }
    }

    private static void restoreMeterFromNutrition(@NotNull ServerPlayer player, @NotNull CompoundTag data, int meter) {
        if (data.getBoolean(STORM_ENABLED_TAG)) {
            return;
        }

        if (meter >= NANO_METER_MAX) {
            return;
        }

        FoodData foodData = player.getFoodData();
        if (foodData.getFoodLevel() <= METER_RECOVERY_FOOD_FLOOR) {
            return;
        }

        float saturation = foodData.getSaturationLevel();
        if (saturation > 0.0F) {
            float consumed = Math.min(1.0F, saturation);
            foodData.setSaturation(saturation - consumed);
            data.putInt(METER_TAG, Math.min(NANO_METER_MAX, meter + Math.round(METER_RESTORE_PER_NUTRITION * consumed)));
            return;
        }

        foodData.setFoodLevel(foodData.getFoodLevel() - 1);
        data.putInt(METER_TAG, Math.min(NANO_METER_MAX, meter + METER_RESTORE_PER_NUTRITION));
    }

    private static void applyNanoStorm(@NotNull ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        CompoundTag data = getOrCreateData(player);
        spawnNanoStormParticles(serverLevel, player, data.getInt(METER_TAG));
        StormRecoveryWindow recovery = new StormRecoveryWindow(data, serverLevel.getGameTime());

        AABB area = player.getBoundingBox().inflate(STORM_RADIUS);
        double radiusSqr = STORM_RADIUS * STORM_RADIUS;
        for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class, area)) {
            if (isSelf(player, target) || target.distanceToSqr(player) > radiusSqr) {
                continue;
            }

            if (isFriendly(player, target)) {
                addStackingEffect(target, MobEffects.REGENERATION, 0, STORM_EFFECT_ADD_TICKS, STORM_EFFECT_MAX_TICKS);
                addStackingEffect(target, MobEffects.DAMAGE_RESISTANCE, 0, STORM_EFFECT_ADD_TICKS, STORM_EFFECT_MAX_TICKS);
                repairFriendlyShieldFromStorm(player, target, serverLevel.getGameTime());
                continue;
            }

            damageEnemyShieldFromStorm(target, STORM_ENEMY_SHIELD_DRAIN_PER_SECOND, serverLevel.getGameTime());

            boolean nanoRiftApplied = NanoRiftCorrosionHandler.addNanoRiftCorrosion(
                    target,
                    STORM_EFFECT_ADD_TICKS,
                    STORM_EFFECT_MAX_TICKS,
                    false
            );
            if (nanoRiftApplied) {
                recoverFromStormTarget(player, target, recovery);
            }
            addStackingEffect(target, MobEffects.BLINDNESS, 2, STORM_EFFECT_ADD_TICKS, STORM_EFFECT_MAX_TICKS);
            addStackingEffect(target, MobEffects.DARKNESS, 0, STORM_EFFECT_ADD_TICKS, STORM_EFFECT_MAX_TICKS);
            addStackingEffect(target, MobEffects.GLOWING, 0, STORM_EFFECT_ADD_TICKS, STORM_EFFECT_MAX_TICKS);
            addStackingEffect(target, MobEffects.WEAKNESS, 0, STORM_EFFECT_ADD_TICKS, STORM_EFFECT_MAX_TICKS);
            addStackingEffect(target, MobEffects.MOVEMENT_SLOWDOWN, 1, STORM_EFFECT_ADD_TICKS, STORM_EFFECT_MAX_TICKS);
        }
    }

    private static void tickNanoRepair(@NotNull ServerPlayer player) {
        if (player.tickCount % METER_TICK_INTERVAL != 0 || player.getHealth() <= 0.0F) {
            return;
        }

        float repairThreshold = player.getMaxHealth() * NANO_REPAIR_HEALTH_THRESHOLD;
        if (player.getHealth() >= repairThreshold) {
            return;
        }

        CompoundTag data = getOrCreateData(player);
        int meter = data.getInt(METER_TAG);
        if (meter < NANO_REPAIR_DISABLE_METER_THRESHOLD) {
            return;
        }

        if (meter < NANO_REPAIR_COST) {
            return;
        }

        data.putInt(METER_TAG, meter - NANO_REPAIR_COST);
        player.heal(NANO_REPAIR_HEALTH);
        if (player.level() instanceof ServerLevel serverLevel) {
            spawnNanoRepairParticles(serverLevel, player);
        }
    }

    private static void tickNanoPurification(@NotNull ServerPlayer player) {
        if (player.tickCount % NANO_PURIFICATION_INTERVAL_TICKS != 0 || player.getHealth() <= 0.0F) {
            return;
        }

        List<MobEffectInstance> harmfulEffects = new ArrayList<>(player.getActiveEffects());
        for (MobEffectInstance effectInstance : harmfulEffects) {
            if (!shouldNanoPurify(effectInstance)) {
                continue;
            }

            if (getMeter(player) < NANO_PURIFICATION_COST_PER_EFFECT) {
                break;
            }

            if (player.removeEffect(effectInstance.getEffect())) {
                consumeMeter(player, NANO_PURIFICATION_COST_PER_EFFECT);
            }
        }
    }

    private static boolean shouldNanoPurify(@NotNull MobEffectInstance effectInstance) {
        return effectInstance.getEffect().value().getCategory() == MobEffectCategory.HARMFUL
                && (effectInstance.isVisible() || effectInstance.showIcon());
    }

    private static void tickNanoAggregate(@NotNull ServerPlayer player) {
        int amplifier = getNanoAggregateResistanceAmplifier(player);
        if (amplifier < 0) {
            return;
        }

        player.addEffect(new MobEffectInstance(
                MobEffects.DAMAGE_RESISTANCE,
                30,
                amplifier,
                false,
                false,
                false
        ));
    }

    private static int getNanoAggregateResistanceAmplifier(@NotNull ServerPlayer player) {
        float maxHealth = player.getMaxHealth();
        if (maxHealth <= 0.0F) {
            return -1;
        }

        float healthRatio = player.getHealth() / maxHealth;
        if (healthRatio <= 0.2F) {
            return 3;
        }
        if (healthRatio <= 0.4F) {
            return 2;
        }
        if (healthRatio <= 0.6F) {
            return 1;
        }
        if (healthRatio <= 0.8F) {
            return 0;
        }

        return -1;
    }

    private void scheduleFlightResync(@NotNull UUID playerId) {
        flightResyncTicks.put(playerId, NANO_FLIGHT_RESYNC_TICKS);
        pendingFlightAbilitySync.add(playerId);
    }

    private void clearFlightResync(@NotNull UUID playerId) {
        flightResyncTicks.remove(playerId);
        pendingFlightAbilitySync.remove(playerId);
    }

    private void tickFlight(@NotNull ServerPlayer player) {
        UUID playerId = player.getUUID();
        int remainingResyncTicks = flightResyncTicks.getOrDefault(playerId, 0);
        boolean forceSync = pendingFlightAbilitySync.remove(playerId);
        if (remainingResyncTicks > 1) {
            flightResyncTicks.put(playerId, remainingResyncTicks - 1);
        } else if (remainingResyncTicks == 1) {
            flightResyncTicks.remove(playerId);
        }

        if (player.getFoodData().getFoodLevel() < LOW_FOOD_THRESHOLD) {
            forceLanding(player);
            revokeFlight(player);
            clearFlightResync(playerId);
            return;
        }

        grantFlight(player, forceSync);
        if (!player.getAbilities().flying) {
            return;
        }

        player.fallDistance = 0.0F;
        boolean shielded = getNanoShieldValue(nanoShieldState(player)) > 0.0F;
        // A weaker effect cannot replace Resistance IV. Refresh it briefly so shield recovery
        // can lower the flight bonus without removing resistance from low health or other sources.
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, shielded ? 30 : 2,
                shielded ? 1 : 3, false, false, false));
        if (player.tickCount % FLIGHT_PARTICLE_INTERVAL_TICKS == 0 && player.level() instanceof ServerLevel serverLevel) {
            spawnNanoFlightParticles(serverLevel, player);
        }
    }

    private static void tickLowFoodPenalty(@NotNull ServerPlayer player) {
        if (player.getFoodData().getFoodLevel() >= LOW_FOOD_THRESHOLD) {
            return;
        }

        addSelfAppliedEffect(player, new MobEffectInstance(MobEffects.WEAKNESS, 30, 4, false, false, false));
        addSelfAppliedEffect(player, new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1, false, false, false));
    }

    private static float applyCriticalFuseCap(@NotNull ServerPlayer player, float amount) {
        float maxDamage = player.getMaxHealth() * 0.2F;
        if (amount < maxDamage) {
            return amount;
        }

        return maxDamage;
    }

    private void grantFlight(@NotNull ServerPlayer player) {
        grantFlight(player, false);
    }

    private void grantFlight(@NotNull ServerPlayer player, boolean forceSync) {
        UUID playerId = player.getUUID();
        Abilities abilities = player.getAbilities();
        boolean changed = false;

        if (!abilities.mayfly) {
            abilities.mayfly = true;
            changed = true;
        }

        grantedFlight.put(playerId, true);
        if (changed || forceSync) {
            player.onUpdateAbilities();
        }
    }

    private void revokeFlight(@NotNull ServerPlayer player) {
        UUID playerId = player.getUUID();
        boolean wasGranted = grantedFlight.remove(playerId) != null;
        if (!wasGranted) {
            return;
        }

        Abilities abilities = player.getAbilities();
        boolean changed = false;
        if (!player.isCreative() && !player.isSpectator() && abilities.mayfly) {
            abilities.mayfly = false;
            changed = true;
        }
        if (!player.isCreative() && !player.isSpectator() && abilities.flying) {
            abilities.flying = false;
            changed = true;
        }
        if (changed) {
            player.onUpdateAbilities();
        }
    }

    private static void forceLanding(@NotNull ServerPlayer player) {
        Abilities abilities = player.getAbilities();
        if (abilities.flying) {
            abilities.flying = false;
            player.onUpdateAbilities();
        }
        player.fallDistance = 0.0F;
    }

    private static @NotNull PrototypeShieldLogic.AbsorbResult absorbNanoShield(
            @NotNull ServerPlayer player,
            @NotNull PrototypeShieldState state,
            float damage,
            long gameTime,
            boolean stormEnabled
    ) {
        if (damage <= 0.0F) {
            return new PrototypeShieldLogic.AbsorbResult(damage, false, false);
        }

        float shieldValue = getNanoShieldValue(state);
        if (shieldValue <= 0.0F) {
            return new PrototypeShieldLogic.AbsorbResult(damage, false, false);
        }

        float remainingShield = Math.max(0.0F, shieldValue - damage);
        float remainingDamage = Math.max(0.0F, damage - shieldValue);
        setNanoShieldValue(state, remainingShield);
        state.setLastDamageTick(gameTime);

        boolean depleted = remainingShield <= 0.0F;
        if (depleted) {
            if (stormEnabled) {
                state.removeDepletedUntil();
            } else {
                state.setDepletedUntil(gameTime + NANO_SHIELD_DEPLETED_RECOVERY_TICKS);
            }
            pulseNanoShieldBreak(player);
        }

        return new PrototypeShieldLogic.AbsorbResult(remainingDamage, depleted, true);
    }

    private static void pulseNanoShieldBreak(@NotNull ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel)) {
            return;
        }

        AABB area = player.getBoundingBox().inflate(NANO_SHIELD_BREAK_PULSE_RADIUS);
        double radiusSqr = NANO_SHIELD_BREAK_PULSE_RADIUS * NANO_SHIELD_BREAK_PULSE_RADIUS;
        double knockbackRadiusSqr = NANO_SHIELD_BREAK_KNOCKBACK_RADIUS * NANO_SHIELD_BREAK_KNOCKBACK_RADIUS;
        for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class, area)) {
            if (isSelf(player, target) || isFriendly(player, target) || target.distanceToSqr(player) > radiusSqr) {
                continue;
            }

            if (target.distanceToSqr(player) <= knockbackRadiusSqr) {
                knockbackFromNanoShieldBreak(player, target);
            }
            NanoRiftCorrosionHandler.addNanoRiftCorrosionDuration(target, NANO_SHIELD_BREAK_PULSE_TICKS);
        }
    }

    private static void knockbackFromNanoShieldBreak(@NotNull ServerPlayer player, @NotNull LivingEntity target) {
        target.knockback(
                NANO_SHIELD_BREAK_KNOCKBACK_STRENGTH,
                player.getX() - target.getX(),
                player.getZ() - target.getZ()
        );

        if (target instanceof ServerPlayer targetPlayer) {
            targetPlayer.connection.send(new ClientboundSetEntityMotionPacket(targetPlayer));
        }
    }

    private static void playShieldLayerSound(
            @NotNull LivingEntity entity,
            @NotNull PrototypeShieldLogic.AbsorbResult result
    ) {
        if (!result.consumed()) {
            return;
        }

        PrototypeShieldLogic.playShieldSound(
                entity,
                result.depleted()
                        ? ModSoundEvents.PROTOTYPE_SHIELD_PROJECTOR_OVERLOAD_POWERDOWN.get()
                        : ModSoundEvents.PROTOTYPE_SHIELD_PROJECTOR_HURT.get()
        );
    }

    private static void repairFriendlyShieldFromStorm(
            @NotNull ServerPlayer player,
            @NotNull LivingEntity target,
            long gameTime
    ) {
        if (player.tickCount % STORM_ALLY_SHIELD_REPAIR_INTERVAL_TICKS != 0
                || getMeter(player) < STORM_ALLY_SHIELD_REPAIR_COST) {
            return;
        }

        boolean repaired = findProjector(target)
                .map(slot -> restoreShield(PrototypeShieldProjectorItem.state(slot.stack()),
                        PrototypeShieldProjectorItem.MAX_SHIELD, gameTime))
                .orElse(false);

        if (!repaired && target instanceof ServerPlayer targetPlayer && !isNanoMachine(targetPlayer)) {
            repaired = LyraPrototypeShieldHandler.restoreLyraShieldFromNanoStorm(
                    targetPlayer,
                    STORM_ALLY_SHIELD_REPAIR_AMOUNT,
                    gameTime
            );
        }

        if (repaired) {
            consumeMeter(player, STORM_ALLY_SHIELD_REPAIR_COST);
        }
    }

    private static boolean restoreShield(
            @NotNull PrototypeShieldState state,
            float maxShieldValue,
            long gameTime
    ) {
        return PrototypeShieldLogic.restoreShield(state, STORM_ALLY_SHIELD_REPAIR_AMOUNT, maxShieldValue, gameTime);
    }

    private static void damageEnemyShieldFromStorm(@NotNull LivingEntity target, float amount, long gameTime) {
        float remainingDrain = amount;

        Optional<SlotResult> projector = findProjector(target);
        if (projector.isPresent() && remainingDrain > 0.0F) {
            PrototypeShieldLogic.AbsorbResult result = PrototypeShieldLogic.absorbDamage(
                    PrototypeShieldProjectorItem.state(projector.get().stack()),
                    remainingDrain,
                    gameTime
            );
            remainingDrain = result.remainingDamage();
            playShieldLayerSound(target, result);
        }

        if (target instanceof ServerPlayer targetPlayer && remainingDrain > 0.0F) {
            PrototypeShieldLogic.AbsorbResult lyraResult = LyraPrototypeShieldHandler.damageLyraShieldFromNanoStorm(
                    targetPlayer,
                    remainingDrain,
                    gameTime
            );
            remainingDrain = lyraResult.remainingDamage();
        }

        if (target instanceof ServerPlayer targetPlayer && remainingDrain > 0.0F && isNanoMachine(targetPlayer)) {
            PrototypeShieldState nanoShield = nanoShieldState(targetPlayer);
            ensureNanoShieldInitialized(nanoShield, gameTime);
            PrototypeShieldLogic.AbsorbResult nanoResult = absorbNanoShield(
                    targetPlayer,
                    nanoShield,
                    remainingDrain,
                    gameTime,
                    isStormEnabled(targetPlayer)
            );
            playShieldLayerSound(targetPlayer, nanoResult);
            syncNanoShield(targetPlayer, nanoShield);
        }
    }

    private static boolean hasAnyNanoMachineShield(
            @NotNull Optional<SlotResult> projector,
            @NotNull PrototypeShieldState nanoShield
    ) {
        return projector
                .map(slot -> PrototypeShieldProjectorItem.getShieldValue(slot.stack()) > 0.0F)
                .orElse(false)
                || getNanoShieldValue(nanoShield) > 0.0F;
    }

    private static @NotNull Optional<SlotResult> findProjector(@NotNull LivingEntity entity) {
        return CuriosApi.getCuriosInventory(entity)
                .flatMap(handler -> handler.findFirstCurio(
                        stack -> stack.getItem() instanceof PrototypeShieldProjectorItem
                ));
    }

    private static @NotNull PrototypeShieldState nanoShieldState(@NotNull LivingEntity entity) {
        return new EntityPrototypeShieldState(entity, NANO_SHIELD_TAG_PREFIX);
    }

    private static void ensureNanoShieldInitialized(@NotNull PrototypeShieldState state, long gameTime) {
        if (state.hasShieldValue()) {
            return;
        }

        setNanoShieldValue(state, NANO_SHIELD_MAX);
        state.setLastRegenTick(gameTime);
        state.removeDepletedUntil();
    }

    private static float getNanoShieldValue(@NotNull PrototypeShieldState state) {
        return Math.max(0.0F, Math.min(NANO_SHIELD_MAX, state.getShieldValue()));
    }

    private static void setNanoShieldValue(@NotNull PrototypeShieldState state, float value) {
        state.setShieldValue(Math.max(0.0F, Math.min(NANO_SHIELD_MAX, value)));
    }

    private static void syncNanoShield(@NotNull ServerPlayer player, @NotNull PrototypeShieldState state) {
        CompoundTag data = getOrCreateData(player);
        float shieldValue = getNanoShieldValue(state);
        long depletedUntil = state.getDepletedUntil();
        if (data.contains(NANO_SHIELD_LAST_SYNCED_ENABLED_TAG)
                && data.getBoolean(NANO_SHIELD_LAST_SYNCED_ENABLED_TAG)
                && data.getFloat(NANO_SHIELD_LAST_SYNCED_VALUE_TAG) == shieldValue
                && data.getLong(NANO_SHIELD_LAST_SYNCED_DEPLETED_UNTIL_TAG) == depletedUntil) {
            return;
        }

        ModNetworking.sendNanoShieldSync(
                player,
                true,
                shieldValue,
                depletedUntil
        );
        data.putBoolean(NANO_SHIELD_LAST_SYNCED_ENABLED_TAG, true);
        data.putFloat(NANO_SHIELD_LAST_SYNCED_VALUE_TAG, shieldValue);
        data.putLong(NANO_SHIELD_LAST_SYNCED_DEPLETED_UNTIL_TAG, depletedUntil);
    }

    private static void syncNanoShieldDisabled(@NotNull ServerPlayer player) {
        CompoundTag data = getData(player);
        if (data == null) {
            if (NanoShieldStatus.isNanoMachine(player)) {
                ModNetworking.sendNanoShieldSync(player, false, 0.0F, 0L);
            }
            return;
        }

        if (data != null
                && data.contains(NANO_SHIELD_LAST_SYNCED_ENABLED_TAG)
                && !data.getBoolean(NANO_SHIELD_LAST_SYNCED_ENABLED_TAG)) {
            return;
        }

        ModNetworking.sendNanoShieldSync(player, false, 0.0F, 0L);
        data.putBoolean(NANO_SHIELD_LAST_SYNCED_ENABLED_TAG, false);
    }

    private static boolean isStormEnabled(@NotNull ServerPlayer player) {
        CompoundTag data = getData(player);
        return data != null && data.getBoolean(STORM_ENABLED_TAG);
    }

    private static void addStackingEffect(
            @NotNull LivingEntity target,
            @NotNull Holder<MobEffect> effect,
            int amplifier,
            int addTicks,
            int maxTicks
    ) {
        MobEffectInstance existing = target.getEffect(effect);
        int targetAmplifier = amplifier;
        int targetDuration = addTicks;
        if (existing != null) {
            targetAmplifier = Math.max(existing.getAmplifier(), amplifier);
            targetDuration = Math.min(maxTicks, existing.getDuration() + addTicks);
        }

        target.addEffect(new MobEffectInstance(effect, targetDuration, targetAmplifier, false, true));
    }

    private static boolean isFastConsumable(@NotNull ItemStack stack) {
        UseAnim useAnimation = stack.getUseAnimation();
        return useAnimation == UseAnim.EAT || useAnimation == UseAnim.DRINK;
    }

    private static void addSelfAppliedEffect(@NotNull LivingEntity entity, @NotNull MobEffectInstance effect) {
        SelfConsumedEffectAllowlist.allow(entity, effect);
        entity.addEffect(effect);
    }

    private static boolean isImmuneEffect(@NotNull Holder<MobEffect> effect) {
        return IMMUNE_EFFECTS.contains(effect)
                || (ModEffects.NANO_RIFT_CORROSION.isBound() && effect == ModEffects.NANO_RIFT_CORROSION);
    }

    // Each target has one entry for the same 10 seconds used by the caster's rolling meter limit.
    private static final class StormRecoveryWindow {
        private final CompoundTag targets;
        private final long expiresAt;
        private int remaining = STORM_METER_RECOVERY_LIMIT;

        private StormRecoveryWindow(CompoundTag data, long gameTime) {
            targets = data.getCompound(STORM_RECOVERIES_TAG);
            if (!data.contains(STORM_RECOVERIES_TAG, Tag.TAG_COMPOUND)) {
                data.put(STORM_RECOVERIES_TAG, targets);
            }
            expiresAt = gameTime + STORM_METER_RECOVERY_COOLDOWN_TICKS;
            targets.getAllKeys().removeIf(id -> targets.getCompound(id).getLong("Until") <= gameTime);
            for (String id : targets.getAllKeys()) {
                remaining -= targets.getCompound(id).getInt(METER_TAG);
            }
        }

        private boolean onCooldown(String targetId) {
            return targets.contains(targetId);
        }

        private int claimMeter(String targetId, int currentMeter) {
            int amount = Math.min(STORM_METER_RECOVERY, Math.min(remaining, NANO_METER_MAX - currentMeter));
            if (amount <= 0 || onCooldown(targetId)) {
                return 0;
            }
            record(targetId, amount);
            return amount;
        }

        private void record(String targetId, int meter) {
            CompoundTag entry = new CompoundTag();
            entry.putLong("Until", expiresAt);
            entry.putInt(METER_TAG, meter);
            targets.put(targetId, entry);
            remaining -= meter;
        }
    }

    private static void recoverFromStormTarget(
            @NotNull ServerPlayer player, @NotNull LivingEntity target, @NotNull StormRecoveryWindow recovery
    ) {
        String targetId = target.getStringUUID();
        PrototypeShieldState nanoShield = nanoShieldState(player);
        ensureNanoShieldInitialized(nanoShield, player.level().getGameTime());
        if (getNanoShieldValue(nanoShield) < NANO_SHIELD_MAX) {
            if (recovery.onCooldown(targetId)) {
                return;
            }
            recovery.record(targetId, 0);
            if (PrototypeShieldLogic.restoreShield(
                    nanoShield,
                    STORM_SHIELD_RECOVERY,
                    NANO_SHIELD_MAX,
                    player.level().getGameTime()
            )) {
                syncNanoShield(player, nanoShield);
            }
            return;
        }

        int amount = recovery.claimMeter(targetId, getMeter(player));
        if (amount > 0) {
            addMeter(player, amount);
        }
    }

    private static void addMeter(@NotNull ServerPlayer player, int amount) {
        CompoundTag data = getOrCreateData(player);
        data.putInt(METER_TAG, Math.min(NANO_METER_MAX, Math.max(0, data.getInt(METER_TAG) + amount)));
    }

    private static int getMeter(@NotNull ServerPlayer player) {
        return getOrCreateData(player).getInt(METER_TAG);
    }

    private static boolean consumeMeter(@NotNull ServerPlayer player, int amount) {
        CompoundTag data = getOrCreateData(player);
        int meter = data.getInt(METER_TAG);
        if (meter < amount) {
            return false;
        }

        data.putInt(METER_TAG, meter - amount);
        return true;
    }

    private static void updateNanoMetalUsePermission(@NotNull Player player, @NotNull ItemStack stack) {
        if (!NanoMetalConsumption.isNanoMetal(stack)) {
            return;
        }

        player.getPersistentData().putBoolean(NanoMetalConsumption.getUsePermissionKey(stack),
                player instanceof ServerPlayer serverPlayer && canUseNanoMetal(serverPlayer, stack));
    }

    private static boolean canUseNanoMetal(@NotNull ServerPlayer player, @NotNull ItemStack stack) {
        if (!NanoMetalConsumption.isNanoMetal(stack)) {
            return false;
        }

        return isNanoMachine(player) && initializeMeter(player).getInt(METER_TAG) < NANO_METER_MAX;
    }

    private static boolean isFriendly(@NotNull ServerPlayer player, @NotNull LivingEntity target) {
        if (target.isAlliedTo(player) || player.isAlliedTo(target)) {
            return true;
        }

        if (target instanceof Player targetPlayer && !player.canHarmPlayer(targetPlayer)) {
            return true;
        }

        return target instanceof TamableAnimal tamable
                && player.getUUID().equals(tamable.getOwnerUUID());
    }

    private static boolean isSelf(@NotNull ServerPlayer player, @NotNull LivingEntity target) {
        return player.getUUID().equals(target.getUUID());
    }

    private static void tickMeterStatusParticles(@NotNull ServerPlayer player) {
        if (player.tickCount % METER_STATUS_PARTICLE_INTERVAL_TICKS != 0
                || !(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        int meter = getOrCreateData(player).getInt(METER_TAG);
        if (meter >= HIGH_METER_PARTICLE_THRESHOLD) {
            spawnMeterStatusParticles(serverLevel, player, HIGH_METER_PARTICLE_COUNT, 0.012D);
        } else if (meter < LOW_METER_PARTICLE_THRESHOLD) {
            spawnMeterStatusParticles(serverLevel, player, LOW_METER_PARTICLE_COUNT, 0.0D);
        }
    }

    private static void spawnNanoBeamParticles(@NotNull ServerLevel level, @NotNull Vec3 start, @NotNull Vec3 end) {
        Vec3 direction = end.subtract(start);
        level.playSound(
                null,
                start.x,
                start.y,
                start.z,
                ModSoundEvents.MICRO_VESPAR_STAR_LASER_FIRE.get(),
                SoundSource.PLAYERS,
                0.6F,
                1.6F
        );

        for (int i = 0; i <= NANO_BEAM_PARTICLE_COUNT; i++) {
            double progress = i / (double) NANO_BEAM_PARTICLE_COUNT;
            Vec3 point = start.add(direction.scale(progress));
            level.sendParticles(NANO_PARTICLE, point.x, point.y, point.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    private static void spawnNanoBeamExtinctionParticles(@NotNull ServerLevel level, @NotNull LivingEntity source) {
        RandomSource random = source.getRandom();
        for (int i = 0; i < NANO_BEAM_PARTICLE_COUNT; i++) {
            double x = source.getX() + (random.nextDouble() - 0.5D) * source.getBbWidth() * 2.0D;
            double y = source.getY() + source.getBbHeight() * random.nextDouble();
            double z = source.getZ() + (random.nextDouble() - 0.5D) * source.getBbWidth() * 2.0D;
            level.sendParticles(NANO_PARTICLE, x, y, z, 1, 0.04D, 0.04D, 0.04D, 0.01D);
        }
    }

    private static void spawnNanoStormParticles(@NotNull ServerLevel level, @NotNull ServerPlayer player, int meter) {
        RandomSource random = player.getRandom();
        int particleCount = getNanoStormParticleCount(meter);
        for (int i = 0; i < particleCount; i++) {
            double radius = STORM_RADIUS * Math.cbrt(random.nextDouble());
            double theta = random.nextDouble() * Math.PI * 2.0D;
            double phi = Math.acos(2.0D * random.nextDouble() - 1.0D);
            double x = player.getX() + radius * Math.sin(phi) * Math.cos(theta);
            double y = player.getY() + player.getBbHeight() * 0.5D + radius * Math.cos(phi);
            double z = player.getZ() + radius * Math.sin(phi) * Math.sin(theta);

            level.sendParticles(NANO_PARTICLE, x, y, z, 1, 0.02D, 0.02D, 0.02D, 0.0D);
        }
    }

    private static int getNanoStormParticleCount(int meter) {
        if (meter >= HIGH_METER_PARTICLE_THRESHOLD) {
            return STORM_PARTICLE_COUNT_HIGH;
        }
        if (meter < LOW_METER_PARTICLE_THRESHOLD) {
            return STORM_PARTICLE_COUNT_LOW;
        }

        return STORM_PARTICLE_COUNT_NORMAL;
    }

    private static void spawnMeterStatusParticles(
            @NotNull ServerLevel level,
            @NotNull ServerPlayer player,
            int count,
            double speed
    ) {
        RandomSource random = player.getRandom();
        for (int i = 0; i < count; i++) {
            double x = player.getX() + (random.nextDouble() - 0.5D) * FLIGHT_PARTICLE_HORIZONTAL_RADIUS * 2.0D;
            double y = player.getY() + player.getBbHeight() * random.nextDouble();
            double z = player.getZ() + (random.nextDouble() - 0.5D) * FLIGHT_PARTICLE_HORIZONTAL_RADIUS * 2.0D;

            level.sendParticles(NANO_PARTICLE, x, y, z, 1, 0.01D, 0.01D, 0.01D, speed);
        }
    }

    private static void spawnNanoRepairParticles(@NotNull ServerLevel level, @NotNull ServerPlayer player) {
        spawnMeterStatusParticles(level, player, 8, 0.02D);
    }

    private static void spawnNanoFlightParticles(@NotNull ServerLevel level, @NotNull ServerPlayer player) {
        RandomSource random = player.getRandom();
        for (int i = 0; i < FLIGHT_PARTICLE_COUNT; i++) {
            double x = player.getX() + (random.nextDouble() - 0.5D) * FLIGHT_PARTICLE_HORIZONTAL_RADIUS * 2.0D;
            double y = player.getY() + player.getBbHeight() * 0.5D
                    + (random.nextDouble() - 0.5D) * FLIGHT_PARTICLE_VERTICAL_RADIUS * 2.0D;
            double z = player.getZ() + (random.nextDouble() - 0.5D) * FLIGHT_PARTICLE_HORIZONTAL_RADIUS * 2.0D;

            level.sendParticles(NANO_PARTICLE, x, y, z, 1, 0.01D, 0.01D, 0.01D, 0.0D);
        }
    }

    private static void syncNanoMeterResource(@NotNull ServerPlayer player) {
        CompoundTag data = getOrCreateData(player);
        int meter = Math.max(0, Math.min(NANO_METER_MAX, data.getInt(METER_TAG)));
        if (data.contains(LAST_SYNCED_METER_TAG)
                && data.getInt(LAST_SYNCED_METER_TAG) == meter) {
            return;
        }

        CommandSourceStack source = player.createCommandSourceStack().withSuppressedOutput().withPermission(4);
        player.getServer().getCommands().performPrefixedCommand(
                source,
                "resource set @s border_zero_origins:nano_machine/nano_meter " + meter
        );
        data.putInt(LAST_SYNCED_METER_TAG, meter);
    }

    private static @NotNull CompoundTag initializeMeter(@NotNull ServerPlayer player) {
        CompoundTag data = getOrCreateData(player);
        int meter = data.getInt(METER_TAG);
        if (!data.contains(METER_TAG, Tag.TAG_INT) || meter > NANO_METER_MAX) {
            data.putInt(METER_TAG, NANO_METER_MAX);
        } else if (meter < 0) {
            data.putInt(METER_TAG, 0);
        }
        return data;
    }

    private static void disableStorm(@NotNull ServerPlayer player) {
        CompoundTag data = getData(player);
        if (data != null) {
            data.putBoolean(STORM_ENABLED_TAG, false);
            data.remove(LAST_SYNCED_METER_TAG);
        }
    }

    private static boolean isNanoMachine(@NotNull ServerPlayer player) {
        PlayerOriginData originData = player.getData(OriginAttachments.originData());
        if (originData == null) {
            return false;
        }

        ResourceLocation origin = originData.getOrigin(ORIGIN_LAYER);
        return origin != null && NANO_MACHINE_ORIGIN.equals(origin);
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
}


