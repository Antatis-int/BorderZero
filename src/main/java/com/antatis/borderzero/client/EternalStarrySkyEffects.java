package com.antatis.borderzero.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

public class EternalStarrySkyEffects extends DimensionSpecialEffects {

    private static final int STAR_COUNT = 2400;
    private static final Star[] STARS = createStars();

    public EternalStarrySkyEffects() {
        super(
                Float.NaN,
                true,
                DimensionSpecialEffects.SkyType.NORMAL,
                false,
                false
        );
    }

    @Override
    public @NotNull Vec3 getBrightnessDependentFogColor(@NotNull Vec3 fogColor, float brightness) {
        return new Vec3(0.002D, 0.004D, 0.006D);
    }

    @Override
    public boolean isFoggyAt(int x, int z) {
        return false;
    }

    @Override
    public boolean renderSky(
            @NotNull ClientLevel level,
            int ticks,
            float partialTick,
            @NotNull PoseStack poseStack,
            @NotNull Camera camera,
            @NotNull Matrix4f projectionMatrix,
            boolean isFoggy,
            @NotNull Runnable setupFog
    ) {
        RenderSystem.disableBlend();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        renderDarkSkyBackground(poseStack);
        renderStars(ticks, partialTick, poseStack);

        RenderSystem.depthMask(true);
        return true;
    }

    private static void renderDarkSkyBackground(@NotNull PoseStack poseStack) {
        Matrix4f matrix = poseStack.last().pose();

        float topR = 0.0025F;
        float topG = 0.0075F;
        float topB = 0.0125F;

        float bottomR = 0.0075F;
        float bottomG = 0.015F;
        float bottomB = 0.025F;

        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder builder = tesselator.getBuilder();

        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

        float size = 100.0F;
        float yTop = 100.0F;
        float yBottom = -20.0F;

        builder.vertex(matrix, -size, yBottom, -size).color(bottomR, bottomG, bottomB, 1.0F).endVertex();
        builder.vertex(matrix, -size, yTop, -size).color(topR, topG, topB, 1.0F).endVertex();
        builder.vertex(matrix, size, yTop, -size).color(topR, topG, topB, 1.0F).endVertex();
        builder.vertex(matrix, size, yBottom, -size).color(bottomR, bottomG, bottomB, 1.0F).endVertex();

        builder.vertex(matrix, size, yBottom, size).color(bottomR, bottomG, bottomB, 1.0F).endVertex();
        builder.vertex(matrix, size, yTop, size).color(topR, topG, topB, 1.0F).endVertex();
        builder.vertex(matrix, -size, yTop, size).color(topR, topG, topB, 1.0F).endVertex();
        builder.vertex(matrix, -size, yBottom, size).color(bottomR, bottomG, bottomB, 1.0F).endVertex();

        builder.vertex(matrix, -size, yBottom, size).color(bottomR, bottomG, bottomB, 1.0F).endVertex();
        builder.vertex(matrix, -size, yTop, size).color(topR, topG, topB, 1.0F).endVertex();
        builder.vertex(matrix, -size, yTop, -size).color(topR, topG, topB, 1.0F).endVertex();
        builder.vertex(matrix, -size, yBottom, -size).color(bottomR, bottomG, bottomB, 1.0F).endVertex();

        builder.vertex(matrix, size, yBottom, -size).color(bottomR, bottomG, bottomB, 1.0F).endVertex();
        builder.vertex(matrix, size, yTop, -size).color(topR, topG, topB, 1.0F).endVertex();
        builder.vertex(matrix, size, yTop, size).color(topR, topG, topB, 1.0F).endVertex();
        builder.vertex(matrix, size, yBottom, size).color(bottomR, bottomG, bottomB, 1.0F).endVertex();

        builder.vertex(matrix, -size, yTop, -size).color(topR, topG, topB, 1.0F).endVertex();
        builder.vertex(matrix, -size, yTop, size).color(topR, topG, topB, 1.0F).endVertex();
        builder.vertex(matrix, size, yTop, size).color(topR, topG, topB, 1.0F).endVertex();
        builder.vertex(matrix, size, yTop, -size).color(topR, topG, topB, 1.0F).endVertex();

        BufferUploader.drawWithShader(builder.end());
    }

    private static void renderStars(int ticks, float partialTick, @NotNull PoseStack poseStack) {
        Matrix4f matrix = poseStack.last().pose();

        float time = (ticks + partialTick) * 0.00015F;
        float twinkleBase = 0.75F + 0.25F * Mth.sin((ticks + partialTick) * 0.03F);

        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder builder = tesselator.getBuilder();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

        for (Star star : STARS) {
            float angle = star.angle + time * star.speed;

            float cos = Mth.cos(angle);
            float sin = Mth.sin(angle);

            float x = star.x * cos - star.z * sin;
            float z = star.x * sin + star.z * cos;
            float y = star.y;

            float size = star.size;
            float brightness = star.brightness * twinkleBase;

            float r = 0.70F * brightness;
            float g = 0.90F * brightness;
            float b = 1.00F * brightness;
            float a = 1.00F;

            float len = Mth.sqrt(x * x + y * y + z * z);

            if (len <= 0.0001F) {
                continue;
            }

            float dirX = x / len;
            float dirY = y / len;
            float dirZ = z / len;

            float refX = 0.0F;
            float refY = 1.0F;
            float refZ = 0.0F;

            if (Math.abs(dirY) > 0.95F) {
                refX = 0.0F;
                refY = 0.0F;
                refZ = 1.0F;
            }

            float rightX = refY * dirZ - refZ * dirY;
            float rightY = refZ * dirX - refX * dirZ;
            float rightZ = refX * dirY - refY * dirX;

            float rightLen = Mth.sqrt(rightX * rightX + rightY * rightY + rightZ * rightZ);

            if (rightLen <= 0.0001F) {
                continue;
            }

            rightX /= rightLen;
            rightY /= rightLen;
            rightZ /= rightLen;

            float upX = dirY * rightZ - dirZ * rightY;
            float upY = dirZ * rightX - dirX * rightZ;
            float upZ = dirX * rightY - dirY * rightX;

            float x1 = x - rightX * size - upX * size;
            float y1 = y - rightY * size - upY * size;
            float z1 = z - rightZ * size - upZ * size;

            float x2 = x - rightX * size + upX * size;
            float y2 = y - rightY * size + upY * size;
            float z2 = z - rightZ * size + upZ * size;

            float x3 = x + rightX * size + upX * size;
            float y3 = y + rightY * size + upY * size;
            float z3 = z + rightZ * size + upZ * size;

            float x4 = x + rightX * size - upX * size;
            float y4 = y + rightY * size - upY * size;
            float z4 = z + rightZ * size - upZ * size;

            builder.vertex(matrix, x1, y1, z1).color(r, g, b, a).endVertex();
            builder.vertex(matrix, x2, y2, z2).color(r, g, b, a).endVertex();
            builder.vertex(matrix, x3, y3, z3).color(r, g, b, a).endVertex();
            builder.vertex(matrix, x4, y4, z4).color(r, g, b, a).endVertex();
        }

        BufferUploader.drawWithShader(builder.end());

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private static @NotNull Star[] createStars() {
        RandomSource random = RandomSource.create(114514L);
        Star[] stars = new Star[STAR_COUNT];

        for (int i = 0; i < STAR_COUNT; i++) {
            double theta = random.nextDouble() * Math.PI * 2.0D;

            float radius = 95.0F;

            float minHeightFactor = -0.80F;
            float maxHeightFactor = 1.00F;
            float heightFactor = minHeightFactor + random.nextFloat() * (maxHeightFactor - minHeightFactor);

            float horizontalFactor = Mth.sqrt(1.0F - heightFactor * heightFactor);

            float x = (float) (Math.cos(theta) * horizontalFactor * radius);
            float z = (float) (Math.sin(theta) * horizontalFactor * radius);
            float y = heightFactor * radius + 8.0F;

            float size = 0.12F + random.nextFloat() * 0.22F;
            float brightness = 0.55F + random.nextFloat() * 0.45F;
            float angle = random.nextFloat() * Mth.TWO_PI;
            float speed = 0.4F + random.nextFloat() * 0.8F;

            stars[i] = new Star(x, y, z, size, brightness, angle, speed);
        }

        return stars;
    }

    private record Star(
            float x,
            float y,
            float z,
            float size,
            float brightness,
            float angle,
            float speed
    ) {
    }
}
