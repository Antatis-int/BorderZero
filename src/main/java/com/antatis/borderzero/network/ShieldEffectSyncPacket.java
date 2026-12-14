package com.antatis.borderzero.network;

import com.antatis.borderzero.client.ShieldEffectSyncClient;
import io.netty.handler.codec.DecoderException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public record ShieldEffectSyncPacket(boolean active, List<MobEffectInstance> effects) {
    public ShieldEffectSyncPacket {
        effects = effects.stream().map(MobEffectInstance::new).toList();
    }

    public static void encode(@NotNull ShieldEffectSyncPacket packet, @NotNull FriendlyByteBuf buffer) {
        buffer.writeBoolean(packet.active());
        buffer.writeVarInt(packet.effects().size());
        for (MobEffectInstance effect : packet.effects()) {
            buffer.writeNbt(effect.save(new CompoundTag()));
        }
    }

    public static @NotNull ShieldEffectSyncPacket decode(@NotNull FriendlyByteBuf buffer) {
        boolean active = buffer.readBoolean();
        int size = buffer.readVarInt();
        if (size < 0 || size > 1024) {
            throw new DecoderException("Invalid shield effect snapshot size: " + size);
        }

        List<MobEffectInstance> effects = new ArrayList<>(size);
        for (int index = 0; index < size; index++) {
            CompoundTag tag = buffer.readNbt();
            MobEffectInstance effect = tag == null ? null : MobEffectInstance.load(tag);
            if (effect == null) {
                throw new DecoderException("Invalid effect in shield snapshot");
            }
            effects.add(effect);
        }
        return new ShieldEffectSyncPacket(active, effects);
    }

    public static void handle(
            @NotNull ShieldEffectSyncPacket packet, @NotNull Supplier<NetworkEvent.Context> contextSupplier
    ) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                ShieldEffectSyncClient.applySnapshot(packet.active(), packet.effects())
        ));
        context.setPacketHandled(true);
    }
}
