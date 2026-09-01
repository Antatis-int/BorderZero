package com.antatis.borderzero.client;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.registry.ModEffects;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

import org.jetbrains.annotations.NotNull;
@EventBusSubscriber(
        modid = BorderZero.MOD_ID,
        value = Dist.CLIENT
)
public class BlackWhiteningClientEvents {
    private static final ResourceLocation DESATURATE_SHADER = ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID, "shaders/post/black_whitening.json");
    private static CameraType lastCameraType = CameraType.FIRST_PERSON;
    private static boolean blackWhiteningLoaded;

    @SubscribeEvent
    public static void onClientTick(@NotNull ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.gameRenderer == null) {
            lastCameraType = CameraType.FIRST_PERSON;
            blackWhiteningLoaded = false;
            return;
        }

        CameraType cameraType = minecraft.options.getCameraType();
        boolean hasBlackWhitening = ModEffects.hasBlackWhitening(minecraft.player);

        if (hasBlackWhitening && (!cameraType.equals(lastCameraType) || !blackWhiteningLoaded || minecraft.gameRenderer.currentEffect() == null)) {
            minecraft.gameRenderer.loadEffect(DESATURATE_SHADER);
            blackWhiteningLoaded = true;
        } else if (!hasBlackWhitening && blackWhiteningLoaded) {
            minecraft.gameRenderer.shutdownEffect();
            blackWhiteningLoaded = false;
        }

        lastCameraType = cameraType;
    }

    @SubscribeEvent
    public static void onRenderLevelStage(@NotNull RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.gameRenderer == null || minecraft.options.getCameraType().isFirstPerson()) {
            return;
        }

        if (ModEffects.hasBlackWhitening(minecraft.player)) {
            minecraft.gameRenderer.loadEffect(DESATURATE_SHADER);
            blackWhiteningLoaded = true;
        }
    }
}


