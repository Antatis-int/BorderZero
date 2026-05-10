package com.antatis.borderzero.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

import java.util.List;


public class BasicForceEliminatorItem extends CuriosItem {
    public static final int DAMAGE_REDUCTION = 5;

    public BasicForceEliminatorItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    protected void equipmentTick(LivingEntity livingEntity) {

    }

}