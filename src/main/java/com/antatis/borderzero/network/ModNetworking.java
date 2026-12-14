package com.antatis.borderzero.network;

import com.antatis.borderzero.BorderZero;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import org.jetbrains.annotations.NotNull;
import java.util.List;

public final class ModNetworking {
    private static final String PROTOCOL_VERSION = "4";
    private static int packetId = 0;

    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private ModNetworking() {
    }

    public static void register() {
        CHANNEL.messageBuilder(DustLightThrusterInputPacket.class, nextPacketId(), NetworkDirection.PLAY_TO_SERVER)
                .encoder(DustLightThrusterInputPacket::encode)
                .decoder(DustLightThrusterInputPacket::decode)
                .consumerMainThread(DustLightThrusterInputPacket::handle)
                .add();
        CHANNEL.messageBuilder(OpenShoulderMountedIronLauncherPacket.class, nextPacketId(), NetworkDirection.PLAY_TO_SERVER)
                .encoder(OpenShoulderMountedIronLauncherPacket::encode)
                .decoder(OpenShoulderMountedIronLauncherPacket::decode)
                .consumerMainThread(OpenShoulderMountedIronLauncherPacket::handle)
                .add();
        CHANNEL.messageBuilder(LyraShieldSyncPacket.class, nextPacketId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(LyraShieldSyncPacket::encode)
                .decoder(LyraShieldSyncPacket::decode)
                .consumerMainThread(LyraShieldSyncPacket::handle)
                .add();
        CHANNEL.messageBuilder(NanoRiftHealthHudSyncPacket.class, nextPacketId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(NanoRiftHealthHudSyncPacket::encode)
                .decoder(NanoRiftHealthHudSyncPacket::decode)
                .consumerMainThread(NanoRiftHealthHudSyncPacket::handle)
                .add();
        CHANNEL.messageBuilder(NanoShieldSyncPacket.class, nextPacketId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(NanoShieldSyncPacket::encode)
                .decoder(NanoShieldSyncPacket::decode)
                .consumerMainThread(NanoShieldSyncPacket::handle)
                .add();
        CHANNEL.messageBuilder(DustLightBladeSweepPacket.class, nextPacketId(), NetworkDirection.PLAY_TO_SERVER)
                .encoder(DustLightBladeSweepPacket::encode)
                .decoder(DustLightBladeSweepPacket::decode)
                .consumerMainThread(DustLightBladeSweepPacket::handle)
                .add();
        CHANNEL.messageBuilder(ShieldEffectSyncPacket.class, nextPacketId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(ShieldEffectSyncPacket::encode)
                .decoder(ShieldEffectSyncPacket::decode)
                .consumerMainThread(ShieldEffectSyncPacket::handle)
                .add();
    }

    public static void sendDustLightThrusterInput(boolean jumpDown) {
        CHANNEL.sendToServer(new DustLightThrusterInputPacket(jumpDown));
    }

    public static void sendOpenShoulderMountedIronLauncher(@NotNull net.minecraft.world.InteractionHand hand) {
        CHANNEL.sendToServer(new OpenShoulderMountedIronLauncherPacket(hand));
    }

    public static void sendLyraShieldSync(@NotNull ServerPlayer player, boolean enabled, float shieldValue, long depletedUntil) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new LyraShieldSyncPacket(enabled, shieldValue, depletedUntil));
    }

    public static void sendNanoRiftHealthHudSync(@NotNull ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new NanoRiftHealthHudSyncPacket(player.getHealth()));
    }

    public static void sendNanoShieldSync(@NotNull ServerPlayer player, boolean enabled, float shieldValue, long depletedUntil) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new NanoShieldSyncPacket(enabled, shieldValue, depletedUntil));
    }

    public static void sendDustLightBladeSweep() {
        CHANNEL.sendToServer(new DustLightBladeSweepPacket());
    }

    public static void sendShieldEffectSync(
            @NotNull ServerPlayer player, boolean active, @NotNull List<MobEffectInstance> effects
    ) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new ShieldEffectSyncPacket(active, effects));
    }

    private static int nextPacketId() {
        return packetId++;
    }
}
