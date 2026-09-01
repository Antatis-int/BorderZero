
package com.antatis.borderzero.item;

import com.antatis.borderzero.BorderZero;
import org.jetbrains.annotations.NotNull;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;

public class EyeOfTunerItem extends CuriosItem {
    private static final ResourceLocation REACH_MODIFIER_ID = ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID, "eye_of_tuner_entity_reach");
    private static final ResourceLocation B_REACH_MODIFIER_ID = ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID, "eye_of_tuner_block_reach");
    private static final double REACH_BOOST = 5.0;

    private final ImmutableMultimap<Holder<Attribute>, AttributeModifier> defaultModifiers;

    public EyeOfTunerItem(@NotNull Properties properties) {
        super(properties.stacksTo(1));
        ImmutableMultimap.Builder<Holder<Attribute>, AttributeModifier> builder = ImmutableMultimap.builder();

        builder.put(Attributes.ENTITY_INTERACTION_RANGE,
                new AttributeModifier(REACH_MODIFIER_ID, REACH_BOOST, AttributeModifier.Operation.ADD_VALUE));

        builder.put(Attributes.BLOCK_INTERACTION_RANGE,
                new AttributeModifier(B_REACH_MODIFIER_ID, REACH_BOOST, AttributeModifier.Operation.ADD_VALUE));

        this.defaultModifiers = builder.build();
    }

    @Override
    protected void equipmentTick(@NotNull LivingEntity livingEntity) {
    }

    @Override
    public @NotNull Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(@NotNull SlotContext slotContext, @NotNull ResourceLocation id, @NotNull ItemStack stack) {
        return defaultModifiers;
    }
}

