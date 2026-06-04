package com.antatis.borderzero.network;

import com.antatis.borderzero.item.DustLightThrusterItem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

import org.jetbrains.annotations.NotNull;
public record DustLightThrusterInputPacket(boolean jumpDown) {

    public static void encode(@NotNull DustLightThrusterInputPacket packet, @NotNull FriendlyByteBuf buffer) {
        buffer.writeBoolean(packet.jumpDown());
    }

    public static @NotNull DustLightThrusterInputPacket decode(@NotNull FriendlyByteBuf buffer) {
        return new DustLightThrusterInputPacket(buffer.readBoolean());
    }

    public static void handle(@NotNull DustLightThrusterInputPacket packet, @NotNull Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                DustLightThrusterItem.setJumpDown(player, packet.jumpDown());
            }
        });
        context.setPacketHandled(true);
    }
}
