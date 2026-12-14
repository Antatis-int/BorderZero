package com.antatis.borderzero.entity;

import com.antatis.borderzero.registry.ModEntities;
import com.antatis.borderzero.registry.ModItems;
import com.antatis.borderzero.registry.ModParticles;
import com.antatis.borderzero.registry.ModSoundEvents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

public class ChargedShiningCrystalArrowEntity extends ShiningCrystalArrowEntity {
    public ChargedShiningCrystalArrowEntity(@NotNull EntityType<? extends ChargedShiningCrystalArrowEntity> entityType, @NotNull Level level) {
        super(entityType, level);
    }

    public ChargedShiningCrystalArrowEntity(@NotNull Level level, @NotNull LivingEntity owner) {
        super(ModEntities.CHARGED_SHINING_CRYSTAL_ARROW.get(), level, owner);
    }

    @Override
    protected float getVelocityMultiplier() {
        return 2.0F;
    }

    @Override
    protected float getDirectHitDamageMultiplier() {
        return 1.0F;
    }

    @Override
    protected float getBurstBaseDamage() {
        return 10.0F;
    }

    @Override
    protected float getBurstDirectHitDamageMultiplier() {
        return 1.0F;
    }

    @Override
    protected double getBurstRadius() {
        return 6.0D;
    }

    @Override
    protected @NotNull RegistryObject<SoundEvent> getBurstSound() {
        return ModSoundEvents.CHARGED_SHINING_CRYSTAL_ARROW_HIT;
    }

    @Override
    protected @NotNull ParticleOptions getTrailParticleType() {
        return ModParticles.SHINING_STAR_PARTICLE.get();
    }

    @Override
    protected int getTrailParticleCount() {
        return 6;
    }

    @Override
    protected @NotNull ItemStack getPickupItem() {
        return getPickupStackOrDefault(new ItemStack(ModItems.CHARGED_SHINING_CRYSTAL_ARROW.get()));
    }
}
