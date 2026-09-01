package com.antatis.borderzero.registry;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.client.PrototypeShieldProjectorHudOverlay;
import com.antatis.borderzero.client.ShoulderMountedIronLauncherKeyHandler;
import com.antatis.borderzero.client.screen.ShoulderMountedIronLauncherScreen;
import com.antatis.borderzero.client.particle.ShiningStarParticle;
import com.antatis.borderzero.client.EternalStarrySkyEffects;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;

import org.jetbrains.annotations.NotNull;
@EventBusSubscriber(
        modid = BorderZero.MOD_ID,
        value = Dist.CLIENT
)
public final class ModClientEvents {

    private ModClientEvents() {
    }

    @SubscribeEvent
    public static void registerDimensionSpecialEffects(@NotNull RegisterDimensionSpecialEffectsEvent event) {
        event.register(
                ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID, "eternal_shining_star_plains"),
                new EternalStarrySkyEffects()
        );
    }

    @SubscribeEvent
    public static void registerParticleProviders(@NotNull RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.SHINING_STAR_PARTICLE.get(), ShiningStarParticle.Provider::new);
    }

    @SubscribeEvent
    public static void registerGuiOverlays(@NotNull RegisterGuiLayersEvent event) {
        event.registerAboveAll(
                ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID, "prototype_shield_projector"),
                PrototypeShieldProjectorHudOverlay.OVERLAY
        );
    }

    @SubscribeEvent
    public static void registerKeyMappings(@NotNull RegisterKeyMappingsEvent event) {
        event.register(ShoulderMountedIronLauncherKeyHandler.OPEN_AMMO_MENU);
    }

    @SubscribeEvent
    public static void registerMenuScreens(@NotNull RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.SHOULDER_MOUNTED_IRON_LAUNCHER.get(), ShoulderMountedIronLauncherScreen::new);
    }
}


