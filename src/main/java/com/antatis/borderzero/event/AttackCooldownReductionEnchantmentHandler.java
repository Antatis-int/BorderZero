package com.antatis.borderzero.event;

import com.antatis.borderzero.enchantment.AttackCooldownReductionEnchantment;
import com.antatis.borderzero.registry.ModEnchantments;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.UUID;

import org.jetbrains.annotations.NotNull;
public class AttackCooldownReductionEnchantmentHandler {
    private static final UUID ATTACK_SPEED_MODIFIER_ID = UUID.fromString("b0fe6546-8d7f-4a7a-b5bf-e099d9b58924");

    @SubscribeEvent
    public void onItemAttributeModifier(@NotNull ItemAttributeModifierEvent event) {
        if (event.getSlotType() != EquipmentSlot.MAINHAND) {
            return;
        }

        int level = event.getItemStack().getEnchantmentLevel(ModEnchantments.ATTACK_COOLDOWN_REDUCTION.get());
        if (level <= 0) {
            return;
        }

        event.addModifier(
                Attributes.ATTACK_SPEED,
                new AttributeModifier(
                        ATTACK_SPEED_MODIFIER_ID,
                        "Border Zero attack cooldown reduction",
                        level * AttackCooldownReductionEnchantment.ATTACK_SPEED_BONUS_PER_LEVEL,
                        AttributeModifier.Operation.ADDITION
                )
        );
    }
}
