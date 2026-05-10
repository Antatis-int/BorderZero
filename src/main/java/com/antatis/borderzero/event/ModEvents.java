package com.antatis.borderzero.event;

import net.minecraftforge.eventbus.api.IEventBus;

public class ModEvents {

    public static void register(IEventBus eventBus) {
        eventBus.register(new BasicForceEliminatorHurtHandler());
        eventBus.register(new VoidFallTeleportHandler());
    }
}