package com.antatis.borderzero.event;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.item.PrototypeShieldProjectorItem;
import com.antatis.borderzero.item.syringe.SyringeItem;
import com.antatis.borderzero.network.ModNetworking;
import com.antatis.borderzero.registry.ModSoundEvents;
import com.antatis.borderzero.shield.EntityPrototypeShieldState;
import com.antatis.borderzero.shield.LyraPrototypeShieldStatus;
import com.antatis.borderzero.shield.PrototypeShieldLogic;
import com.antatis.borderzero.shield.PrototypeShieldState;
import com.antatis.borderzero.shield.ShieldEffectSyncHelper;
import com.antatis.borderzero.shield.ShieldEffectSyncState;
import com.antatis.borderzero.shield.SelfConsumedEffectAllowlist;
import com.cyberday1.neoorigins.attachment.OriginAttachments;
import com.cyberday1.neoorigins.attachment.PlayerOriginData;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

import java.util.List;
import java.util.Optional;

import org.jetbrains.annotations.NotNull;
public class LyraPrototypeShieldHandler {
    private static final String LYRA_SHIELD_TAG_PREFIX = "BorderZeroLyraPrototypeShield";
    private static final String LAST_SYNCED_BARRIER_TAG = "BorderZeroLyraPrototypeShieldLastSyncedBarrier";
    private static final int LYRA_BARRIER_MAX = 50;
    private static final int LYRA_REGEN_DELAY_TICKS = 3 * 20;
    private static final int LYRA_REGEN_INTERVAL_TICKS = 30;
    private static final int LYRA_DEPLETED_RECOVERY_TICKS = 10 * 20;
    private static final float LYRA_EMP_SHIELD_COST = 5.0F;
    private static final int MELT_INTERVAL_TICKS = 5;
    private static final float MELT_AMOUNT = 1.0F;
    private static final String ELECTRIC_LEAK_SOUND_COOLDOWN_TAG = "BorderZeroLyraElectricLeakSoundCooldownUntil";
    private static final int ELECTRIC_LEAK_SOUND_COOLDOWN_TICKS = 2 * 20;
    private static final ResourceLocation ELECTRIC_LEAK_SOUND =
            ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID + "_origins", "lyra_minus_one.energy_shield_electric_leak");
    private static final SoundEvent ELECTRIC_LEAK_SOUND_EVENT =
            SoundEvent.createVariableRangeEvent(ELECTRIC_LEAK_SOUND);
    private static final ResourceLocation ORIGIN_LAYER = ResourceLocation.fromNamespaceAndPath("neoorigins", "origin");
    private static final ResourceLocation LYRA_MINUS_ONE_ORIGIN =
            ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID + "_origins", "lyra_minus_one");

    @SubscribeEvent
    public void registerCommands(@NotNull RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(
                Commands.literal("borderzero_lyra_shield_deplete")
                        .requires(source -> source.hasPermission(2))
                        .executes(context -> depleteLyraShield(context.getSource()))
        );
        dispatcher.register(
                Commands.literal("borderzero_lyra_shield_consume_emp")
                        .requires(source -> source.hasPermission(2))
                        .executes(context -> consumeLyraShieldForEmp(context.getSource()))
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

        boolean lyra = isLyra(player);
        LyraPrototypeShieldStatus.setLyra(player.getUUID(), lyra);
        if (!lyra) {
            ModNetworking.sendLyraShieldSync(player, false, 0.0F, 0L);
            ShieldEffectSyncHelper.updateSourceState(player, ShieldEffectSyncState.LYRA_ACTIVE_TAG, false);
            return;
        }

        PrototypeShieldState lyraState = lyraState(player);
        Optional<SlotResult> projector = findProjector(player);
        boolean hasActiveProjectorShield = projector
                .map(slot -> PrototypeShieldProjectorItem.getShieldValue(slot.stack()) > 0.0F)
                .orElse(false);

        tickLyraShieldRecovery(lyraState, player);
        if (!hasActiveProjectorShield) {
            meltInWater(lyraState, player);
        }

        if (hasAnyActiveShield(player, projector, lyraState)) {
            player.clearFire();
        }

        ShieldEffectSyncHelper.updateSourceState(
                player,
                ShieldEffectSyncState.LYRA_ACTIVE_TAG,
                PrototypeShieldLogic.hasActiveShield(lyraState)
        );
        syncLyraBarrierResource(player, lyraState);
        ModNetworking.sendLyraShieldSync(
                player,
                true,
                PrototypeShieldLogic.getShieldValue(lyraState),
                lyraState.getDepletedUntil()
        );
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onLivingAttack(@NotNull LivingIncomingDamageEvent event) {
        if (event.isCanceled() || event.getAmount() <= 0.0F) {
            return;
        }

        LivingEntity entity = event.getEntity();
        if (!(entity instanceof ServerPlayer player) || !(entity.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        if (!isLyra(player)) {
            return;
        }

        LyraPrototypeShieldStatus.setLyra(player.getUUID(), true);
        if (entity.isDamageSourceBlocked(event.getSource())) {
            return;
        }

        if (PrototypeShieldLogic.shouldDrowningBypassShield(entity, event.getSource())) {
            return;
        }

        Optional<SlotResult> projector = findProjector(player);
        PrototypeShieldState lyraState = lyraState(player);
        if (!hasAnyActiveShield(player, projector, lyraState)) {
            return;
        }

        float shieldDamage = PrototypeShieldLogic.estimateFinalShieldDamage(entity, event.getSource(), event.getAmount());
        if (shieldDamage <= 0.0F) {
            event.setCanceled(true);
            return;
        }

        boolean shieldConsumed = false;
        if (projector.isPresent()
                && PrototypeShieldProjectorItem.getShieldValue(projector.get().stack()) > 0.0F) {
            PrototypeShieldLogic.AbsorbResult result = PrototypeShieldLogic.absorbDamage(
                    PrototypeShieldProjectorItem.state(projector.get().stack()),
                    shieldDamage,
                    serverLevel.getGameTime()
            );
            shieldConsumed = result.consumed();
            playLayerSound(entity, result);
        } else if (PrototypeShieldLogic.hasActiveShield(lyraState)) {
            PrototypeShieldLogic.AbsorbResult lyraResult = PrototypeShieldLogic.absorbDamage(
                    lyraState,
                    shieldDamage,
                    serverLevel.getGameTime(),
                    LYRA_DEPLETED_RECOVERY_TICKS
            );
            shieldConsumed = lyraResult.consumed();
            playLayerSound(entity, lyraResult);
        }

        if (shieldConsumed) {
            PrototypeShieldLogic.knockbackBlockedAttacker(entity, event.getSource());
        }
        syncLyraBarrierResource(player, lyraState);
        event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onLivingBreathe(@NotNull LivingBreatheEvent event) {
        if (event.canBreathe() || event.getConsumeAirAmount() <= 0) {
            return;
        }

        LivingEntity entity = event.getEntity();
        if (!(entity instanceof ServerPlayer player) || !(entity.level() instanceof ServerLevel)) {
            return;
        }

        if (!isLyra(player)) {
            return;
        }

        LyraPrototypeShieldStatus.setLyra(player.getUUID(), true);
        PrototypeShieldState lyraState = lyraState(player);
        if (!hasAnyActiveShield(player, findProjector(player), lyraState)) {
            return;
        }

        if (entity.getRandom().nextInt(2) > 0) {
            event.setConsumeAirAmount(0);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onMobEffectApplicable(@NotNull MobEffectEvent.Applicable event) {
        if (event.getEffectInstance().getEffect().value().getCategory() != MobEffectCategory.HARMFUL) {
            return;
        }

        LivingEntity entity = event.getEntity();
        if (!(entity instanceof ServerPlayer player) || !(entity.level() instanceof ServerLevel)) {
            return;
        }

        if (!isLyra(player)
                || SelfConsumedEffectAllowlist.consume(entity, event.getEffectInstance())
                || SyringeItem.isApplyingSyringeEffect()) {
            return;
        }

        LyraPrototypeShieldStatus.setLyra(player.getUUID(), true);
        if (hasAnyActiveShield(player, findProjector(player), lyraState(player))) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    @SubscribeEvent
    public void onPlayerLoggedIn(@NotNull PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            LyraPrototypeShieldStatus.setLyra(player.getUUID(), isLyra(player));
        }
    }

    @SubscribeEvent
    public void onPlayerLoggedOut(@NotNull PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ShieldEffectSyncHelper.updateSourceState(player, ShieldEffectSyncState.LYRA_ACTIVE_TAG, false);
        }
        LyraPrototypeShieldStatus.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public void onPlayerClone(@NotNull PlayerEvent.Clone event) {
        if (!(event.getOriginal() instanceof ServerPlayer original) || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        PrototypeShieldState originalState = lyraState(original);
        PrototypeShieldState newState = lyraState(player);
        newState.setShieldValue(originalState.getShieldValue());
        newState.setLastDamageTick(originalState.getLastDamageTick());
        newState.setLastRegenTick(originalState.getLastRegenTick());
        newState.setDepletedUntil(originalState.getDepletedUntil());
        ShieldEffectSyncHelper.updateSourceState(player, ShieldEffectSyncState.LYRA_ACTIVE_TAG, false);
    }

    public static int depleteLyraShield(@NotNull ServerPlayer player) {
        if (!isLyra(player)) {
            return 0;
        }

        PrototypeShieldState state = lyraState(player);
        PrototypeShieldLogic.forceDeplete(state, player.level().getGameTime(), LYRA_DEPLETED_RECOVERY_TICKS);
        syncLyraBarrierResource(player, state);
        ModNetworking.sendLyraShieldSync(player, true, PrototypeShieldLogic.getShieldValue(state), state.getDepletedUntil());
        return 1;
    }

    private static int depleteLyraShield(@NotNull CommandSourceStack source) {
        ServerPlayer player;
        try {
            player = source.getPlayerOrException();
        } catch (Exception ignored) {
            return 0;
        }

        return depleteLyraShield(player);
    }

    private static int consumeLyraShieldForEmp(@NotNull CommandSourceStack source) {
        ServerPlayer player;
        try {
            player = source.getPlayerOrException();
        } catch (Exception ignored) {
            return 0;
        }

        if (!isLyra(player)) {
            return 0;
        }

        PrototypeShieldState state = lyraState(player);
        if (!PrototypeShieldLogic.hasActiveShield(state)) {
            return 0;
        }

        PrototypeShieldLogic.absorbDamage(
                state,
                LYRA_EMP_SHIELD_COST,
                player.level().getGameTime(),
                LYRA_DEPLETED_RECOVERY_TICKS
        );
        syncLyraBarrierResource(player, state);
        ModNetworking.sendLyraShieldSync(player, true, PrototypeShieldLogic.getShieldValue(state), state.getDepletedUntil());
        return 1;
    }

    public static boolean restoreLyraShieldFromNanoStorm(@NotNull ServerPlayer player, float amount, long gameTime) {
        if (!isLyra(player)) {
            return false;
        }

        PrototypeShieldState state = lyraState(player);
        boolean restored = PrototypeShieldLogic.restoreShield(state, amount, PrototypeShieldLogic.MAX_SHIELD, gameTime);
        if (!restored) {
            return false;
        }

        syncLyraBarrierResource(player, state);
        ModNetworking.sendLyraShieldSync(player, true, PrototypeShieldLogic.getShieldValue(state), state.getDepletedUntil());
        return true;
    }

    public static @NotNull PrototypeShieldLogic.AbsorbResult damageLyraShieldFromNanoStorm(
            @NotNull ServerPlayer player,
            float amount,
            long gameTime
    ) {
        if (!isLyra(player)) {
            return new PrototypeShieldLogic.AbsorbResult(amount, false, false);
        }

        PrototypeShieldState state = lyraState(player);
        PrototypeShieldLogic.AbsorbResult result = PrototypeShieldLogic.absorbDamage(
                state,
                amount,
                gameTime,
                LYRA_DEPLETED_RECOVERY_TICKS
        );
        if (result.consumed()) {
            playLayerSound(player, result);
            syncLyraBarrierResource(player, state);
            ModNetworking.sendLyraShieldSync(player, true, PrototypeShieldLogic.getShieldValue(state), state.getDepletedUntil());
        }
        return result;
    }

    private static @NotNull PrototypeShieldState lyraState(@NotNull LivingEntity entity) {
        return new EntityPrototypeShieldState(entity, LYRA_SHIELD_TAG_PREFIX);
    }

    private static @NotNull Optional<SlotResult> findProjector(@NotNull LivingEntity entity) {
        return CuriosApi.getCuriosInventory(entity)
                .flatMap(handler -> handler.findFirstCurio(
                        stack -> stack.getItem() instanceof PrototypeShieldProjectorItem
                ));
    }

    private static boolean hasAnyActiveShield(
            @NotNull LivingEntity entity,
            @NotNull Optional<SlotResult> projector,
            @NotNull PrototypeShieldState lyraState
    ) {
        return projector
                .map(slot -> PrototypeShieldProjectorItem.getShieldValue(slot.stack()) > 0.0F)
                .orElse(false)
                || PrototypeShieldLogic.hasActiveShield(lyraState);
    }

    private static void meltInWater(@NotNull PrototypeShieldState lyraState, @NotNull ServerPlayer player) {
        if (!player.isInWater() || player.tickCount % MELT_INTERVAL_TICKS != 0) {
            return;
        }

        float before = PrototypeShieldLogic.getShieldValue(lyraState);
        PrototypeShieldLogic.meltShield(
                lyraState,
                player,
                MELT_AMOUNT,
                player.level().getGameTime(),
                LYRA_DEPLETED_RECOVERY_TICKS
        );
        if (before > PrototypeShieldLogic.getShieldValue(lyraState)) {
            playElectricLeakSound(player);
        }
    }

    private static void tickLyraShieldRecovery(@NotNull PrototypeShieldState lyraState, @NotNull ServerPlayer player) {
        PrototypeShieldLogic.tickShieldRecovery(
                lyraState,
                player,
                LYRA_REGEN_DELAY_TICKS,
                LYRA_REGEN_INTERVAL_TICKS,
                LYRA_DEPLETED_RECOVERY_TICKS
        );
    }

    private static void syncLyraBarrierResource(@NotNull ServerPlayer player, @NotNull PrototypeShieldState lyraState) {
        int target = Math.round(PrototypeShieldLogic.getShieldValue(lyraState) * 5.0F);
        target = Math.max(0, Math.min(LYRA_BARRIER_MAX, target));
        if (player.getPersistentData().contains(LAST_SYNCED_BARRIER_TAG)
                && player.getPersistentData().getInt(LAST_SYNCED_BARRIER_TAG) == target) {
            return;
        }

        CommandSourceStack source = player.createCommandSourceStack().withSuppressedOutput().withPermission(4);
        player.getServer().getCommands().performPrefixedCommand(
                source,
                "resource change @s border_zero_origins:lyra_minus_one/barrier -50"
        );
        if (target > 0) {
            player.getServer().getCommands().performPrefixedCommand(
                    source,
                    "resource change @s border_zero_origins:lyra_minus_one/barrier " + target
            );
        }
        player.getPersistentData().putInt(LAST_SYNCED_BARRIER_TAG, target);
    }

    private static void playLayerSound(@NotNull LivingEntity entity, @NotNull PrototypeShieldLogic.AbsorbResult result) {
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

    private static void playElectricLeakSound(@NotNull ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        long gameTime = serverLevel.getGameTime();
        if (gameTime < player.getPersistentData().getLong(ELECTRIC_LEAK_SOUND_COOLDOWN_TAG)) {
            return;
        }

        player.getPersistentData().putLong(ELECTRIC_LEAK_SOUND_COOLDOWN_TAG, gameTime + ELECTRIC_LEAK_SOUND_COOLDOWN_TICKS);
        serverLevel.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                ELECTRIC_LEAK_SOUND_EVENT,
                SoundSource.PLAYERS,
                0.9F,
                1.0F
        );
    }

    private static boolean isLyra(@NotNull ServerPlayer player) {
        PlayerOriginData originData = player.getData(OriginAttachments.originData());
        if (originData == null) {
            return false;
        }

        ResourceLocation origin = originData.getOrigin(ORIGIN_LAYER);
        return origin != null && LYRA_MINUS_ONE_ORIGIN.equals(origin);
    }
}


