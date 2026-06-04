package com.antatis.borderzero.registry;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.enchantment.AttackCooldownReductionEnchantment;
import com.antatis.borderzero.enchantment.HighCapacityEnchantment;
import com.antatis.borderzero.enchantment.OriginLockingEnchantment;
import com.antatis.borderzero.enchantment.SelfChargingEnchantment;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import org.jetbrains.annotations.NotNull;
public class ModEnchantments {
    public static final DeferredRegister<Enchantment> ENCHANTMENTS =
            DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, BorderZero.MOD_ID);

    public static final RegistryObject<Enchantment> ORIGIN_LOCKING =
            ENCHANTMENTS.register("origin_locking", OriginLockingEnchantment::new);
    public static final RegistryObject<Enchantment> HIGH_CAPACITY =
            ENCHANTMENTS.register("high_capacity", HighCapacityEnchantment::new);
    public static final RegistryObject<Enchantment> SELF_CHARGING =
            ENCHANTMENTS.register("self_charging", SelfChargingEnchantment::new);
    public static final RegistryObject<Enchantment> ATTACK_COOLDOWN_REDUCTION =
            ENCHANTMENTS.register("attack_cooldown_reduction", AttackCooldownReductionEnchantment::new);

    public static void register(@NotNull IEventBus eventBus) {
        ENCHANTMENTS.register(eventBus);
    }
}
