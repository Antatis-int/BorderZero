package com.antatis.borderzero.world.level.levelgen.structure;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.registry.ModStructurePieceTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.Locale;

public final class TreasureDungeonPiece extends StructurePiece {
    private static final BlockState CAVE_AIR = Blocks.CAVE_AIR.defaultBlockState();
    private static final ResourceKey<LootTable> COMMON_LOOT = lootTable("chests/treasure_dungeon/common");
    private static final ResourceKey<LootTable> VALUABLE_LOOT = lootTable("chests/treasure_dungeon/valuable");
    private static final ResourceKey<LootTable> VAULT_LOOT = lootTable("chests/treasure_dungeon/vault");
    private static final DungeonBlockSelector BLOCK_SELECTOR = new DungeonBlockSelector();

    private final Kind kind;
    private boolean forwardExit;
    private boolean leftExit;
    private boolean rightExit;
    private boolean bonusChest;
    private boolean primaryChestPlaced;
    private boolean secondaryChestPlaced;
    private boolean bonusChestPlaced;

    private TreasureDungeonPiece(
            Kind kind,
            int generationDepth,
            BoundingBox boundingBox,
            Direction orientation
    ) {
        super(ModStructurePieceTypes.TREASURE_DUNGEON.get(), generationDepth, boundingBox);
        this.kind = kind;
        setOrientation(orientation);
    }

    public TreasureDungeonPiece(CompoundTag tag) {
        super(ModStructurePieceTypes.TREASURE_DUNGEON.get(), tag);
        this.kind = Kind.byName(tag.getString("Kind"));
        this.forwardExit = tag.getBoolean("ForwardExit");
        this.leftExit = tag.getBoolean("LeftExit");
        this.rightExit = tag.getBoolean("RightExit");
        this.bonusChest = tag.getBoolean("BonusChest");
        this.primaryChestPlaced = tag.getBoolean("PrimaryChest");
        this.secondaryChestPlaced = tag.getBoolean("SecondaryChest");
        this.bonusChestPlaced = tag.getBoolean("BonusChestPlaced");
    }

    static TreasureDungeonPiece create(
            Kind kind,
            int generationDepth,
            int x,
            int y,
            int z,
            Direction orientation,
            TreasureDungeonPieces.GenerationState state,
            StructurePieceAccessor pieces
    ) {
        BoundingBox box = BoundingBox.orientBox(
                x,
                y,
                z,
                -kind.entranceX(),
                -kind.entranceY(),
                0,
                kind.width(),
                kind.height(),
                kind.depth(),
                orientation
        );
        if (box.minY() < state.minimumY() || box.maxY() > state.maximumY()) {
            return null;
        }
        if (Math.abs(box.minX() - state.originX()) > TreasureDungeonPieces.MAX_DISTANCE
                || Math.abs(box.maxX() - state.originX()) > TreasureDungeonPieces.MAX_DISTANCE
                || Math.abs(box.minZ() - state.originZ()) > TreasureDungeonPieces.MAX_DISTANCE
                || Math.abs(box.maxZ() - state.originZ()) > TreasureDungeonPieces.MAX_DISTANCE) {
            return null;
        }
        if (pieces.findCollisionPiece(box) != null) {
            return null;
        }
        return new TreasureDungeonPiece(kind, generationDepth, box, orientation);
    }

    Kind kind() {
        return kind;
    }

    void setBonusChest(boolean bonusChest) {
        this.bonusChest = bonusChest;
    }

    void expand(
            TreasureDungeonPieces.GenerationState state,
            StructurePieceAccessor pieces,
            RandomSource random
    ) {
        switch (kind) {
            case START -> {
                forwardExit = addForward(state, pieces, random);
                leftExit = random.nextFloat() < 0.65F && addLeft(state, pieces, random);
                rightExit = random.nextFloat() < 0.65F && addRight(state, pieces, random);
            }
            case STRAIGHT -> {
                forwardExit = addForward(state, pieces, random);
                leftExit = random.nextFloat() < 0.15F && addLeft(state, pieces, random);
                rightExit = random.nextFloat() < 0.15F && addRight(state, pieces, random);
            }
            case LEFT_TURN -> leftExit = addLeft(state, pieces, random);
            case RIGHT_TURN -> rightExit = addRight(state, pieces, random);
            case T_JUNCTION, CROSSING -> {
                forwardExit = addForward(state, pieces, random);
                leftExit = addLeft(state, pieces, random);
                rightExit = addRight(state, pieces, random);
            }
            case STAIRS_DOWN, TRAP_CORRIDOR -> forwardExit = addForward(state, pieces, random);
            case SMALL_ROOM -> {
                forwardExit = addForward(state, pieces, random);
                leftExit = random.nextBoolean() && addLeft(state, pieces, random);
                rightExit = random.nextBoolean() && addRight(state, pieces, random);
            }
            case STORAGE -> forwardExit = random.nextBoolean() && addForward(state, pieces, random);
            case PRISON -> {
                forwardExit = addForward(state, pieces, random);
                if (random.nextBoolean()) {
                    leftExit = addLeft(state, pieces, random);
                } else {
                    rightExit = addRight(state, pieces, random);
                }
            }
            case TREASURE_ROOM, VAULT -> {
            }
        }
    }

    private boolean addForward(
            TreasureDungeonPieces.GenerationState state,
            StructurePieceAccessor pieces,
            RandomSource random
    ) {
        Direction orientation = getOrientation();
        if (orientation == null) {
            return false;
        }
        int x;
        int z;
        switch (orientation) {
            case NORTH -> {
                x = boundingBox.minX() + kind.exitX();
                z = boundingBox.minZ() - 1;
            }
            case SOUTH -> {
                x = boundingBox.minX() + kind.exitX();
                z = boundingBox.maxZ() + 1;
            }
            case WEST -> {
                x = boundingBox.minX() - 1;
                z = boundingBox.minZ() + kind.exitX();
            }
            case EAST -> {
                x = boundingBox.maxX() + 1;
                z = boundingBox.minZ() + kind.exitX();
            }
            default -> {
                return false;
            }
        }
        int y = boundingBox.minY() + kind.exitY();
        return TreasureDungeonPieces.generateAndAddPiece(
                this, state, pieces, random, x, y, z, orientation
        ) != null;
    }

    private boolean addLeft(
            TreasureDungeonPieces.GenerationState state,
            StructurePieceAccessor pieces,
            RandomSource random
    ) {
        Direction orientation = getOrientation();
        if (orientation == null) {
            return false;
        }
        int x;
        int z;
        Direction childOrientation;
        switch (orientation) {
            case NORTH, SOUTH -> {
                x = boundingBox.minX() - 1;
                z = boundingBox.minZ() + kind.sideZ();
                childOrientation = Direction.WEST;
            }
            case WEST, EAST -> {
                x = boundingBox.minX() + kind.sideZ();
                z = boundingBox.minZ() - 1;
                childOrientation = Direction.NORTH;
            }
            default -> {
                return false;
            }
        }
        int y = boundingBox.minY() + kind.sideY();
        return TreasureDungeonPieces.generateAndAddPiece(
                this, state, pieces, random, x, y, z, childOrientation
        ) != null;
    }

    private boolean addRight(
            TreasureDungeonPieces.GenerationState state,
            StructurePieceAccessor pieces,
            RandomSource random
    ) {
        Direction orientation = getOrientation();
        if (orientation == null) {
            return false;
        }
        int x;
        int z;
        Direction childOrientation;
        switch (orientation) {
            case NORTH, SOUTH -> {
                x = boundingBox.maxX() + 1;
                z = boundingBox.minZ() + kind.sideZ();
                childOrientation = Direction.EAST;
            }
            case WEST, EAST -> {
                x = boundingBox.minX() + kind.sideZ();
                z = boundingBox.maxZ() + 1;
                childOrientation = Direction.SOUTH;
            }
            default -> {
                return false;
            }
        }
        int y = boundingBox.minY() + kind.sideY();
        return TreasureDungeonPieces.generateAndAddPiece(
                this, state, pieces, random, x, y, z, childOrientation
        ) != null;
    }

    @Override
    protected void addAdditionalSaveData(
            StructurePieceSerializationContext context,
            CompoundTag tag
    ) {
        tag.putString("Kind", kind.serializedName());
        tag.putBoolean("ForwardExit", forwardExit);
        tag.putBoolean("LeftExit", leftExit);
        tag.putBoolean("RightExit", rightExit);
        tag.putBoolean("BonusChest", bonusChest);
        tag.putBoolean("PrimaryChest", primaryChestPlaced);
        tag.putBoolean("SecondaryChest", secondaryChestPlaced);
        tag.putBoolean("BonusChestPlaced", bonusChestPlaced);
    }

    @Override
    public void postProcess(
            WorldGenLevel level,
            StructureManager structureManager,
            ChunkGenerator generator,
            RandomSource random,
            BoundingBox chunkBox,
            ChunkPos chunkPos,
            BlockPos pivot
    ) {
        generateBox(
                level,
                chunkBox,
                0,
                0,
                0,
                kind.width() - 1,
                kind.height() - 1,
                kind.depth() - 1,
                false,
                random,
                BLOCK_SELECTOR
        );

        if (kind != Kind.START) {
            carveDoor(level, chunkBox, kind.entranceX(), kind.entranceY(), 0, DoorWall.FRONT);
        }
        if (forwardExit) {
            carveDoor(
                    level,
                    chunkBox,
                    kind.exitX(),
                    kind.exitY(),
                    kind.depth() - 1,
                    DoorWall.FRONT
            );
        }
        if (leftExit) {
            carveDoor(level, chunkBox, 0, kind.sideY(), kind.sideZ(), DoorWall.SIDE);
        }
        if (rightExit) {
            carveDoor(
                    level,
                    chunkBox,
                    kind.width() - 1,
                    kind.sideY(),
                    kind.sideZ(),
                    DoorWall.SIDE
            );
        }

        decorate(level, chunkBox, random);
        placeLoot(level, chunkBox, random);
    }

    private void carveDoor(
            WorldGenLevel level,
            BoundingBox chunkBox,
            int x,
            int y,
            int z,
            DoorWall wall
    ) {
        if (wall == DoorWall.FRONT) {
            generateBox(level, chunkBox, x, y, z, x + 2, y + 2, z, CAVE_AIR, CAVE_AIR, false);
        } else {
            generateBox(level, chunkBox, x, y, z, x, y + 2, z + 2, CAVE_AIR, CAVE_AIR, false);
        }
    }

    private void decorate(WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        switch (kind) {
            case START -> {
                BlockState chiseledDeepslate = Blocks.CHISELED_DEEPSLATE.defaultBlockState();
                generateBox(level, chunkBox, 0, 0, 0,
                        kind.width() - 1, 0, kind.depth() - 1,
                        chiseledDeepslate, chiseledDeepslate, false);
                generateBox(level, chunkBox, 0, kind.height() - 1, 0,
                        kind.width() - 1, kind.height() - 1, kind.depth() - 1,
                        chiseledDeepslate, chiseledDeepslate, false);
                placeWallTorches(level, chunkBox, 3, 3, 2);
            }
            case STRAIGHT -> {
                if (random.nextBoolean()) {
                    placeWallTorches(level, chunkBox, 2, 3, kind.depth() / 2);
                }
            }
            case T_JUNCTION, CROSSING -> {
                generateBox(level, chunkBox, 3, 0, 3, kind.width() - 4, 0, kind.depth() - 4,
                        Blocks.CHISELED_STONE_BRICKS.defaultBlockState(),
                        Blocks.CHISELED_STONE_BRICKS.defaultBlockState(), false);
                placeWallTorches(level, chunkBox, kind.width() / 2, 3, kind.depth() / 2);
            }
            case STAIRS_DOWN -> generateDescendingStairs(level, chunkBox);
            case SMALL_ROOM -> {
                generateBox(level, chunkBox, 2, 1, 2, kind.width() - 3, 1, kind.depth() - 3,
                        Blocks.STONE_BRICK_SLAB.defaultBlockState(),
                        Blocks.STONE_BRICK_SLAB.defaultBlockState(), false);
                placeWallTorches(level, chunkBox, kind.width() / 2, 3, kind.depth() / 2);
            }
            case STORAGE -> {
                generateBox(level, chunkBox, 1, 1, 2, 1, 2, kind.depth() - 3,
                        Blocks.OAK_PLANKS.defaultBlockState(), Blocks.OAK_PLANKS.defaultBlockState(), false);
                generateBox(level, chunkBox, kind.width() - 2, 1, 2, kind.width() - 2, 2, kind.depth() - 3,
                        Blocks.OAK_PLANKS.defaultBlockState(), Blocks.OAK_PLANKS.defaultBlockState(), false);
                generateMaybeBox(level, chunkBox, random, 0.18F, 2, 2, 2,
                        kind.width() - 3, 3, kind.depth() - 3,
                        Blocks.COBWEB.defaultBlockState(), Blocks.COBWEB.defaultBlockState(), false, false);
            }
            case TRAP_CORRIDOR -> {
                generateMaybeBox(level, chunkBox, random, 0.22F, 1, 1, 2, 3, 3, kind.depth() - 3,
                        Blocks.COBWEB.defaultBlockState(), Blocks.COBWEB.defaultBlockState(), false, false);
                for (int z = 3; z < kind.depth() - 2; z += 3) {
                    placeBlock(level, Blocks.POINTED_DRIPSTONE.defaultBlockState(), 1, 1, z, chunkBox);
                    placeBlock(level, Blocks.POINTED_DRIPSTONE.defaultBlockState(), 3, 1, z, chunkBox);
                }
            }
            case PRISON -> {
                for (int z = 2; z <= kind.depth() - 3; z += 4) {
                    generateBox(level, chunkBox, 1, 1, z, 3, 3, z,
                            Blocks.IRON_BARS.defaultBlockState(), Blocks.IRON_BARS.defaultBlockState(), false);
                    generateBox(level, chunkBox, kind.width() - 4, 1, z, kind.width() - 2, 3, z,
                            Blocks.IRON_BARS.defaultBlockState(), Blocks.IRON_BARS.defaultBlockState(), false);
                }
                generateMaybeBox(level, chunkBox, random, 0.12F, 1, 1, 1,
                        kind.width() - 2, 3, kind.depth() - 2,
                        Blocks.COBWEB.defaultBlockState(), Blocks.COBWEB.defaultBlockState(), false, false);
            }
            case TREASURE_ROOM -> {
                generateBox(level, chunkBox, 2, 0, 2, kind.width() - 3, 0, kind.depth() - 3,
                        Blocks.POLISHED_DEEPSLATE.defaultBlockState(),
                        Blocks.POLISHED_DEEPSLATE.defaultBlockState(), false);
                placeWallTorches(level, chunkBox, kind.width() / 2, 3, kind.depth() / 2);
            }
            case VAULT -> {
                generateBox(level, chunkBox, 2, 0, 2, kind.width() - 3, 0, kind.depth() - 3,
                        Blocks.CHISELED_DEEPSLATE.defaultBlockState(),
                        Blocks.POLISHED_DEEPSLATE.defaultBlockState(), false);
                for (int x = 2; x <= kind.width() - 3; x += 3) {
                    placeBlock(level, Blocks.CHAIN.defaultBlockState(), x, kind.height() - 2, kind.depth() / 2, chunkBox);
                    placeBlock(level, Blocks.LANTERN.defaultBlockState(), x, kind.height() - 3, kind.depth() / 2, chunkBox);
                }
            }
            case LEFT_TURN, RIGHT_TURN -> {
            }
        }
    }

    private void generateDescendingStairs(WorldGenLevel level, BoundingBox chunkBox) {
        BlockState stair = Blocks.STONE_BRICK_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, Direction.SOUTH);
        for (int step = 0; step < 6; step++) {
            int z = 1 + step;
            int stepY = 6 - step;
            if (stepY > 0) {
                generateBox(level, chunkBox, 1, 0, z, 3, stepY - 1, z,
                        Blocks.STONE_BRICKS.defaultBlockState(),
                        Blocks.STONE_BRICKS.defaultBlockState(), false);
            }
            for (int x = 1; x <= 3; x++) {
                placeBlock(level, stair, x, stepY, z, chunkBox);
            }
        }
    }

    private void placeWallTorches(WorldGenLevel level, BoundingBox chunkBox, int x, int y, int z) {
        if (kind.width() >= 7) {
            placeBlock(
                    level,
                    Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.EAST),
                    1,
                    y,
                    z,
                    chunkBox
            );
            placeBlock(
                    level,
                    Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.WEST),
                    kind.width() - 2,
                    y,
                    z,
                    chunkBox
            );
        } else {
            placeBlock(level, Blocks.TORCH.defaultBlockState(), x, y, z, chunkBox);
        }
    }

    private void placeLoot(WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        if (kind == Kind.STORAGE) {
            primaryChestPlaced = placeChestIfNeeded(
                    level, chunkBox, random, primaryChestPlaced,
                    kind.width() - 2, 1, kind.depth() - 3, Direction.WEST, COMMON_LOOT
            );
        } else if (kind == Kind.TREASURE_ROOM) {
            primaryChestPlaced = placeChestIfNeeded(
                    level, chunkBox, random, primaryChestPlaced,
                    2, 1, kind.depth() - 3, Direction.EAST, VALUABLE_LOOT
            );
            secondaryChestPlaced = placeChestIfNeeded(
                    level, chunkBox, random, secondaryChestPlaced,
                    kind.width() - 3, 1, kind.depth() - 3, Direction.WEST, VALUABLE_LOOT
            );
        } else if (kind == Kind.VAULT) {
            primaryChestPlaced = placeChestIfNeeded(
                    level, chunkBox, random, primaryChestPlaced,
                    2, 1, kind.depth() - 3, Direction.EAST, VAULT_LOOT
            );
            secondaryChestPlaced = placeChestIfNeeded(
                    level, chunkBox, random, secondaryChestPlaced,
                    kind.width() - 3, 1, kind.depth() - 3, Direction.WEST, VAULT_LOOT
            );
        }

        if (bonusChest) {
            bonusChestPlaced = placeChestIfNeeded(
                    level,
                    chunkBox,
                    random,
                    bonusChestPlaced,
                    kind.width() - 2,
                    1,
                    Math.max(2, kind.depth() / 2),
                    Direction.WEST,
                    COMMON_LOOT
            );
        }
    }

    private boolean placeChestIfNeeded(
            WorldGenLevel level,
            BoundingBox chunkBox,
            RandomSource random,
            boolean alreadyPlaced,
            int x,
            int y,
            int z,
            Direction localFacing,
            ResourceKey<LootTable> lootTable
    ) {
        if (alreadyPlaced) {
            return true;
        }
        BlockPos position = getWorldPos(x, y, z);
        if (!chunkBox.isInside(position)) {
            return false;
        }
        BlockState chestState = Blocks.CHEST.defaultBlockState()
                .setValue(ChestBlock.FACING, toWorldDirection(localFacing));
        return createChest(level, chunkBox, random, position, lootTable, chestState);
    }

    private static ResourceKey<LootTable> lootTable(String path) {
        return ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID, path));
    }

    private Direction toWorldDirection(Direction localDirection) {
        int localX = kind.width() / 2;
        int localZ = kind.depth() / 2;
        BlockPos origin = getWorldPos(localX, 0, localZ);
        BlockPos target = getWorldPos(
                localX + localDirection.getStepX(),
                0,
                localZ + localDirection.getStepZ()
        );
        return Direction.getNearest(
                target.getX() - origin.getX(),
                0,
                target.getZ() - origin.getZ()
        );
    }

    private enum DoorWall {
        FRONT,
        SIDE
    }

    public enum Kind {
        START(7, 7, 9, 1, 1, 1),
        STRAIGHT(5, 5, 9, 1, 1, 1),
        LEFT_TURN(5, 5, 5, 1, 1, 1),
        RIGHT_TURN(5, 5, 5, 1, 1, 1),
        T_JUNCTION(9, 5, 9, 1, 1, 1),
        CROSSING(9, 7, 9, 1, 1, 1),
        STAIRS_DOWN(5, 10, 9, 7, 1, 1),
        SMALL_ROOM(9, 6, 9, 1, 1, 1),
        STORAGE(9, 6, 11, 1, 1, 1),
        TRAP_CORRIDOR(5, 5, 11, 1, 1, 1),
        PRISON(9, 6, 11, 1, 1, 1),
        TREASURE_ROOM(9, 6, 9, 1, 1, 1),
        VAULT(11, 7, 13, 1, 1, 1);

        private final int width;
        private final int height;
        private final int depth;
        private final int entranceY;
        private final int exitY;
        private final int sideY;

        Kind(int width, int height, int depth, int entranceY, int exitY, int sideY) {
            this.width = width;
            this.height = height;
            this.depth = depth;
            this.entranceY = entranceY;
            this.exitY = exitY;
            this.sideY = sideY;
        }

        static Kind byName(String name) {
            for (Kind value : values()) {
                if (value.serializedName().equals(name)) {
                    return value;
                }
            }
            return STRAIGHT;
        }

        String serializedName() {
            return name().toLowerCase(Locale.ROOT);
        }

        int width() {
            return width;
        }

        int height() {
            return height;
        }

        int depth() {
            return depth;
        }

        int entranceX() {
            return (width - 3) / 2;
        }

        int entranceY() {
            return entranceY;
        }

        int exitX() {
            return (width - 3) / 2;
        }

        int exitY() {
            return exitY;
        }

        int sideZ() {
            return (depth - 3) / 2;
        }

        int sideY() {
            return sideY;
        }

        boolean hasBuiltInLoot() {
            return this == STORAGE || this == TREASURE_ROOM || this == VAULT;
        }

        boolean canHoldBonusChest() {
            return this == START || this == SMALL_ROOM || this == T_JUNCTION || this == CROSSING;
        }
    }

    private static final class DungeonBlockSelector extends BlockSelector {
        @Override
        public void next(RandomSource random, int x, int y, int z, boolean boundary) {
            if (!boundary) {
                next = CAVE_AIR;
                return;
            }

            float value = random.nextFloat();
            if (value < 0.55F) {
                next = Blocks.STONE_BRICKS.defaultBlockState();
            } else if (value < 0.73F) {
                next = Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
            } else if (value < 0.85F) {
                next = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
            } else if (value < 0.95F) {
                next = Blocks.DEEPSLATE_BRICKS.defaultBlockState();
            } else {
                next = Blocks.COBBLED_DEEPSLATE.defaultBlockState();
            }
        }
    }
}
