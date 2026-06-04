package com.antatis.borderzero.client.renderer;

import com.antatis.borderzero.client.model.ShiningCrystalArrowModel;
import com.antatis.borderzero.entity.ShiningCrystalArrowEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class ShiningCrystalArrowRenderer extends GeoEntityRenderer<ShiningCrystalArrowEntity> {
    public ShiningCrystalArrowRenderer(@NotNull EntityRendererProvider.Context context) {
        super(context, new ShiningCrystalArrowModel());
        this.shadowRadius = 0.0F;
    }

    @Override
    public void preRender(
            @NotNull PoseStack poseStack,
            @NotNull ShiningCrystalArrowEntity animatable,
            @NotNull BakedGeoModel model,
            @NotNull MultiBufferSource bufferSource,
            @NotNull VertexConsumer buffer,
            boolean isReRender,
            float partialTick,
            int packedLight,
            int packedOverlay,
            float red,
            float green,
            float blue,
            float alpha
    ) {
        poseStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(
                Mth.lerp(partialTick, animatable.yRotO, animatable.getYRot()) - 90.0F
        ));
        poseStack.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(
                Mth.lerp(partialTick, animatable.xRotO, animatable.getXRot())
        ));

        super.preRender(
                poseStack,
                animatable,
                model,
                bufferSource,
                buffer,
                isReRender,
                partialTick,
                packedLight,
                packedOverlay,
                red,
                green,
                blue,
                alpha
        );
    }
}
