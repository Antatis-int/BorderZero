package com.antatis.borderzero.client;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.event.DustLightBladeSweepHandler;
import com.antatis.borderzero.network.ModNetworking;
import com.antatis.borderzero.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.NotNull;

@Mod.EventBusSubscriber(modid = BorderZero.MOD_ID, value = Dist.CLIENT)
public final class DustLightBladeSweepClientHandler {
    private DustLightBladeSweepClientHandler() {
    }

    @SubscribeEvent
    public static void handleDustLightBladeLeftClick(@NotNull InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isAttack()) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null
                || !minecraft.player.getMainHandItem().is(ModItems.DUST_LIGHT_BLADE.get())
                || DustLightBladeSweepHandler.isFallingForSweep(minecraft.player)
                || minecraft.player.getAttackStrengthScale(0.5F) < 1.0F
                || minecraft.hitResult == null
                || minecraft.hitResult.getType() == HitResult.Type.ENTITY) {
            return;
        }

        ModNetworking.sendDustLightBladeSweep();
    }
}
