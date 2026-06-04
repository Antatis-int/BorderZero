package com.antatis.borderzero.network;

import com.antatis.borderzero.shield.LyraPrototypeShieldStatus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

import org.jetbrains.annotations.NotNull;
public record LyraShieldSyncPacket(boolean enabled, float shieldValue, long depletedUntil) {

    public static void encode(@NotNull LyraShieldSyncPacket packet, @NotNull FriendlyByteBuf buffer) {
        buffer.writeBoolean(packet.enabled());
        buffer.writeFloat(packet.shieldValue());
        buffer.writeLong(packet.depletedUntil());
    }

    public static @NotNull LyraShieldSyncPacket decode(@NotNull FriendlyByteBuf buffer) {
        return new LyraShieldSyncPacket(buffer.readBoolean(), buffer.readFloat(), buffer.readLong());
    }

    public static void handle(@NotNull LyraShieldSyncPacket packet, @NotNull Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                LyraPrototypeShieldStatus.setClientState(
                        packet.enabled(),
                        packet.shieldValue(),
                        packet.depletedUntil()
                )
        ));
        context.setPacketHandled(true);
    }
}
