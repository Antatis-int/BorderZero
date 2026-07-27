package com.antatis.borderzero.registry;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.world.level.levelgen.structure.TreasureDungeonStructure;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

public final class ModStructureTypes {
    private ModStructureTypes() {
    }

    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, BorderZero.MOD_ID);

    public static final RegistryObject<StructureType<TreasureDungeonStructure>> TREASURE_DUNGEON =
            STRUCTURE_TYPES.register("treasure_dungeon", () -> () -> TreasureDungeonStructure.CODEC);

    public static void register(@NotNull IEventBus eventBus) {
        STRUCTURE_TYPES.register(eventBus);
    }
}
