package com.antatis.borderzero.enchantment;

import com.antatis.borderzero.Config;
import com.antatis.borderzero.registry.ModItems;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.item.enchantment.Enchantments;
import org.jetbrains.annotations.NotNull;

public class OriginLockingEnchantment extends Enchantment {

    public OriginLockingEnchantment() {
        super(Rarity.VERY_RARE, EnchantmentCategory.VANISHABLE, EquipmentSlot.values());
    }

    @Override
    public int getMinCost(int level) {
        return 30;
    }

    @Override
    public int getMaxCost(int level) {
        return 50;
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
        return stack.is(Items.BOOK)
                || stack.is(ModItems.DUST_LIGHT_THRUSTER.get())
                || stack.is(ModItems.DUST_LIGHT_BLADE.get())
                || stack.is(ModItems.PROTOTYPE_SHIELD_PROJECTOR.get())
                || stack.is(ModItems.SHOULDER_MOUNTED_IRON_LAUNCHER.get())
                || stack.is(ModItems.VETERAN_TALISMAN.get());
    }

    @Override
    protected boolean checkCompatibility(@NotNull Enchantment other) {
        return super.checkCompatibility(other) && other != Enchantments.VANISHING_CURSE;
    }
}
