package com.antatis.borderzero.client;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.registry.ModEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
        modid = BorderZero.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE,
        value = Dist.CLIENT
)
public class BlackWhiteningClientEvents {
    private static final ResourceLocation DESATURATE_SHADER = new ResourceLocation("shaders/post/desaturate.json");
    private static boolean shaderLoaded;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.gameRenderer == null) {
            return;
        }

        boolean hasEffect = minecraft.player.hasEffect(ModEffects.BLACK_WHITENING.get());

        if (hasEffect && !shaderLoaded) {
            minecraft.gameRenderer.loadEffect(DESATURATE_SHADER);
            shaderLoaded = true;
        } else if (!hasEffect && shaderLoaded) {
            minecraft.gameRenderer.shutdownEffect();
            shaderLoaded = false;
        }
    }
}
