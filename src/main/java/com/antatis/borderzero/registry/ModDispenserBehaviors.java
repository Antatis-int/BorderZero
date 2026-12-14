package com.antatis.borderzero.registry;

import com.antatis.borderzero.entity.ChargedShiningCrystalArrowEntity;
import com.antatis.borderzero.entity.ShiningCrystalArrowEntity;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.AbstractProjectileDispenseBehavior;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;

import org.jetbrains.annotations.NotNull;
public class ModDispenserBehaviors {
    public static void register() {
        DispenserBlock.registerBehavior(ModItems.SHINING_CRYSTAL_ARROW.get(), new AbstractProjectileDispenseBehavior() {
            @Override
            protected @NotNull Projectile getProjectile(@NotNull Level level, @NotNull Position position, @NotNull ItemStack stack) {
                ShiningCrystalArrowEntity arrow = new ShiningCrystalArrowEntity(
                        ModEntities.SHINING_CRYSTAL_ARROW.get(),
                        level
                );
                arrow.setPos(position.x(), position.y(), position.z());
                arrow.setPickupStack(stack);
                arrow.pickup = net.minecraft.world.entity.projectile.AbstractArrow.Pickup.ALLOWED;
                return arrow;
            }
        });
        DispenserBlock.registerBehavior(ModItems.CHARGED_SHINING_CRYSTAL_ARROW.get(), new AbstractProjectileDispenseBehavior() {
            @Override
            protected @NotNull Projectile getProjectile(@NotNull Level level, @NotNull Position position, @NotNull ItemStack stack) {
                ChargedShiningCrystalArrowEntity arrow = new ChargedShiningCrystalArrowEntity(
                        ModEntities.CHARGED_SHINING_CRYSTAL_ARROW.get(),
                        level
                );
                arrow.setPos(position.x(), position.y(), position.z());
                arrow.setPickupStack(stack);
                arrow.pickup = net.minecraft.world.entity.projectile.AbstractArrow.Pickup.ALLOWED;
                return arrow;
            }
        });
    }
}
