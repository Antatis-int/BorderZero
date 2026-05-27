package com.antatis.borderzero.enchantment;

import com.antatis.borderzero.registry.ModItems;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import org.jetbrains.annotations.NotNull;

public class HighCapacityEnchantment extends Enchantment {

    public HighCapacityEnchantment() {
        super(Rarity.UNCOMMON, EnchantmentCategory.BREAKABLE, EquipmentSlot.values());
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }

    @Override
    public int getMinCost(int level) {
        return 10 + (level - 1) * 15;
    }

    @Override
    public int getMaxCost(int level) {
        return getMinCost(level) + 30;
    }

    @Override
    public boolean canApplyAtEnchantingTable(@NotNull ItemStack stack) {
        return stack.is(ModItems.DUST_LIGHT_THRUSTER.get());
    }

    @Override
    public boolean canEnchant(@NotNull ItemStack stack) {
        return stack.is(Items.BOOK) || stack.is(ModItems.DUST_LIGHT_THRUSTER.get());
    }
}
