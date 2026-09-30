package com.antatis.borderzero.entity;

import com.antatis.borderzero.debug.StarParticleTrace;
import com.antatis.borderzero.registry.ModDamageTypes;
import com.antatis.borderzero.registry.ModEntities;
import com.antatis.borderzero.registry.ModItems;
import com.antatis.borderzero.registry.ModParticles;
import com.antatis.borderzero.registry.ModSoundEvents;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public class ShiningCrystalArrowEntity extends AbstractArrow implements GeoEntity {
    private static final double BURST_RADIUS = 4.0D;
    private static final double PARTICLE_Y_OFFSET = -0.25D;
    private static final int TRAIL_PARTICLE_COUNT = 2;
    private static final int BURST_WAVES = 5;
    private static final int BURST_PARTICLES_PER_WAVE = 32;
    private static final double BURST_INITIAL_SPEED = 0.18D;
    private static final float BURST_BASE_DAMAGE = 5.0F;
    private static final float MIN_DIRECT_HIT_DAMAGE = 1.0F;
    private static final float MAX_DIRECT_HIT_DAMAGE = 10.0F;
    private static final float POWER_BONUS_PER_LEVEL = 0.25F;
    private static final float FULLY_CHARGED_VELOCITY = 2.9F;

    private boolean burst;
    private float launchPower = 1.0F;
    private boolean fullyCharged;

    private final AnimatableInstanceCache animationCache =
            GeckoLibUtil.createInstanceCache(this);

    public ShiningCrystalArrowEntity(@NotNull EntityType<? extends ShiningCrystalArrowEntity> entityType, @NotNull Level level) {
        super(entityType, level);
        configure();
    }

    public ShiningCrystalArrowEntity(@NotNull Level level, @NotNull LivingEntity owner) {
        this(ModEntities.SHINING_CRYSTAL_ARROW.get(), level, owner, new ItemStack(ModItems.SHINING_CRYSTAL_ARROW.get()), owner.getMainHandItem());
    }

    public ShiningCrystalArrowEntity(@NotNull Level level, @NotNull LivingEntity owner, @NotNull ItemStack pickupStack, @Nullable ItemStack weaponStack) {
        this(ModEntities.SHINING_CRYSTAL_ARROW.get(), level, owner, pickupStack, weaponStack);
    }

    protected ShiningCrystalArrowEntity(@NotNull EntityType<? extends ShiningCrystalArrowEntity> entityType, @NotNull Level level, @NotNull LivingEntity owner) {
        this(entityType, level, owner, new ItemStack(ModItems.SHINING_CRYSTAL_ARROW.get()), owner.getMainHandItem());
    }

    protected ShiningCrystalArrowEntity(@NotNull EntityType<? extends ShiningCrystalArrowEntity> entityType, @NotNull Level level, @NotNull LivingEntity owner, @NotNull ItemStack pickupStack, @Nullable ItemStack weaponStack) {
        super(entityType, owner, level, pickupStack, weaponStack);
        configure();
        applyPowerEnchantment(owner);
    }

    private void configure() {
        this.setNoGravity(true);
        this.pickup = Pickup.DISALLOWED;
    }

    @Override
    public void shoot(double x, double y, double z, float velocity, float inaccuracy) {
        this.launchPower = Mth.clamp(velocity / 3.0F, 0.0F, 1.0F);
        this.fullyCharged = velocity >= FULLY_CHARGED_VELOCITY;
        super.shoot(x, y, z, velocity * getVelocityMultiplier(), inaccuracy);
        this.setCritArrow(false);
    }

    @Override
    public void shootFromRotation(@NotNull Entity shooter, float xRot, float yRot, float pitchOffset, float velocity, float inaccuracy) {
        this.launchPower = Mth.clamp(velocity / 3.0F, 0.0F, 1.0F);
        this.fullyCharged = velocity >= FULLY_CHARGED_VELOCITY;
        super.shootFromRotation(shooter, xRot, yRot, pitchOffset, velocity * getVelocityMultiplier(), inaccuracy);
        this.setCritArrow(false);
    }

    @Override
    public void setCritArrow(boolean critArrow) {
        if (critArrow) {
            this.fullyCharged = true;
        }

        super.setCritArrow(false);
    }

    private void applyPowerEnchantment(@NotNull LivingEntity owner) {
        int powerLevel = EnchantmentHelper.getEnchantmentLevel(
                owner.registryAccess()
                        .registryOrThrow(Registries.ENCHANTMENT)
                        .getHolderOrThrow(Enchantments.POWER),
                owner
        );
        if (powerLevel > 0) {
            this.setBaseDamage(this.getBaseDamage() + powerLevel * POWER_BONUS_PER_LEVEL);
        }
    }

    @Override
    public void tick() {
        this.setNoGravity(true);
        Vec3 movementBeforeTick = this.getDeltaMovement();

        if (handleFriendlyFireBlockedPlayerHit(movementBeforeTick)) {
            return;
        }

        super.tick();
        keepCurrentSpeed(movementBeforeTick);
        spawnTrailParticles();
    }

    @Override
    protected void onHitEntity(@NotNull EntityHitResult result) {
        float directHitDamage = damageDirectHit(result.getEntity());
        burst(result.getLocation(), directHitDamage);
    }

    @Override
    protected void onHitBlock(@NotNull BlockHitResult result) {
        burst(result.getLocation(), computeDirectHitDamage());
    }

    private void burst(@NotNull Vec3 center, float directHitDamage) {
        if (this.burst) {
            return;
        }

        this.burst = true;

        if (this.level() instanceof ServerLevel serverLevel) {
            DamageSource damageSource = createBlasterDamageSource(serverLevel);
            float burstDamage = getBurstBaseDamage() + directHitDamage * getBurstDirectHitDamageMultiplier();
            double burstRadius = getBurstRadius();
            AABB area = AABB.ofSize(center, burstRadius * 2.0D, burstRadius * 2.0D, burstRadius * 2.0D);

            Entity owner = this.getOwner();

            for (LivingEntity target : serverLevel.getEntitiesOfClass(LivingEntity.class, area, Entity::isAlive)) {
                if (target == owner) {
                    continue;
                }

                if (target.distanceToSqr(center) <= burstRadius * burstRadius) {
                    if (target.hurt(damageSource, burstDamage)) {
                        onBurstAffectTarget(serverLevel, target, center);
                    }
                }
            }

            serverLevel.playSound(
                    null,
                    center.x,
                    center.y,
                    center.z,
                    getBurstSound().get(),
                    SoundSource.PLAYERS,
                    1.2F,
                    0.7F + serverLevel.random.nextFloat() * 0.6F
            );
            spawnBurstParticles(serverLevel, center.add(0.0D, PARTICLE_Y_OFFSET, 0.0D), burstRadius);
        }

        this.discard();
    }

    private float damageDirectHit(@NotNull Entity target) {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return 0.0F;
        }

        float directDamage = computeDirectHitDamage();
        return target.hurt(createBlasterDamageSource(serverLevel), directDamage) ? directDamage : 0.0F;
    }

    private boolean handleFriendlyFireBlockedPlayerHit(@NotNull Vec3 movement) {
        if (!(this.level() instanceof ServerLevel serverLevel) || this.burst || !this.isAlive()) {
            return false;
        }

        Entity owner = this.getOwner();
        if (!(owner instanceof Player ownerPlayer) || movement.lengthSqr() <= 0.0D) {
            return false;
        }

        Vec3 start = this.position();
        Vec3 end = start.add(movement);
        HitResult blockHit = serverLevel.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (blockHit.getType() != HitResult.Type.MISS) {
            end = blockHit.getLocation();
        }

        AABB scanBox = this.getBoundingBox().expandTowards(movement).inflate(1.0D);
        Player target = findFriendlyFireBlockedPlayer(serverLevel, ownerPlayer, start, end, scanBox);
        if (target == null) {
            return false;
        }

        this.onHitEntity(new EntityHitResult(target));
        return true;
    }

    private @Nullable Player findFriendlyFireBlockedPlayer(@NotNull ServerLevel serverLevel, @NotNull Player ownerPlayer, @NotNull Vec3 start, @NotNull Vec3 end, @NotNull AABB scanBox) {
        double closestDistance = Double.MAX_VALUE;
        Player closestTarget = null;

        for (Player target : serverLevel.getEntitiesOfClass(Player.class, scanBox, Entity::canBeHitByProjectile)) {
            if (target == ownerPlayer || target.getRootVehicle() == ownerPlayer.getRootVehicle() || ownerPlayer.canHarmPlayer(target)) {
                continue;
            }

            AABB targetBox = target.getBoundingBox().inflate(0.3D);
            Optional<Vec3> hitLocation = targetBox.clip(start, end);
            if (hitLocation.isEmpty()) {
                continue;
            }

            double distance = start.distanceToSqr(hitLocation.get());
            if (distance < closestDistance) {
                closestDistance = distance;
                closestTarget = target;
            }
        }

        return closestTarget;
    }

    protected float computeDirectHitDamage() {
        int damage = Mth.ceil(Mth.lerp(this.launchPower, MIN_DIRECT_HIT_DAMAGE, MAX_DIRECT_HIT_DAMAGE));

        if (this.fullyCharged) {
            long bonus = this.random.nextInt(damage / 2 + 2);
            damage = (int) Math.min(bonus + damage, Integer.MAX_VALUE);
        }

        return damage * getDirectHitDamageMultiplier();
    }

    private @NotNull DamageSource createBlasterDamageSource(@NotNull ServerLevel serverLevel) {
        return new DamageSource(
                serverLevel.registryAccess()
                        .registryOrThrow(Registries.DAMAGE_TYPE)
                        .getHolderOrThrow(ModDamageTypes.BLASTER),
                this,
                this.getOwner()
        );
    }

    private void spawnBurstParticles(@NotNull ServerLevel serverLevel, @NotNull Vec3 center, double burstRadius) {
        int burstWaves = getBurstWaves();
        int particlesPerWave = getBurstParticlesPerWave();
        double initialSpeed = getBurstInitialParticleSpeed();

        for (int wave = 0; wave < burstWaves; wave++) {
            double radius = burstRadius * (wave + 1) / burstWaves;
            double speed = initialSpeed * (1.0D - wave * 0.12D);

            for (int i = 0; i < particlesPerWave; i++) {
                Vec3 direction = randomUnitVector(serverLevel);
                Vec3 position = center.add(direction.scale(radius));

                StarParticleTrace.logServerParticle(
                        0L,
                        "shining_crystal_arrow.burst",
                        position,
                        0,
                        direction.x,
                        direction.y,
                        direction.z,
                        speed
                );

                serverLevel.sendParticles(
                        ModParticles.SHINING_STAR_PARTICLE.get(),
                        position.x,
                        position.y,
                        position.z,
                        0,
                        direction.x,
                        direction.y,
                        direction.z,
                        speed
                );
            }
        }
    }

    private static @NotNull Vec3 randomUnitVector(@NotNull ServerLevel serverLevel) {
        double x;
        double y;
        double z;
        double lengthSquared;

        do {
            x = serverLevel.random.nextDouble() * 2.0D - 1.0D;
            y = serverLevel.random.nextDouble() * 2.0D - 1.0D;
            z = serverLevel.random.nextDouble() * 2.0D - 1.0D;
            lengthSquared = x * x + y * y + z * z;
        } while (lengthSquared <= 0.0001D || lengthSquared > 1.0D);

        double length = Math.sqrt(lengthSquared);
        return new Vec3(x / length, y / length, z / length);
    }

    private void keepCurrentSpeed(@NotNull Vec3 movementBeforeTick) {
        if (this.burst || !this.isAlive()) {
            return;
        }

        double speedBeforeTick = movementBeforeTick.length();
        Vec3 movementAfterTick = this.getDeltaMovement();

        if (speedBeforeTick <= 0.0D || movementAfterTick.lengthSqr() <= 0.0D) {
            return;
        }

        this.setDeltaMovement(movementAfterTick.normalize().scale(speedBeforeTick));
    }

    private void spawnTrailParticles() {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        Vec3 movement = this.getDeltaMovement();
        double speed = movement.length();
        Vec3 backward = speed > 0.0D ? movement.normalize().scale(-0.25D) : Vec3.ZERO;
        Vec3 trailPoint = new Vec3(
                this.getX() + backward.x,
                this.getY() + this.getBbHeight() * 0.5D + PARTICLE_Y_OFFSET + backward.y,
                this.getZ() + backward.z
        );

        StarParticleTrace.logServerParticle(
                0L,
                "shining_crystal_arrow.trail",
                trailPoint,
                getTrailParticleCount(),
                0.015D,
                0.015D,
                0.015D,
                0.0D
        );

        serverLevel.sendParticles(
                getTrailParticleType(),
                trailPoint.x,
                trailPoint.y,
                trailPoint.z,
                getTrailParticleCount(),
                0.015D,
                0.015D,
                0.015D,
                0.0D
        );
    }

    protected float getVelocityMultiplier() {
        return 1.0F;
    }

    protected float getDirectHitDamageMultiplier() {
        return 1.0F;
    }

    protected float getBurstBaseDamage() {
        return BURST_BASE_DAMAGE;
    }

    protected float getBurstDirectHitDamageMultiplier() {
        return 0.5F;
    }

    protected double getBurstRadius() {
        return BURST_RADIUS;
    }

    protected net.neoforged.neoforge.registries.DeferredHolder<SoundEvent, SoundEvent> getBurstSound() {
        return ModSoundEvents.SHINING_CRYSTAL_ARROW_HIT;
    }

    protected @NotNull ParticleOptions getTrailParticleType() {
        return ParticleTypes.END_ROD;
    }

    protected int getTrailParticleCount() {
        return TRAIL_PARTICLE_COUNT;
    }

    protected int getBurstWaves() {
        return BURST_WAVES;
    }

    protected int getBurstParticlesPerWave() {
        return BURST_PARTICLES_PER_WAVE;
    }

    protected double getBurstInitialParticleSpeed() {
        return BURST_INITIAL_SPEED;
    }

    protected void onBurstAffectTarget(@NotNull ServerLevel serverLevel, @NotNull LivingEntity target, @NotNull Vec3 center) {
    }

    @Override
    protected @NotNull ItemStack getDefaultPickupItem() {
        return new ItemStack(ModItems.SHINING_CRYSTAL_ARROW.get());
    }

    @Override
    public void registerControllers(@NotNull AnimatableManager.ControllerRegistrar controllers) {
    }

    @Override
    public @NotNull AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.animationCache;
    }
}


