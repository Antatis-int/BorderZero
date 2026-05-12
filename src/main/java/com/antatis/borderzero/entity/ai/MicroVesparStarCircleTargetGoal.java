package com.antatis.borderzero.entity.ai;

import com.antatis.borderzero.entity.MicroVesparStarEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class MicroVesparStarCircleTargetGoal extends Goal {

    private static final int MOVE_UPDATE_INTERVAL_TICKS = 60;

    private final MicroVesparStarEntity mob;
    private final double speedModifier;
    private final double radius;
    private final double angularSpeedDegrees;

    private double angle;
    private int moveUpdateCooldown;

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
        this.moveUpdateCooldown = 0;

        /*
         * 保留 LOOK flag，阻止其他 LookGoal 抢视线。
         * 但本 Goal 不直接调用 LookControl。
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
        this.moveUpdateCooldown = 0;
    }

    @Override
    public void tick() {
        LivingEntity target = this.mob.getTarget();

        if (target == null || !target.isAlive()) {
            return;
        }

        this.angle += Math.toRadians(this.angularSpeedDegrees);

        if (this.moveUpdateCooldown > 0) {
            this.moveUpdateCooldown--;
            return;
        }

        this.moveUpdateCooldown = MOVE_UPDATE_INTERVAL_TICKS;

        Vec3 targetPos = target.position();

        double x = targetPos.x + Math.cos(this.angle) * this.radius;
        double z = targetPos.z + Math.sin(this.angle) * this.radius;

        /*
         * 关键优化：
         * 不再每 tick 扫描地表高度。
         * 直接以目标高度为基准做低空环绕。
         */
        double y = target.getY() + 8.0D + this.mob.getRandom().nextDouble() * 3.0D;

        this.mob.getNavigation().moveTo(x, y, z, this.speedModifier);
    }

    @Override
    public void stop() {
        this.mob.getNavigation().stop();
        this.moveUpdateCooldown = 0;
    }
}