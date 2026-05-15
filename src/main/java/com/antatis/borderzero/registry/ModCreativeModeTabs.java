package com.antatis.borderzero.registry;

import com.antatis.borderzero.BorderZero;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, BorderZero.MOD_ID);

    public static final RegistryObject<CreativeModeTab> BORDER_ZERO_TAB =
            CREATIVE_MODE_TABS.register("border_zero_tab", () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModItems.NORTHERN_STAR.get()))
                    .title(Component.translatable("itemGroup.border_zero_tab"))
                    .displayItems((pParameters,pOutput)->{
                        pOutput.accept(ModItems.EYE_OF_TUNER.get());
                        pOutput.accept(ModItems.BASIC_FORCE_ELIMINATOR.get());
                        pOutput.accept(ModItems.NORTHERN_STAR.get());
                        pOutput.accept(ModItems.VIBRATION_ISOLATION_DEVICE.get());
                        pOutput.accept(ModItems.ENERGY_STORING_LIGHT_DUST.get());
                        pOutput.accept(ModItems.EMPTY_SYRINGE.get());
                        pOutput.accept(ModItems.SIMPLE_RECOVERY_SYRINGE.get());
                        pOutput.accept(ModItems.LAST_HEALING_SYRINGE.get());
                        pOutput.accept(ModItems.SUGAR_SOLUTION_SYRINGE.get());

                        pOutput.accept(ModItems.MICRO_VESPAR_STAR_SPAWN_EGG.get());
                    }).build()
            );

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
