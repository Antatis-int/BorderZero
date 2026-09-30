package com.antatis.borderzero.combat;

import com.antatis.borderzero.registry.ModDamageTypes;
import com.antatis.borderzero.registry.ModParticles;
import com.antatis.borderzero.registry.ModSoundEvents;
import com.antatis.borderzero.debug.StarParticleTrace;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public final class BlasterRayAttack {
    private static final int PARTICLE_COUNT = 18;

    private BlasterRayAttack() {
    }

    public static boolean perform(@NotNull ServerLevel level,
                                  @NotNull Entity directEntity,
                                  @NotNull Entity causingEntity,
                                  @NotNull Vec3 start,
                                  @NotNull LivingEntity target,
                                  float damage) {
        DamageSource damageSource = new DamageSource(
                level.registryAccess()
                        .registryOrThrow(Registries.DAMAGE_TYPE)
                        .getHolderOrThrow(ModDamageTypes.BLASTER),
                directEntity,
                causingEntity
        );

        boolean damaged = target.hurt(damageSource, damage);
        Vec3 end = target.getEyePosition();
        Vec3 direction = end.subtract(start);

        level.playSound(
                null,
                start.x,
                start.y,
                start.z,
                ModSoundEvents.MICRO_VESPAR_STAR_LASER_FIRE.get(),
                SoundSource.HOSTILE,
                1.0F,
                1.2F
        );

        for (int i = 0; i <= PARTICLE_COUNT; i++) {
            double progress = i / (double) PARTICLE_COUNT;
            Vec3 point = start.add(direction.scale(progress));

            StarParticleTrace.logServerParticle(
                    0L,
                    "blaster_ray.shining_star",
                    point,
                    1,
                    0.0D,
                    0.0D,
                    0.0D,
                    0.0D
            );

            level.sendParticles(
                    ModParticles.SHINING_STAR_PARTICLE.get(),
                    point.x,
                    point.y,
                    point.z,
                    1,
                    0.0D,
                    0.0D,
                    0.0D,
                    0.0D
            );
        }

        return damaged;
    }
}
