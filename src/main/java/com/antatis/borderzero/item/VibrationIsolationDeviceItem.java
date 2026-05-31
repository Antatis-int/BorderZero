package com.antatis.borderzero.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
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

public class VibrationIsolationDeviceItem extends Item {

    private static final ResourceKey<Level> TARGET_DIMENSION = ResourceKey.create(
            Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath("border_zero", "eternal_shining_star_plains")
    );

    private static final int COOLDOWN_TICKS = 6000;

    public VibrationIsolationDeviceItem(Properties properties) {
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

        BlockPos targetPos = findSafeTeleportPosNear(destinationLevel, targetX, targetZ);

        if (targetPos == null) {
            serverPlayer.sendSystemMessage(
                    Component.translatable("message.border_zero.vibration_isolation_device.dimension_cannot_find_pos")
                            .withStyle(ChatFormatting.RED)
            );
            return InteractionResultHolder.fail(stack);
        }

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

    private static BlockPos findSafeTeleportPosNear(ServerLevel level, int centerX, int centerZ) {
        for (int radius = 0; radius <= 16; radius += 4) {
            for (int dx = -radius; dx <= radius; dx += 4) {
                for (int dz = -radius; dz <= radius; dz += 4) {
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

        int fallbackY = level.getHeight(
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                centerX,
                centerZ
        );

        BlockPos fallback = new BlockPos(centerX, fallbackY, centerZ);

        if (isSafeTeleportPos(level, fallback)) {
            return fallback;
        }

        return null;
    }

    private static boolean isSafeTeleportPos(ServerLevel level, BlockPos pos) {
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
