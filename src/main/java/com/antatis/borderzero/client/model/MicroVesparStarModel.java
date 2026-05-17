package com.antatis.borderzero.client.model;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.entity.MicroVesparStarEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

public class MicroVesparStarModel extends GeoModel<MicroVesparStarEntity> {

    @Override
    public @NotNull ResourceLocation getModelResource(@NotNull MicroVesparStarEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(
                BorderZero.MOD_ID,
                "geo/micro_vespar_star.geo.json"
        );
    }

    @Override
    public @NotNull ResourceLocation getTextureResource(@NotNull MicroVesparStarEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(
                BorderZero.MOD_ID,
                "textures/entity/micro_vespar_star.png"
        );
    }

    @Override
    public @NotNull ResourceLocation getAnimationResource(@NotNull MicroVesparStarEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(
                BorderZero.MOD_ID,
                "animations/micro_vespar_star.animation.json"
        );
    }

    @Override
    public void setCustomAnimations(
            @NotNull MicroVesparStarEntity animatable,
            long instanceId,
            @NotNull AnimationState<MicroVesparStarEntity> animationState
    ) {
        super.setCustomAnimations(animatable, instanceId, animationState);

        GeoBone center = (GeoBone) this.getAnimationProcessor().getBone("center");

        if (center == null) {
            return;
        }


        center.setRotY(0.0F);
        center.setRotZ(0.0F);

        if (!animatable.isAngryAnimationActive()) {
            center.setRotX(0.0F);
            return;
        }


        center.setRotX(-animatable.getLockedLookPitch() * Mth.DEG_TO_RAD);
    }
}
