package com.antatis.borderzero.event;

import com.antatis.borderzero.BorderZero;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import org.slf4j.Logger;

import org.jetbrains.annotations.NotNull;
public class ForgeRuntimeEvents {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String ORIGINS_MOD_ID = "neoorigins";
    private static final String NORTHERN_STAR_FLIGHT_BRIDGE_HANDLER_CLASS =
            "com.antatis.borderzero.event.NorthernStarFlightBridgeHandler";
    private static final String LYRA_PROTOTYPE_SHIELD_HANDLER_CLASS =
            "com.antatis.borderzero.event.LyraPrototypeShieldHandler";
    private static final String NANO_MACHINE_ORIGIN_HANDLER_CLASS =
            "com.antatis.borderzero.event.NanoMachineOriginHandler";
    private static final boolean ENABLE_ORIGINS_INTEGRATION =
            Boolean.parseBoolean(System.getProperty("borderzero.enableOriginsIntegration", "true"));

    public static void register(@NotNull IEventBus forgeEventBus) {
        forgeEventBus.register(new BasicForceEliminatorHurtHandler());
        forgeEventBus.register(new VeteranTalismanDeathProtectionHandler());
        forgeEventBus.register(new PrototypeShieldProjectorDamageHandler());
        forgeEventBus.register(new VoidFallTeleportHandler());
        forgeEventBus.register(new SugarSolutionSyringeHandler());
        forgeEventBus.register(new SelfConsumedEffectAllowlistHandler());
        forgeEventBus.register(new ShieldEffectSyncHandler());
        forgeEventBus.register(new ShiningCrystalOreSoundHandler());
        forgeEventBus.register(new OriginLockingDeathHandler());
        forgeEventBus.register(new OriginLockingSlotGuardHandler());
        forgeEventBus.register(new RegenerateMeltdownHandler());
        forgeEventBus.register(new EnderMeltdownHandler());
        forgeEventBus.register(new NanoRiftCorrosionHandler());
        forgeEventBus.register(new BlackWhiteningHandler());
        forgeEventBus.register(new EternalShiningStarPlainsSpawnFilterHandler());
        forgeEventBus.register(new EternalShiningStarPlainsGrassSpreadHandler());
        forgeEventBus.register(new EternalShiningStarPlainsCropGrowthHandler());
        forgeEventBus.register(new NorthernStarBeamCommandHandler());
        forgeEventBus.register(new VibrationIsolationDeviceSlowFallHandler());
        forgeEventBus.register(new DustlightArmorSetRetaliationHandler());
        registerOriginsEvents(forgeEventBus);
        forgeEventBus.register(new DustLightThrusterElytraProtectionHandler());
        forgeEventBus.register(new DustLightThrusterKineticDamageHandler());
        forgeEventBus.register(new DustLightThrusterSelfChargingHandler());
        forgeEventBus.register(new AttackCooldownReductionEnchantmentHandler());
        forgeEventBus.register(new DustLightBladeSweepHandler());
        forgeEventBus.register(new ShoulderMountedIronLauncherImpactTntHandler());
    }

    private static void registerOriginsEvents(@NotNull IEventBus forgeEventBus) {
        if (!ENABLE_ORIGINS_INTEGRATION) {
            LOGGER.info("Skipping NeoOrigins integration events during the NeoForge 1.21.1 baseline for {}", BorderZero.MOD_ID);
            return;
        }

        if (!ModList.get().isLoaded(ORIGINS_MOD_ID)) {
            LOGGER.info("{} is not loaded; skipping NeoOrigins integration events for {}", ORIGINS_MOD_ID, BorderZero.MOD_ID);
            return;
        }

        try {
            forgeEventBus.register(Class.forName(NORTHERN_STAR_FLIGHT_BRIDGE_HANDLER_CLASS)
                    .getConstructor()
                    .newInstance());
            forgeEventBus.register(Class.forName(LYRA_PROTOTYPE_SHIELD_HANDLER_CLASS)
                    .getConstructor()
                    .newInstance());
            forgeEventBus.register(Class.forName(NANO_MACHINE_ORIGIN_HANDLER_CLASS)
                    .getConstructor()
                    .newInstance());
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Failed to register NeoOrigins integration events for " + BorderZero.MOD_ID, exception);
        }
    }
}


