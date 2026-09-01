package com.antatis.borderzero.network;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.item.ShoulderMountedIronLauncherItem;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record OpenShoulderMountedIronLauncherPacket(InteractionHand hand) implements CustomPacketPayload {
    public static final Type<OpenShoulderMountedIronLauncherPacket> TYPE = new Type<>(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID, "open_shoulder_mounted_iron_launcher")
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenShoulderMountedIronLauncherPacket> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT,
                    OpenShoulderMountedIronLauncherPacket::handId,
                    OpenShoulderMountedIronLauncherPacket::fromHandId
            );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(@NotNull OpenShoulderMountedIronLauncherPacket packet, @NotNull IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }

            ItemStack stack = player.getItemInHand(packet.hand());
            if (stack.getItem() instanceof ShoulderMountedIronLauncherItem) {
                ShoulderMountedIronLauncherItem.openMenu(player, packet.hand());
            }
        });
    }

    private int handId() {
        return this.hand.ordinal();
    }

    private static @NotNull OpenShoulderMountedIronLauncherPacket fromHandId(int handId) {
        InteractionHand[] hands = InteractionHand.values();
        int index = Math.max(0, Math.min(handId, hands.length - 1));
        return new OpenShoulderMountedIronLauncherPacket(hands[index]);
    }
}

