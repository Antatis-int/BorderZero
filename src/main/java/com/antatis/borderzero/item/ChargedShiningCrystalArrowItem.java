package com.antatis.borderzero.item;

import com.antatis.borderzero.entity.ChargedShiningCrystalArrowEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.NotNull;
public class ChargedShiningCrystalArrowItem extends ArrowItem {
    public ChargedShiningCrystalArrowItem(@NotNull Properties properties) {
        super(properties);
    }

    @Override
    public @NotNull AbstractArrow createArrow(@NotNull Level level, @NotNull ItemStack ammoStack, @NotNull LivingEntity owner) {
        ChargedShiningCrystalArrowEntity arrow = new ChargedShiningCrystalArrowEntity(level, owner);
        arrow.setPickupStack(ammoStack);
        return arrow;
    }

    @Override
    public boolean isInfinite(@NotNull ItemStack ammoStack, @NotNull ItemStack bowStack, @NotNull Player player) {
        return false;
    }
}
