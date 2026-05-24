package com.antatis.borderzero.entity;

import com.antatis.borderzero.entity.ai.MicroVesparStarCircleTargetGoal;
import com.antatis.borderzero.entity.ai.MicroVesparStarWanderGoal;
import com.antatis.borderzero.registry.ModDamageTypes;
import com.antatis.borderzero.registry.ModParticles;
import com.antatis.borderzero.registry.ModSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.UUID;

public class MicroVesparStarEntity extends FlyingMob implements NeutralMob, GeoEntity {

    private static final EntityDataAccessor<Boolean> DATA_ANGRY =
            SynchedEntityData.defineId(MicroVesparStarEntity.class, EntityDataSerializers.BOOLEAN);

    private static final EntityDataAccessor<Float> DATA_LOCKED_LOOK_PITCH =
            SynchedEntityData.defineId(MicroVesparStarEntity.class, EntityDataSerializers.FLOAT);

    private static final int ATTACK_COOLDOWN_TICKS = 50; // 50 tick = 2.5 秒
    private static final double TARGET_SCAN_RANGE = 48.0D;
    private static final double RAY_ATTACK_RANGE = 48.0D;
    private static final float RAY_ATTACK_DAMAGE = 5.0F;

    private static final double LEASH_FOLLOW_DISTANCE = 10.0D;
    private static final double LEASH_FOLLOW_SPEED = 1.6D;
    private static final double LEASH_FORCE_PULL_DISTANCE = 14.0D;

    private static final double CENTER_HEIGHT_RATIO = 0.5D;

    private static final float LOCK_YAW_SPEED = 180.0F;
    private static final float LOCK_PITCH_SPEED = 180.0F;
    private static final float MAX_LOCKED_PITCH = 75.0F;

    private static final double DESPAWN_DISTANCE = 128.0D;

    private static final UniformInt PERSISTENT_ANGER_TIME =
            TimeUtil.rangeOfSeconds(20, 39);

    private static final RawAnimation ROLL_ANIMATION =
            RawAnimation.begin().thenLoop("animation.micro_vespar_star.roll");

    private static final RawAnimation ANGRY_ANIMATION =
            RawAnimation.begin().thenLoop("animation.micro_vespar_star.angry");

    private final AnimatableInstanceCache animationCache =
            GeckoLibUtil.createInstanceCache(this);

    private int remainingPersistentAngerTime;

    @Nullable
    private UUID persistentAngerTarget;

    /*
     * 只有本实体自己的 hurt() 逻辑才能写入这个字段。
     * 外部模组直接 setTarget(player) 不会设置它，因此会被 setTarget(...) 守卫拒绝。
     */
    @Nullable
    private UUID legitimatePlayerAngerTarget;

    private int rayAttackCooldown = ATTACK_COOLDOWN_TICKS;
    private int targetScanCooldown = 0;

    public MicroVesparStarEntity(EntityType<? extends FlyingMob> type, Level level) {
        super(type, level);

        this.moveControl = new FlyingMoveControl(this, 20, true);
        this.setNoGravity(true);

        this.setPathfindingMalus(BlockPathTypes.WATER, -1.0F);
        this.setPathfindingMalus(BlockPathTypes.DANGER_FIRE, -1.0F);
        this.setPathfindingMalus(BlockPathTypes.DAMAGE_FIRE, -1.0F);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_ANGRY, false);
        this.entityData.define(DATA_LOCKED_LOOK_PITCH, 0.0F);
    }

    public boolean isAngryAnimationActive() {
        return this.entityData.get(DATA_ANGRY);
    }

    private void setAngryAnimationActive(boolean angry) {
        this.entityData.set(DATA_ANGRY, angry);
    }

    public float getLockedLookPitch() {
        return this.entityData.get(DATA_LOCKED_LOOK_PITCH);
    }

    private void setLockedLookPitch(float pitch) {
        this.entityData.set(DATA_LOCKED_LOOK_PITCH, pitch);
    }

    public Vec3 getCenterLookPosition() {
        return this.position().add(
                0.0D,
                this.getBbHeight() * CENTER_HEIGHT_RATIO,
                0.0D
        );
    }

    private void lockLookAtTarget(@NotNull LivingEntity target) {
        Vec3 start = this.getCenterLookPosition();
        Vec3 end = target.getEyePosition();

        Vec3 direction = end.subtract(start);

        double dx = direction.x;
        double dy = direction.y;
        double dz = direction.z;

        double horizontalDistance = Math.sqrt(dx * dx + dz * dz);

        float targetYaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;

        /*
         * Minecraft 实体 pitch：
         * 向上通常为负，向下通常为正。
         */
        float targetPitch = (float) -(Mth.atan2(dy, horizontalDistance) * Mth.RAD_TO_DEG);
        targetPitch = Mth.clamp(targetPitch, -MAX_LOCKED_PITCH, MAX_LOCKED_PITCH);

        float lockedYaw = Mth.approachDegrees(this.getYRot(), targetYaw, LOCK_YAW_SPEED);
        float lockedPitch = Mth.approachDegrees(this.getXRot(), targetPitch, LOCK_PITCH_SPEED);

        this.setYRot(lockedYaw);
        this.setXRot(lockedPitch);
        this.setYHeadRot(lockedYaw);

        this.yBodyRot = lockedYaw;
        this.yHeadRot = lockedYaw;

        this.yRotO = lockedYaw;
        this.xRotO = lockedPitch;
        this.yBodyRotO = lockedYaw;
        this.yHeadRotO = lockedYaw;

        this.setLockedLookPitch(lockedPitch);
    }

    private void clearLockedLook() {
        this.setLockedLookPitch(0.0F);
    }

    private boolean canTargetPlayer(@NotNull Player player) {
        return !player.isCreative() && !player.isSpectator();
    }

    private boolean isLegitimatePlayerAngerTarget(@NotNull Player player) {
        UUID playerUuid = player.getUUID();

        return this.canTargetPlayer(player)
                && this.legitimatePlayerAngerTarget != null
                && this.legitimatePlayerAngerTarget.equals(playerUuid)
                && this.persistentAngerTarget != null
                && this.persistentAngerTarget.equals(playerUuid)
                && this.remainingPersistentAngerTime > 0;
    }

    private void markLegitimatePlayerAngerTarget(@NotNull Player player) {
        UUID playerUuid = player.getUUID();

        this.legitimatePlayerAngerTarget = playerUuid;
        this.setPersistentAngerTarget(playerUuid);
        this.startPersistentAngerTimer();
    }

    private void clearLegitimatePlayerAngerTargetIfExpired() {
        if (this.legitimatePlayerAngerTarget == null) {
            return;
        }

        if (this.persistentAngerTarget == null || this.remainingPersistentAngerTime <= 0) {
            this.legitimatePlayerAngerTarget = null;
            return;
        }

        if (!this.legitimatePlayerAngerTarget.equals(this.persistentAngerTarget)) {
            this.legitimatePlayerAngerTarget = null;
        }
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target instanceof Player player && !this.isLegitimatePlayerAngerTarget(player)) {
            /*
             * 拒绝任何非合法愤怒来源的玩家目标。
             *
             * 可以阻止：
             * - 七咒之戒 neutral.setTarget(player)
             * - 其他外部模组强制 setTarget(player)
             *
             * 不会阻止：
             * - 玩家主动攻击微烁星体后，由 hurt() 建立的合法反击目标
             */
            return;
        }

        super.setTarget(target);
    }

    @Override
    public boolean canBeLeashed(@NotNull Player player) {
        return !this.isLeashed();
    }

    private void tickLeashFollow() {
        if (this.level().isClientSide) {
            return;
        }

        if (!this.isLeashed()) {
            return;
        }

        Entity leashHolder = this.getLeashHolder();

        if (leashHolder == null || !leashHolder.isAlive()) {
            return;
        }

        double distanceSqr = this.distanceToSqr(leashHolder);
        double followDistanceSqr = LEASH_FOLLOW_DISTANCE * LEASH_FOLLOW_DISTANCE;

        /*
         * 被拴住时，不再让普通导航路径继续影响移动。
         * 这样可以避免 wander / circle goal 和拴绳拉动互相抢控制。
         */
        this.getNavigation().stop();

        /*
         * 10 格以内不主动拉动，保持当前位置。
         */
        if (distanceSqr <= followDistanceSqr) {
            return;
        }

        Vec3 holderPos = leashHolder.position().add(
                0.0D,
                leashHolder.getBbHeight() * 0.5D,
                0.0D
        );

        Vec3 mobPos = this.position().add(
                0.0D,
                this.getBbHeight() * 0.5D,
                0.0D
        );

        Vec3 holderToMob = mobPos.subtract(holderPos);

        if (holderToMob.lengthSqr() < 0.0001D) {
            holderToMob = Vec3.directionFromRotation(0.0F, leashHolder.getYRot()).scale(-1.0D);
        } else {
            holderToMob = holderToMob.normalize();
        }

        /*
         * 目标位置：
         * 保持在持有者周围约 10 格处。
         */
        Vec3 followPos = holderPos.add(holderToMob.scale(LEASH_FOLLOW_DISTANCE));

        this.getMoveControl().setWantedPosition(
                followPos.x,
                followPos.y,
                followPos.z,
                LEASH_FOLLOW_SPEED
        );

        /*
         * 距离过远时额外给一点速度修正，避免拉动感太弱。
         */
        if (distanceSqr > LEASH_FORCE_PULL_DISTANCE * LEASH_FORCE_PULL_DISTANCE) {
            Vec3 pull = followPos.subtract(mobPos);

            if (pull.lengthSqr() > 0.0001D) {
                Vec3 pullMotion = pull.normalize().scale(0.08D);
                this.setDeltaMovement(this.getDeltaMovement().add(pullMotion));
                this.hasImpulse = true;
            }
        }
    }

    @Override
    protected @NotNull PathNavigation createNavigation(@NotNull Level level) {
        FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
        navigation.setCanOpenDoors(false);
        navigation.setCanFloat(true);
        navigation.setCanPassDoors(true);
        return navigation;
    }

    @Override
    protected void registerGoals() {
        /*
         * 战斗模式：
         * 锁定敌人后先提升高度，
         * 再以目标 X/Z 为圆心进行带 Y 轴高度变化的三维环绕。
         */
        this.goalSelector.addGoal(
                1,
                new MicroVesparStarCircleTargetGoal(this, 2.5D, 32.0D, 5.0D)
        );

        this.goalSelector.addGoal(
                2,
                new MicroVesparStarWanderGoal(this, 1.0D)
        );

        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(
                1,
                new NearestAttackableTargetGoal<>(
                        this,
                        Monster.class,
                        5,
                        false,
                        false,
                        target -> target.distanceToSqr(this) <= TARGET_SCAN_RANGE * TARGET_SCAN_RANGE
                )
        );

        this.targetSelector.addGoal(
                2,
                new NearestAttackableTargetGoal<>(
                        this,
                        Player.class,
                        5,
                        false,
                        false,
                        player -> this.isLegitimatePlayerAngerTarget((Player) player)
                                && player.distanceToSqr(this) <= TARGET_SCAN_RANGE * TARGET_SCAN_RANGE
                )
        );
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 10.0D)
                .add(Attributes.FLYING_SPEED, 5.0D)
                .add(Attributes.MOVEMENT_SPEED, 5.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D)
                .add(Attributes.ATTACK_DAMAGE, 10.0D);
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return distanceToClosestPlayer > DESPAWN_DISTANCE * DESPAWN_DISTANCE;
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return ModSoundEvents.MICRO_VESPAR_STAR_ACTIVE.get();
    }

    @Override
    protected SoundEvent getHurtSound(@NotNull DamageSource damageSource) {
        return ModSoundEvents.MICRO_VESPAR_STAR_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSoundEvents.MICRO_VESPAR_STAR_DEATH.get();
    }

    @Override
    public float getVoicePitch() {
        return 0.8F + this.random.nextFloat() * 0.4F;
    }

    private void scanAndLockNearestMonster() {
        if (this.level().isClientSide) {
            return;
        }

        LivingEntity currentTarget = this.getTarget();

        if (currentTarget != null
                && currentTarget.isAlive()
                && this.distanceToSqr(currentTarget) <= TARGET_SCAN_RANGE * TARGET_SCAN_RANGE) {
            return;
        }

        AABB scanBox = this.getBoundingBox().inflate(TARGET_SCAN_RANGE);

        this.level()
                .getEntitiesOfClass(
                        Monster.class,
                        scanBox,
                        monster -> monster.isAlive()
                                && !monster.isSpectator()
                                && this.distanceToSqr(monster) <= TARGET_SCAN_RANGE * TARGET_SCAN_RANGE
                )
                .stream()
                .min(Comparator.comparingDouble(this::distanceToSqr))
                .ifPresent(this::setTarget);
    }

    @Override
    public void tick() {
        super.tick();

        this.setNoGravity(true);

        if (this.level().isClientSide) {
            return;
        }

        if (this.level() instanceof ServerLevel serverLevel) {
            this.updatePersistentAnger(serverLevel, true);
            this.clearLegitimatePlayerAngerTargetIfExpired();
        }

        if (this.rayAttackCooldown > 0) {
            this.rayAttackCooldown--;
        }

        if (this.targetScanCooldown > 0) {
            this.targetScanCooldown--;
        } else {
            this.scanAndLockNearestMonster();
            this.targetScanCooldown = 20;
        }

        LivingEntity target = this.getTarget();

        if (target instanceof Player player && !this.isLegitimatePlayerAngerTarget(player)) {
            this.setTarget(null);
            this.setAngryAnimationActive(false);
            this.clearLockedLook();
            this.tickLeashFollow();
            return;
        }

        boolean hasValidTarget = target != null && target.isAlive();

        this.setAngryAnimationActive(hasValidTarget);

        if (!hasValidTarget) {
            this.clearLockedLook();
            this.tickLeashFollow();
            return;
        }

        this.lockLookAtTarget(target);

        if (this.distanceToSqr(target) <= RAY_ATTACK_RANGE * RAY_ATTACK_RANGE
                && this.hasLineOfSight(target)
                && this.rayAttackCooldown <= 0) {

            this.performRayAttack(target);
            this.rayAttackCooldown = ATTACK_COOLDOWN_TICKS;
        }

        this.tickLeashFollow();
    }

    @Override
    public boolean hurt(@NotNull DamageSource source, float amount) {
        if (source.is(DamageTypeTags.IS_PROJECTILE)) {
            amount *= 0.5F;
        }

        LivingEntity oldTarget = this.getTarget();

        boolean result = super.hurt(source, amount);

        if (result && source.getEntity() instanceof LivingEntity attacker) {
            if (attacker instanceof Player player) {
                if (!this.canTargetPlayer(player)) {
                    return result;
                }

                /*
                 * 只有 hurt() 中由玩家攻击触发的目标，
                 * 才会被标记为合法玩家愤怒目标。
                 */
                this.markLegitimatePlayerAngerTarget(player);
            }

            this.setTarget(attacker);
            this.setAngryAnimationActive(true);

            if (oldTarget == null) {
                this.rayAttackCooldown = 40;
            }
        }

        return result;
    }

    /**
     * 射线攻击。
     * 伤害类型：border_zero:blaster
     */
    private void performRayAttack(@NotNull LivingEntity target) {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        if (!this.hasLineOfSight(target)) {
            return;
        }

        DamageSource damageSource = new DamageSource(
                serverLevel.registryAccess()
                        .registryOrThrow(Registries.DAMAGE_TYPE)
                        .getHolderOrThrow(ModDamageTypes.BLASTER),
                this,
                this
        );

        target.hurt(damageSource, RAY_ATTACK_DAMAGE);

        Vec3 start = this.getCenterLookPosition();
        Vec3 end = target.getEyePosition();
        Vec3 direction = end.subtract(start);

        serverLevel.playSound(
                null,
                start.x,
                start.y,
                start.z,
                ModSoundEvents.MICRO_VESPAR_STAR_LASER_FIRE.get(),
                SoundSource.HOSTILE,
                1.0F,
                1.2F
        );

        int particleCount = 18;

        for (int i = 0; i <= particleCount; i++) {
            double progress = i / (double) particleCount;
            Vec3 point = start.add(direction.scale(progress));

            serverLevel.sendParticles(
                    ModParticles.SHINING_STAR_PARTICLE.get(),
                    point.x,
                    point.y,
                    point.z,
                    1,
                    0.0D,
                    0.0D,
                    0.0D,
                    0.0D
            );
        }
    }

    /**
     * 自然生成后把它抬升到地表上方 8~16 格。
     */
    @Override
    @Nullable
    @SuppressWarnings("deprecation")
    public SpawnGroupData finalizeSpawn(
            @NotNull ServerLevelAccessor level,
            @NotNull DifficultyInstance difficulty,
            @NotNull MobSpawnType spawnType,
            @Nullable SpawnGroupData spawnData,
            @Nullable CompoundTag dataTag
    ) {
        SpawnGroupData result = super.finalizeSpawn(
                level,
                difficulty,
                spawnType,
                spawnData,
                dataTag
        );

        if (spawnType == MobSpawnType.NATURAL || spawnType == MobSpawnType.CHUNK_GENERATION) {
            this.moveToNaturalAirBand(level);
        }

        return result;
    }

    private void moveToNaturalAirBand(@NotNull ServerLevelAccessor level) {
        BlockPos current = this.blockPosition();

        int groundY = findGroundY(
                level,
                current.getX(),
                current.getY() + 8,
                current.getZ()
        );

        int targetY = groundY + 8 + this.random.nextInt(9);

        for (int i = 0; i < 9; i++) {
            BlockPos targetPos = new BlockPos(current.getX(), targetY + i, current.getZ());

            if (level.getBlockState(targetPos).isAir()
                    && level.getBlockState(targetPos.above()).isAir()) {

                this.moveTo(
                        current.getX() + 0.5D,
                        targetPos.getY() + 0.5D,
                        current.getZ() + 0.5D,
                        this.getYRot(),
                        this.getXRot()
                );

                return;
            }
        }
    }

    private int findGroundY(@NotNull ServerLevelAccessor level, int x, int startY, int z) {
        for (int y = startY; y > level.getMinBuildHeight(); y--) {
            BlockPos pos = new BlockPos(x, y, z);

            if (!level.getBlockState(pos).isAir()) {
                return y;
            }
        }

        return level.getMinBuildHeight();
    }

    @Override
    protected float getStandingEyeHeight(@NotNull Pose pose, @NotNull EntityDimensions dimensions) {
        return dimensions.height * (float) CENTER_HEIGHT_RATIO;
    }

    @Override
    public int getRemainingPersistentAngerTime() {
        return this.remainingPersistentAngerTime;
    }

    @Override
    public void setRemainingPersistentAngerTime(int time) {
        this.remainingPersistentAngerTime = time;
    }

    @Nullable
    @Override
    public UUID getPersistentAngerTarget() {
        return this.persistentAngerTarget;
    }

    @Override
    public void setPersistentAngerTarget(@Nullable UUID target) {
        this.persistentAngerTarget = target;
    }

    @Override
    public void startPersistentAngerTimer() {
        this.setRemainingPersistentAngerTime(PERSISTENT_ANGER_TIME.sample(this.random));
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        this.addPersistentAngerSaveData(tag);
        tag.putInt("RayAttackCooldown", this.rayAttackCooldown);

        if (this.legitimatePlayerAngerTarget != null) {
            tag.putUUID("LegitimatePlayerAngerTarget", this.legitimatePlayerAngerTarget);
        }
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.readPersistentAngerSaveData(this.level(), tag);

        if (tag.contains("RayAttackCooldown")) {
            this.rayAttackCooldown = tag.getInt("RayAttackCooldown");
        }

        if (tag.hasUUID("LegitimatePlayerAngerTarget")) {
            this.legitimatePlayerAngerTarget = tag.getUUID("LegitimatePlayerAngerTarget");
        } else {
            this.legitimatePlayerAngerTarget = null;
        }
    }

    @Override
    public void registerControllers(@NotNull AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(
                new AnimationController<>(
                        this,
                        "main_controller",
                        5,
                        state -> {
                            if (this.isAngryAnimationActive()) {
                                state.setAnimation(ANGRY_ANIMATION);
                            } else {
                                state.setAnimation(ROLL_ANIMATION);
                            }

                            return PlayState.CONTINUE;
                        }
                )
        );
    }

    @Override
    public @NotNull AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.animationCache;
    }
}
