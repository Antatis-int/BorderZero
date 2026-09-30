package com.antatis.borderzero.item;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.registry.ModArmorMaterials;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class DustlightArmorItem extends ArmorItem {
    private static final int[] FRAME_DURATIONS = {1, 2, 2, 2, 2, 2, 2, 2, 1};
    private static final int TOTAL_ANIMATION_TICKS = totalAnimationTicks();

    public DustlightArmorItem(@NotNull Holder<ArmorMaterial> material, @NotNull Type type, @NotNull Properties properties) {
        super(material, type, properties.durability(type.getDurability(ModArmorMaterials.DUSTLIGHT_DURABILITY_MULTIPLIER)));
    }

    @Override
    public int getEnchantmentValue(@NotNull ItemStack stack) {
        return ModArmorMaterials.DUSTLIGHT_ENCHANTMENT_VALUE;
    }

    @Override
    public @Nullable ResourceLocation getArmorTexture(@NotNull ItemStack stack, @NotNull Entity entity, @NotNull EquipmentSlot slot, @NotNull ArmorMaterial.Layer layerInfo, boolean innerModel) {
        if (innerModel != (slot == EquipmentSlot.LEGS)) {
            return null;
        }

        int layer = slot == EquipmentSlot.LEGS ? 2 : 1;
        int frame = getFrame(entity);
        return ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID, "textures/models/armor/dustlight_layer_" + layer + "_" + frame + ".png");
    }

    private static int getFrame(@NotNull Entity entity) {
        int animationTick = Math.floorMod(entity.tickCount, TOTAL_ANIMATION_TICKS);

        for (int frame = 0; frame < FRAME_DURATIONS.length; frame++) {
            animationTick -= FRAME_DURATIONS[frame];
            if (animationTick < 0) {
                return frame;
            }
        }

        return 0;
    }

    private static int totalAnimationTicks() {
        int total = 0;
        for (int frameDuration : FRAME_DURATIONS) {
            total += frameDuration;
        }
        return total;
    }
}
