package com.antatis.borderzero.network;

import com.antatis.borderzero.event.DustLightBladeSweepHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public record DustLightBladeSweepPacket() {
    public static void encode(@NotNull DustLightBladeSweepPacket packet, @NotNull FriendlyByteBuf buffer) {
        // This packet intentionally carries no data; the server revalidates the player state.
    }

    public static @NotNull DustLightBladeSweepPacket decode(@NotNull FriendlyByteBuf buffer) {
        return new DustLightBladeSweepPacket();
    }

    public static void handle(@NotNull DustLightBladeSweepPacket packet,
                              @NotNull Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                DustLightBladeSweepHandler.handleEmptySweep(player);
            }
        });
        context.setPacketHandled(true);
    }
}
