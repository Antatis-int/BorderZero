package com.antatis.borderzero.event;

import com.antatis.borderzero.item.BasicForceEliminatorItem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

import java.util.List;

public class BasicForceEliminatorHurtHandler {

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        LivingEntity entity = event.getEntity();

        CuriosApi.getCuriosInventory(entity).ifPresent(handler -> {
            List<SlotResult> results = handler.findCurios(
                    stack -> stack.getItem() instanceof BasicForceEliminatorItem
            );

            if (!results.isEmpty()) {
                float newAmount = Math.max(
                        0,
                        event.getAmount() - BasicForceEliminatorItem.DAMAGE_REDUCTION
                );

                event.setAmount(newAmount);
            }
        });
    }
}