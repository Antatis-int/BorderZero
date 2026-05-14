package com.antatis.borderzero.registry;

import com.antatis.borderzero.BorderZero;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModSoundEvents {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, BorderZero.MOD_ID);

    public static final RegistryObject<SoundEvent> SIMPLE_RECOVERY_SYRINGE_USE =
            registerVariableRange("item.simple_recovery_syringe.use");

    private static RegistryObject<SoundEvent> registerVariableRange(String name) {
        ResourceLocation location = ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID, name);
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(location));
    }

    public static void register(IEventBus eventBus) {
        SOUND_EVENTS.register(eventBus);
    }
}
