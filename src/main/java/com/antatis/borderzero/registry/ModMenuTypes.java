package com.antatis.borderzero.registry;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.menu.ShoulderMountedIronLauncherMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

public final class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENU_TYPES =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, BorderZero.MOD_ID);

    public static final RegistryObject<MenuType<ShoulderMountedIronLauncherMenu>> SHOULDER_MOUNTED_IRON_LAUNCHER =
            MENU_TYPES.register("shoulder_mounted_iron_launcher", () -> IForgeMenuType.create(ShoulderMountedIronLauncherMenu::new));

    private ModMenuTypes() {
    }

    public static void register(@NotNull IEventBus eventBus) {
        MENU_TYPES.register(eventBus);
    }
}
