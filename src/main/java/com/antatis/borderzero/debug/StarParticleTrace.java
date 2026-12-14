package com.antatis.borderzero.debug;

import com.mojang.logging.LogUtils;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Temporary diagnostics for tracing shining-star particle creation from the
 * server send site through the client particle provider and first ticks.
 */
public final class StarParticleTrace {
    public static final String PREFIX = "[STARDBG-20260930]";
    public static final boolean ENABLED = true;

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final AtomicLong SERVER_ATTACK_SEQUENCE = new AtomicLong();
    private static final AtomicLong CLIENT_PARTICLE_SEQUENCE = new AtomicLong();

    private StarParticleTrace() {
    }

    public static long beginAttack(@NotNull String path, @NotNull String handMode, @NotNull Vec3 look) {
        if (!ENABLED) {
            return 0L;
        }

        long attackId = SERVER_ATTACK_SEQUENCE.incrementAndGet();
        LOGGER.info("{} side=server event=attack_begin attackId={} path={} handMode={} look={}",
                PREFIX, attackId, path, handMode, format(look));
        return attackId;
    }

    public static void logServerParticle(
            long attackId,
            @NotNull String source,
            @NotNull Vec3 point,
            int count,
            double xDist,
            double yDist,
            double zDist,
            double maxSpeed
    ) {
        if (!ENABLED) {
            return;
        }

        LOGGER.info("{} side=server event=send_particles attackId={} source={} point={} count={} args=({}, {}, {}) maxSpeed={}",
                PREFIX,
                attackId,
                source,
                format(point),
                count,
                format(xDist),
                format(yDist),
                format(zDist),
                format(maxSpeed));
    }

    public static void logServerEvent(@NotNull String event, @NotNull String detail) {
        if (ENABLED) {
            LOGGER.info("{} side=server event={} {}", PREFIX, event, detail);
        }
    }

    public static long beginClientParticle(
            @NotNull String source,
            @NotNull Vec3 position,
            @NotNull Vec3 velocity
    ) {
        if (!ENABLED) {
            return 0L;
        }

        long particleId = CLIENT_PARTICLE_SEQUENCE.incrementAndGet();
        LOGGER.info("{} side=client event=particle_create particleId={} source={} position={} velocity={}",
                PREFIX, particleId, source, format(position), format(velocity));
        return particleId;
    }

    public static void logClientTick(
            long particleId,
            int age,
            @NotNull Vec3 position,
            @NotNull Vec3 velocity
    ) {
        if (ENABLED && age <= 2) {
            LOGGER.info("{} side=client event=particle_tick particleId={} age={} position={} velocity={}",
                    PREFIX, particleId, age, format(position), format(velocity));
        }
    }

    public static void logClientEvent(@NotNull String event, @NotNull String detail) {
        if (ENABLED) {
            LOGGER.info("{} side=client event={} {}", PREFIX, event, detail);
        }
    }

    private static String format(@NotNull Vec3 value) {
        return "(" + format(value.x) + "," + format(value.y) + "," + format(value.z) + ")";
    }

    private static String format(double value) {
        return String.format(java.util.Locale.ROOT, "%.6f", value);
    }
}
