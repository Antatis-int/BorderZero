package com.antatis.borderzero.event;

import com.antatis.borderzero.item.PrototypeShieldProjectorItem;
import com.antatis.borderzero.shield.ShieldEffectSyncHelper;
import com.antatis.borderzero.shield.ShieldEffectSyncState;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import top.theillusivec4.curios.api.CuriosApi;

import org.jetbrains.annotations.NotNull;

public class ShieldEffectSyncHandler {
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onPlayerTick(@NotNull PlayerTickEvent.Post event) {
        if (event.getEntity().level().isClientSide) {
            return;
        }

        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        boolean projectorActive = CuriosApi.getCuriosInventory(player)
                .flatMap(handler -> handler.findFirstCurio(
                        stack -> stack.getItem() instanceof PrototypeShieldProjectorItem
                ))
                .map(slotResult -> PrototypeShieldProjectorItem.getShieldValue(slotResult.stack()) > 0.0F)
                .orElse(false);

        ShieldEffectSyncHelper.updateSourceState(player, ShieldEffectSyncState.PROJECTOR_ACTIVE_TAG, projectorActive);
        ShieldEffectSyncHelper.syncShieldEffects(player);
    }
}
