package com.antatis.borderzero.item;

import net.minecraft.world.entity.LivingEntity;


import org.jetbrains.annotations.NotNull;
public class BasicForceEliminatorItem extends CuriosItem {
    public static final int DAMAGE_REDUCTION = 5;

    public BasicForceEliminatorItem(@NotNull Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    protected void equipmentTick(@NotNull LivingEntity livingEntity) {

    }

}