package com.antatis.borderzero.shield;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;
public class EntityPrototypeShieldState implements PrototypeShieldState {
    private final LivingEntity entity;
    private final String shieldValueTag;
    private final String lastDamageTickTag;
    private final String lastRegenTickTag;
    private final String depletedUntilTag;

    public EntityPrototypeShieldState(@NotNull LivingEntity entity, @NotNull String tagPrefix) {
        this.entity = entity;
        this.shieldValueTag = tagPrefix + "Value";
        this.lastDamageTickTag = tagPrefix + "LastDamageTick";
        this.lastRegenTickTag = tagPrefix + "LastRegenTick";
        this.depletedUntilTag = tagPrefix + "DepletedUntil";
    }

    @Override
    public boolean hasShieldValue() {
        return tag().contains(shieldValueTag);
    }

    @Override
    public float getShieldValue() {
        if (!hasShieldValue()) {
            return PrototypeShieldLogic.MAX_SHIELD;
        }

        return Mth.clamp(tag().getFloat(shieldValueTag), 0.0F, PrototypeShieldLogic.MAX_SHIELD);
    }

    @Override
    public void setShieldValue(float value) {
        tag().putFloat(shieldValueTag, Mth.clamp(value, 0.0F, PrototypeShieldLogic.MAX_SHIELD));
    }

    @Override
    public long getLastDamageTick() {
        return tag().getLong(lastDamageTickTag);
    }

    @Override
    public void setLastDamageTick(long gameTime) {
        tag().putLong(lastDamageTickTag, gameTime);
    }

    @Override
    public long getLastRegenTick() {
        return tag().getLong(lastRegenTickTag);
    }

    @Override
    public void setLastRegenTick(long gameTime) {
        tag().putLong(lastRegenTickTag, gameTime);
    }

    @Override
    public long getDepletedUntil() {
        return tag().getLong(depletedUntilTag);
    }

    @Override
    public void setDepletedUntil(long gameTime) {
        tag().putLong(depletedUntilTag, gameTime);
    }

    @Override
    public void removeDepletedUntil() {
        tag().remove(depletedUntilTag);
    }

    private @NotNull CompoundTag tag() {
        return entity.getPersistentData();
    }
}
