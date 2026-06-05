package com.antatis.borderzero.network;

import com.antatis.borderzero.item.ShoulderMountedIronLauncherItem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public record OpenShoulderMountedIronLauncherPacket(InteractionHand hand) {
    public static void encode(@NotNull OpenShoulderMountedIronLauncherPacket packet, @NotNull FriendlyByteBuf buffer) {
        buffer.writeEnum(packet.hand());
    }

    public static @NotNull OpenShoulderMountedIronLauncherPacket decode(@NotNull FriendlyByteBuf buffer) {
        return new OpenShoulderMountedIronLauncherPacket(buffer.readEnum(InteractionHand.class));
    }

    public static void handle(@NotNull OpenShoulderMountedIronLauncherPacket packet, @NotNull Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) {
                return;
            }

            ItemStack stack = player.getItemInHand(packet.hand());
            if (stack.getItem() instanceof ShoulderMountedIronLauncherItem) {
                ShoulderMountedIronLauncherItem.openMenu(player, packet.hand());
            }
        });
        context.setPacketHandled(true);
    }
}
