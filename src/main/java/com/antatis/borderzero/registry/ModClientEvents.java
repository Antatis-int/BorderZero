package com.antatis.borderzero.registry;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.client.PrototypeShieldProjectorHudOverlay;
import com.antatis.borderzero.client.ShoulderMountedIronLauncherKeyHandler;
import com.antatis.borderzero.client.screen.ShoulderMountedIronLauncherScreen;
import com.antatis.borderzero.client.particle.ShiningStarParticle;
import com.antatis.borderzero.client.EternalStarrySkyEffects;
import com.antatis.borderzero.debug.StarParticleTrace;
import com.antatis.borderzero.event.DustLightBladeSweepHandler;
import com.antatis.borderzero.network.ModNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.InputEvent;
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
        event.registerSpriteSet(ModParticles.STARLIGHT_PARTICLE.get(), ShiningStarParticle.Provider::new);
        event.registerSpriteSet(ModParticles.DUST_LIGHT_BLADE_PARTICLE.get(), ShiningStarParticle.DirectedProvider::new);
    }

    @SubscribeEvent
    public static void handleDustLightBladeLeftClick(@NotNull InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isAttack()) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null
                || !minecraft.player.getMainHandItem().is(ModItems.DUST_LIGHT_BLADE.get())
                || minecraft.player.getAttackStrengthScale(0.5F) < 1.0F
                || DustLightBladeSweepHandler.isFallingForSweep(minecraft.player)
                || minecraft.hitResult == null
                || minecraft.hitResult.getType() == HitResult.Type.ENTITY) {
            return;
        }

        StarParticleTrace.logClientEvent(
                "left_click_empty_sweep_send",
                "player=" + minecraft.player.getUUID()
                        + " attackStrength=" + minecraft.player.getAttackStrengthScale(0.5F)
                        + " hitType=" + minecraft.hitResult.getType()
        );
        ModNetworking.sendDustLightBladeSweep();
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


