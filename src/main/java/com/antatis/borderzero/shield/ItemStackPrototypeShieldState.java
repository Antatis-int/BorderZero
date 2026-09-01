package com.antatis.borderzero.shield;

import com.antatis.borderzero.util.ItemStackDataHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.NotNull;
public class ItemStackPrototypeShieldState implements PrototypeShieldState {
    private final ItemStack stack;
    private final String shieldValueTag;
    private final String lastDamageTickTag;
    private final String lastRegenTickTag;
    private final String depletedUntilTag;

    public ItemStackPrototypeShieldState(
            @NotNull ItemStack stack,
            @NotNull String shieldValueTag,
            @NotNull String lastDamageTickTag,
            @NotNull String lastRegenTickTag,
            @NotNull String depletedUntilTag
    ) {
        this.stack = stack;
        this.shieldValueTag = shieldValueTag;
        this.lastDamageTickTag = lastDamageTickTag;
        this.lastRegenTickTag = lastRegenTickTag;
        this.depletedUntilTag = depletedUntilTag;
    }

    @Override
    public boolean hasShieldValue() {
        return ItemStackDataHelper.contains(stack, shieldValueTag);
    }

    @Override
    public float getShieldValue() {
        if (!hasShieldValue()) {
            return PrototypeShieldLogic.MAX_SHIELD;
        }

        return Mth.clamp(ItemStackDataHelper.getFloat(stack, shieldValueTag), 0.0F, PrototypeShieldLogic.MAX_SHIELD);
    }

    @Override
    public void setShieldValue(float value) {
        ItemStackDataHelper.putFloat(stack, shieldValueTag, Mth.clamp(value, 0.0F, PrototypeShieldLogic.MAX_SHIELD));
    }

    @Override
    public long getLastDamageTick() {
        return ItemStackDataHelper.getLong(stack, lastDamageTickTag);
    }

    @Override
    public void setLastDamageTick(long gameTime) {
        ItemStackDataHelper.putLong(stack, lastDamageTickTag, gameTime);
    }

    @Override
    public long getLastRegenTick() {
        return ItemStackDataHelper.getLong(stack, lastRegenTickTag);
    }

    @Override
    public void setLastRegenTick(long gameTime) {
        ItemStackDataHelper.putLong(stack, lastRegenTickTag, gameTime);
    }

    @Override
    public long getDepletedUntil() {
        return ItemStackDataHelper.getLong(stack, depletedUntilTag);
    }

    @Override
    public void setDepletedUntil(long gameTime) {
        ItemStackDataHelper.putLong(stack, depletedUntilTag, gameTime);
    }

    @Override
    public void removeDepletedUntil() {
        ItemStackDataHelper.remove(stack, depletedUntilTag);
    }
}
