package com.antatis.borderzero.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

public class ShiningStarParticle extends TextureSheetParticle {
    private static final int SPRITE_FRAME_COUNT = 8;
    private static final int SPRITE_FRAME_TIME = 2;
    private static final int LIFETIME = SPRITE_FRAME_COUNT * SPRITE_FRAME_TIME;
    private final SpriteSet spriteSet;

    protected ShiningStarParticle(
            ClientLevel level,
            double x,
            double y,
            double z,
            double xd,
            double yd,
            double zd,
            SpriteSet spriteSet
    ) {
        super(level, x, y, z, xd, yd, zd);
        this.spriteSet = spriteSet;
        this.friction = 0.96F;
        this.quadSize = 0.18F;
        this.lifetime = LIFETIME;
        this.hasPhysics = false;
        this.setSpriteFromAge(spriteSet);
    }

    @Override
    public void tick() {
        super.tick();
        this.setSpriteFromAge(this.spriteSet);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {

        private final SpriteSet spriteSet;

        public Provider(SpriteSet spriteSet) {
            this.spriteSet = spriteSet;
        }

        @Override
        public Particle createParticle(
                SimpleParticleType type,
                ClientLevel level,
                double x,
                double y,
                double z,
                double xd,
                double yd,
                double zd
        ) {
            return new ShiningStarParticle(level, x, y, z, xd, yd, zd, this.spriteSet);
        }
    }
}
