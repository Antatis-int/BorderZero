
package com.antatis.borderzero.item;

import org.jetbrains.annotations.NotNull;

import com.google.common.collect.ImmutableMultimap;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.ForgeMod;
import top.theillusivec4.curios.api.SlotContext;

import java.util.UUID;

public class EyeOfTunerItem extends CuriosItem {
    private static final UUID REACH_MODIFIER_ID = UUID.fromString("a7b9c6e4-faa6-7b7c-bede-9a8bfc156d88");
    private static final UUID B_REACH_MODIFIER_ID = UUID.fromString("b8c0d7e5-fbb7-8c8d-cfef-0b9cad167e99");
    private static final double REACH_BOOST = 5.0;

    private final ImmutableMultimap<Attribute, AttributeModifier> defaultModifiers;

    public EyeOfTunerItem(@NotNull Properties properties) {
        super(properties.stacksTo(1));
        ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();

        builder.put(ForgeMod.ENTITY_REACH.get(),
                new AttributeModifier(REACH_MODIFIER_ID, "Reach Boost", REACH_BOOST, AttributeModifier.Operation.ADDITION));

        builder.put(ForgeMod.BLOCK_REACH.get(),
                new AttributeModifier(B_REACH_MODIFIER_ID, "Touch Boost", REACH_BOOST, AttributeModifier.Operation.ADDITION));

        this.defaultModifiers = builder.build();
    }


    @Override
    protected void equipmentTick(@NotNull LivingEntity livingEntity) {

    }


    @Override
    public @NotNull ImmutableMultimap<Attribute, AttributeModifier> getAttributeModifiers(@NotNull SlotContext slotContext, @NotNull UUID uuid, @NotNull ItemStack stack) {
        return defaultModifiers;
    }
}