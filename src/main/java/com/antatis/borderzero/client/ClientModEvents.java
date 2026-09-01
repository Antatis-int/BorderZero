package com.antatis.borderzero.client;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.client.renderer.ChargedShiningCrystalArrowRenderer;
import com.antatis.borderzero.client.renderer.MicroVesparStarRenderer;
import com.antatis.borderzero.client.renderer.ShiningCrystalArrowRenderer;
import com.antatis.borderzero.registry.ModEntities;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;

import org.jetbrains.annotations.NotNull;
@EventBusSubscriber(
        modid = BorderZero.MOD_ID,
        value = Dist.CLIENT
)
public class ClientModEvents {

    @SubscribeEvent
    public static void registerRenderers(@NotNull EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(
                ModEntities.MICRO_VESPAR_STAR.get(),
                MicroVesparStarRenderer::new
        );
        event.registerEntityRenderer(
                ModEntities.SHINING_CRYSTAL_ARROW.get(),
                ShiningCrystalArrowRenderer::new
        );
        event.registerEntityRenderer(
                ModEntities.CHARGED_SHINING_CRYSTAL_ARROW.get(),
                ChargedShiningCrystalArrowRenderer::new
        );
        event.registerEntityRenderer(
                ModEntities.NORTHERN_STAR_BEAM_ARROW.get(),
                NoopRenderer::new
        );
    }
}


