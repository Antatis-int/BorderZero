package com.antatis.borderzero.item;

import com.antatis.borderzero.BorderZero;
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

    public DustlightArmorItem(@NotNull ArmorMaterial material, @NotNull Type type, @NotNull Properties properties) {
        super(material, type, properties);
    }

    @Override
    public @Nullable String getArmorTexture(@NotNull ItemStack stack, @NotNull Entity entity, @NotNull EquipmentSlot slot, @NotNull String type) {
        if (type != null) {
            return null;
        }

        int layer = slot == EquipmentSlot.LEGS ? 2 : 1;
        int frame = getFrame(entity);
        return BorderZero.MOD_ID + ":textures/models/armor/dustlight_layer_" + layer + "_" + frame + ".png";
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
