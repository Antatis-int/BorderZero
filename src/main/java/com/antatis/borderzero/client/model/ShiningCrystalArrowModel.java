package com.antatis.borderzero.client.model;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.entity.ShiningCrystalArrowEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.model.GeoModel;

public class ShiningCrystalArrowModel extends GeoModel<ShiningCrystalArrowEntity> {
    @Override
    public @NotNull ResourceLocation getModelResource(@NotNull ShiningCrystalArrowEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(
                BorderZero.MOD_ID,
                "geo/shining_crystal_arrow_gl.geo.json"
        );
    }

    @Override
    public @NotNull ResourceLocation getTextureResource(@NotNull ShiningCrystalArrowEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(
                BorderZero.MOD_ID,
                "textures/entity/shining_crystal_arrow_et.png"
        );
    }

    @Override
    public @NotNull ResourceLocation getAnimationResource(@NotNull ShiningCrystalArrowEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(
                BorderZero.MOD_ID,
                "animations/shining_crystal_arrow.animation.json"
        );
    }
}
