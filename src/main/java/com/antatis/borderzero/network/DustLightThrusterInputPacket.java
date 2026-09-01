package com.antatis.borderzero.network;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.item.DustLightThrusterItem;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import org.jetbrains.annotations.NotNull;

public record DustLightThrusterInputPacket(boolean jumpDown) implements CustomPacketPayload {
    public static final Type<DustLightThrusterInputPacket> TYPE = new Type<>(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID, "dust_light_thruster_input")
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, DustLightThrusterInputPacket> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.BOOL, DustLightThrusterInputPacket::jumpDown, DustLightThrusterInputPacket::new);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(@NotNull DustLightThrusterInputPacket packet, @NotNull IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                DustLightThrusterItem.setJumpDown(player, packet.jumpDown());
            }
        });
    }
}

