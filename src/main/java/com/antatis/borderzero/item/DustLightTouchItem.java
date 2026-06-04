package com.antatis.borderzero.item;

import com.google.common.collect.ImmutableMultimap;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.ForgeMod;
import org.jetbrains.annotations.NotNull;
import top.theillusivec4.curios.api.SlotContext;

import java.util.UUID;

public class DustLightTouchItem extends CuriosItem {
    private static final UUID ENTITY_REACH_MODIFIER_ID = UUID.fromString("8c0d4b6f-3c9e-4f6a-ae62-1f20af3b2c19");
    private static final UUID BLOCK_REACH_MODIFIER_ID = UUID.fromString("d2dfc2f4-9f36-4fd0-9867-2d4ecf6cb90b");
    private static final double REACH_BOOST = 1.0;

    private final ImmutableMultimap<Attribute, AttributeModifier> defaultModifiers;

    public DustLightTouchItem(@NotNull Properties properties) {
        super(properties.stacksTo(1));
        ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();

        builder.put(ForgeMod.ENTITY_REACH.get(),
                new AttributeModifier(ENTITY_REACH_MODIFIER_ID, "Dust Light Touch Entity Reach", REACH_BOOST, AttributeModifier.Operation.ADDITION));

        builder.put(ForgeMod.BLOCK_REACH.get(),
                new AttributeModifier(BLOCK_REACH_MODIFIER_ID, "Dust Light Touch Block Reach", REACH_BOOST, AttributeModifier.Operation.ADDITION));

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
