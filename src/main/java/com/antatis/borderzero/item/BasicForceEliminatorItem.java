package com.antatis.borderzero.item;

import net.minecraft.world.entity.LivingEntity;


public class BasicForceEliminatorItem extends CuriosItem {
    public static final int DAMAGE_REDUCTION = 5;

    public BasicForceEliminatorItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    protected void equipmentTick(LivingEntity livingEntity) {

    }

}