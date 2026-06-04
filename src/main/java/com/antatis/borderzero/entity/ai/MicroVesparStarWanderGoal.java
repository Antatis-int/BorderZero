package com.antatis.borderzero.entity.ai;

import com.antatis.borderzero.entity.MicroVesparStarEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

import org.jetbrains.annotations.NotNull;
public class MicroVesparStarWanderGoal extends Goal {

    private final MicroVesparStarEntity mob;
    private final double speedModifier;

    private double targetX;
    private double targetY;
    private double targetZ;

    public MicroVesparStarWanderGoal(@NotNull MicroVesparStarEntity mob, double speedModifier) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (this.mob.getTarget() != null) {
            return false;
        }
        
        if (this.mob.getRandom().nextInt(30) != 0) {
            return false;
        }

        Vec3 target = this.findWanderTarget();

        if (target == null) {
            return false;
        }

        this.targetX = target.x;
        this.targetY = target.y;
        this.targetZ = target.z;

        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return this.mob.getTarget() == null
                && !this.mob.getNavigation().isDone();
    }

    @Override
    public void start() {
        this.mob.getNavigation().moveTo(
                this.targetX,
                this.targetY,
                this.targetZ,
                this.speedModifier
        );
    }

    @Override
    public void stop() {
        this.mob.getNavigation().stop();
    }

    private Vec3 findWanderTarget() {
        BlockPos origin = this.mob.blockPosition();

        for (int i = 0; i < 12; i++) {
            int x = origin.getX() + this.mob.getRandom().nextInt(17) - 8;
            int z = origin.getZ() + this.mob.getRandom().nextInt(17) - 8;

            int groundY = this.findGroundY(x, origin.getY() + 24, z);

            if (groundY <= this.mob.level().getMinBuildHeight()) {
                continue;
            }

            int y = groundY + 8 + this.mob.getRandom().nextInt(9);

            BlockPos targetPos = new BlockPos(x, y, z);

            if (this.mob.level().getBlockState(targetPos).isAir()
                    && this.mob.level().getBlockState(targetPos.above()).isAir()) {
                return Vec3.atCenterOf(targetPos);
            }
        }

        return null;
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