package com.antatis.borderzero.registry;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.world.level.levelgen.structure.TreasureDungeonPiece;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.NotNull;

public final class ModStructurePieceTypes {
    private ModStructurePieceTypes() {
    }

    public static final DeferredRegister<StructurePieceType> STRUCTURE_PIECE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_PIECE, BorderZero.MOD_ID);

    public static final DeferredHolder<StructurePieceType, StructurePieceType> TREASURE_DUNGEON =
            STRUCTURE_PIECE_TYPES.register(
                    "treasure_dungeon",
                    () -> (StructurePieceType.ContextlessType) TreasureDungeonPiece::new
            );

    public static void register(@NotNull IEventBus eventBus) {
        STRUCTURE_PIECE_TYPES.register(eventBus);
    }
}


