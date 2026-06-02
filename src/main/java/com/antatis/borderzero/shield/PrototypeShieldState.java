package com.antatis.borderzero.shield;

public interface PrototypeShieldState {
    boolean hasShieldValue();

    float getShieldValue();

    void setShieldValue(float value);

    long getLastDamageTick();

    void setLastDamageTick(long gameTime);

    long getLastRegenTick();

    void setLastRegenTick(long gameTime);

    long getDepletedUntil();

    void setDepletedUntil(long gameTime);

    void removeDepletedUntil();
}
