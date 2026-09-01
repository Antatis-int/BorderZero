package com.antatis.borderzero.network;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.shield.NanoShieldStatus;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record NanoShieldSyncPacket(boolean enabled, float shieldValue, long depletedUntil) implements CustomPacketPayload {
    public static final Type<NanoShieldSyncPacket> TYPE = new Type<>(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID, "nano_shield_sync")
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, NanoShieldSyncPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, NanoShieldSyncPacket::enabled,
            ByteBufCodecs.FLOAT, NanoShieldSyncPacket::shieldValue,
            ByteBufCodecs.VAR_LONG, NanoShieldSyncPacket::depletedUntil,
            NanoShieldSyncPacket::new
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(@NotNull NanoShieldSyncPacket packet, @NotNull IPayloadContext context) {
        context.enqueueWork(() ->
                NanoShieldStatus.setClientState(
                        packet.enabled(),
                        packet.shieldValue(),
                        packet.depletedUntil()
                )
        );
    }
}

