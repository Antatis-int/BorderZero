package com.antatis.borderzero.event;

import com.antatis.borderzero.event.entity.ModEntityEvents;
import net.neoforged.bus.api.IEventBus;

import org.jetbrains.annotations.NotNull;
public class ModBusEvents {

    public static void register(@NotNull IEventBus modEventBus) {
        ModEntityEvents.register(modEventBus);
    }
}

