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


    public static void registerEventHandler() {
        MinecraftForge.EVENT_BUS.register(new HurtHandler());
    }

    private static class HurtHandler {
        @SubscribeEvent
        public void onLivingHurt(LivingHurtEvent event) {
            LivingEntity entity = event.getEntity();
            CuriosApi.getCuriosInventory(entity).ifPresent(handler -> {
                List<SlotResult> results = handler.findCurios(
                        stack -> stack.getItem() instanceof BasicForceEliminatorItem
                );
                if (!results.isEmpty()) {
                    float newAmount = Math.max(0, event.getAmount() - DAMAGE_REDUCTION);
                    event.setAmount(newAmount);
                }
            });
        }
    }
}