package com.antatis.borderzero.event;

import com.antatis.borderzero.registry.ModBlocks;
import com.antatis.borderzero.registry.ModSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.bus.api.SubscribeEvent;

import org.jetbrains.annotations.NotNull;
public class ShiningCrystalOreSoundHandler {
    private static final int SEARCH_RADIUS = 5;
    private static final double SEARCH_RADIUS_SQR = SEARCH_RADIUS * SEARCH_RADIUS;
    private static final String COOLDOWN_UNTIL_TAG = "BorderZeroShiningCrystalOreSoundCooldownUntil";
    private static final int MIN_COOLDOWN_TICKS = 40;
    private static final int RANDOM_COOLDOWN_TICKS = 80;
    private static final float MIN_VOLUME = 0.15F;
    private static final float MAX_VOLUME = 1.0F;
    private static final float MIN_PITCH = 0.6F;
    private static final float MAX_PITCH = 1.4F;

    @SubscribeEvent
    public void onPlayerTick(@NotNull PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }

        if (serverPlayer.tickCount % 10 != 0) {
            return;
        }

        ServerLevel level = serverPlayer.serverLevel();
        long gameTime = level.getGameTime();
        if (serverPlayer.getPersistentData().getLong(COOLDOWN_UNTIL_TAG) > gameTime) {
            return;
        }

        BlockPos nearestOrePos = findNearestShiningCrystalOre(level, serverPlayer);
        if (nearestOrePos == null) {
            return;
        }

        Vec3 oreCenter = Vec3.atCenterOf(nearestOrePos);
        double distance = Math.sqrt(serverPlayer.distanceToSqr(oreCenter));
        float distanceFactor = 1.0F - Mth.clamp((float) (distance / SEARCH_RADIUS), 0.0F, 1.0F);
        float volume = Mth.lerp(distanceFactor, MIN_VOLUME, MAX_VOLUME);
        float pitch = Mth.nextFloat(level.random, MIN_PITCH, MAX_PITCH);

        level.playSound(
                null,
                nearestOrePos,
                ModSoundEvents.SHINING_CRYSTAL_ORE_BURST.get(),
                SoundSource.BLOCKS,
                volume,
                pitch
        );

        serverPlayer.getPersistentData().putLong(
                COOLDOWN_UNTIL_TAG,
                gameTime + MIN_COOLDOWN_TICKS + level.random.nextInt(RANDOM_COOLDOWN_TICKS + 1)
        );
    }

    private static @NotNull BlockPos findNearestShiningCrystalOre(@NotNull ServerLevel level, @NotNull ServerPlayer player) {
        BlockPos playerPos = player.blockPosition();
        BlockPos nearestPos = null;
        double nearestDistanceSqr = Double.MAX_VALUE;

        for (BlockPos pos : BlockPos.betweenClosed(
                playerPos.offset(-SEARCH_RADIUS, -SEARCH_RADIUS, -SEARCH_RADIUS),
                playerPos.offset(SEARCH_RADIUS, SEARCH_RADIUS, SEARCH_RADIUS)
        )) {
            Vec3 center = Vec3.atCenterOf(pos);
            double distanceSqr = player.distanceToSqr(center);
            if (distanceSqr > SEARCH_RADIUS_SQR || distanceSqr >= nearestDistanceSqr) {
                continue;
            }

            BlockState state = level.getBlockState(pos);
            if (!state.is(ModBlocks.SHINING_CRYSTAL_ORE.get())) {
                continue;
            }

            nearestDistanceSqr = distanceSqr;
            nearestPos = pos.immutable();
        }

        return nearestPos;
    }
}


