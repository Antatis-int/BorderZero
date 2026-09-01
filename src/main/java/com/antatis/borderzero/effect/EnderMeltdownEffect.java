package com.antatis.borderzero.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.Shulker;
import net.neoforged.neoforge.common.EffectCure;

import java.util.Set;

import org.jetbrains.annotations.NotNull;
public class EnderMeltdownEffect extends MobEffect {
    private static final int DAMAGE_INTERVAL_TICKS = 10;
    private static final float DAMAGE_PER_LEVEL = 5.0F;

    public EnderMeltdownEffect() {
        super(MobEffectCategory.HARMFUL, 0x5B2A86);
    }

    @Override
    public boolean applyEffectTick(@NotNull LivingEntity entity, int amplifier) {
        if (isEnderEntity(entity)) {
            entity.hurt(entity.damageSources().magic(), DAMAGE_PER_LEVEL * (amplifier + 1));
        }
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % DAMAGE_INTERVAL_TICKS == 0;
    }

    @Override
    public void fillEffectCures(@NotNull Set<EffectCure> cures, @NotNull MobEffectInstance effectInstance) {
    }

    public static boolean isEnderEntity(@NotNull LivingEntity entity) {
        return entity instanceof EnderMan
                || entity instanceof Endermite
                || entity instanceof Shulker
                || entity instanceof EnderDragon;
    }
}
