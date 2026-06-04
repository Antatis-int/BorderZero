package com.antatis.borderzero.event;

import com.antatis.borderzero.item.BasicForceEliminatorItem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

import java.util.List;

import org.jetbrains.annotations.NotNull;
public class BasicForceEliminatorHurtHandler {

    @SubscribeEvent
    public void onLivingHurt(@NotNull LivingHurtEvent event) {
        CuriosApi.getCuriosInventory(event.getEntity()).ifPresent(handler -> {
            List<SlotResult> results = handler.findCurios(
                    stack -> stack.getItem() instanceof BasicForceEliminatorItem
            );

            if (!results.isEmpty()) {
                event.setAmount(applyReduction(event.getAmount()));
            }
        });
    }

    public static float applyReduction(float amount) {
        return Math.max(0.0F, amount - BasicForceEliminatorItem.DAMAGE_REDUCTION);
    }
}
