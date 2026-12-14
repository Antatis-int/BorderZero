package com.antatis.borderzero.event;

import com.antatis.borderzero.registry.ModItems;
import com.antatis.borderzero.debug.StarParticleTrace;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.SweepAttackEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class DustLightBladeSweepHandler {
    private static final float FULL_ATTACK_STRENGTH = 1.0F;
    private static final double EXTRA_SWEEP_REACH = 3.0D;
    private static final double VANILLA_SWEEP_VERTICAL_INFLATE = 0.25D;
    private static final double DIRECTION_EPSILON = 1.0E-7D;

    @SubscribeEvent
    public void onSweepAttack(@NotNull SweepAttackEvent event) {
        Player player = event.getEntity();
        if (!player.getMainHandItem().is(ModItems.DUST_LIGHT_BLADE.get())) {
            return;
        }

        // Replace only the sweep; the primary target still receives the normal attack.
        // Suppress vanilla's >90% sweep as well, so every blade sweep uses the full-charge rules.
        event.setSweeping(false);
        event.setCanceled(true);
        StarParticleTrace.logServerEvent(
                "left_click_entity_sweep",
                "player=" + player.getUUID() + " starParticles=false"
        );
        if (player.level() instanceof ServerLevel level && isReadyForForcedSweep(player)) {
            performSweep(level, player, player.getMainHandItem(), event.getTarget());
        }
    }

    public static void handleEmptySweep(@NotNull Player player) {
        if (!(player.level() instanceof ServerLevel level) || !isReadyForForcedSweep(player)) {
            return;
        }

        ItemStack stack = player.getMainHandItem();
        StarParticleTrace.logServerEvent(
                "left_click_empty_sweep_received",
                "player=" + player.getUUID() + " starParticles=false"
        );
        performSweep(level, player, stack, null);
        player.resetAttackStrengthTicker();
    }

    private static boolean isReadyForForcedSweep(@NotNull Player player) {
        return !player.isSpectator()
                && player.isAlive()
                && player.getMainHandItem().is(ModItems.DUST_LIGHT_BLADE.get())
                && !isFallingForSweep(player)
                && player.getAttackStrengthScale(0.5F) >= FULL_ATTACK_STRENGTH;
    }

    public static boolean isFallingForSweep(@NotNull Player player) {
        // Ground contact takes precedence over residual downward velocity.
        return !player.onGround()
                && (player.fallDistance > 0.0F || player.getDeltaMovement().y < -1.0E-5D);
    }

    private static void performSweep(
            @NotNull ServerLevel level,
            @NotNull Player player,
            @NotNull ItemStack stack,
            @Nullable Entity primaryTarget
    ) {
        double sweepReach = EXTRA_SWEEP_REACH + player.entityInteractionRange();
        AABB playerBounds = player.getBoundingBox();
        AABB area = playerBounds.inflate(
                sweepReach,
                VANILLA_SWEEP_VERTICAL_INFLATE,
                sweepReach
        );
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, area,
                target -> target != primaryTarget && isValidSweepTarget(player, target));
        var damageSource = player.damageSources().playerAttack(player);
        float attackDamage = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE);
        float sweepDamage = Math.max(attackDamage * 0.5F,
                1.0F + (float) player.getAttributeValue(Attributes.SWEEPING_DAMAGE_RATIO) * attackDamage);
        double yawRadians = Math.toRadians(player.getYRot());
        double forwardX = -Math.sin(yawRadians);
        double forwardZ = Math.cos(yawRadians);
        double knockbackX = -forwardX;
        double knockbackZ = -forwardZ;

        for (LivingEntity target : targets) {
            if (!intersectsForwardSweep(playerBounds, target.getBoundingBox(), forwardX, forwardZ, sweepReach)) {
                continue;
            }

            float damage = EnchantmentHelper.modifyDamage(level, stack, target, damageSource, sweepDamage);
            target.knockback(0.4F, knockbackX, knockbackZ);
            if (target.hurt(damageSource, damage)) {
                EnchantmentHelper.doPostAttackEffectsWithItemSource(level, target, damageSource, stack);
            }
        }

        level.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.PLAYER_ATTACK_SWEEP,
                SoundSource.PLAYERS,
                1.0F,
                1.0F
        );
        player.sweepAttack();
    }

    private static boolean intersectsForwardSweep(
            @NotNull AABB playerBounds,
            @NotNull AABB targetBounds,
            double forwardX,
            double forwardZ,
            double reach
    ) {
        if (targetBounds.maxY < playerBounds.minY - VANILLA_SWEEP_VERTICAL_INFLATE
                || targetBounds.minY > playerBounds.maxY + VANILLA_SWEEP_VERTICAL_INFLATE) {
            return false;
        }

        double centerX = (playerBounds.minX + playerBounds.maxX) * 0.5D;
        double centerZ = (playerBounds.minZ + playerBounds.maxZ) * 0.5D;
        double nearestX = Mth.clamp(centerX, targetBounds.minX, targetBounds.maxX);
        double nearestZ = Mth.clamp(centerZ, targetBounds.minZ, targetBounds.maxZ);

        // The nearest point to the player's center also minimizes distance to its AABB.
        // If it is behind the player, the closest allowed point lies on the 180-degree boundary.
        if ((nearestX - centerX) * forwardX + (nearestZ - centerZ) * forwardZ < 0.0D) {
            double sideX = -forwardZ;
            double sideZ = forwardX;
            double minSide = Double.NEGATIVE_INFINITY;
            double maxSide = Double.POSITIVE_INFINITY;

            if (Math.abs(sideX) < DIRECTION_EPSILON) {
                if (centerX < targetBounds.minX || centerX > targetBounds.maxX) {
                    return false;
                }
            } else {
                double first = (targetBounds.minX - centerX) / sideX;
                double second = (targetBounds.maxX - centerX) / sideX;
                minSide = Math.max(minSide, Math.min(first, second));
                maxSide = Math.min(maxSide, Math.max(first, second));
            }

            if (Math.abs(sideZ) < DIRECTION_EPSILON) {
                if (centerZ < targetBounds.minZ || centerZ > targetBounds.maxZ) {
                    return false;
                }
            } else {
                double first = (targetBounds.minZ - centerZ) / sideZ;
                double second = (targetBounds.maxZ - centerZ) / sideZ;
                minSide = Math.max(minSide, Math.min(first, second));
                maxSide = Math.min(maxSide, Math.max(first, second));
            }

            if (minSide > maxSide) {
                return false;
            }
            double nearestSide = Mth.clamp(0.0D, minSide, maxSide);
            nearestX = centerX + sideX * nearestSide;
            nearestZ = centerZ + sideZ * nearestSide;
        }

        double distanceX = Math.max(0.0D, Math.max(playerBounds.minX - nearestX, nearestX - playerBounds.maxX));
        double distanceZ = Math.max(0.0D, Math.max(playerBounds.minZ - nearestZ, nearestZ - playerBounds.maxZ));
        return distanceX * distanceX + distanceZ * distanceZ <= reach * reach;
    }

    private static boolean isValidSweepTarget(@NotNull Player player, @NotNull LivingEntity target) {
        return target != player
                && target.isAlive()
                && !target.isSpectator()
                && player.canAttack(target)
                && !player.isAlliedTo(target)
                && (!(target instanceof ArmorStand armorStand) || !armorStand.isMarker());
    }
}
