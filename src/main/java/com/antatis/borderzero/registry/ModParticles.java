package com.antatis.borderzero.registry;

import com.antatis.borderzero.BorderZero;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import org.jetbrains.annotations.NotNull;
public final class ModParticles {

    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
            DeferredRegister.create(Registries.PARTICLE_TYPE, BorderZero.MOD_ID);

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SHINING_STAR_PARTICLE =
            PARTICLE_TYPES.register("shining_star_particle", () -> new SimpleParticleType(true));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> STARLIGHT_PARTICLE =
            PARTICLE_TYPES.register("starlight_particle", () -> new SimpleParticleType(true));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> DUST_LIGHT_BLADE_PARTICLE =
            PARTICLE_TYPES.register("dust_light_blade_particle", () -> new SimpleParticleType(true));

    private ModParticles() {
    }

    public static void register(@NotNull IEventBus eventBus) {
        PARTICLE_TYPES.register(eventBus);
    }
}



