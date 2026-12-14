package com.antatis.borderzero.network;

import com.antatis.borderzero.shield.NanoShieldStatus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public record NanoShieldSyncPacket(boolean enabled, float shieldValue, long depletedUntil) {
    public static void encode(@NotNull NanoShieldSyncPacket packet, @NotNull FriendlyByteBuf buffer) {
        buffer.writeBoolean(packet.enabled());
        buffer.writeFloat(packet.shieldValue());
        buffer.writeLong(packet.depletedUntil());
    }

    public static @NotNull NanoShieldSyncPacket decode(@NotNull FriendlyByteBuf buffer) {
        return new NanoShieldSyncPacket(buffer.readBoolean(), buffer.readFloat(), buffer.readLong());
    }

    public static void handle(@NotNull NanoShieldSyncPacket packet, @NotNull Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                        NanoShieldStatus.setClientState(
                                packet.enabled(),
                                packet.shieldValue(),
                                packet.depletedUntil()
                        )
                )
        );
        context.setPacketHandled(true);
    }
}

