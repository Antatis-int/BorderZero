
package com.antatis.borderzero.item;

import org.jetbrains.annotations.NotNull;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

public abstract class CuriosItem extends Item implements ICurioItem {
    public CuriosItem(@NotNull Properties properties) {
        super(properties);
    }

    @Override
    public void curioTick(@NotNull SlotContext slotContext, @NotNull ItemStack stack) {
        equipmentTick(slotContext.entity());
    }

    protected abstract void equipmentTick(@NotNull LivingEntity livingEntity);
}