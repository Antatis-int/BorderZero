package com.antatis.borderzero.client;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.network.ModNetworking;
import com.antatis.borderzero.registry.ModItems;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = BorderZero.MOD_ID, value = Dist.CLIENT)
public final class ShoulderMountedIronLauncherKeyHandler {
    public static final KeyMapping OPEN_AMMO_MENU = new KeyMapping(
            "key.border_zero.open_shoulder_mounted_iron_launcher",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_TAB,
            "key.categories.border_zero"
    );

    private ShoulderMountedIronLauncherKeyHandler() {
    }

    @SubscribeEvent
    public static void onClientTick(@NotNull TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.screen != null) {
            drainClicks();
            return;
        }

        while (OPEN_AMMO_MENU.consumeClick()) {
            if (minecraft.player.getMainHandItem().is(ModItems.SHOULDER_MOUNTED_IRON_LAUNCHER.get())) {
                ModNetworking.sendOpenShoulderMountedIronLauncher(InteractionHand.MAIN_HAND);
            } else if (minecraft.player.getOffhandItem().is(ModItems.SHOULDER_MOUNTED_IRON_LAUNCHER.get())) {
                ModNetworking.sendOpenShoulderMountedIronLauncher(InteractionHand.OFF_HAND);
            }
        }
    }

    private static void drainClicks() {
        while (OPEN_AMMO_MENU.consumeClick()) {
            // Discard buffered clicks while another screen owns keyboard focus.
        }
    }
}
