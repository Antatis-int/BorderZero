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
                    .icon(() -> new ItemStack(ModItems.BORDER_ZERO_TAB_ICON.get()))
                    .title(Component.translatable("itemGroup.border_zero_tab"))
                    .displayItems((pParameters,pOutput)->{
                        pOutput.accept(ModItems.EYE_OF_TUNER.get());
                        pOutput.accept(ModItems.BASIC_FORCE_ELIMINATOR.get());
                        pOutput.accept(ModItems.VETERAN_TALISMAN.get());
                        pOutput.accept(ModItems.VIBRATION_ISOLATION_DEVICE.get());
                        pOutput.accept(ModItems.ENERGY_STORING_LIGHT_DUST.get());
                        pOutput.accept(ModItems.DUSTLIGHT_ALLOY_INGOT_ORIGIN.get());
                        pOutput.accept(ModItems.DUSTLIGHT_ALLOY_INGOT.get());
                        pOutput.accept(ModItems.SHINING_CRYSTAL.get());
                        pOutput.accept(ModItems.SHINING_CRYSTAL_STICK.get());
                        pOutput.accept(ModItems.SHINING_CRYSTAL_ARROW.get());
                        pOutput.accept(ModItems.CHARGED_SHINING_CRYSTAL_ARROW.get());
                        pOutput.accept(ModItems.SHINING_CRYSTAL_ORE.get());

                        pOutput.accept(ModItems.MICRO_VESPAR_STAR_SPAWN_EGG.get());
                    }).build()
            );
    public static final RegistryObject<CreativeModeTab> BORDER_ZERO_SYRINGE_TAB =
            CREATIVE_MODE_TABS.register("border_zero_syringe_tab", () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModItems.EMPTY_SYRINGE.get()))
                    .title(Component.translatable("itemGroup.border_zero_syringe_tab"))
                    .withTabsBefore(BORDER_ZERO_TAB.getId())
                    .displayItems((pParameters,pOutput)->{
                        // Materials and base syringe components
                        pOutput.accept(ModItems.LONG_TERM_PURIFIED_MIXTURE.get());
                        pOutput.accept(ModItems.QUICK_EFFECT_PURIFIED_MIXTURE.get());
                        pOutput.accept(ModItems.EXTRACT_COAGULANT_MIXTURE.get());
                        pOutput.accept(ModItems.SPECIAL_ACTIVATED_AGENT.get());
                        pOutput.accept(ModItems.EMPTY_SYRINGE.get());

                        // Recovery syringes
                        pOutput.accept(ModItems.SIMPLE_RECOVERY_SYRINGE.get());
                        pOutput.accept(ModItems.STANDARD_RECOVERY_SYRINGE.get());
                        pOutput.accept(ModItems.STRONG_RECOVERY_SYRINGE.get());
                        pOutput.accept(ModItems.SPECIAL_RECOVERY_SYRINGE.get());

                        // Healing syringes
                        pOutput.accept(ModItems.LAST_HEALING_SYRINGE.get());
                        pOutput.accept(ModItems.LONG_HEALING_SYRINGE.get());
                        pOutput.accept(ModItems.FAST_HEALING_SYRINGE.get());
                        pOutput.accept(ModItems.PERSISTENT_HEALING_SYRINGE.get());
                        pOutput.accept(ModItems.CONDENSED_HEALING_SYRINGE.get());
                        pOutput.accept(ModItems.SPECIAL_HEALING_SYRINGE.get());
                        pOutput.accept(ModItems.VIOLENT_HEALING_SYRINGE.get());

                        // Sugar solution syringes
                        pOutput.accept(ModItems.SUGAR_SOLUTION_SYRINGE.get());

                        // Muscle amplifier syringes
                        pOutput.accept(ModItems.MUSCLE_AMPLIFIER_SYRINGE.get());
                        pOutput.accept(ModItems.LONG_MUSCLE_AMPLIFIER_SYRINGE.get());
                        pOutput.accept(ModItems.STRONG_MUSCLE_AMPLIFIER_SYRINGE.get());
                        pOutput.accept(ModItems.PERSISTENT_MUSCLE_AMPLIFIER_SYRINGE.get());
                        pOutput.accept(ModItems.CONDENSED_MUSCLE_AMPLIFIER_SYRINGE.get());
                        pOutput.accept(ModItems.PERPETUAL_MUSCLE_AMPLIFIER_SYRINGE.get());
                        pOutput.accept(ModItems.VIOLENT_MUSCLE_AMPLIFIER_SYRINGE.get());

                        // Damage blocking syringes
                        pOutput.accept(ModItems.DAMAGE_BLOCKING_SYRINGE.get());
                        pOutput.accept(ModItems.STRONG_DAMAGE_BLOCKING_SYRINGE.get());
                        pOutput.accept(ModItems.CONDENSED_DAMAGE_BLOCKING_SYRINGE.get());
                        pOutput.accept(ModItems.VIOLENT_DAMAGE_BLOCKING_SYRINGE.get());
                    }).build()
            );

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
