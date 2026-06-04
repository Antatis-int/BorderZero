package com.antatis.borderzero.registry;

import com.antatis.borderzero.BorderZero;
import net.minecraft.Util;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.LazyLoadedValue;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.EnumMap;
import java.util.function.Supplier;

import org.jetbrains.annotations.NotNull;
public enum ModArmorMaterials implements ArmorMaterial {
    DUSTLIGHT(
            "dustlight",
            56,
            Util.make(new EnumMap<>(ArmorItem.Type.class), protection -> {
                protection.put(ArmorItem.Type.BOOTS, 4);
                protection.put(ArmorItem.Type.LEGGINGS, 7);
                protection.put(ArmorItem.Type.CHESTPLATE, 9);
                protection.put(ArmorItem.Type.HELMET, 4);
            }),
            30,
            SoundEvents.ARMOR_EQUIP_NETHERITE,
            4.0F,
            0.0F,
            () -> Ingredient.of(ModItems.DUSTLIGHT_ALLOY_INGOT.get())
    );

    private static final EnumMap<ArmorItem.Type, Integer> DURABILITY_BY_TYPE = Util.make(new EnumMap<>(ArmorItem.Type.class), durability -> {
        durability.put(ArmorItem.Type.BOOTS, 13);
        durability.put(ArmorItem.Type.LEGGINGS, 15);
        durability.put(ArmorItem.Type.CHESTPLATE, 16);
        durability.put(ArmorItem.Type.HELMET, 11);
    });

    private final String name;
    private final int durabilityMultiplier;
    private final EnumMap<ArmorItem.Type, Integer> protectionByType;
    private final int enchantmentValue;
    private final SoundEvent equipSound;
    private final float toughness;
    private final float knockbackResistance;
    private final LazyLoadedValue<Ingredient> repairIngredient;

    ModArmorMaterials(String name,
                      int durabilityMultiplier,
                      EnumMap<ArmorItem.Type, Integer> protectionByType,
                      int enchantmentValue,
                      SoundEvent equipSound,
                      float toughness,
                      float knockbackResistance,
                      Supplier<Ingredient> repairIngredient) {
        this.name = name;
        this.durabilityMultiplier = durabilityMultiplier;
        this.protectionByType = protectionByType;
        this.enchantmentValue = enchantmentValue;
        this.equipSound = equipSound;
        this.toughness = toughness;
        this.knockbackResistance = knockbackResistance;
        this.repairIngredient = new LazyLoadedValue<>(repairIngredient);
    }

    @Override
    public int getDurabilityForType(@NotNull ArmorItem.Type type) {
        return DURABILITY_BY_TYPE.get(type) * this.durabilityMultiplier;
    }

    @Override
    public int getDefenseForType(@NotNull ArmorItem.Type type) {
        return this.protectionByType.get(type);
    }

    @Override
    public int getEnchantmentValue() {
        return this.enchantmentValue;
    }

    @Override
    public @NotNull SoundEvent getEquipSound() {
        return this.equipSound;
    }

    @Override
    public @NotNull Ingredient getRepairIngredient() {
        return this.repairIngredient.get();
    }

    @Override
    public @NotNull String getName() {
        return BorderZero.MOD_ID + ":" + this.name;
    }

    @Override
    public float getToughness() {
        return this.toughness;
    }

    @Override
    public float getKnockbackResistance() {
        return this.knockbackResistance;
    }
}
