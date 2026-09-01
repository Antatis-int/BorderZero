package com.antatis.borderzero.event;

import com.antatis.borderzero.BorderZero;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.bus.api.SubscribeEvent;

import java.util.Optional;

import org.jetbrains.annotations.NotNull;
public class EternalShiningStarPlainsCropGrowthHandler {

    private static final ResourceKey<Level> TARGET_DIMENSION = ResourceKey.create(
            Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID, "eternal_shining_star_plains")
    );

    private static final String AGE_PROPERTY_NAME = "age";
    private static final int PLAYER_SAMPLE_COUNT = 12;
    private static final int HORIZONTAL_SAMPLE_RADIUS = 8;
    private static final int VERTICAL_SAMPLE_RADIUS = 4;

    @SubscribeEvent
    public void onLevelTick(@NotNull LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }

        if (!level.dimension().equals(TARGET_DIMENSION)) {
            return;
        }

        if (level.getGameRules().getInt(GameRules.RULE_RANDOMTICKING) <= 0) {
            return;
        }

        RandomSource random = level.random;

        for (ServerPlayer player : level.players()) {
            tickNearPlayer(level, random, player);
        }
    }

    private static void tickNearPlayer(@NotNull ServerLevel level, @NotNull RandomSource random, @NotNull ServerPlayer player) {
        BlockPos playerPos = player.blockPosition();

        for (int i = 0; i < PLAYER_SAMPLE_COUNT; i++) {
            BlockPos cropPos = playerPos.offset(
                    random.nextInt(HORIZONTAL_SAMPLE_RADIUS * 2 + 1) - HORIZONTAL_SAMPLE_RADIUS,
                    random.nextInt(VERTICAL_SAMPLE_RADIUS * 2 + 1) - VERTICAL_SAMPLE_RADIUS,
                    random.nextInt(HORIZONTAL_SAMPLE_RADIUS * 2 + 1) - HORIZONTAL_SAMPLE_RADIUS
            );

            if (!level.isLoaded(cropPos)) {
                continue;
            }

            BlockState cropState = level.getBlockState(cropPos);
            if (isCrop(cropState, level, cropPos)) {
                growCrop(level, random, cropPos, cropState);
            }
        }
    }

    private static boolean isCrop(@NotNull BlockState state, @NotNull ServerLevel level, @NotNull BlockPos pos) {
        Block block = state.getBlock();
        return (block instanceof CropBlock || block instanceof StemBlock)
                && findAgeProperty(state).isPresent();
    }

    private static void growCrop(@NotNull ServerLevel level, @NotNull RandomSource random, @NotNull BlockPos pos, @NotNull BlockState state) {
        Optional<IntegerProperty> ageProperty = findAgeProperty(state);
        if (ageProperty.isEmpty()) {
            return;
        }

        IntegerProperty age = ageProperty.get();
        int currentAge = state.getValue(age);
        int maxAge = age.getPossibleValues().stream().mapToInt(Integer::intValue).max().orElse(currentAge);
        boolean matureStem = currentAge >= maxAge && state.getBlock() instanceof StemBlock;
        if (currentAge >= maxAge && !matureStem) {
            return;
        }

        float growthSpeed = getGrowthSpeed(state.getBlock(), level, pos);
        int growthChance = Math.max(1, (int) (25.0F / growthSpeed) + 1);

        if (!CommonHooks.canCropGrow(level, pos, state, random.nextInt(growthChance) == 0)) {
            return;
        }

        if (currentAge < maxAge) {
            level.setBlock(pos, state.setValue(age, currentAge + 1), 2);
            CommonHooks.fireCropGrowPost(level, pos, state);
            return;
        }

        if (state.getBlock() instanceof StemBlock stemBlock) {
            state.randomTick(level, pos, random);
        }

        CommonHooks.fireCropGrowPost(level, pos, state);
    }

    private static @NotNull Optional<IntegerProperty> findAgeProperty(@NotNull BlockState state) {
        for (Property<?> property : state.getProperties()) {
            if (property instanceof IntegerProperty integerProperty
                    && AGE_PROPERTY_NAME.equals(integerProperty.getName())) {
                return Optional.of(integerProperty);
            }
        }

        return Optional.empty();
    }

    private static float getGrowthSpeed(@NotNull Block block, @NotNull BlockGetter level, @NotNull BlockPos pos) {
        BlockState cropState = level.getBlockState(pos);
        if (!(block instanceof CropBlock || block instanceof StemBlock)) {
            return 1.0F;
        }

        float growthSpeed = 1.0F;
        BlockPos soilCenter = pos.below();

        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                float soilSpeed = 0.0F;
                BlockPos soilPos = soilCenter.offset(x, 0, z);
                BlockState soilState = level.getBlockState(soilPos);

                if (soilState.canSustainPlant(level, soilPos, Direction.UP, cropState).isTrue()) {
                    soilSpeed = 1.0F;

                    if (soilState.isFertile(level, soilPos)) {
                        soilSpeed = 3.0F;
                    }
                }

                if (x != 0 || z != 0) {
                    soilSpeed /= 4.0F;
                }

                growthSpeed += soilSpeed;
            }
        }

        BlockPos north = pos.north();
        BlockPos south = pos.south();
        BlockPos west = pos.west();
        BlockPos east = pos.east();
        boolean sameCropWestEast = level.getBlockState(west).is(block) || level.getBlockState(east).is(block);
        boolean sameCropNorthSouth = level.getBlockState(north).is(block) || level.getBlockState(south).is(block);

        if (sameCropWestEast && sameCropNorthSouth) {
            return growthSpeed / 2.0F;
        }

        boolean sameCropDiagonal = level.getBlockState(west.north()).is(block)
                || level.getBlockState(east.north()).is(block)
                || level.getBlockState(east.south()).is(block)
                || level.getBlockState(west.south()).is(block);

        return sameCropDiagonal ? growthSpeed / 2.0F : growthSpeed;
    }
}


