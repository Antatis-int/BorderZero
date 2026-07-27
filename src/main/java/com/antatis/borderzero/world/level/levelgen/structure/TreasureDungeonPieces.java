package com.antatis.borderzero.world.level.levelgen.structure;

import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

public final class TreasureDungeonPieces {
    public static final int MAX_DEPTH = 16;
    public static final int MAX_DISTANCE = 96;
    public static final int MAX_PIECES = 50;
    private static final int PIECE_ATTEMPTS = 5;

    private static final List<PieceWeight> PIECE_WEIGHTS = List.of(
            new PieceWeight(TreasureDungeonPiece.Kind.STRAIGHT, 35, 0, 1),
            new PieceWeight(TreasureDungeonPiece.Kind.LEFT_TURN, 15, 0, 1),
            new PieceWeight(TreasureDungeonPiece.Kind.RIGHT_TURN, 15, 0, 1),
            new PieceWeight(TreasureDungeonPiece.Kind.T_JUNCTION, 12, 8, 1),
            new PieceWeight(TreasureDungeonPiece.Kind.CROSSING, 6, 3, 2),
            new PieceWeight(TreasureDungeonPiece.Kind.STAIRS_DOWN, 8, 6, 1),
            new PieceWeight(TreasureDungeonPiece.Kind.SMALL_ROOM, 12, 8, 1),
            new PieceWeight(TreasureDungeonPiece.Kind.STORAGE, 6, 4, 2),
            new PieceWeight(TreasureDungeonPiece.Kind.TRAP_CORRIDOR, 5, 3, 3),
            new PieceWeight(TreasureDungeonPiece.Kind.PRISON, 5, 4, 2),
            new PieceWeight(TreasureDungeonPiece.Kind.TREASURE_ROOM, 4, 3, 4),
            new PieceWeight(TreasureDungeonPiece.Kind.VAULT, 1, 1, 7)
    );

    private TreasureDungeonPieces() {
    }

    static TreasureDungeonPiece generateAndAddPiece(
            TreasureDungeonPiece parent,
            GenerationState state,
            StructurePieceAccessor pieces,
            RandomSource random,
            int x,
            int y,
            int z,
            Direction orientation
    ) {
        int depth = parent.getGenDepth() + 1;
        if (depth > MAX_DEPTH || state.pieceCount() >= MAX_PIECES) {
            return null;
        }
        if (Math.abs(x - state.originX()) > MAX_DISTANCE || Math.abs(z - state.originZ()) > MAX_DISTANCE) {
            return null;
        }

        for (int attempt = 0; attempt < PIECE_ATTEMPTS; attempt++) {
            int totalWeight = 0;
            for (PieceWeight entry : PIECE_WEIGHTS) {
                if (entry.canPlace(state, depth, parent.kind())) {
                    totalWeight += entry.weight();
                }
            }
            if (totalWeight == 0) {
                return null;
            }

            int selection = random.nextInt(totalWeight);
            TreasureDungeonPiece.Kind selected = null;
            for (PieceWeight entry : PIECE_WEIGHTS) {
                if (!entry.canPlace(state, depth, parent.kind())) {
                    continue;
                }
                selection -= entry.weight();
                if (selection < 0) {
                    selected = entry.kind();
                    break;
                }
            }
            if (selected == null) {
                continue;
            }

            TreasureDungeonPiece piece = TreasureDungeonPiece.create(
                    selected,
                    depth,
                    x,
                    y,
                    z,
                    orientation,
                    state,
                    pieces
            );
            if (piece != null) {
                pieces.addPiece(piece);
                state.addGeneratedPiece(piece);
                return piece;
            }
        }

        return null;
    }

    private record PieceWeight(TreasureDungeonPiece.Kind kind, int weight, int maximumCount, int minimumDepth) {
        boolean canPlace(GenerationState state, int depth, TreasureDungeonPiece.Kind parentKind) {
            if (depth < minimumDepth || kind == parentKind) {
                return false;
            }
            return maximumCount == 0 || state.count(kind) < maximumCount;
        }
    }

    public static final class GenerationState {
        private final int originX;
        private final int originZ;
        private final int minimumY;
        private final int maximumY;
        private final EnumMap<TreasureDungeonPiece.Kind, Integer> counts =
                new EnumMap<>(TreasureDungeonPiece.Kind.class);
        private final List<TreasureDungeonPiece> pendingPieces = new ArrayList<>();
        private final List<TreasureDungeonPiece> allPieces = new ArrayList<>();
        private int lootBearingPieces;

        GenerationState(int originX, int originZ, int minimumY, int maximumY) {
            this.originX = originX;
            this.originZ = originZ;
            this.minimumY = minimumY;
            this.maximumY = maximumY;
        }

        void addInitialPiece(TreasureDungeonPiece piece) {
            allPieces.add(piece);
            counts.merge(piece.kind(), 1, Integer::sum);
        }

        void addGeneratedPiece(TreasureDungeonPiece piece) {
            allPieces.add(piece);
            pendingPieces.add(piece);
            counts.merge(piece.kind(), 1, Integer::sum);
            if (piece.kind().hasBuiltInLoot()) {
                lootBearingPieces++;
            }
        }

        void ensureTreasureChest() {
            if (lootBearingPieces > 0) {
                return;
            }
            TreasureDungeonPiece target = allPieces.stream()
                    .filter(piece -> piece.kind().canHoldBonusChest())
                    .max((left, right) -> Integer.compare(left.getGenDepth(), right.getGenDepth()))
                    .orElse(allPieces.get(0));
            target.setBonusChest(true);
        }

        int count(TreasureDungeonPiece.Kind kind) {
            return counts.getOrDefault(kind, 0);
        }

        public int originX() {
            return originX;
        }

        public int originZ() {
            return originZ;
        }

        public int minimumY() {
            return minimumY;
        }

        public int maximumY() {
            return maximumY;
        }

        public int pieceCount() {
            return allPieces.size();
        }

        public List<TreasureDungeonPiece> pendingPieces() {
            return pendingPieces;
        }
    }
}
