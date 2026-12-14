package com.antatis.borderzero.event;

import com.antatis.borderzero.item.PrototypeShieldProjectorItem;
import com.antatis.borderzero.shield.ShieldEffectSyncHelper;
import com.antatis.borderzero.shield.ShieldEffectSyncState;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import top.theillusivec4.curios.api.CuriosApi;

import org.jetbrains.annotations.NotNull;

public class ShieldEffectSyncHandler {
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onPlayerTick(@NotNull TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) {
            return;
        }

        if (!(event.player instanceof ServerPlayer player)) {
            return;
        }

        boolean projectorActive = CuriosApi.getCuriosInventory(player)
                .resolve()
                .flatMap(handler -> handler.findFirstCurio(
                        stack -> stack.getItem() instanceof PrototypeShieldProjectorItem
                ))
                .map(slotResult -> PrototypeShieldProjectorItem.getShieldValue(slotResult.stack()) > 0.0F)
                .orElse(false);

        ShieldEffectSyncHelper.updateSourceState(player, ShieldEffectSyncState.PROJECTOR_ACTIVE_TAG, projectorActive);
        ShieldEffectSyncHelper.syncShieldEffects(player);
    }
}
