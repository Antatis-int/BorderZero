package com.antatis.borderzero.event;

import com.antatis.borderzero.registry.ModItems;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import top.theillusivec4.curios.api.CuriosApi;

import org.jetbrains.annotations.NotNull;
public class DustLightThrusterKineticDamageHandler {
    private static final float KINETIC_DAMAGE_MULTIPLIER = 0.0F;

    @SubscribeEvent
    public void onLivingHurt(@NotNull LivingHurtEvent event) {
        if (!event.getSource().is(DamageTypes.FLY_INTO_WALL)) {
            return;
        }

        LivingEntity entity = event.getEntity();
        CuriosApi.getCuriosInventory(entity).ifPresent(handler -> {
            if (handler.isEquipped(ModItems.DUST_LIGHT_THRUSTER.get())) {
                event.setAmount(event.getAmount() * KINETIC_DAMAGE_MULTIPLIER);
            }
        });
    }
}
