package com.antatis.borderzero.debug;

import com.antatis.borderzero.Config;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;

import java.util.EnumMap;
import java.util.Map;

import org.jetbrains.annotations.NotNull;
public final class VibrationIsolationDeviceDebug {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String PREFIX = "[DEBUG-VIBRATION-ISOLATION]";
    private static final int SAMPLE_LIMIT = 8;

    private VibrationIsolationDeviceDebug() {
    }

    public static @NotNull SearchTrace beginSearch(
            @NotNull ServerPlayer player,
            @NotNull ResourceKey<Level> destinationDimension,
            double coordinateScale,
            int centerX,
            int centerZ
    ) {
        if (!isEnabled()) {
            return SearchTrace.disabled();
        }

        SearchTrace trace = new SearchTrace(
                player.level().dimension().location().toString(),
                destinationDimension.location().toString(),
                player.getX(),
                player.getY(),
                player.getZ(),
                coordinateScale,
                centerX,
                centerZ
        );

        LOGGER.info(
                "{} begin player={} source={} destination={} playerPos=({}, {}, {}) scale={} center=({}, {})",
                PREFIX,
                player.getGameProfile().getName(),
                trace.sourceDimension,
                trace.destinationDimension,
                trace.playerX,
                trace.playerY,
                trace.playerZ,
                trace.coordinateScale,
                trace.centerX,
                trace.centerZ
        );

        return trace;
    }

    private static boolean isEnabled() {
        return Config.vibrationIsolationDeviceDebugLog;
    }

    public static void recordColumn(@NotNull SearchTrace trace, int x, int z, int startY) {
        if (!trace.enabled) {
            return;
        }

        trace.columnsChecked++;
        trace.minStartY = Math.min(trace.minStartY, startY);
        trace.maxStartY = Math.max(trace.maxStartY, startY);
    }

    public static void recordCandidate(@NotNull SearchTrace trace) {
        if (!trace.enabled) {
            return;
        }

        trace.positionsChecked++;
    }

    public static void recordRejected(@NotNull SearchTrace trace, @NotNull ServerLevel level, @NotNull BlockPos pos) {
        if (!trace.enabled) {
            return;
        }

        RejectReason reason = getRejectReason(level, pos);
        trace.rejectCounts.merge(reason, 1, Integer::sum);

        if (trace.samples.length() == 0) {
            trace.samples.append(reason).append("@").append(formatPos(pos));
        } else if (trace.sampleCount < SAMPLE_LIMIT) {
            trace.samples.append("; ").append(reason).append("@").append(formatPos(pos));
        }

        trace.sampleCount++;
    }

    public static void recordFound(@NotNull SearchTrace trace, @NotNull BlockPos pos) {
        if (!trace.enabled) {
            return;
        }

        LOGGER.info(
                "{} found destination={} center=({}, {}) result={} columnsChecked={} positionsChecked={} startYRange={}..{} rejects={} samples={}",
                PREFIX,
                trace.destinationDimension,
                trace.centerX,
                trace.centerZ,
                formatPos(pos),
                trace.columnsChecked,
                trace.positionsChecked,
                trace.minStartY == Integer.MAX_VALUE ? "none" : trace.minStartY,
                trace.maxStartY == Integer.MIN_VALUE ? "none" : trace.maxStartY,
                formatRejectCounts(trace.rejectCounts),
                trace.samples
        );
    }

    public static void recordFailure(@NotNull SearchTrace trace) {
        if (!trace.enabled) {
            return;
        }

        LOGGER.warn(
                "{} failed source={} destination={} playerPos=({}, {}, {}) scale={} center=({}, {}) columnsChecked={} positionsChecked={} startYRange={}..{} rejects={} samples={}",
                PREFIX,
                trace.sourceDimension,
                trace.destinationDimension,
                trace.playerX,
                trace.playerY,
                trace.playerZ,
                trace.coordinateScale,
                trace.centerX,
                trace.centerZ,
                trace.columnsChecked,
                trace.positionsChecked,
                trace.minStartY == Integer.MAX_VALUE ? "none" : trace.minStartY,
                trace.maxStartY == Integer.MIN_VALUE ? "none" : trace.maxStartY,
                formatRejectCounts(trace.rejectCounts),
                trace.samples
        );
    }

    public static void recordPlatformCreated(@NotNull SearchTrace trace, @NotNull BlockPos pos, int platformY) {
        if (!trace.enabled) {
            return;
        }

        LOGGER.info(
                "{} platform_created destination={} center=({}, {}) platformY={} result={}",
                PREFIX,
                trace.destinationDimension,
                trace.centerX,
                trace.centerZ,
                platformY,
                formatPos(pos)
        );
    }

    public static void recordPlatformSkipped(@NotNull SearchTrace trace, @NotNull BlockPos pos, @NotNull String reason) {
        if (!trace.enabled || trace.platformSkipSamples >= SAMPLE_LIMIT) {
            return;
        }

        trace.platformSkipSamples++;

        LOGGER.info(
                "{} platform_skipped destination={} center=({}, {}) reason={} pos={}",
                PREFIX,
                trace.destinationDimension,
                trace.centerX,
                trace.centerZ,
                reason,
                formatPos(pos)
        );
    }

    public static @NotNull RejectReason getRejectReason(@NotNull ServerLevel level, @NotNull BlockPos pos) {
        BlockPos belowPos = pos.below();
        BlockPos feetPos = pos;
        BlockPos headPos = pos.above();

        BlockState belowState = level.getBlockState(belowPos);
        BlockState feetState = level.getBlockState(feetPos);
        BlockState headState = level.getBlockState(headPos);

        if (belowState.getCollisionShape(level, belowPos).isEmpty()) {
            return RejectReason.NO_SOLID_GROUND;
        }

        if (!feetState.getCollisionShape(level, feetPos).isEmpty()) {
            return RejectReason.FEET_BLOCKED;
        }

        if (!headState.getCollisionShape(level, headPos).isEmpty()) {
            return RejectReason.HEAD_BLOCKED;
        }

        if (!level.getFluidState(belowPos).isEmpty()) {
            return RejectReason.LIQUID_BELOW;
        }

        if (!level.getFluidState(feetPos).isEmpty()) {
            return RejectReason.LIQUID_FEET;
        }

        if (!level.getFluidState(headPos).isEmpty()) {
            return RejectReason.LIQUID_HEAD;
        }

        return RejectReason.SAFE;
    }

    private static @NotNull String formatRejectCounts(@NotNull Map<RejectReason, Integer> counts) {
        if (counts.isEmpty()) {
            return "{}";
        }

        StringBuilder builder = new StringBuilder("{");
        boolean first = true;

        for (Map.Entry<RejectReason, Integer> entry : counts.entrySet()) {
            if (!first) {
                builder.append(", ");
            }

            builder.append(entry.getKey()).append("=").append(entry.getValue());
            first = false;
        }

        return builder.append("}").toString();
    }

    private static @NotNull String formatPos(@NotNull BlockPos pos) {
        return "(" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + ")";
    }

    public enum RejectReason {
        SAFE,
        NO_SOLID_GROUND,
        FEET_BLOCKED,
        HEAD_BLOCKED,
        LIQUID_BELOW,
        LIQUID_FEET,
        LIQUID_HEAD
    }

    public static final class SearchTrace {
        private static final SearchTrace DISABLED = new SearchTrace();

        private final boolean enabled;
        private final String sourceDimension;
        private final String destinationDimension;
        private final double playerX;
        private final double playerY;
        private final double playerZ;
        private final double coordinateScale;
        private final int centerX;
        private final int centerZ;
        private final EnumMap<RejectReason, Integer> rejectCounts;
        private final StringBuilder samples;
        private int columnsChecked;
        private int positionsChecked;
        private int minStartY;
        private int maxStartY;
        private int sampleCount;
        private int platformSkipSamples;

        private SearchTrace() {
            this.enabled = false;
            this.sourceDimension = "";
            this.destinationDimension = "";
            this.playerX = 0.0D;
            this.playerY = 0.0D;
            this.playerZ = 0.0D;
            this.coordinateScale = 0.0D;
            this.centerX = 0;
            this.centerZ = 0;
            this.rejectCounts = new EnumMap<>(RejectReason.class);
            this.samples = new StringBuilder();
            this.minStartY = Integer.MAX_VALUE;
            this.maxStartY = Integer.MIN_VALUE;
        }

        private SearchTrace(
                @NotNull String sourceDimension,
                @NotNull String destinationDimension,
                double playerX,
                double playerY,
                double playerZ,
                double coordinateScale,
                int centerX,
                int centerZ
        ) {
            this.enabled = true;
            this.sourceDimension = sourceDimension;
            this.destinationDimension = destinationDimension;
            this.playerX = playerX;
            this.playerY = playerY;
            this.playerZ = playerZ;
            this.coordinateScale = coordinateScale;
            this.centerX = centerX;
            this.centerZ = centerZ;
            this.rejectCounts = new EnumMap<>(RejectReason.class);
            this.samples = new StringBuilder();
            this.minStartY = Integer.MAX_VALUE;
            this.maxStartY = Integer.MIN_VALUE;
        }

        private static @NotNull SearchTrace disabled() {
            return DISABLED;
        }
    }
}
