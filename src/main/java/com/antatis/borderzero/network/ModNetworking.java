package com.antatis.borderzero.network;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.jetbrains.annotations.NotNull;

public final class ModNetworking {
    private static final String PROTOCOL_VERSION = "3";

    private ModNetworking() {
    }

    public static void register(@NotNull RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);
        registrar.playToServer(DustLightThrusterInputPacket.TYPE, DustLightThrusterInputPacket.STREAM_CODEC, DustLightThrusterInputPacket::handle);
        registrar.playToServer(OpenShoulderMountedIronLauncherPacket.TYPE, OpenShoulderMountedIronLauncherPacket.STREAM_CODEC, OpenShoulderMountedIronLauncherPacket::handle);
        registrar.playToClient(LyraShieldSyncPacket.TYPE, LyraShieldSyncPacket.STREAM_CODEC, LyraShieldSyncPacket::handle);
        registrar.playToClient(NanoRiftHealthHudSyncPacket.TYPE, NanoRiftHealthHudSyncPacket.STREAM_CODEC, NanoRiftHealthHudSyncPacket::handle);
        registrar.playToClient(NanoShieldSyncPacket.TYPE, NanoShieldSyncPacket.STREAM_CODEC, NanoShieldSyncPacket::handle);
    }

    public static void sendDustLightThrusterInput(boolean jumpDown) {
        PacketDistributor.sendToServer(new DustLightThrusterInputPacket(jumpDown));
    }

    public static void sendOpenShoulderMountedIronLauncher(@NotNull InteractionHand hand) {
        PacketDistributor.sendToServer(new OpenShoulderMountedIronLauncherPacket(hand));
    }

    public static void sendLyraShieldSync(@NotNull ServerPlayer player, boolean enabled, float shieldValue, long depletedUntil) {
        PacketDistributor.sendToPlayer(player, new LyraShieldSyncPacket(enabled, shieldValue, depletedUntil));
    }

    public static void sendNanoRiftHealthHudSync(@NotNull ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new NanoRiftHealthHudSyncPacket(player.getHealth()));
    }

    public static void sendNanoShieldSync(@NotNull ServerPlayer player, boolean enabled, float shieldValue, long depletedUntil) {
        PacketDistributor.sendToPlayer(player, new NanoShieldSyncPacket(enabled, shieldValue, depletedUntil));
    }
}

