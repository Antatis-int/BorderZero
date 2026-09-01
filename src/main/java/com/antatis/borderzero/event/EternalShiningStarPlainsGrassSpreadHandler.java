package com.antatis.borderzero.event;

import com.antatis.borderzero.BorderZero;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.SnowyDirtBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LightEngine;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import org.jetbrains.annotations.NotNull;

public class EternalShiningStarPlainsGrassSpreadHandler {

    private static final ResourceKey<Level> TARGET_DIMENSION = ResourceKey.create(
            Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID, "eternal_shining_star_plains")
    );

    private static final int PLAYER_SAMPLE_COUNT = 6;
    private static final int HORIZONTAL_SAMPLE_RADIUS = 8;
    private static final int VERTICAL_SAMPLE_RADIUS = 4;
    private static final int SPREAD_ATTEMPTS = 4;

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
            BlockPos grassPos = playerPos.offset(
                    random.nextInt(HORIZONTAL_SAMPLE_RADIUS * 2 + 1) - HORIZONTAL_SAMPLE_RADIUS,
                    random.nextInt(VERTICAL_SAMPLE_RADIUS * 2 + 1) - VERTICAL_SAMPLE_RADIUS,
                    random.nextInt(HORIZONTAL_SAMPLE_RADIUS * 2 + 1) - HORIZONTAL_SAMPLE_RADIUS
            );

            if (!level.getBlockState(grassPos).is(Blocks.GRASS_BLOCK)) {
                continue;
            }

            spreadFromGrass(level, random, grassPos);
        }
    }

    private static void spreadFromGrass(@NotNull ServerLevel level, @NotNull RandomSource random, @NotNull BlockPos sourcePos) {
        BlockState grassState = Blocks.GRASS_BLOCK.defaultBlockState();

        if (!canRemainGrass(grassState, level, sourcePos)) {
            return;
        }

        for (int i = 0; i < SPREAD_ATTEMPTS; i++) {
            BlockPos targetPos = sourcePos.offset(
                    random.nextInt(3) - 1,
                    random.nextInt(5) - 3,
                    random.nextInt(3) - 1
            );

            if (!level.isLoaded(targetPos) || !level.getBlockState(targetPos).is(Blocks.DIRT)) {
                continue;
            }

            if (canPropagate(level, targetPos)) {
                boolean snowy = level.getBlockState(targetPos.above()).is(Blocks.SNOW);
                level.setBlockAndUpdate(
                        targetPos,
                        grassState.setValue(SnowyDirtBlock.SNOWY, snowy)
                );
            }
        }
    }

    private static boolean canPropagate(@NotNull ServerLevel level, @NotNull BlockPos pos) {
        return canRemainGrass(Blocks.GRASS_BLOCK.defaultBlockState(), level, pos)
                && !level.getFluidState(pos.above()).is(FluidTags.WATER);
    }

    private static boolean canRemainGrass(@NotNull BlockState state, @NotNull ServerLevel level, @NotNull BlockPos pos) {
        BlockPos abovePos = pos.above();
        BlockState aboveState = level.getBlockState(abovePos);

        if (aboveState.is(Blocks.SNOW) && aboveState.getValue(SnowLayerBlock.LAYERS) == 1) {
            return true;
        }

        if (aboveState.getFluidState().getAmount() == 8) {
            return false;
        }

        int lightBlock = LightEngine.getLightBlockInto(
                level,
                state,
                pos,
                aboveState,
                abovePos,
                Direction.UP,
                aboveState.getLightBlock(level, abovePos)
        );

        return lightBlock < level.getMaxLightLevel();
    }
}


