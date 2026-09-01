package com.antatis.borderzero.item;

import com.antatis.borderzero.entity.ChargedShiningCrystalArrowEntity;
import com.antatis.borderzero.registry.ModEntities;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.NotNull;
public class ChargedShiningCrystalArrowItem extends ArrowItem {
    public ChargedShiningCrystalArrowItem(@NotNull Properties properties) {
        super(properties);
    }

    @Override
    public @NotNull AbstractArrow createArrow(@NotNull Level level, @NotNull ItemStack ammoStack, @NotNull LivingEntity owner, ItemStack weaponStack) {
        return new ChargedShiningCrystalArrowEntity(level, owner, ammoStack.copyWithCount(1), weaponStack);
    }

    @Override
    public @NotNull Projectile asProjectile(@NotNull Level level, @NotNull Position position, @NotNull ItemStack stack, @NotNull Direction direction) {
        ChargedShiningCrystalArrowEntity arrow = new ChargedShiningCrystalArrowEntity(ModEntities.CHARGED_SHINING_CRYSTAL_ARROW.get(), level);
        arrow.setPos(position.x(), position.y(), position.z());
        arrow.pickup = AbstractArrow.Pickup.ALLOWED;
        return arrow;
    }

    @Override
    public boolean isInfinite(@NotNull ItemStack ammoStack, @NotNull ItemStack bowStack, @NotNull LivingEntity livingEntity) {
        return false;
    }
}
