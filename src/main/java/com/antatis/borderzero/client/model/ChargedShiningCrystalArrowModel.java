package com.antatis.borderzero.client.model;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.entity.ChargedShiningCrystalArrowEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.model.GeoModel;

public class ChargedShiningCrystalArrowModel extends GeoModel<ChargedShiningCrystalArrowEntity> {
    @Override
    public @NotNull ResourceLocation getModelResource(@NotNull ChargedShiningCrystalArrowEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(
                BorderZero.MOD_ID,
                "geo/shining_crystal_arrow_gl.geo.json"
        );
    }

    @Override
    public @NotNull ResourceLocation getTextureResource(@NotNull ChargedShiningCrystalArrowEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(
                BorderZero.MOD_ID,
                "textures/entity/shining_crystal_arrow_et.png"
        );
    }

    @Override
    public @NotNull ResourceLocation getAnimationResource(@NotNull ChargedShiningCrystalArrowEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(
                BorderZero.MOD_ID,
                "animations/shining_crystal_arrow.animation.json"
        );
    }
}
