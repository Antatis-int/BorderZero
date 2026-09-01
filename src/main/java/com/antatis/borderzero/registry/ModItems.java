package com.antatis.borderzero.registry;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.item.BasicForceEliminatorItem;
import com.antatis.borderzero.item.ChargedShiningCrystalArrowItem;
import com.antatis.borderzero.item.DustLightBladeItem;
import com.antatis.borderzero.item.DustLightTouchItem;
import com.antatis.borderzero.item.DustlightArmorItem;
import com.antatis.borderzero.item.DustLightThrusterItem;
import com.antatis.borderzero.item.EyeOfTunerItem;
import com.antatis.borderzero.item.PrototypeShieldProjectorItem;
import com.antatis.borderzero.item.ShiningCrystalArrowItem;
import com.antatis.borderzero.item.ShoulderMountedIronLauncherItem;
import com.antatis.borderzero.item.VeteranTalismanItem;
import com.antatis.borderzero.item.syringe.advanced.LongHealingSyringeItem;
import com.antatis.borderzero.item.syringe.advanced.FastHealingSyringeItem;
import com.antatis.borderzero.item.syringe.advanced.StandardRecoverySyringeItem;
import com.antatis.borderzero.item.syringe.advanced.LongMuscleAmplifierSyringeItem;
import com.antatis.borderzero.item.syringe.advanced.StrongDamageBlockingSyringeItem;
import com.antatis.borderzero.item.syringe.advanced.StrongMuscleAmplifierSyringeItem;
import com.antatis.borderzero.item.syringe.normal.DamageBlockingSyringeItem;
import com.antatis.borderzero.item.syringe.normal.MuscleAmplifierSyringeItem;
import com.antatis.borderzero.item.syringe.premium.CondensedDamageBlockingSyringeItem;
import com.antatis.borderzero.item.syringe.premium.CondensedMuscleAmplifierSyringeItem;
import com.antatis.borderzero.item.syringe.premium.PersistentMuscleAmplifierSyringeItem;
import com.antatis.borderzero.item.syringe.ultimate.PerpetualMuscleAmplifierSyringeItem;
import com.antatis.borderzero.item.syringe.ultimate.ViolentDamageBlockingSyringeItem;
import com.antatis.borderzero.item.syringe.ultimate.ViolentMuscleAmplifierSyringeItem;
import com.antatis.borderzero.item.syringe.normal.LastHealingSyringeItem;
import com.antatis.borderzero.item.syringe.normal.SimpleRecoverySyringeItem;
import com.antatis.borderzero.item.syringe.normal.SugarSolutionSyringeItem;
import com.antatis.borderzero.item.syringe.premium.PersistentHealingSyringeItem;
import com.antatis.borderzero.item.syringe.premium.CondensedHealingSyringeItem;
import com.antatis.borderzero.item.syringe.premium.StrongRecoverySyringeItem;
import com.antatis.borderzero.item.syringe.ultimate.SpecialHealingSyringeItem;
import com.antatis.borderzero.item.syringe.ultimate.SpecialRecoverySyringeItem;
import com.antatis.borderzero.item.syringe.ultimate.UltraSugarSolutionSyringeItem;
import com.antatis.borderzero.item.syringe.ultimate.ViolentHealingSyringeItem;
import com.antatis.borderzero.item.VibrationIsolationDeviceItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import org.jetbrains.annotations.NotNull;
public class ModItems {
    public static final DeferredRegister<Item> ITEMS=
            DeferredRegister.create(Registries.ITEM, BorderZero.MOD_ID);

    public static final DeferredHolder<Item, Item> NORTHERN_STAR =
            ITEMS.register("northern_star",()->new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> LYRA =
            ITEMS.register("lyra",()->new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> DREAM_KNIGHT =
            ITEMS.register("dream_knight",()->new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> NANO_MACHINE_RACE_ICON =
            ITEMS.register("nano_machine_race_icon",()->new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> BORDER_ZERO_TAB_ICON =
            ITEMS.register("border_zero_tab_icon",()->new Item(new Item.Properties()));

    public static final DeferredHolder<Item, Item> EYE_OF_TUNER =
            ITEMS.register("eye_of_tuner",()->new EyeOfTunerItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> DUST_LIGHT_TOUCH =
            ITEMS.register("dust_light_touch",()->new DustLightTouchItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> BASIC_FORCE_ELIMINATOR =
            ITEMS.register("basic_force_eliminator",()->new BasicForceEliminatorItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> VETERAN_TALISMAN =
            ITEMS.register("veteran_talisman",()->new VeteranTalismanItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> VIBRATION_ISOLATION_DEVICE =
            ITEMS.register("vibration_isolation_device",()->new VibrationIsolationDeviceItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> PROTOTYPE_SHIELD_PROJECTOR =
            ITEMS.register("prototype_shield_projector",()->new PrototypeShieldProjectorItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> ENERGY_STORING_LIGHT_DUST =
            ITEMS.register("energy_storing_light_dust",()->new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> DUST_LIGHT_THRUSTER =
            ITEMS.register("dust_light_thruster",()->new DustLightThrusterItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> DUST_LIGHT_BLADE =
            ITEMS.register("dust_light_blade",()->new DustLightBladeItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> SHOULDER_MOUNTED_IRON_LAUNCHER =
            ITEMS.register("shoulder_mounted_iron_launcher",()->new ShoulderMountedIronLauncherItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> DUSTLIGHT_ALLOY_INGOT_ORIGIN =
            ITEMS.register("dustlight_alloy_ingot_origin",()->new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> DUSTLIGHT_ALLOY_INGOT =
            ITEMS.register("dustlight_alloy_ingot",()->new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> DUSTLIGHT_HELMET =
            ITEMS.register("dustlight_helmet", () -> new DustlightArmorItem(
                    ModArmorMaterials.DUSTLIGHT,
                    DustlightArmorItem.Type.HELMET,
                    new Item.Properties().fireResistant()
            ));
    public static final DeferredHolder<Item, Item> DUSTLIGHT_CHESTPLATE =
            ITEMS.register("dustlight_chestplate", () -> new DustlightArmorItem(
                    ModArmorMaterials.DUSTLIGHT,
                    DustlightArmorItem.Type.CHESTPLATE,
                    new Item.Properties().fireResistant()
            ));
    public static final DeferredHolder<Item, Item> DUSTLIGHT_LEGGINGS =
            ITEMS.register("dustlight_leggings", () -> new DustlightArmorItem(
                    ModArmorMaterials.DUSTLIGHT,
                    DustlightArmorItem.Type.LEGGINGS,
                    new Item.Properties().fireResistant()
            ));
    public static final DeferredHolder<Item, Item> DUSTLIGHT_BOOTS =
            ITEMS.register("dustlight_boots", () -> new DustlightArmorItem(
                    ModArmorMaterials.DUSTLIGHT,
                    DustlightArmorItem.Type.BOOTS,
                    new Item.Properties().fireResistant()
            ));
    public static final DeferredHolder<Item, Item> SHINING_CRYSTAL =
            ITEMS.register("shining_crystal",()->new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> SHINING_CRYSTAL_STICK =
            ITEMS.register("shining_crystal_stick",()->new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> SHINING_CRYSTAL_ARROW =
            ITEMS.register("shining_crystal_arrow", () -> new ShiningCrystalArrowItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> CHARGED_SHINING_CRYSTAL_ARROW =
            ITEMS.register("shining_crystal_arrow_mk2", () -> new ChargedShiningCrystalArrowItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> SHINING_CRYSTAL_ORE =
            ITEMS.register("shining_crystal_ore", () -> new BlockItem(
                    ModBlocks.SHINING_CRYSTAL_ORE.get(),
                    new Item.Properties()
            ));
    public static final DeferredHolder<Item, Item> EMPTY_SYRINGE =
            ITEMS.register("empty_syringe",()->new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> LONG_TERM_PURIFIED_MIXTURE =
            ITEMS.register("long_term_purified_mixture",()->new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> QUICK_EFFECT_PURIFIED_MIXTURE =
            ITEMS.register("quick_effect_purified_mixture",()->new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> EXTRACT_COAGULANT_MIXTURE =
            ITEMS.register("extract_coagulant_mixture",()->new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> SPECIAL_ACTIVATED_AGENT =
            ITEMS.register("special_activated_agent",()->new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> SIMPLE_RECOVERY_SYRINGE =
            ITEMS.register("simple_recovery_syringe",()->new SimpleRecoverySyringeItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> LAST_HEALING_SYRINGE =
            ITEMS.register("last_healing_syringe",()->new LastHealingSyringeItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> STANDARD_RECOVERY_SYRINGE =
            ITEMS.register("standard_recovery_syringe",()->new StandardRecoverySyringeItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> LONG_HEALING_SYRINGE =
            ITEMS.register("long_healing_syringe",()->new LongHealingSyringeItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> FAST_HEALING_SYRINGE =
            ITEMS.register("fast_healing_syringe",()->new FastHealingSyringeItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> STRONG_RECOVERY_SYRINGE =
            ITEMS.register("strong_recovery_syringe",()->new StrongRecoverySyringeItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> PERSISTENT_HEALING_SYRINGE =
            ITEMS.register("persistent_healing_syringe",()->new PersistentHealingSyringeItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> CONDENSED_HEALING_SYRINGE =
            ITEMS.register("condensed_healing_syringe",()->new CondensedHealingSyringeItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> SUGAR_SOLUTION_SYRINGE =
            ITEMS.register("sugar_solution_syringe",()->new SugarSolutionSyringeItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> ULTRA_SUGAR_SOLUTION_SYRINGE =
            ITEMS.register("ultra_sugar_solution_syringe",()->new UltraSugarSolutionSyringeItem(new Item.Properties()));

    public static final DeferredHolder<Item, Item> MUSCLE_AMPLIFIER_SYRINGE =
            ITEMS.register("muscle_amplifier_syringe",()->new MuscleAmplifierSyringeItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> LONG_MUSCLE_AMPLIFIER_SYRINGE =
            ITEMS.register("long_muscle_amplifier_syringe",()->new LongMuscleAmplifierSyringeItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> PERSISTENT_MUSCLE_AMPLIFIER_SYRINGE =
            ITEMS.register("persistent_muscle_amplifier_syringe",()->new PersistentMuscleAmplifierSyringeItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> PERPETUAL_MUSCLE_AMPLIFIER_SYRINGE =
            ITEMS.register("perpetual_muscle_amplifier_syringe",()->new PerpetualMuscleAmplifierSyringeItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> STRONG_MUSCLE_AMPLIFIER_SYRINGE =
            ITEMS.register("strong_muscle_amplifier_syringe",()->new StrongMuscleAmplifierSyringeItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> CONDENSED_MUSCLE_AMPLIFIER_SYRINGE =
            ITEMS.register("condensed_muscle_amplifier_syringe",()->new CondensedMuscleAmplifierSyringeItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> VIOLENT_MUSCLE_AMPLIFIER_SYRINGE =
            ITEMS.register("violent_muscle_amplifier_syringe",()->new ViolentMuscleAmplifierSyringeItem(new Item.Properties()));

    public static final DeferredHolder<Item, Item> DAMAGE_BLOCKING_SYRINGE =
            ITEMS.register("damage_blocking_syringe",()->new DamageBlockingSyringeItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> STRONG_DAMAGE_BLOCKING_SYRINGE =
            ITEMS.register("strong_damage_blocking_syringe",()->new StrongDamageBlockingSyringeItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> CONDENSED_DAMAGE_BLOCKING_SYRINGE =
            ITEMS.register("condensed_damage_blocking_syringe",()->new CondensedDamageBlockingSyringeItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> VIOLENT_DAMAGE_BLOCKING_SYRINGE =
            ITEMS.register("violent_damage_blocking_syringe",()->new ViolentDamageBlockingSyringeItem(new Item.Properties()));

    public static final DeferredHolder<Item, Item> SPECIAL_RECOVERY_SYRINGE =
            ITEMS.register("special_recovery_syringe",()->new SpecialRecoverySyringeItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> SPECIAL_HEALING_SYRINGE =
            ITEMS.register("special_healing_syringe",()->new SpecialHealingSyringeItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> VIOLENT_HEALING_SYRINGE =
            ITEMS.register("violent_healing_syringe",()->new ViolentHealingSyringeItem(new Item.Properties()));

    public static final DeferredHolder<Item, Item> MICRO_VESPAR_STAR_SPAWN_EGG =
            ITEMS.register("micro_vespar_star_spawn_egg", () ->
                    new DeferredSpawnEggItem(
                            ModEntities.MICRO_VESPAR_STAR,
                            0xE9F7FF,
                            0x80C8FF,
                            new Item.Properties()
                    )
            );

    public static void register(@NotNull IEventBus eventBus) {
            ITEMS.register(eventBus);
    }
}



