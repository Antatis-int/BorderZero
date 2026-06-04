package com.antatis.borderzero.client.renderer;

import com.antatis.borderzero.client.model.MicroVesparStarModel;
import com.antatis.borderzero.entity.MicroVesparStarEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class MicroVesparStarRenderer extends GeoEntityRenderer<MicroVesparStarEntity> {

    public MicroVesparStarRenderer(@NotNull EntityRendererProvider.Context renderManager) {
        super(renderManager, new MicroVesparStarModel());

        this.shadowRadius = 0.25F;
    }

    @Override
    public void preRender(
            @NotNull PoseStack poseStack,
            @NotNull MicroVesparStarEntity animatable,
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
        poseStack.translate(0.0D, 0.8D, 0.0D);
        poseStack.scale(2.0F, 2.0F, 2.0F);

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
