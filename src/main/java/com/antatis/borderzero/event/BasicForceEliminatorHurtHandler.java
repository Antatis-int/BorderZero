package com.antatis.borderzero.event;

import com.antatis.borderzero.item.BasicForceEliminatorItem;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.bus.api.SubscribeEvent;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

import java.util.List;

import org.jetbrains.annotations.NotNull;
public class BasicForceEliminatorHurtHandler {

    @SubscribeEvent
    public void onLivingHurt(@NotNull LivingIncomingDamageEvent event) {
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


