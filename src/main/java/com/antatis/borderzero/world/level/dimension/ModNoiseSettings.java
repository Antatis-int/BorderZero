//package com.antatis.borderzero.world.level.dimension;
//
//import com.antatis.borderzero.BorderZero;
//import net.minecraft.core.registries.Registries;
//import net.minecraft.data.worldgen.SurfaceRuleData;
//import net.minecraft.world.level.block.Blocks;
//import net.minecraft.world.level.levelgen.*;
//import net.neoforged.bus.api.IEventBus;
//import net.neoforged.neoforge.registries.DeferredRegister;
//import net.neoforged.neoforge.registries.RegistryObject;
//
//public class ModNoiseSettings {
//    public static final DeferredRegister<NoiseGeneratorSettings> NOISE_SETTINGS =
//            DeferredRegister.create(Registries.NOISE_SETTINGS, BorderZero.MOD_ID);
//
//    public static final RegistryObject<NoiseGeneratorSettings> BORDER_NOISE = NOISE_SETTINGS.register(
//            "border_noise",
//            () -> {
//
//                DensityFunction zero = DensityFunctions.constant(0.0);
//                DensityFunction one = DensityFunctions.constant(1.0);
//
//                DensityFunction continents = DensityFunctions.yClampedGradient(-64, 320, 0, 1);
//
//                DensityFunction initialDensity = DensityFunctions.yClampedGradient(-10, 10, 1, -1);
//
//
//                NoiseRouter customRouter = new NoiseRouter(
//                        zero,
//                        zero,
//                        zero,
//                        zero,
//                        one,
//                        one,
//                        continents,
//                        zero,
//                        zero,
//                        zero,
//                        initialDensity,
//                        initialDensity,
//                        zero,
//                        zero,
//                        zero
//                );
//
//                return new NoiseGeneratorSettings(
//                        NoiseSettings.create(256, 16, 1, 2),
//                        Blocks.STONE.defaultBlockState(),
//                        Blocks.WATER.defaultBlockState(),
//                        customRouter,
//                        SurfaceRuleData.overworld(),
//                        java.util.List.of(),
//                        63,
//                        false,
//                        true,
//                        true,
//                        false
//                );
//            }
//    );
//
//
//
//    public static void register(IEventBus eventBus) {
//        NOISE_SETTINGS.register(eventBus);
//    }
//}


