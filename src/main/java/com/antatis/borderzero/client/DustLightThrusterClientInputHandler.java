package com.antatis.borderzero.client;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.item.DustLightThrusterItem;
import com.antatis.borderzero.registry.ModItems;
import com.antatis.borderzero.network.ModNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import top.theillusivec4.curios.api.CuriosApi;

import org.jetbrains.annotations.NotNull;
@EventBusSubscriber(modid = BorderZero.MOD_ID, value = Dist.CLIENT)
public final class DustLightThrusterClientInputHandler {
    private static boolean lastJumpDown;
    private static boolean hasSentInitialState;

    private DustLightThrusterClientInputHandler() {
    }

    @SubscribeEvent
    public static void onClientTick(@NotNull ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) {
            lastJumpDown = false;
            hasSentInitialState = false;
            return;
        }

        boolean jumpDown = minecraft.options.keyJump.isDown();
        if (!hasSentInitialState || jumpDown != lastJumpDown) {
            ModNetworking.sendDustLightThrusterInput(jumpDown);
            lastJumpDown = jumpDown;
            hasSentInitialState = true;
        }

        if (jumpDown) {
            boostLocalPlayerIfActive(minecraft.player);
        }
    }

    private static void boostLocalPlayerIfActive(@NotNull LocalPlayer player) {
        if (player.isSpectator() || !player.isFallFlying()) {
            return;
        }

        CuriosApi.getCuriosInventory(player).ifPresent(handler -> handler.findFirstCurio(ModItems.DUST_LIGHT_THRUSTER.get())
                .map(slotResult -> slotResult.stack())
                .filter(stack -> canClientBoost(player, stack))
                .ifPresent(stack -> DustLightThrusterItem.applyBoost(player)));
    }

    private static boolean canClientBoost(@NotNull LocalPlayer player, @NotNull ItemStack stack) {
        return !stack.isEmpty() && DustLightThrusterItem.hasFuelForBoost(player, stack);
    }
}


