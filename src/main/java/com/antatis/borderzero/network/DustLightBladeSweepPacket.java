package com.antatis.borderzero.network;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.debug.StarParticleTrace;
import com.antatis.borderzero.event.DustLightBladeSweepHandler;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record DustLightBladeSweepPacket() implements CustomPacketPayload {
    public static final Type<DustLightBladeSweepPacket> TYPE = new Type<>(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID, "dust_light_blade_sweep")
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, DustLightBladeSweepPacket> STREAM_CODEC =
            StreamCodec.unit(new DustLightBladeSweepPacket());

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(@NotNull DustLightBladeSweepPacket packet, @NotNull IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                StarParticleTrace.logServerEvent(
                        "left_click_packet_received",
                        "player=" + player.getUUID()
                );
                DustLightBladeSweepHandler.handleEmptySweep(player);
            }
        });
    }
}
