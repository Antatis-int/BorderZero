//package com.antatis.borderzero.world.level.dimension;
//
//import com.antatis.borderzero.BorderZero;
//import net.minecraft.core.registries.Registries;
//import net.minecraft.world.level.levelgen.synth.NormalNoise;
//import net.minecraftforge.eventbus.api.IEventBus;
//import net.minecraftforge.registries.DeferredRegister;
//import net.minecraftforge.registries.RegistryObject;
//
//
//public class ModNoiseParameters {
//    public static final DeferredRegister<NormalNoise.NoiseParameters> NOISE_PARAMETERS =
//            DeferredRegister.create(Registries.NOISE, BorderZero.MOD_ID);
//
//
//    public static final RegistryObject<NormalNoise.NoiseParameters> PLAINS_TERRAIN =
//            NOISE_PARAMETERS.register("plains_terrain",
//                    () -> new NormalNoise.NoiseParameters(2, 0.02, 0.01));
//
//    public static void register(IEventBus eventBus) {
//        NOISE_PARAMETERS.register(eventBus);
//    }
//}