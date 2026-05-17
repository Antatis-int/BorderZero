package com.antatis.borderzero.registry;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.item.BasicForceEliminatorItem;
import com.antatis.borderzero.item.EyeOfTunerItem;
import com.antatis.borderzero.item.VeteranTalismanItem;
import com.antatis.borderzero.item.syringe.advanced.LongHealingSyringeItem;
import com.antatis.borderzero.item.syringe.advanced.StandardRecoverySyringeItem;
import com.antatis.borderzero.item.syringe.normal.LastHealingSyringeItem;
import com.antatis.borderzero.item.syringe.normal.SimpleRecoverySyringeItem;
import com.antatis.borderzero.item.syringe.normal.SugarSolutionSyringeItem;
import com.antatis.borderzero.item.syringe.premium.PersistentHealingSyringeItem;
import com.antatis.borderzero.item.syringe.premium.StrongRecoverySyringeItem;
import com.antatis.borderzero.item.syringe.ultimate.SpecialHealingSyringeItem;
import com.antatis.borderzero.item.syringe.ultimate.SpecialRecoverySyringeItem;
import com.antatis.borderzero.item.syringe.ultimate.UltraSugarSolutionSyringeItem;
import com.antatis.borderzero.item.VibrationIsolationDeviceItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS=
            DeferredRegister.create(ForgeRegistries.ITEMS, BorderZero.MOD_ID);

    public static final RegistryObject<Item> NORTHERN_STAR =
            ITEMS.register("northern_star",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> LYRA =
            ITEMS.register("lyra",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> DREAM_KNIGHT =
            ITEMS.register("dream_knight",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> BORDER_ZERO_TAB_ICON =
            ITEMS.register("border_zero_tab_icon",()->new Item(new Item.Properties()));

    public static final RegistryObject<Item> EYE_OF_TUNER =
            ITEMS.register("eye_of_tuner",()->new EyeOfTunerItem(new Item.Properties()));
    public static final RegistryObject<Item> BASIC_FORCE_ELIMINATOR =
            ITEMS.register("basic_force_eliminator",()->new BasicForceEliminatorItem(new Item.Properties()));
    public static final RegistryObject<Item> VETERAN_TALISMAN =
            ITEMS.register("veteran_talisman",()->new VeteranTalismanItem(new Item.Properties()));
    public static final RegistryObject<Item> VIBRATION_ISOLATION_DEVICE =
            ITEMS.register("vibration_isolation_device",()->new VibrationIsolationDeviceItem(new Item.Properties()));
    public static final RegistryObject<Item> ENERGY_STORING_LIGHT_DUST =
            ITEMS.register("energy_storing_light_dust",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> DUSTLIGHT_ALLOY_INGOT_ORIGIN =
            ITEMS.register("dustlight_alloy_ingot_origin",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> DUSTLIGHT_ALLOY_INGOT =
            ITEMS.register("dustlight_alloy_ingot",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> EMPTY_SYRINGE =
            ITEMS.register("empty_syringe",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> SIMPLE_RECOVERY_SYRINGE =
            ITEMS.register("simple_recovery_syringe",()->new SimpleRecoverySyringeItem(new Item.Properties()));
    public static final RegistryObject<Item> LAST_HEALING_SYRINGE =
            ITEMS.register("last_healing_syringe",()->new LastHealingSyringeItem(new Item.Properties()));
    public static final RegistryObject<Item> STANDARD_RECOVERY_SYRINGE =
            ITEMS.register("standard_recovery_syringe",()->new StandardRecoverySyringeItem(new Item.Properties()));
    public static final RegistryObject<Item> LONG_HEALING_SYRINGE =
            ITEMS.register("long_healing_syringe",()->new LongHealingSyringeItem(new Item.Properties()));
    public static final RegistryObject<Item> STRONG_RECOVERY_SYRINGE =
            ITEMS.register("strong_recovery_syringe",()->new StrongRecoverySyringeItem(new Item.Properties()));
    public static final RegistryObject<Item> PERSISTENT_HEALING_SYRINGE =
            ITEMS.register("persistent_healing_syringe",()->new PersistentHealingSyringeItem(new Item.Properties()));
    public static final RegistryObject<Item> SUGAR_SOLUTION_SYRINGE =
            ITEMS.register("sugar_solution_syringe",()->new SugarSolutionSyringeItem(new Item.Properties()));
    public static final RegistryObject<Item> ULTRA_SUGAR_SOLUTION_SYRINGE =
            ITEMS.register("ultra_sugar_solution_syringe",()->new UltraSugarSolutionSyringeItem(new Item.Properties()));
    public static final RegistryObject<Item> SPECIAL_RECOVERY_SYRINGE =
            ITEMS.register("special_recovery_syringe",()->new SpecialRecoverySyringeItem(new Item.Properties()));
    public static final RegistryObject<Item> SPECIAL_HEALING_SYRINGE =
            ITEMS.register("special_healing_syringe",()->new SpecialHealingSyringeItem(new Item.Properties()));

    public static final RegistryObject<Item> MICRO_VESPAR_STAR_SPAWN_EGG =
            ITEMS.register("micro_vespar_star_spawn_egg", () ->
                    new ForgeSpawnEggItem(
                            ModEntities.MICRO_VESPAR_STAR,
                            0xE9F7FF,
                            0x80C8FF,
                            new Item.Properties()
                    )
            );

    public static void register(IEventBus eventBus) {
            ITEMS.register(eventBus);
    }
}
