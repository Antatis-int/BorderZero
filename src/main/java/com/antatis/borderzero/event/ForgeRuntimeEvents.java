package com.antatis.borderzero.event;

import net.minecraftforge.eventbus.api.IEventBus;

public class ForgeRuntimeEvents {

    public static void register(IEventBus forgeEventBus) {
        forgeEventBus.register(new BasicForceEliminatorHurtHandler());
        forgeEventBus.register(new VeteranTalismanDeathProtectionHandler());
        forgeEventBus.register(new VoidFallTeleportHandler());
        forgeEventBus.register(new SugarSolutionSyringeHandler());
        forgeEventBus.register(new ShiningCrystalOreSoundHandler());
        forgeEventBus.register(new OriginLockingDeathHandler());
        forgeEventBus.register(new OriginLockingSlotGuardHandler());
        forgeEventBus.register(new RegenerateMeltdownHandler());
        forgeEventBus.register(new EnderMeltdownHandler());
        forgeEventBus.register(new BlackWhiteningHandler());
        forgeEventBus.register(new EternalShiningStarPlainsSpawnFilterHandler());
        forgeEventBus.register(new EternalShiningStarPlainsGrassSpreadHandler());
        forgeEventBus.register(new EternalShiningStarPlainsCropGrowthHandler());
        forgeEventBus.register(new NorthernStarBeamCommandHandler());
        forgeEventBus.register(new NorthernStarFlightBridgeHandler());
        forgeEventBus.register(new DustLightThrusterElytraProtectionHandler());
        forgeEventBus.register(new DustLightThrusterKineticDamageHandler());
        forgeEventBus.register(new DustLightThrusterSelfChargingHandler());
    }
}
