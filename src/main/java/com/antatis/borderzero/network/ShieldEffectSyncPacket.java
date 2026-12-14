package com.antatis.borderzero.network;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.client.ShieldEffectSyncClient;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public record ShieldEffectSyncPacket(boolean active, List<MobEffectInstance> effects) implements CustomPacketPayload {
    public static final Type<ShieldEffectSyncPacket> TYPE = new Type<>(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID, "shield_effect_sync")
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, ShieldEffectSyncPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, ShieldEffectSyncPacket::active,
            ByteBufCodecs.collection(ArrayList::new, MobEffectInstance.STREAM_CODEC), ShieldEffectSyncPacket::effects,
            ShieldEffectSyncPacket::new
    );

    public ShieldEffectSyncPacket {
        effects = List.copyOf(effects);
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(@NotNull ShieldEffectSyncPacket packet, @NotNull IPayloadContext context) {
        context.enqueueWork(() -> ShieldEffectSyncClient.applySnapshot(packet.active(), packet.effects()));
    }
}
