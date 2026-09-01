package com.antatis.borderzero.event;

import com.antatis.borderzero.BorderZero;
//import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
//import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.bus.api.SubscribeEvent;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
public class VoidFallTeleportHandler {

    private static final ResourceKey<Level> SOURCE_DIMENSION = ResourceKey.create(
            Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID, "eternal_shining_star_plains")
    );

    //更改掉入虚空后传送到的维度
    private static final ResourceKey<Level> DESTINATION_DIMENSION = Level.OVERWORLD;

    //更改落入虚空多深后传送
    private static final int VOID_TRIGGER_DEPTH = 32;

    //检查安全位置的半径和步长
    private static final int SEARCH_RADIUS = 256;
    private static final int SEARCH_STEP = 4;
    private static final String VOID_ESCAPE_COOLDOWN_TAG = "BorderZeroVoidEscapeCooldown";

    @SubscribeEvent
    public void onPlayerTick(@NotNull PlayerTickEvent.Post event) {
        Player player = event.getEntity();

        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        if (serverPlayer.tickCount % 5 != 0) {
            return;
        }

        ServerLevel currentLevel = serverPlayer.serverLevel();

        if (!currentLevel.dimension().equals(SOURCE_DIMENSION)) {
            return;
        }

        double triggerY = currentLevel.getMinBuildHeight() - VOID_TRIGGER_DEPTH;

        if (serverPlayer.getY() > triggerY) {
            return;
        }

        long gameTime = currentLevel.getGameTime();

        long cooldownUntil = serverPlayer.getPersistentData().getLong(VOID_ESCAPE_COOLDOWN_TAG);

        if (gameTime < cooldownUntil) {
            return;
        }

        serverPlayer.getPersistentData().putLong(VOID_ESCAPE_COOLDOWN_TAG, gameTime + 20);

        MinecraftServer server = serverPlayer.getServer();

        if (server == null) {
            return;
        }

        ServerLevel destinationLevel = server.getLevel(DESTINATION_DIMENSION);

//        if (destinationLevel == null) {
//            serverPlayer.sendSystemMessage(
//                    Component.translatable("message.border_zero.void_fall_escape.dimension_missing")
//                            .withStyle(ChatFormatting.RED)
//            );
//            return;
//        }

        double coordinateScale = 0;
        if (destinationLevel != null) {
            coordinateScale = DimensionType.getTeleportationScale(
                    currentLevel.dimensionType(),
                    destinationLevel.dimensionType()
            );
        }

        int targetX = Mth.floor(serverPlayer.getX() * coordinateScale);
        int targetZ = Mth.floor(serverPlayer.getZ() * coordinateScale);

        BlockPos targetPos = findSafeTeleportPosNear(destinationLevel, targetX, targetZ);

        if (targetPos == null) {
            BlockPos spawnPos = null;
            if (destinationLevel != null) {
                spawnPos = destinationLevel.getSharedSpawnPos();
            }
            if (spawnPos != null) {
                targetPos = findSafeTeleportPosNear(destinationLevel, spawnPos.getX(), spawnPos.getZ());
            }
        }

//        if (targetPos == null) {
//            serverPlayer.sendSystemMessage(
//                    Component.translatable("message.border_zero.void_fall_escape.no_safe_pos")
//                            .withStyle(ChatFormatting.RED)
//            );
//            return;
//        }

        serverPlayer.stopRiding();

        serverPlayer.fallDistance = 0.0F;
        serverPlayer.setDeltaMovement(Vec3.ZERO);

        if (targetPos != null) {
            if (destinationLevel != null) {
                serverPlayer.teleportTo(
                        destinationLevel,
                        targetPos.getX() + 0.5D,
                        targetPos.getY(),
                        targetPos.getZ() + 0.5D,
                        serverPlayer.getYRot(),
                        serverPlayer.getXRot()
                );
            }
        }

        if (targetPos != null) {
            if (destinationLevel != null) {
                destinationLevel.playSound(
                        null,
                        targetPos,
                        SoundEvents.ILLUSIONER_MIRROR_MOVE,
                        SoundSource.PLAYERS,
                        1.0F,
                        0.8F
                );
            }
        }

//        serverPlayer.sendSystemMessage(
//                Component.translatable("message.border_zero.void_fall_escape.success")
//                        .withStyle(ChatFormatting.AQUA)
//        );
    }

    private static @Nullable BlockPos findSafeTeleportPosNear(@NotNull ServerLevel level, int centerX, int centerZ) {
        for (int radius = 0; radius <= SEARCH_RADIUS; radius += SEARCH_STEP) {
            for (int dx = -radius; dx <= radius; dx += SEARCH_STEP) {
                for (int dz = -radius; dz <= radius; dz += SEARCH_STEP) {
                    int x = centerX + dx;
                    int z = centerZ + dz;

                    int y = level.getHeight(
                            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                            x,
                            z
                    );

                    BlockPos candidate = new BlockPos(x, y, z);

                    if (isSafeTeleportPos(level, candidate)) {
                        return candidate;
                    }
                }
            }
        }

        return null;
    }

    private static boolean isSafeTeleportPos(@NotNull ServerLevel level, @NotNull BlockPos pos) {
        BlockPos belowPos = pos.below();
        BlockPos feetPos = pos;
        BlockPos headPos = pos.above();

        BlockState belowState = level.getBlockState(belowPos);
        BlockState feetState = level.getBlockState(feetPos);
        BlockState headState = level.getBlockState(headPos);

        boolean hasSolidGround = !belowState.getCollisionShape(level, belowPos).isEmpty();
        boolean feetClear = feetState.getCollisionShape(level, feetPos).isEmpty();
        boolean headClear = headState.getCollisionShape(level, headPos).isEmpty();

        boolean noLiquid =
                level.getFluidState(belowPos).isEmpty()
                        && level.getFluidState(feetPos).isEmpty()
                        && level.getFluidState(headPos).isEmpty();

        return hasSolidGround && feetClear && headClear && noLiquid;
    }
}


