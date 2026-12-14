package com.antatis.borderzero.registry;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.effect.BlackWhiteningEffect;
import com.antatis.borderzero.effect.EnderMeltdownEffect;
import com.antatis.borderzero.effect.NanoRiftCorrosionEffect;
import com.antatis.borderzero.effect.RegenerateMeltdownEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import org.jetbrains.annotations.NotNull;
public class ModEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, BorderZero.MOD_ID);

    public static final RegistryObject<MobEffect> REGENERATE_MELTDOWN =
            MOB_EFFECTS.register("regenerate_meltdown", RegenerateMeltdownEffect::new);

    public static final RegistryObject<MobEffect> ENDER_MELTDOWN =
            MOB_EFFECTS.register("ender_meltdown", EnderMeltdownEffect::new);

    public static final RegistryObject<MobEffect> BLACK_WHITENING =
            MOB_EFFECTS.register("black_whitening", BlackWhiteningEffect::new);

    public static final RegistryObject<MobEffect> NANO_RIFT_CORROSION =
            MOB_EFFECTS.register("nano_rift_corrosion", NanoRiftCorrosionEffect::new);

    public static void register(@NotNull IEventBus eventBus) {
        MOB_EFFECTS.register(eventBus);
    }

    public static boolean isBlackWhiteningRegistered() {
        return BLACK_WHITENING.isPresent();
    }

    public static boolean hasBlackWhitening(@NotNull LivingEntity entity) {
        return isBlackWhiteningRegistered() && entity.hasEffect(BLACK_WHITENING.get());
    }
}
