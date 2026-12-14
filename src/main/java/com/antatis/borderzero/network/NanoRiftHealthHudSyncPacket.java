package com.antatis.borderzero.network;

import com.antatis.borderzero.client.NanoRiftHealthHudSyncClient;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public record NanoRiftHealthHudSyncPacket(float health) {
    public static void encode(@NotNull NanoRiftHealthHudSyncPacket packet, @NotNull FriendlyByteBuf buffer) {
        buffer.writeFloat(packet.health());
    }

    public static @NotNull NanoRiftHealthHudSyncPacket decode(@NotNull FriendlyByteBuf buffer) {
        return new NanoRiftHealthHudSyncPacket(buffer.readFloat());
    }

    public static void handle(@NotNull NanoRiftHealthHudSyncPacket packet, @NotNull Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                NanoRiftHealthHudSyncClient.refresh(packet.health())
        ));
        context.setPacketHandled(true);
    }
}

