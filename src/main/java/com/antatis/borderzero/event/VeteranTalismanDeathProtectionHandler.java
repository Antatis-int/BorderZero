package com.antatis.borderzero.event;

import com.antatis.borderzero.item.VeteranTalismanItem;
import com.antatis.borderzero.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

import java.util.List;

public class VeteranTalismanDeathProtectionHandler {
    @SubscribeEvent
    public void onLivingDamage(LivingDamageEvent event) {
        LivingEntity entity = event.getEntity();

        if (!(entity.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        if (event.getAmount() < entity.getHealth()) {
            return;
        }

        long gameTime = serverLevel.getGameTime();
        if (entity.getPersistentData().getLong(VeteranTalismanItem.COOLDOWN_UNTIL_TAG) > gameTime) {
            return;
        }

        CuriosApi.getCuriosInventory(entity).ifPresent(handler -> {
            List<SlotResult> talismans = handler.findCurios(
                    stack -> stack.getItem() instanceof VeteranTalismanItem
            );

            if (talismans.isEmpty()) {
                return;
            }

            preventDeath(event, entity, talismans.get(0), gameTime);
        });
    }

    private static void preventDeath(LivingDamageEvent event, LivingEntity entity, SlotResult talisman, long gameTime) {
        event.setCanceled(true);
        event.setAmount(0.0F);

        float recoveredHealth = Math.max(
                1.0F,
                entity.getMaxHealth() * VeteranTalismanItem.RECOVERY_HEALTH_RATIO
        );
        entity.setHealth(Math.min(entity.getMaxHealth(), recoveredHealth));
        entity.addEffect(new MobEffectInstance(
                MobEffects.DAMAGE_RESISTANCE,
                VeteranTalismanItem.RESISTANCE_DURATION_TICKS,
                VeteranTalismanItem.RESISTANCE_AMPLIFIER
        ));
        entity.level().playSound(
                null,
                entity.blockPosition(),
                SoundEvents.ELDER_GUARDIAN_CURSE,
                SoundSource.PLAYERS,
                1.0F,
                1.0F
        );

        CompoundTag persistentData = entity.getPersistentData();
        long cooldownUntil = gameTime + VeteranTalismanItem.COOLDOWN_TICKS;
        persistentData.putLong(
                VeteranTalismanItem.COOLDOWN_UNTIL_TAG,
                cooldownUntil
        );
        talisman.stack().getOrCreateTag().putLong(VeteranTalismanItem.COOLDOWN_UNTIL_TAG, cooldownUntil);

        if (entity instanceof Player player) {
            player.getCooldowns().addCooldown(
                    ModItems.VETERAN_TALISMAN.get(),
                    VeteranTalismanItem.COOLDOWN_TICKS
            );
        }
    }
}
