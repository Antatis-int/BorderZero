package com.antatis.borderzero.event;

import com.antatis.borderzero.combat.BlasterRayAttack;
import com.antatis.borderzero.registry.ModDamageTypes;
import com.antatis.borderzero.registry.ModItems;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.bus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
public class DustlightArmorSetRetaliationHandler {
    private static final float RETALIATION_DAMAGE = 6.0F;
    private static final int[] TARGET_COOLDOWN_TICKS_BY_ARMOR_PIECES = {0, 200, 100, 40, 10};
    private static final double RAY_ORIGIN_RADIUS = 6.0D;
    private static final double[] RAY_ORIGIN_RADII = {6.0D, 4.5D, 3.0D};
    private static final double[] HEAD_Y_OFFSETS = {3.0D, 2.25D, 1.5D};
    private static final double[] FOOT_Y_OFFSETS = {-1.0D, -0.5D, 0.25D};
    private static final int RAY_ORIGIN_RING_STEPS = 16;
    private static final double MIN_VERTICAL_LINE_ANGLE_DEGREES = 30.0D;

    private final Map<UUID, Map<UUID, Integer>> cooldownsByWearer = new HashMap<>();
    private final List<PendingRetaliation> pendingRetaliations = new ArrayList<>();

    @SubscribeEvent
    public void onLivingHurt(@NotNull LivingIncomingDamageEvent event) {
        if (event.isCanceled() || event.getAmount() <= 0.0F) {
            return;
        }

        if (event.getSource().is(ModDamageTypes.BLASTER)) {
            return;
        }

        LivingEntity wearer = event.getEntity();
        if (!(wearer.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        int armorPieces = countDustlightArmorPieces(wearer);
        if (armorPieces <= 0) {
            return;
        }

        Entity sourceEntity = event.getSource().getEntity();
        if (!(sourceEntity instanceof LivingEntity target)) {
            return;
        }

        if (target == wearer || !target.isAlive() || target.isSpectator()) {
            return;
        }

        int currentTick = wearer.getServer().getTickCount();
        UUID wearerId = wearer.getUUID();
        UUID targetId = target.getUUID();

        if (isOnCooldown(wearerId, targetId, currentTick)) {
            return;
        }

        Vec3 rayStart = findReachableRayStart(serverLevel, target);
        if (rayStart == null) {
            return;
        }

        pendingRetaliations.add(new PendingRetaliation(
                serverLevel.dimension().location().toString(),
                wearerId,
                targetId,
                rayStart
        ));
        setCooldown(wearerId, targetId, currentTick, getTargetCooldownTicks(armorPieces));
    }

    @SubscribeEvent
    public void onServerTick(@NotNull ServerTickEvent.Post event) {
        if (pendingRetaliations.isEmpty()) {
            return;
        }

        MinecraftServer server = event.getServer();
        Iterator<PendingRetaliation> iterator = pendingRetaliations.iterator();

        while (iterator.hasNext()) {
            PendingRetaliation pending = iterator.next();
            iterator.remove();
            executePendingRetaliation(server, pending);
        }
    }

    private static void executePendingRetaliation(@NotNull MinecraftServer server, @NotNull PendingRetaliation pending) {
        ServerLevel serverLevel = findLevel(server, pending.dimensionId);
        if (serverLevel == null) {
            return;
        }

        Entity wearerEntity = serverLevel.getEntity(pending.wearerId);
        Entity targetEntity = serverLevel.getEntity(pending.targetId);

        if (!(wearerEntity instanceof LivingEntity wearer)
                || !(targetEntity instanceof LivingEntity target)
                || !wearer.isAlive()
                || !target.isAlive()) {
            return;
        }

        if (countDustlightArmorPieces(wearer) <= 0) {
            return;
        }

        if (!isOpen(serverLevel, pending.rayStart)
                || !hasClearPath(serverLevel, pending.rayStart, target.getEyePosition())) {
            return;
        }

        BlasterRayAttack.perform(
                serverLevel,
                wearer,
                wearer,
                pending.rayStart,
                target,
                RETALIATION_DAMAGE
        );
    }

    private static @Nullable ServerLevel findLevel(@NotNull MinecraftServer server, @NotNull String dimensionId) {
        for (ServerLevel serverLevel : server.getAllLevels()) {
            if (serverLevel.dimension().location().toString().equals(dimensionId)) {
                return serverLevel;
            }
        }

        return null;
    }

    private static int countDustlightArmorPieces(@NotNull LivingEntity entity) {
        int pieces = 0;
        if (entity.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.DUSTLIGHT_HELMET.get())) {
            pieces++;
        }
        if (entity.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.DUSTLIGHT_CHESTPLATE.get())) {
            pieces++;
        }
        if (entity.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.DUSTLIGHT_LEGGINGS.get())) {
            pieces++;
        }
        if (entity.getItemBySlot(EquipmentSlot.FEET).is(ModItems.DUSTLIGHT_BOOTS.get())) {
            pieces++;
        }
        return pieces;
    }

    private static int getTargetCooldownTicks(int armorPieces) {
        return TARGET_COOLDOWN_TICKS_BY_ARMOR_PIECES[Math.min(armorPieces, TARGET_COOLDOWN_TICKS_BY_ARMOR_PIECES.length - 1)];
    }

    private boolean isOnCooldown(@NotNull UUID wearerId, @NotNull UUID targetId, int currentTick) {
        Map<UUID, Integer> targetCooldowns = cooldownsByWearer.get(wearerId);
        if (targetCooldowns == null) {
            return false;
        }

        return targetCooldowns.getOrDefault(targetId, Integer.MIN_VALUE) > currentTick;
    }

    private void setCooldown(@NotNull UUID wearerId, @NotNull UUID targetId, int currentTick, int cooldownTicks) {
        cooldownsByWearer
                .computeIfAbsent(wearerId, unused -> new HashMap<>())
                .put(targetId, currentTick + cooldownTicks);
    }

    private static @Nullable Vec3 findReachableRayStart(@NotNull ServerLevel level, @NotNull LivingEntity target) {
        Vec3 targetEye = target.getEyePosition();
        Vec3 targetFeet = target.position();

        Vec3 headCandidate = findReachableRayStartAround(level, targetEye, targetEye, HEAD_Y_OFFSETS);
        if (headCandidate != null) {
            return headCandidate;
        }

        Vec3 footCandidate = findReachableRayStartAround(level, targetFeet, targetEye, FOOT_Y_OFFSETS);
        if (footCandidate != null) {
            return footCandidate;
        }

        return null;
    }

    private static @Nullable Vec3 findReachableRayStartAround(@NotNull ServerLevel level, @NotNull Vec3 center, @NotNull Vec3 targetEye, double[] yOffsets) {
        for (double yOffset : yOffsets) {
            for (double radius : RAY_ORIGIN_RADII) {
                for (int step = 0; step < RAY_ORIGIN_RING_STEPS; step++) {
                    double angle = (Math.PI * 2.0D * step) / RAY_ORIGIN_RING_STEPS;
                    Vec3 candidate = center.add(
                            Math.cos(angle) * radius,
                            yOffset,
                            Math.sin(angle) * radius
                    );

                    if (isFarEnoughFromVerticalLine(candidate, targetEye)
                            && isOpen(level, candidate)
                            && hasClearPath(level, candidate, targetEye)) {
                        return candidate;
                    }
                }
            }
        }

        return null;
    }

    private static boolean isFarEnoughFromVerticalLine(@NotNull Vec3 start, @NotNull Vec3 targetEye) {
        Vec3 ray = targetEye.subtract(start);
        double length = ray.length();
        if (length <= 0.0001D) {
            return false;
        }

        double verticalCos = Math.abs(ray.y) / length;
        double angleFromVertical = Math.toDegrees(Math.acos(verticalCos));
        return angleFromVertical >= MIN_VERTICAL_LINE_ANGLE_DEGREES;
    }

    private static boolean isOpen(@NotNull ServerLevel level, @NotNull Vec3 position) {
        return level.noCollision(AABB.ofSize(position, 0.6D, 0.6D, 0.6D));
    }

    private static boolean hasClearPath(@NotNull ServerLevel level, @NotNull Vec3 start, @NotNull Vec3 end) {
        BlockHitResult result = level.clip(new ClipContext(
                start,
                end,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                CollisionContext.empty()
        ));

        return result.getType() == HitResult.Type.MISS;
    }

    private static class PendingRetaliation {
        private final String dimensionId;
        private final UUID wearerId;
        private final UUID targetId;
        private final Vec3 rayStart;

        private PendingRetaliation(@NotNull String dimensionId, @NotNull UUID wearerId, @NotNull UUID targetId, @NotNull Vec3 rayStart) {
            this.dimensionId = dimensionId;
            this.wearerId = wearerId;
            this.targetId = targetId;
            this.rayStart = rayStart;
        }
    }
}


