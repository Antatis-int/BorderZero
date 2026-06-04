package com.antatis.borderzero.effect;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;

import java.util.List;

import org.jetbrains.annotations.NotNull;
public class BlackWhiteningEffect extends MobEffect {
    private static final int PARTICLE_INTERVAL_TICKS = 12;
    private static final DustParticleOptions BLACK_PARTICLE =
            new DustParticleOptions(new Vector3f(0.0F, 0.0F, 0.0F), 1.0F);
    private static final DustParticleOptions WHITE_PARTICLE =
            new DustParticleOptions(new Vector3f(1.0F, 1.0F, 1.0F), 1.0F);

    public BlackWhiteningEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x808080);
    }

    @Override
    public void applyEffectTick(@NotNull LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide) {
            spawnParticles(entity);
        }
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return duration % PARTICLE_INTERVAL_TICKS == 0;
    }

    @Override
    public @NotNull List<ItemStack> getCurativeItems() {
        return List.of();
    }

    private static void spawnParticles(@NotNull LivingEntity entity) {
        double x = entity.getRandomX(0.6D);
        double y = entity.getRandomY();
        double z = entity.getRandomZ(0.6D);
        if (entity.getRandom().nextBoolean()) {
            entity.level().addParticle(BLACK_PARTICLE, x, y, z, 0.0D, 0.0D, 0.0D);
        } else {
            entity.level().addParticle(WHITE_PARTICLE, x, y, z, 0.0D, 0.0D, 0.0D);
        }
    }
}
