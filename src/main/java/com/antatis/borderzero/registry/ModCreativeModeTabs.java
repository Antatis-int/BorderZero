package com.antatis.borderzero.registry;

import com.antatis.borderzero.BorderZero;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import org.jetbrains.annotations.NotNull;
public class ModCreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, BorderZero.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> BORDER_ZERO_TAB =
            CREATIVE_MODE_TABS.register("border_zero_tab", () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModRegistryChecks.requirePresent(ModItems.BORDER_ZERO_TAB_ICON)))
                    .title(Component.translatable("itemGroup.border_zero_tab"))
                    .displayItems((pParameters,pOutput)->{
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.EYE_OF_TUNER));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.DUST_LIGHT_TOUCH));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.BASIC_FORCE_ELIMINATOR));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.VETERAN_TALISMAN));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.VIBRATION_ISOLATION_DEVICE));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.PROTOTYPE_SHIELD_PROJECTOR));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.ENERGY_STORING_LIGHT_DUST));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.DUST_LIGHT_THRUSTER));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.DUST_LIGHT_BLADE));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.SHOULDER_MOUNTED_IRON_LAUNCHER));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.DUSTLIGHT_ALLOY_INGOT_ORIGIN));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.DUSTLIGHT_ALLOY_INGOT));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.DUSTLIGHT_HELMET));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.DUSTLIGHT_CHESTPLATE));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.DUSTLIGHT_LEGGINGS));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.DUSTLIGHT_BOOTS));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.SHINING_CRYSTAL));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.SHINING_CRYSTAL_STICK));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.SHINING_CRYSTAL_ARROW));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.CHARGED_SHINING_CRYSTAL_ARROW));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.SHINING_CRYSTAL_ORE));

                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.MICRO_VESPAR_STAR_SPAWN_EGG));
                    }).build()
            );
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> BORDER_ZERO_SYRINGE_TAB =
            CREATIVE_MODE_TABS.register("border_zero_syringe_tab", () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModRegistryChecks.requirePresent(ModItems.EMPTY_SYRINGE)))
                    .title(Component.translatable("itemGroup.border_zero_syringe_tab"))
                    .withTabsBefore(BORDER_ZERO_TAB.getId())
                    .displayItems((pParameters,pOutput)->{
                        // Materials and base syringe components
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.LONG_TERM_PURIFIED_MIXTURE));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.QUICK_EFFECT_PURIFIED_MIXTURE));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.EXTRACT_COAGULANT_MIXTURE));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.SPECIAL_ACTIVATED_AGENT));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.EMPTY_SYRINGE));

                        // Recovery syringes
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.SIMPLE_RECOVERY_SYRINGE));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.STANDARD_RECOVERY_SYRINGE));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.STRONG_RECOVERY_SYRINGE));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.SPECIAL_RECOVERY_SYRINGE));

                        // Healing syringes
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.LAST_HEALING_SYRINGE));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.LONG_HEALING_SYRINGE));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.FAST_HEALING_SYRINGE));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.PERSISTENT_HEALING_SYRINGE));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.CONDENSED_HEALING_SYRINGE));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.SPECIAL_HEALING_SYRINGE));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.VIOLENT_HEALING_SYRINGE));

                        // Sugar solution syringes
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.SUGAR_SOLUTION_SYRINGE));

                        // Muscle amplifier syringes
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.MUSCLE_AMPLIFIER_SYRINGE));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.LONG_MUSCLE_AMPLIFIER_SYRINGE));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.STRONG_MUSCLE_AMPLIFIER_SYRINGE));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.PERSISTENT_MUSCLE_AMPLIFIER_SYRINGE));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.CONDENSED_MUSCLE_AMPLIFIER_SYRINGE));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.PERPETUAL_MUSCLE_AMPLIFIER_SYRINGE));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.VIOLENT_MUSCLE_AMPLIFIER_SYRINGE));

                        // Damage blocking syringes
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.DAMAGE_BLOCKING_SYRINGE));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.STRONG_DAMAGE_BLOCKING_SYRINGE));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.CONDENSED_DAMAGE_BLOCKING_SYRINGE));
                        pOutput.accept(ModRegistryChecks.requirePresent(ModItems.VIOLENT_DAMAGE_BLOCKING_SYRINGE));
                    }).build()
            );

    public static void register(@NotNull IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}


