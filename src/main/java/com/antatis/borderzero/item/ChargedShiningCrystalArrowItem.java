package com.antatis.borderzero.item;

import com.antatis.borderzero.entity.ChargedShiningCrystalArrowEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ChargedShiningCrystalArrowItem extends ArrowItem {
    public ChargedShiningCrystalArrowItem(Properties properties) {
        super(properties);
    }

    @Override
    public AbstractArrow createArrow(Level level, ItemStack ammoStack, LivingEntity owner) {
        return new ChargedShiningCrystalArrowEntity(level, owner);
    }

    @Override
    public boolean isInfinite(ItemStack ammoStack, ItemStack bowStack, Player player) {
        return false;
    }
}
