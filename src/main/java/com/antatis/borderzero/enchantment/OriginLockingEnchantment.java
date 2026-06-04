package com.antatis.borderzero.enchantment;

import com.antatis.borderzero.Config;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.item.enchantment.Enchantments;
import org.jetbrains.annotations.NotNull;

public class OriginLockingEnchantment extends Enchantment {

    public OriginLockingEnchantment() {
        super(Rarity.VERY_RARE, EnchantmentCategory.VANISHABLE, EquipmentSlot.values());
    }

    @Override
    public boolean isTreasureOnly() {
        return Config.originLockingTreasureOnly;
    }

    @Override
    public boolean canApplyAtEnchantingTable(@NotNull ItemStack stack) {
        return Config.originLockingEnchantingTable && canEnchant(stack);
    }

    @Override
    public boolean canEnchant(@NotNull ItemStack stack) {
        return !stack.isEmpty();
    }

    @Override
    protected boolean checkCompatibility(@NotNull Enchantment other) {
        return super.checkCompatibility(other) && other != Enchantments.VANISHING_CURSE;
    }
}
