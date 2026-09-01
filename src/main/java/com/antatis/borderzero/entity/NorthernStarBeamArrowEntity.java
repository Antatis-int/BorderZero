package com.antatis.borderzero.entity;

import com.antatis.borderzero.registry.ModEntities;
import com.antatis.borderzero.registry.ModEffects;
import com.antatis.borderzero.registry.ModItems;
import com.antatis.borderzero.registry.ModParticles;
import com.antatis.borderzero.registry.ModSoundEvents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.NotNull;

public class NorthernStarBeamArrowEntity extends ShiningCrystalArrowEntity {
    private static final int MAX_FLIGHT_TICKS = 120;
    private static final int SUPPRESSION_DURATION_TICKS = 100;

    public NorthernStarBeamArrowEntity(@NotNull EntityType<? extends NorthernStarBeamArrowEntity> entityType, @NotNull Level level) {
        super(entityType, level);
    }

    public NorthernStarBeamArrowEntity(@NotNull Level level, @NotNull LivingEntity owner) {
        super(ModEntities.NORTHERN_STAR_BEAM_ARROW.get(), level, owner);
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide && this.tickCount > MAX_FLIGHT_TICKS) {
            this.discard();
        }
    }

    @Override
    protected float getVelocityMultiplier() {
        return 2.5F;
    }

    @Override
    protected float computeDirectHitDamage() {
        return 10.0F;
    }

    @Override
    protected float getBurstBaseDamage() {
        return 6.0F;
    }

    @Override
    protected float getBurstDirectHitDamageMultiplier() {
        return 0.5F;
    }

    @Override
    protected double getBurstRadius() {
        return 4.0D;
    }

    @Override
    protected @NotNull DeferredHolder<SoundEvent, SoundEvent> getBurstSound() {
        return ModSoundEvents.CHARGED_SHINING_CRYSTAL_ARROW_HIT;
    }

    @Override
    protected @NotNull ParticleOptions getTrailParticleType() {
        return ModParticles.SHINING_STAR_PARTICLE.get();
    }

    @Override
    protected int getTrailParticleCount() {
        return 10;
    }

    @Override
    protected int getBurstWaves() {
        return 5;
    }

    @Override
    protected int getBurstParticlesPerWave() {
        return 32;
    }

    @Override
    protected double getBurstInitialParticleSpeed() {
        return 0.18D;
    }

    @Override
    protected void onBurstAffectTarget(@NotNull ServerLevel serverLevel, @NotNull LivingEntity target, @NotNull Vec3 center) {
        target.addEffect(new MobEffectInstance(ModEffects.REGENERATE_MELTDOWN, SUPPRESSION_DURATION_TICKS, 0, false, true));
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, SUPPRESSION_DURATION_TICKS, 5, false, true));
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, SUPPRESSION_DURATION_TICKS, 5, false, true));
        target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, SUPPRESSION_DURATION_TICKS, 5, false, true));
    }

    @Override
    protected @NotNull ItemStack getPickupItem() {
        return new ItemStack(ModItems.SHINING_CRYSTAL_ARROW.get());
    }
}


