package com.antatis.borderzero.entity.ai;

import com.antatis.borderzero.entity.MicroVesparStarEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class MicroVesparStarCircleTargetGoal extends Goal {

    private final MicroVesparStarEntity mob;
    private final double speedModifier;
    private final double radius;
    private final double angularSpeedDegrees;

    private double angle;

    public MicroVesparStarCircleTargetGoal(
            MicroVesparStarEntity mob,
            double speedModifier,
            double radius,
            double angularSpeedDegrees
    ) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.radius = radius;
        this.angularSpeedDegrees = angularSpeedDegrees;
        this.angle = mob.getRandom().nextDouble() * Math.PI * 2.0D;

        /*
         * 保留 LOOK flag：
         * 用于阻止 LookAtPlayerGoal / RandomLookAroundGoal 在战斗时抢视线。
         *
         * 但这里不再调用 getLookControl().setLookAt(...)。
         * 视线锁定统一由 MicroVesparStarEntity#lockLookAtTarget 负责。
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
    public void tick() {
        LivingEntity target = this.mob.getTarget();

        if (target == null) {
            return;
        }

        /*
         * 不要在这里写：
         *
         * this.mob.getLookControl().setLookAt(target, ...);
         *
         * 否则会重新和实体 tick 中的 lockLookAtTarget() 抢旋转。
         */

        this.angle += Math.toRadians(this.angularSpeedDegrees);

        Vec3 targetPos = target.position();

        double x = targetPos.x + Math.cos(this.angle) * this.radius;
        double z = targetPos.z + Math.sin(this.angle) * this.radius;

        int groundY = this.findGroundY(
                (int) Math.floor(x),
                Math.max(target.blockPosition().getY(), this.mob.blockPosition().getY()) + 16,
                (int) Math.floor(z)
        );

        /*
         * 战斗时保持低空：地表上方 4~7 格。
         */
        double y = groundY + 4.0D + this.mob.getRandom().nextDouble() * 3.0D;

        /*
         * 如果目标站在高处，不要飞到目标脚下太低的位置。
         */
        double minY = target.getY() + 1.5D;
        double maxY = target.getY() + 8.0D;

        if (y < minY) {
            y = minY;
        }

        if (y > maxY) {
            y = maxY;
        }

        this.mob.getNavigation().moveTo(x, y, z, this.speedModifier);
    }

    @Override
    public void stop() {
        this.mob.getNavigation().stop();
    }

    private int findGroundY(int x, int startY, int z) {
        for (int y = startY; y > this.mob.level().getMinBuildHeight(); y--) {
            BlockPos pos = new BlockPos(x, y, z);

            if (!this.mob.level().getBlockState(pos).isAir()) {
                return y;
            }
        }

        return this.mob.level().getMinBuildHeight();
    }
}