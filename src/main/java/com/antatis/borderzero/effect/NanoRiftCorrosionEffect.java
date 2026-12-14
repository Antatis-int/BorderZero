package com.antatis.borderzero.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class NanoRiftCorrosionEffect extends MobEffect {
    public NanoRiftCorrosionEffect() {
        super(MobEffectCategory.HARMFUL, 0x7A8A8A);
    }

    @Override
    public @NotNull List<ItemStack> getCurativeItems() {
        return List.of();
    }
}
