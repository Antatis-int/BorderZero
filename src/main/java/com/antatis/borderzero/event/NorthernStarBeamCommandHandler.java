package com.antatis.borderzero.event;

import com.antatis.borderzero.entity.NorthernStarBeamArrowEntity;
import com.antatis.borderzero.registry.ModSoundEvents;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.jetbrains.annotations.NotNull;

public class NorthernStarBeamCommandHandler {
    private static final float VELOCITY = 3.0F;
    private static final float INACCURACY = 0.0F;
    private static final double SPAWN_FORWARD_OFFSET = 0.5D;
    private static final double SPAWN_DOWN_OFFSET = 0.1D;

    @SubscribeEvent
    public void registerCommands(@NotNull RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(
                Commands.literal("borderzero")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("northern_star_beam")
                                .executes(context -> fire(context.getSource())))
        );
    }

    private static int fire(@NotNull CommandSourceStack source) {
        ServerPlayer player;

        try {
            player = source.getPlayerOrException();
        } catch (Exception ignored) {
            return 0;
        }

        ServerLevel level = player.serverLevel();
        Vec3 look = player.getLookAngle();
        Vec3 spawnPosition = player.getEyePosition()
                .add(look.scale(SPAWN_FORWARD_OFFSET))
                .subtract(0.0D, SPAWN_DOWN_OFFSET, 0.0D);

        NorthernStarBeamArrowEntity arrow = new NorthernStarBeamArrowEntity(level, player);
        arrow.moveTo(
                spawnPosition.x,
                spawnPosition.y,
                spawnPosition.z,
                player.getYRot(),
                player.getXRot()
        );
        arrow.shoot(look.x, look.y, look.z, VELOCITY, INACCURACY);

        level.addFreshEntity(arrow);
        level.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                ModSoundEvents.MICRO_VESPAR_STAR_LASER_FIRE.get(),
                SoundSource.PLAYERS,
                1.0F,
                1.4F
        );

        return 1;
    }
}
