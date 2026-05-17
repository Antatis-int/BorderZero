package com.antatis.borderzero.event;

import net.minecraftforge.eventbus.api.IEventBus;

public class ForgeRuntimeEvents {

    public static void register(IEventBus forgeEventBus) {
        forgeEventBus.register(new BasicForceEliminatorHurtHandler());
        forgeEventBus.register(new VeteranTalismanDeathProtectionHandler());
        forgeEventBus.register(new VoidFallTeleportHandler());
        forgeEventBus.register(new SugarSolutionSyringeHandler());
        forgeEventBus.register(new ShiningCrystalOreSoundHandler());
    }
}
