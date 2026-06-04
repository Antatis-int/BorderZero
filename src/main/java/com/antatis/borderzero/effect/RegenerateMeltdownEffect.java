package com.antatis.borderzero.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.item.ItemStack;

import java.util.List;

import org.jetbrains.annotations.NotNull;
public class RegenerateMeltdownEffect extends MobEffect {
    public RegenerateMeltdownEffect() {
        super(MobEffectCategory.HARMFUL, 0xC2412D);
    }

    @Override
    public @NotNull List<ItemStack> getCurativeItems() {
        return List.of();
    }
}
