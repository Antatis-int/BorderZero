package com.antatis.borderzero.enchantment;

import com.antatis.borderzero.BorderZero;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

import org.jetbrains.annotations.NotNull;
public class AttackCooldownReductionEnchantment extends Enchantment {
    public static final double ATTACK_SPEED_BONUS_PER_LEVEL = 0.1D;
    private static final TagKey<Item> SUPPORTED_ITEMS = TagKey.create(
            Registries.ITEM, ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID, "dexterity_enchantable"));

    public AttackCooldownReductionEnchantment() {
        super(Rarity.UNCOMMON, EnchantmentCategory.WEAPON, new EquipmentSlot[]{EquipmentSlot.MAINHAND});
    }

    @Override
    public int getMaxLevel() {
        return 5;
    }

    @Override
    public int getMinCost(int level) {
        return 10 + (level - 1) * 5;
    }

    @Override
    public int getMaxCost(int level) {
        return 30 + (level - 1) * 5;
    }

    @Override
    public boolean canEnchant(@NotNull ItemStack stack) {
        return stack.is(SUPPORTED_ITEMS);
    }

    @Override
    public boolean canApplyAtEnchantingTable(@NotNull ItemStack stack) {
        return canEnchant(stack);
    }
}
