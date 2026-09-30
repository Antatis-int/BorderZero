package com.antatis.borderzero.registry;

import com.antatis.borderzero.BorderZero;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import org.jetbrains.annotations.NotNull;

public final class ModEnchantments {
    public static final ResourceKey<Enchantment> ORIGIN_LOCKING = key("origin_locking");
    public static final ResourceKey<Enchantment> HIGH_CAPACITY = key("high_capacity");
    public static final ResourceKey<Enchantment> SELF_CHARGING = key("self_charging");
    public static final ResourceKey<Enchantment> ATTACK_COOLDOWN_REDUCTION = key("attack_cooldown_reduction");

    private ModEnchantments() {
    }

    public static void register(@NotNull net.neoforged.bus.api.IEventBus eventBus) {
        // Minecraft 1.21.1 loads enchantments from data/border_zero/enchantment/*.json.
        // Keep this entry point for the common registration flow; there is no Java
        // DeferredRegister for these data-driven enchantment definitions.
    }

    public static int getLevel(@NotNull ItemStack stack, @NotNull ResourceKey<Enchantment> enchantment) {
        ItemEnchantments enchantments = stack.getEnchantments();
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.entrySet()) {
            if (entry.getKey().is(enchantment)) {
                return entry.getIntValue();
            }
        }

        return 0;
    }

    public static boolean has(@NotNull ItemStack stack, @NotNull ResourceKey<Enchantment> enchantment) {
        return getLevel(stack, enchantment) > 0;
    }

    private static @NotNull ResourceKey<Enchantment> key(@NotNull String name) {
        return ResourceKey.create(
                Registries.ENCHANTMENT,
                ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID, name)
        );
    }
}



