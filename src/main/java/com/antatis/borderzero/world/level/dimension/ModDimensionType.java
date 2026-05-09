//package com.antatis.borderzero.world.level.dimension;
//
//import com.antatis.borderzero.BorderZero;
//import net.minecraft.core.registries.Registries;
//import net.minecraft.resources.ResourceLocation;
//import net.minecraft.tags.BlockTags;
//import net.minecraft.util.valueproviders.UniformInt;
//import net.minecraft.world.level.dimension.DimensionType;
//import net.minecraftforge.eventbus.api.IEventBus;
//import net.minecraftforge.registries.DeferredRegister;
//import net.minecraftforge.registries.RegistryObject;
//
//import java.util.OptionalLong;
//
//public class ModDimensionType {
//
//    public static final DeferredRegister<DimensionType> DIMENSION_TYPES =
//            DeferredRegister.create(Registries.DIMENSION_TYPE, BorderZero.MOD_ID);
//
//    public static final RegistryObject<DimensionType> ETERNAL_SHINING_STAR_PLAINS = DIMENSION_TYPES.register("eternal_shining_star_plains",
//            () -> new DimensionType(
//                    OptionalLong.of(20000L),
//                    true,
//                    false,
//                    false,
//                    true,
//                    16.0D,
//                    true,
//                    true,
//                    -64,
//                    384,
//                    384,
//                    BlockTags.INFINIBURN_OVERWORLD,
//                    ResourceLocation.withDefaultNamespace("overworld"),
//                    0.4F,
//                    new DimensionType.MonsterSettings(true,true, UniformInt.of(8, 15),15)
//            ));
//
//
//    public static void register(IEventBus eventBus) {
//        DIMENSION_TYPES.register(eventBus);
//    }
//}
