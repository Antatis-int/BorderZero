package com.antatis.borderzero.network;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.shield.LyraPrototypeShieldStatus;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import org.jetbrains.annotations.NotNull;

public record LyraShieldSyncPacket(boolean enabled, float shieldValue, long depletedUntil) implements CustomPacketPayload {
    public static final Type<LyraShieldSyncPacket> TYPE = new Type<>(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID, "lyra_shield_sync")
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, LyraShieldSyncPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, LyraShieldSyncPacket::enabled,
            ByteBufCodecs.FLOAT, LyraShieldSyncPacket::shieldValue,
            ByteBufCodecs.VAR_LONG, LyraShieldSyncPacket::depletedUntil,
            LyraShieldSyncPacket::new
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(@NotNull LyraShieldSyncPacket packet, @NotNull IPayloadContext context) {
        context.enqueueWork(() ->
                LyraPrototypeShieldStatus.setClientState(
                        packet.enabled(),
                        packet.shieldValue(),
                        packet.depletedUntil()
                )
        );
    }
}

