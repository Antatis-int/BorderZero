package com.antatis.borderzero.registry;

import com.antatis.borderzero.BorderZero;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import org.jetbrains.annotations.NotNull;
public class ModSoundEvents {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(Registries.SOUND_EVENT, BorderZero.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> SYRINGE_USE =
            registerVariableRange("item.syringe.use");
    public static final DeferredHolder<SoundEvent, SoundEvent> ULTRA_SUGAR_SOLUTION_SYRINGE_USE =
            registerVariableRange("item.ultra_sugar_solution_syringe.use");
    public static final DeferredHolder<SoundEvent, SoundEvent> DUST_LIGHT_BLADE_SLASH =
            registerVariableRange("item.dust_light_blade.slash");
    public static final DeferredHolder<SoundEvent, SoundEvent> MICRO_VESPAR_STAR_ACTIVE =
            registerFixedRange("entity.micro_vespar_star.active", 24.0F);
    public static final DeferredHolder<SoundEvent, SoundEvent> MICRO_VESPAR_STAR_HURT =
            registerVariableRange("entity.micro_vespar_star.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> MICRO_VESPAR_STAR_DEATH =
            registerVariableRange("entity.micro_vespar_star.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> MICRO_VESPAR_STAR_LASER_FIRE =
            registerFixedRange("entity.micro_vespar_star.laser_fire", 48.0F);
    public static final DeferredHolder<SoundEvent, SoundEvent> PROTOTYPE_SHIELD_PROJECTOR_HURT =
            registerVariableRange("item.prototype_shield_projector.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> PROTOTYPE_SHIELD_PROJECTOR_OVERLOAD_POWERDOWN =
            registerVariableRange("item.prototype_shield_projector.overload_powerdown");
    public static final DeferredHolder<SoundEvent, SoundEvent> PROTOTYPE_SHIELD_PROJECTOR_RECHARGE =
            registerVariableRange("item.prototype_shield_projector.recharge");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHINING_CRYSTAL_ORE_BURST =
            registerVariableRange("block.shining_crystal_ore.burst");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHINING_CRYSTAL_ARROW_HIT =
            registerVariableRange("entity.shining_crystal_arrow.hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> CHARGED_SHINING_CRYSTAL_ARROW_HIT =
            registerVariableRange("entity.shining_crystal_arrow_mk2.hit");

    private static @NotNull DeferredHolder<SoundEvent, SoundEvent> registerVariableRange(@NotNull String name) {
        ResourceLocation location = ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID, name);
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(location));
    }

    private static @NotNull DeferredHolder<SoundEvent, SoundEvent> registerFixedRange(@NotNull String name, float range) {
        ResourceLocation location = ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID, name);
        return SOUND_EVENTS.register(name, () -> SoundEvent.createFixedRangeEvent(location, range));
    }

    public static void register(@NotNull IEventBus eventBus) {
        SOUND_EVENTS.register(eventBus);
    }
}



