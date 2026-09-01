package com.antatis.borderzero.event;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.enchantment.AttackCooldownReductionEnchantment;
import com.antatis.borderzero.registry.ModEnchantments;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.bus.api.SubscribeEvent;

import org.jetbrains.annotations.NotNull;
public class AttackCooldownReductionEnchantmentHandler {
    private static final ResourceLocation ATTACK_SPEED_MODIFIER_ID = ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID, "attack_cooldown_reduction");

    @SubscribeEvent
    public void onItemAttributeModifier(@NotNull ItemAttributeModifierEvent event) {
        int level = ModEnchantments.getLevel(event.getItemStack(), ModEnchantments.ATTACK_COOLDOWN_REDUCTION);
        if (level <= 0) {
            return;
        }

        event.addModifier(
                Attributes.ATTACK_SPEED,
                new AttributeModifier(
                        ATTACK_SPEED_MODIFIER_ID,
                        level * AttackCooldownReductionEnchantment.ATTACK_SPEED_BONUS_PER_LEVEL,
                        AttributeModifier.Operation.ADD_VALUE
                ),
                EquipmentSlotGroup.MAINHAND
        );
    }
}


