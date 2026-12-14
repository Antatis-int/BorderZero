package com.antatis.borderzero.registry;

import com.antatis.borderzero.BorderZero;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import org.jetbrains.annotations.NotNull;
public final class ModParticles {

    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
            DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, BorderZero.MOD_ID);

    public static final RegistryObject<SimpleParticleType> SHINING_STAR_PARTICLE =
            PARTICLE_TYPES.register("shining_star_particle", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> STARLIGHT_PARTICLE =
            PARTICLE_TYPES.register("starlight_particle", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> DUST_LIGHT_BLADE_PARTICLE =
            PARTICLE_TYPES.register("dust_light_blade_particle", () -> new SimpleParticleType(true));

    private ModParticles() {
    }

    public static void register(@NotNull IEventBus eventBus) {
        PARTICLE_TYPES.register(eventBus);
    }
}
