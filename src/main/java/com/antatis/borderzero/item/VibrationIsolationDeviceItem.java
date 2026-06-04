package com.antatis.borderzero.item;

import com.antatis.borderzero.debug.VibrationIsolationDeviceDebug;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.Heightmap;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class VibrationIsolationDeviceItem extends Item {

    private static final ResourceKey<Level> TARGET_DIMENSION = ResourceKey.create(
            Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath("border_zero", "eternal_shining_star_plains")
    );

    private static final int COOLDOWN_TICKS = 6000;
    private static final int SEARCH_RADIUS = 96;
    private static final int SEARCH_STEP = 4;
    private static final int SEARCH_Y_RANGE = 24;
    private static final int HIGH_AIR_FALLBACK_HEIGHT = 100;

    public VibrationIsolationDeviceItem(@NotNull Properties properties) {
        super(properties.stacksTo(1));
    }

    @SuppressWarnings("resource")
    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }

        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.fail(stack);
        }

        MinecraftServer server = serverPlayer.getServer();

        if (server == null) {
            return InteractionResultHolder.fail(stack);
        }

        boolean isInTargetDimension = serverPlayer.level().dimension().equals(TARGET_DIMENSION);

        boolean isInOverworld = serverPlayer.level().dimension().equals(Level.OVERWORLD);

        if (!isInTargetDimension && !isInOverworld) {
            serverPlayer.sendSystemMessage(
                    Component.translatable("message.border_zero.vibration_isolation_device.invalid_dimension")
                            .withStyle(ChatFormatting.RED)
            );
            return InteractionResultHolder.fail(stack);
        }

        ResourceKey<Level> destinationDimension = isInTargetDimension
                ? Level.OVERWORLD
                : TARGET_DIMENSION;

        ServerLevel destinationLevel = server.getLevel(destinationDimension);

        if (destinationLevel == null) {
            serverPlayer.sendSystemMessage(
                    Component.translatable("message.border_zero.vibration_isolation_device.dimension_missing")
                            .withStyle(ChatFormatting.RED)
            );
            return InteractionResultHolder.fail(stack);
        }

        double coordinateScale = DimensionType.getTeleportationScale(
                serverPlayer.level().dimensionType(),
                destinationLevel.dimensionType()
        );

        int targetX = Mth.floor(serverPlayer.getX() * coordinateScale);
        int targetZ = Mth.floor(serverPlayer.getZ() * coordinateScale);

        VibrationIsolationDeviceDebug.SearchTrace trace = VibrationIsolationDeviceDebug.beginSearch(
                serverPlayer,
                destinationDimension,
                coordinateScale,
                targetX,
                targetZ
        );

        TeleportTarget target = findTeleportTarget(destinationLevel, targetX, targetZ, trace);

        if (target == null) {
            VibrationIsolationDeviceDebug.recordFailure(trace);
            serverPlayer.sendSystemMessage(
                    Component.translatable("message.border_zero.vibration_isolation_device.dimension_cannot_find_pos")
                            .withStyle(ChatFormatting.RED)
            );
            return InteractionResultHolder.fail(stack);
        }

        BlockPos targetPos = target.pos;

        VibrationIsolationDeviceDebug.recordFound(trace, targetPos);

        serverPlayer.stopRiding();

        serverPlayer.level().playSound(
                null,
                serverPlayer.blockPosition(),
                SoundEvents.ILLUSIONER_MIRROR_MOVE,
                SoundSource.PLAYERS,
                1.0F,
                1.0F
        );

        serverPlayer.teleportTo(
                destinationLevel,
                targetPos.getX() + 0.5D,
                targetPos.getY(),
                targetPos.getZ() + 0.5D,
                serverPlayer.getYRot(),
                serverPlayer.getXRot()
        );

        destinationLevel.playSound(
                null,
                targetPos,
                SoundEvents.ILLUSIONER_MIRROR_MOVE,
                SoundSource.PLAYERS,
                1.0F,
                1.0F
        );

        if (target.slowFallingFallback) {
            com.antatis.borderzero.event.VibrationIsolationDeviceSlowFallHandler.begin(serverPlayer);
        }

        serverPlayer.getCooldowns().addCooldown(this, COOLDOWN_TICKS);

        if (isInTargetDimension) {
            serverPlayer.sendSystemMessage(
                    Component.translatable("message.border_zero.vibration_isolation_device.teleport_back")
                            .withStyle(ChatFormatting.AQUA)
            );
        } else {
            serverPlayer.sendSystemMessage(
                    Component.translatable("message.border_zero.vibration_isolation_device.teleport")
                            .withStyle(ChatFormatting.AQUA)
            );
        }

        return InteractionResultHolder.success(stack);
    }

    private static @NotNull TeleportTarget findTeleportTarget(
            @NotNull ServerLevel level,
            int centerX,
            int centerZ,
            @NotNull VibrationIsolationDeviceDebug.SearchTrace trace
    ) {
        loadChunkForColumn(level, centerX, centerZ);

        int centerY = level.getHeight(
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                centerX,
                centerZ
        );

        for (int radius = 0; radius <= SEARCH_RADIUS; radius += SEARCH_STEP) {
            BlockPos found = findDryTeleportPosOnSpiralRing(level, centerX, centerY, centerZ, radius, trace);

            if (found != null) {
                return new TeleportTarget(found, false);
            }
        }

        return new TeleportTarget(makeHighAirFallbackPos(level, centerX, centerY, centerZ), true);
    }

    private static @Nullable BlockPos findDryTeleportPosOnSpiralRing(
            @NotNull ServerLevel level,
            int centerX,
            int centerY,
            int centerZ,
            int radius,
            @NotNull VibrationIsolationDeviceDebug.SearchTrace trace
    ) {
        if (radius == 0) {
            return findDryTeleportPosInColumn(level, centerX, centerY, centerZ, trace);
        }

        for (int dx = -radius; dx <= radius; dx += SEARCH_STEP) {
            BlockPos found = findDryTeleportPosInColumn(level, centerX + dx, centerY, centerZ - radius, trace);

            if (found != null) {
                return found;
            }

            found = findDryTeleportPosInColumn(level, centerX + dx, centerY, centerZ + radius, trace);

            if (found != null) {
                return found;
            }
        }

        for (int dz = -radius + SEARCH_STEP; dz <= radius - SEARCH_STEP; dz += SEARCH_STEP) {
            BlockPos found = findDryTeleportPosInColumn(level, centerX - radius, centerY, centerZ + dz, trace);

            if (found != null) {
                return found;
            }

            found = findDryTeleportPosInColumn(level, centerX + radius, centerY, centerZ + dz, trace);

            if (found != null) {
                return found;
            }
        }

        return null;
    }

    private static @Nullable BlockPos findDryTeleportPosInColumn(
            @NotNull ServerLevel level,
            int x,
            int centerY,
            int z,
            @NotNull VibrationIsolationDeviceDebug.SearchTrace trace
    ) {
        loadChunkForColumn(level, x, z);

        for (int yOffset = 0; yOffset <= SEARCH_Y_RANGE; yOffset++) {
            BlockPos found = checkDryTeleportCandidate(level, x, centerY + yOffset, z, trace);

            if (found != null) {
                return found;
            }

            if (yOffset == 0) {
                continue;
            }

            found = checkDryTeleportCandidate(level, x, centerY - yOffset, z, trace);

            if (found != null) {
                return found;
            }
        }

        return null;
    }

    private static @Nullable BlockPos checkDryTeleportCandidate(
            @NotNull ServerLevel level,
            int x,
            int y,
            int z,
            @NotNull VibrationIsolationDeviceDebug.SearchTrace trace
    ) {
        int clampedY = Mth.clamp(y, level.getMinBuildHeight() + 1, level.getMaxBuildHeight() - 2);
        BlockPos candidate = new BlockPos(x, clampedY, z);

        VibrationIsolationDeviceDebug.recordColumn(trace, x, z, clampedY);
        VibrationIsolationDeviceDebug.recordCandidate(trace);

        if (isDrySolidTeleportPos(level, candidate)) {
            return candidate;
        }

        VibrationIsolationDeviceDebug.recordRejected(trace, level, candidate);

        return null;
    }

    private static @NotNull BlockPos makeHighAirFallbackPos(@NotNull ServerLevel level, int x, int surfaceY, int z) {
        int minY = level.getMinBuildHeight() + 2;
        int maxY = level.getMaxBuildHeight() - 2;
        int fallbackY = Mth.clamp(surfaceY + HIGH_AIR_FALLBACK_HEIGHT, minY, maxY);

        return new BlockPos(x, fallbackY, z);
    }

    private static void loadChunkForColumn(@NotNull ServerLevel level, int x, int z) {
        level.getChunk(
                SectionPos.blockToSectionCoord(x),
                SectionPos.blockToSectionCoord(z)
        );
    }

    private static boolean isDrySolidTeleportPos(@NotNull ServerLevel level, @NotNull BlockPos pos) {
        BlockPos belowPos = pos.below();
        BlockPos feetPos = pos;
        BlockPos headPos = pos.above();

        BlockState belowState = level.getBlockState(belowPos);
        BlockState feetState = level.getBlockState(feetPos);
        BlockState headState = level.getBlockState(headPos);

        boolean hasSolidGround = !belowState.getCollisionShape(level, belowPos).isEmpty();
        boolean feetClear = feetState.getCollisionShape(level, feetPos).isEmpty();
        boolean headClear = headState.getCollisionShape(level, headPos).isEmpty();
        boolean liquidClear = level.getFluidState(belowPos).isEmpty()
                && level.getFluidState(feetPos).isEmpty()
                && level.getFluidState(headPos).isEmpty();

        return hasSolidGround && feetClear && headClear && liquidClear;
    }

    private static final class TeleportTarget {
        private final BlockPos pos;
        private final boolean slowFallingFallback;

        private TeleportTarget(@NotNull BlockPos pos, boolean slowFallingFallback) {
            this.pos = pos;
            this.slowFallingFallback = slowFallingFallback;
        }
    }
}
