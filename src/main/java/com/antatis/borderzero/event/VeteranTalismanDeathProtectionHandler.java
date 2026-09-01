package com.antatis.borderzero.event;

import com.antatis.borderzero.item.VeteranTalismanItem;
import com.antatis.borderzero.registry.ModItems;
import com.antatis.borderzero.util.ItemStackDataHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.bus.api.SubscribeEvent;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.NotNull;
public class VeteranTalismanDeathProtectionHandler {
    @SubscribeEvent
    public void onLivingDamage(@NotNull LivingIncomingDamageEvent event) {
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

    @SubscribeEvent
    public void onPlayerClone(@NotNull PlayerEvent.Clone event) {
        if (!event.isWasDeath()) {
            return;
        }

        clearPlayerCooldown(event.getEntity());
        clearHeldTalismanCooldownTags(event.getEntity());
    }

    @SubscribeEvent
    public void onLivingDrops(@NotNull LivingDropsEvent event) {
        if (!(event.getEntity() instanceof Player)) {
            return;
        }

        for (ItemEntity itemEntity : event.getDrops()) {
            ItemStack stack = itemEntity.getItem();
            if (stack.getItem() instanceof VeteranTalismanItem) {
                VeteranTalismanItem.clearCooldownTag(stack);
            }
        }
    }

    private static void preventDeath(@NotNull LivingIncomingDamageEvent event, @NotNull LivingEntity entity, @NotNull SlotResult talisman, long gameTime) {
        event.setCanceled(true);
        event.setAmount(0.0F);

        removeHarmfulEffects(entity);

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
        ItemStackDataHelper.putLong(talisman.stack(), VeteranTalismanItem.COOLDOWN_UNTIL_TAG, cooldownUntil);

        if (entity instanceof Player player) {
            player.getCooldowns().addCooldown(
                    ModItems.VETERAN_TALISMAN.get(),
                    VeteranTalismanItem.COOLDOWN_TICKS
            );
        }
    }

    private static void clearPlayerCooldown(@NotNull Player player) {
        player.getPersistentData().remove(VeteranTalismanItem.COOLDOWN_UNTIL_TAG);
        player.getCooldowns().removeCooldown(ModItems.VETERAN_TALISMAN.get());
    }

    private static void clearHeldTalismanCooldownTags(@NotNull Player player) {
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.getItem() instanceof VeteranTalismanItem) {
                VeteranTalismanItem.clearCooldownTag(stack);
            }
        }

        CuriosApi.getCuriosInventory(player).ifPresent(handler -> handler.findCurios(
                stack -> stack.getItem() instanceof VeteranTalismanItem
        ).forEach(slotResult -> VeteranTalismanItem.clearCooldownTag(slotResult.stack())));
    }

    private static void removeHarmfulEffects(@NotNull LivingEntity entity) {
        List<Holder<MobEffect>> harmfulEffects = new ArrayList<>();
        for (MobEffectInstance effectInstance : entity.getActiveEffects()) {
            Holder<MobEffect> effect = effectInstance.getEffect();
            if (effect.value().getCategory() == MobEffectCategory.HARMFUL) {
                harmfulEffects.add(effect);
            }
        }

        RegenerateMeltdownHandler.allowRegenerateMeltdownRemoval(entity, () -> {
            for (Holder<MobEffect> effect : harmfulEffects) {
                entity.removeEffect(effect);
            }
        });
    }
}


