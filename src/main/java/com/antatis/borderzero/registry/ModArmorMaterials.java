package com.antatis.borderzero.registry;

import com.antatis.borderzero.BorderZero;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.EnumMap;
import java.util.List;

public final class ModArmorMaterials {
    public static final int DUSTLIGHT_DURABILITY_MULTIPLIER = 56;
    public static final int DUSTLIGHT_ENCHANTMENT_VALUE = 30;

    public static final Holder<ArmorMaterial> DUSTLIGHT = Holder.direct(new ArmorMaterial(
            Util.make(new EnumMap<>(ArmorItem.Type.class), defense -> {
                defense.put(ArmorItem.Type.BOOTS, 4);
                defense.put(ArmorItem.Type.LEGGINGS, 7);
                defense.put(ArmorItem.Type.CHESTPLATE, 9);
                defense.put(ArmorItem.Type.HELMET, 4);
            }),
            DUSTLIGHT_ENCHANTMENT_VALUE,
            SoundEvents.ARMOR_EQUIP_NETHERITE,
            () -> Ingredient.of(ModItems.DUSTLIGHT_ALLOY_INGOT.get()),
            List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID, "dustlight"))),
            4.0F,
            0.0F
    ));

    private ModArmorMaterials() {
    }
}
