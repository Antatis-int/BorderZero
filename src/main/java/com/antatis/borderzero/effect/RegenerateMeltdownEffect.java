package com.antatis.borderzero.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.neoforge.common.EffectCure;

import java.util.Set;

import org.jetbrains.annotations.NotNull;
public class RegenerateMeltdownEffect extends MobEffect {
    public RegenerateMeltdownEffect() {
        super(MobEffectCategory.HARMFUL, 0xC2412D);
    }

    @Override
    public void fillEffectCures(@NotNull Set<EffectCure> cures, @NotNull MobEffectInstance effectInstance) {
    }
}
