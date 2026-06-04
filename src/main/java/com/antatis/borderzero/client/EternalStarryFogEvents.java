package com.antatis.borderzero.client;

import com.antatis.borderzero.BorderZero;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import org.jetbrains.annotations.NotNull;
@Mod.EventBusSubscriber(
        modid = BorderZero.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE,
        value = Dist.CLIENT
)
public class EternalStarryFogEvents {

    private static final ResourceLocation ETERNAL_SHINING_STAR_PLAINS =
            ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID, "eternal_shining_star_plains");

    private static final float UNDERWATER_FOG_RED = 37.0F / 255.0F;
    private static final float UNDERWATER_FOG_GREEN = 187.0F / 255.0F;
    private static final float UNDERWATER_FOG_BLUE = 230.0F / 255.0F;

    @SubscribeEvent
    public static void onComputeFogColor(@NotNull ViewportEvent.ComputeFogColor event) {
        if (!(event.getCamera().getEntity().level() instanceof ClientLevel level)) {
            return;
        }

        if (!level.dimension().location().equals(ETERNAL_SHINING_STAR_PLAINS)) {
            return;
        }


        if (event.getCamera().getFluidInCamera() == FogType.WATER) {
            event.setRed(UNDERWATER_FOG_RED);
            event.setGreen(UNDERWATER_FOG_GREEN);
            event.setBlue(UNDERWATER_FOG_BLUE);
            return;
        }

        event.setRed(0.0F);
        event.setGreen(0.0F);
        event.setBlue(0.0F);
    }
}