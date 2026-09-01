package com.antatis.borderzero.registry;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.menu.ShoulderMountedIronLauncherMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.NotNull;

public final class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENU_TYPES =
            DeferredRegister.create(Registries.MENU, BorderZero.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<ShoulderMountedIronLauncherMenu>> SHOULDER_MOUNTED_IRON_LAUNCHER =
            MENU_TYPES.register("shoulder_mounted_iron_launcher", () -> IMenuTypeExtension.create(ShoulderMountedIronLauncherMenu::new));

    private ModMenuTypes() {
    }

    public static void register(@NotNull IEventBus eventBus) {
        MENU_TYPES.register(eventBus);
    }
}



