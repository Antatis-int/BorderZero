package com.antatis.borderzero.registry;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.client.PrototypeShieldProjectorHudOverlay;
import com.antatis.borderzero.client.ShoulderMountedIronLauncherKeyHandler;
import com.antatis.borderzero.client.screen.ShoulderMountedIronLauncherScreen;
import com.antatis.borderzero.client.particle.ShiningStarParticle;
import com.antatis.borderzero.client.EternalStarrySkyEffects;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.client.gui.screens.MenuScreens;

import org.jetbrains.annotations.NotNull;
@Mod.EventBusSubscriber(
        modid = BorderZero.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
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
        event.registerSpriteSet(ModParticles.STARLIGHT_PARTICLE.get(), ShiningStarParticle.Provider::new);
        event.registerSpriteSet(ModParticles.DUST_LIGHT_BLADE_PARTICLE.get(), ShiningStarParticle.DirectedProvider::new);
    }

    @SubscribeEvent
    public static void registerGuiOverlays(@NotNull RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("prototype_shield_projector", PrototypeShieldProjectorHudOverlay.OVERLAY);
    }

    @SubscribeEvent
    public static void registerKeyMappings(@NotNull RegisterKeyMappingsEvent event) {
        event.register(ShoulderMountedIronLauncherKeyHandler.OPEN_AMMO_MENU);
    }

    @SubscribeEvent
    public static void onClientSetup(@NotNull FMLClientSetupEvent event) {
        event.enqueueWork(() -> MenuScreens.register(
                ModMenuTypes.SHOULDER_MOUNTED_IRON_LAUNCHER.get(),
                ShoulderMountedIronLauncherScreen::new
        ));
    }
}
