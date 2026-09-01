package com.antatis.borderzero.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.neoforge.common.EffectCure;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public class NanoRiftCorrosionEffect extends MobEffect {
    public NanoRiftCorrosionEffect() {
        super(MobEffectCategory.HARMFUL, 0x7A8A8A);
    }

    @Override
    public void fillEffectCures(@NotNull Set<EffectCure> cures, @NotNull MobEffectInstance effectInstance) {
    }
}
