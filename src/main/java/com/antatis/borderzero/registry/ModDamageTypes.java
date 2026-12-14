package com.antatis.borderzero.registry;

import com.antatis.borderzero.BorderZero;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;

public class ModDamageTypes {

    public static final ResourceKey<DamageType> BLASTER = ResourceKey.create(
            Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID, "blaster")
    );

    public static final ResourceKey<DamageType> NANO_EROSION = ResourceKey.create(
            Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID, "nano_erosion")
    );

    private ModDamageTypes() {
    }
}
