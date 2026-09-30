package com.antatis.borderzero.client.particle;

import com.antatis.borderzero.debug.StarParticleTrace;
import com.antatis.borderzero.registry.ModParticles;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

import org.jetbrains.annotations.NotNull;
public class ShiningStarParticle extends TextureSheetParticle {
    private static final int SPRITE_FRAME_COUNT = 8;
    private static final int SPRITE_FRAME_TIME = 2;
    private static final int LIFETIME = SPRITE_FRAME_COUNT * SPRITE_FRAME_TIME;
    private final SpriteSet spriteSet;
    private final long traceParticleId;

    protected ShiningStarParticle(
            @NotNull ClientLevel level,
            double x,
            double y,
            double z,
            double xd,
            double yd,
            double zd,
            @NotNull SpriteSet spriteSet,
            boolean exactVelocity,
            @NotNull String traceSource
    ) {
        super(level, x, y, z, exactVelocity ? 0.0D : xd, exactVelocity ? 0.0D : yd, exactVelocity ? 0.0D : zd);
        if (exactVelocity) {
            this.setParticleSpeed(xd, yd, zd);
        }
        this.spriteSet = spriteSet;
        this.traceParticleId = StarParticleTrace.beginClientParticle(
                traceSource,
                new net.minecraft.world.phys.Vec3(x, y, z),
                new net.minecraft.world.phys.Vec3(this.xd, this.yd, this.zd)
        );
        this.friction = 0.96F;
        this.quadSize = exactVelocity
                ? 0.15F + this.random.nextFloat() * 0.08F
                : 0.18F;
        this.lifetime = exactVelocity
                ? LIFETIME - this.random.nextInt(3)
                : LIFETIME;
        if (exactVelocity) {
            this.age = this.random.nextInt(3);
        }
        this.hasPhysics = false;
        this.setSpriteFromAge(spriteSet);
    }

    @Override
    public void tick() {
        super.tick();
        StarParticleTrace.logClientTick(
                this.traceParticleId,
                this.age,
                new net.minecraft.world.phys.Vec3(this.x, this.y, this.z),
                new net.minecraft.world.phys.Vec3(this.xd, this.yd, this.zd)
        );
        this.setSpriteFromAge(this.spriteSet);
    }

    @Override
    public @NotNull ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {

        private final SpriteSet spriteSet;

        public Provider(@NotNull SpriteSet spriteSet) {
            this.spriteSet = spriteSet;
        }

        @Override
        public @NotNull Particle createParticle(
                @NotNull SimpleParticleType type,
                @NotNull ClientLevel level,
                double x,
                double y,
                double z,
                double xd,
                double yd,
                double zd
            ) {
            String traceSource = type == ModParticles.STARLIGHT_PARTICLE.get()
                    ? "starlight"
                    : "dust_light_blade_or_other";
            return new ShiningStarParticle(level, x, y, z, xd, yd, zd, this.spriteSet, false, traceSource);
        }
    }

    public static class DirectedProvider implements ParticleProvider<SimpleParticleType> {

        private final SpriteSet spriteSet;

        public DirectedProvider(@NotNull SpriteSet spriteSet) {
            this.spriteSet = spriteSet;
        }

        @Override
        public @NotNull Particle createParticle(
                @NotNull SimpleParticleType type,
                @NotNull ClientLevel level,
                double x,
                double y,
                double z,
                double xd,
                double yd,
                double zd
        ) {
            return new ShiningStarParticle(
                    level,
                    x,
                    y,
                    z,
                    xd,
                    yd,
                    zd,
                    this.spriteSet,
                    true,
                    "dust_light_blade_directed"
            );
        }
    }
}
