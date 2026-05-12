package com.antatis.borderzero.event;

import com.antatis.borderzero.event.entity.ModEntityEvents;
import net.minecraftforge.eventbus.api.IEventBus;

public class ModBusEvents {

    public static void register(IEventBus modEventBus) {
        ModEntityEvents.register(modEventBus);
    }
}