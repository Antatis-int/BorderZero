package com.antatis.borderzero.world.level.levelgen.structure;

import com.antatis.borderzero.registry.ModStructureTypes;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

import java.util.Optional;

public final class TreasureDungeonStructure extends Structure {
    public static final MapCodec<TreasureDungeonStructure> CODEC = simpleCodec(TreasureDungeonStructure::new);
    private static final int MINIMUM_PIECES = 12;
    private static final int LAYOUT_ATTEMPTS = 3;

    public TreasureDungeonStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int x = context.chunkPos().getBlockX(8);
        int z = context.chunkPos().getBlockZ(8);
        int surfaceY = context.chunkGenerator().getFirstOccupiedHeight(
                x,
                z,
                Heightmap.Types.WORLD_SURFACE_WG,
                context.heightAccessor(),
                context.randomState()
        );
        int minimumY = context.heightAccessor().getMinBuildHeight() + 6;
        int maximumY = surfaceY - 8;
        if (maximumY - minimumY < 18) {
            return Optional.empty();
        }

        int startY = Math.max(minimumY + 7, surfaceY - (28 + context.random().nextInt(17)));
        startY = Math.min(startY, maximumY - 7);
        BlockPos position = new BlockPos(x, startY, z);
        return Optional.of(new GenerationStub(position, builder -> generatePieces(
                builder,
                context,
                position,
                minimumY,
                maximumY
        )));
    }

    private static void generatePieces(
            StructurePiecesBuilder builder,
            GenerationContext context,
            BlockPos startPosition,
            int minimumY,
            int maximumY
    ) {
        for (int attempt = 0; attempt < LAYOUT_ATTEMPTS; attempt++) {
            builder.clear();
            context.random().setLargeFeatureSeed(
                    context.seed() + attempt,
                    context.chunkPos().x,
                    context.chunkPos().z
            );

            TreasureDungeonPieces.GenerationState state = new TreasureDungeonPieces.GenerationState(
                    startPosition.getX(),
                    startPosition.getZ(),
                    minimumY,
                    maximumY
            );
            Direction orientation = Direction.from2DDataValue(context.random().nextInt(4));
            TreasureDungeonPiece start = TreasureDungeonPiece.create(
                    TreasureDungeonPiece.Kind.START,
                    0,
                    startPosition.getX(),
                    startPosition.getY(),
                    startPosition.getZ(),
                    orientation,
                    state,
                    builder
            );
            if (start == null) {
                continue;
            }

            builder.addPiece(start);
            state.addInitialPiece(start);
            start.expand(state, builder, context.random());

            while (!state.pendingPieces().isEmpty() && state.pieceCount() < TreasureDungeonPieces.MAX_PIECES) {
                int index = context.random().nextInt(state.pendingPieces().size());
                StructurePiece next = state.pendingPieces().remove(index);
                ((TreasureDungeonPiece) next).expand(state, builder, context.random());
            }

            state.ensureTreasureChest();
            if (state.pieceCount() >= MINIMUM_PIECES) {
                return;
            }
        }

        builder.clear();
    }

    @Override
    public StructureType<?> type() {
        return ModStructureTypes.TREASURE_DUNGEON.get();
    }
}
