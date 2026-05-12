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
            MicroVesparStarEntity animatable,
            long instanceId,
            AnimationState<MicroVesparStarEntity> animationState
    ) {
        super.setCustomAnimations(animatable, instanceId, animationState);

        GeoBone center = (GeoBone) this.getAnimationProcessor().getBone("center");

        if (center == null) {
            return;
        }

        /*
         * 不再控制 center 的 yaw。
         *
         * yaw 由实体本体在服务端 lockLookAtTarget() 中统一锁定。
         * 这样不会再出现：
         * - FlyingMoveControl 改实体 yaw
         * - GeckoLib 再补偿 center yaw
         * - LookControl 又试图改视线
         * 三方互相抢旋转的问题。
         */
        center.setRotY(0.0F);
        center.setRotZ(0.0F);

        if (!animatable.isAngryAnimationActive()) {
            center.setRotX(0.0F);
            return;
        }

        /*
         * center 只处理 pitch。
         * 水平视线锁定由实体本体 yaw 完成。
         */
        center.setRotX(-animatable.getLockedLookPitch() * Mth.DEG_TO_RAD);
    }
}