package com.antatis.borderzero.registry;

import net.minecraft.core.dispenser.ProjectileDispenseBehavior;
import net.minecraft.world.level.block.DispenserBlock;

public class ModDispenserBehaviors {
    public static void register() {
        DispenserBlock.registerBehavior(ModItems.SHINING_CRYSTAL_ARROW.get(), new ProjectileDispenseBehavior(ModItems.SHINING_CRYSTAL_ARROW.get()));
        DispenserBlock.registerBehavior(ModItems.CHARGED_SHINING_CRYSTAL_ARROW.get(), new ProjectileDispenseBehavior(ModItems.CHARGED_SHINING_CRYSTAL_ARROW.get()));
    }
}
