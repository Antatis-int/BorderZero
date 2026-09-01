package com.antatis.borderzero.registry;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.effect.BlackWhiteningEffect;
import com.antatis.borderzero.effect.EnderMeltdownEffect;
import com.antatis.borderzero.effect.NanoRiftCorrosionEffect;
import com.antatis.borderzero.effect.RegenerateMeltdownEffect;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import org.jetbrains.annotations.NotNull;
public class ModEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, BorderZero.MOD_ID);

    public static final DeferredHolder<MobEffect, MobEffect> REGENERATE_MELTDOWN =
            MOB_EFFECTS.register("regenerate_meltdown", RegenerateMeltdownEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> ENDER_MELTDOWN =
            MOB_EFFECTS.register("ender_meltdown", EnderMeltdownEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> BLACK_WHITENING =
            MOB_EFFECTS.register("black_whitening", BlackWhiteningEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> NANO_RIFT_CORROSION =
            MOB_EFFECTS.register("nano_rift_corrosion", NanoRiftCorrosionEffect::new);

    public static void register(@NotNull IEventBus eventBus) {
        MOB_EFFECTS.register(eventBus);
    }

    public static boolean isBlackWhiteningRegistered() {
        return BLACK_WHITENING.isBound();
    }

    public static boolean hasBlackWhitening(@NotNull LivingEntity entity) {
        return isBlackWhiteningRegistered() && entity.hasEffect(BLACK_WHITENING);
    }
}



