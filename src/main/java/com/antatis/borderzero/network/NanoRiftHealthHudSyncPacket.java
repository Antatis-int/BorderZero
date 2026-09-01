package com.antatis.borderzero.network;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.client.NanoRiftHealthHudSyncClient;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record NanoRiftHealthHudSyncPacket(float health) implements CustomPacketPayload {
    public static final Type<NanoRiftHealthHudSyncPacket> TYPE = new Type<>(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID, "nano_rift_health_hud_sync")
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, NanoRiftHealthHudSyncPacket> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.FLOAT, NanoRiftHealthHudSyncPacket::health, NanoRiftHealthHudSyncPacket::new);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(@NotNull NanoRiftHealthHudSyncPacket packet, @NotNull IPayloadContext context) {
        context.enqueueWork(() -> NanoRiftHealthHudSyncClient.refresh(packet.health()));
    }
}

