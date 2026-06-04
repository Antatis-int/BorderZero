package com.antatis.borderzero.registry;

import com.antatis.borderzero.event.ForgeRuntimeEvents;
import com.antatis.borderzero.event.ModBusEvents;
import net.minecraftforge.eventbus.api.IEventBus;

import org.jetbrains.annotations.NotNull;
public class ModEvents {

    /**
     * 注册 Forge 运行时事件。
     *
     * 这个方法应该传入 MinecraftForge.EVENT_BUS。
     */
    public static void registerForgeEvents(@NotNull IEventBus forgeEventBus) {
        ForgeRuntimeEvents.register(forgeEventBus);
    }

    /**
     * 注册 MOD 总线事件。
     *
     * 这个方法应该传入 FMLJavaModLoadingContext.get().getModEventBus()。
     */
    public static void registerModBusEvents(@NotNull IEventBus modEventBus) {
        ModBusEvents.register(modEventBus);
    }
}