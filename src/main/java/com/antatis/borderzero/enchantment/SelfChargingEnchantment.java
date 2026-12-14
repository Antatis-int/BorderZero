package com.antatis.borderzero.enchantment;

import com.antatis.borderzero.registry.ModItems;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import org.jetbrains.annotations.NotNull;

public class SelfChargingEnchantment extends Enchantment {

    public SelfChargingEnchantment() {
        super(Rarity.RARE, EnchantmentCategory.BREAKABLE, EquipmentSlot.values());
    }

    @Override
    public int getMinCost(int level) {
        return 15;
    }

    @Override
    public int getMaxCost(int level) {
        return 35;
    }

    @Override
    public boolean isTreasureOnly() {
        return true;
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
