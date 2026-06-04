package com.antatis.borderzero.entity.ai;

import com.antatis.borderzero.entity.MicroVesparStarEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

import org.jetbrains.annotations.NotNull;
public class MicroVesparStarCircleTargetGoal extends Goal {

    /*
     * 锁定目标后，优先提升到目标上方这个高度。
     */
    private static final double INITIAL_ASCEND_HEIGHT = 18.0D;

    /*
     * Y 轴上下环绕幅度。
     */
    private static final double VERTICAL_RADIUS = 8.0D;

    /*
     * 让期望目标点略微超前于当前位置角度。
     * 这样它会追逐一个不断前移的点，运动更像蝙蝠那种连续飞行。
     */
    private static final double ORBIT_LEAD_DEGREES = 45.0D;

    /*
     * 回归安全点时的速度倍率。
     */
    private static final double RETURN_SPEED_MULTIPLIER = 1.2D;

    private final MicroVesparStarEntity mob;
    private final double speedModifier;
    private final double horizontalRadius;
    private final double angularSpeedDegreesPerTick;

    private double angle;
    private boolean initialAscendFinished;

    private Vec3 lastSafeOrbitPosition;

    public MicroVesparStarCircleTargetGoal(
            @NotNull MicroVesparStarEntity mob,
            double speedModifier,
            double horizontalRadius,
            double angularSpeedDegreesPerTick
    ) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.horizontalRadius = horizontalRadius;
        this.angularSpeedDegreesPerTick = angularSpeedDegreesPerTick;
        this.angle = mob.getRandom().nextDouble() * Math.PI * 2.0D;
        this.initialAscendFinished = false;
        this.lastSafeOrbitPosition = null;

        /*
         * 保留 LOOK flag：
         * 阻止 LookAtPlayerGoal / RandomLookAroundGoal 在战斗时抢视线。
         *
         * 注意：
         * 本 Goal 不使用 LookControl。
         * 视线锁定仍由 MicroVesparStarEntity 负责。
         */
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.mob.getTarget();
        return target != null && target.isAlive();
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity target = this.mob.getTarget();
        return target != null && target.isAlive();
    }

    @Override
    public void start() {
        this.initialAscendFinished = false;
        this.lastSafeOrbitPosition = null;

        /*
         * 进入战斗移动时，先清掉游荡 AI 可能留下的导航路径。
         */
        this.mob.getNavigation().stop();
    }

    @Override
    public void tick() {
        LivingEntity target = this.mob.getTarget();

        if (target == null || !target.isAlive()) {
            return;
        }

        /*
         * 连续推进角度。
         * 这是这版的核心：
         * 不再等 20 tick 才换目标点，而是每 tick 都产生新的飞行期望点。
         */
        this.angle += Math.toRadians(this.angularSpeedDegreesPerTick);

        if (!this.initialAscendFinished) {
            this.tickInitialAscend(target);
            return;
        }

        this.tickContinuousOrbit(target);
    }

    private void tickInitialAscend(@NotNull LivingEntity target) {
        double desiredY = target.getY() + INITIAL_ASCEND_HEIGHT;

        if (this.mob.getY() >= desiredY - 1.0D) {
            this.initialAscendFinished = true;
            return;
        }

        Vec3 ascendPos = new Vec3(
                this.mob.getX(),
                desiredY,
                this.mob.getZ()
        );

        if (this.isSafeDestination(ascendPos.x, ascendPos.y, ascendPos.z)) {
            this.flyTo(ascendPos, this.speedModifier * RETURN_SPEED_MULTIPLIER);
            return;
        }

        Vec3 fallback = this.findFallbackReturnPosition(target);
        this.flyTo(fallback, this.speedModifier * RETURN_SPEED_MULTIPLIER);
    }

    private void tickContinuousOrbit(@NotNull LivingEntity target) {
        Vec3 targetPos = target.position();

        /*
         * 使用超前角度，让移动目标点持续走在实体前方。
         */
        double leadAngle = this.angle + Math.toRadians(ORBIT_LEAD_DEGREES);

        /*
         * 以目标 X/Z 为圆心做水平圆周。
         */
        double x = targetPos.x + Math.cos(leadAngle) * this.horizontalRadius;
        double z = targetPos.z + Math.sin(leadAngle) * this.horizontalRadius;

        /*
         * Y 轴也随同一相位上下变化。
         */
        double centerY = target.getY() + INITIAL_ASCEND_HEIGHT;
        double y = centerY + Math.sin(leadAngle) * VERTICAL_RADIUS;

        Vec3 orbitPos = new Vec3(x, y, z);

        if (this.isSafeDestination(orbitPos.x, orbitPos.y, orbitPos.z)) {
            this.lastSafeOrbitPosition = orbitPos;
            this.flyTo(orbitPos, this.speedModifier);
            return;
        }

        /*
         * 碰到方块或目标点不安全时，回归到安全位置。
         */
        Vec3 fallback = this.findFallbackReturnPosition(target);
        this.flyTo(fallback, this.speedModifier * RETURN_SPEED_MULTIPLIER);
    }

    private @NotNull Vec3 findFallbackReturnPosition(@NotNull LivingEntity target) {
        /*
         * 优先回到上一个安全环绕点。
         */
        if (this.lastSafeOrbitPosition != null
                && this.isSafeDestination(
                this.lastSafeOrbitPosition.x,
                this.lastSafeOrbitPosition.y,
                this.lastSafeOrbitPosition.z
        )) {
            return this.lastSafeOrbitPosition;
        }

        /*
         * 没有安全历史点时，尝试目标正上方。
         */
        double x = target.getX();
        double z = target.getZ();
        double baseY = target.getY() + INITIAL_ASCEND_HEIGHT;

        for (int offset = 0; offset <= 12; offset++) {
            double upY = baseY + offset;

            if (this.isSafeDestination(x, upY, z)) {
                return new Vec3(x, upY, z);
            }

            double downY = baseY - offset;

            if (this.isSafeDestination(x, downY, z)) {
                return new Vec3(x, downY, z);
            }
        }

        /*
         * 最后兜底：保持当前位置。
         */
        return new Vec3(
                this.mob.getX(),
                this.mob.getY(),
                this.mob.getZ()
        );
    }

    private boolean isSafeDestination(double x, double y, double z) {
        if (y <= this.mob.level().getMinBuildHeight() + 1
                || y >= this.mob.level().getMaxBuildHeight() - 1) {
            return false;
        }

        BlockPos pos = BlockPos.containing(x, y, z);

        int chunkX = pos.getX() >> 4;
        int chunkZ = pos.getZ() >> 4;

        if (!this.mob.level().hasChunk(chunkX, chunkZ)) {
            return false;
        }

        /*
         * 使用实体碰撞箱检测目标位置是否安全。
         */
        AABB movedBox = this.mob.getBoundingBox().move(
                x - this.mob.getX(),
                y - this.mob.getY(),
                z - this.mob.getZ()
        );

        return this.mob.level().noCollision(this.mob, movedBox);
    }

    private void flyTo(@NotNull Vec3 position, double speed) {
        /*
         * 关键：
         * 不使用 Navigation.moveTo(...)
         * 直接使用 MoveControl，形成类似蝙蝠的连续飞行控制。
         */
        this.mob.getMoveControl().setWantedPosition(
                position.x,
                position.y,
                position.z,
                speed
        );
    }

    @Override
    public void stop() {
        this.mob.getNavigation().stop();

        /*
         * 停止时把期望点设置为当前位置，避免退出战斗后继续追旧目标点。
         */
        this.mob.getMoveControl().setWantedPosition(
                this.mob.getX(),
                this.mob.getY(),
                this.mob.getZ(),
                0.0D
        );

        this.initialAscendFinished = false;
        this.lastSafeOrbitPosition = null;
    }
}