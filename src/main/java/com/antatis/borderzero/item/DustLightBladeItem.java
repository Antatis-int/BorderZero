package com.antatis.borderzero.item;

import com.antatis.borderzero.BorderZero;
import com.antatis.borderzero.debug.StarParticleTrace;
import com.antatis.borderzero.registry.ModSoundEvents;
import com.antatis.borderzero.registry.ModItems;
import com.antatis.borderzero.registry.ModParticles;
import com.antatis.borderzero.registry.ModTiers;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class DustLightBladeItem extends SwordItem {
    private static final double ATTACK_DAMAGE = 9.0;
    private static final float DISPLAYED_ATTACK_DAMAGE = 10.0F;
    private static final double ATTACK_SPEED = -2.4;
    private static final double REACH_BOOST = 1.0;
    private static final double ARMOR_BOOST = 2.0;
    private static final double ARMOR_TOUGHNESS_BOOST = 2.0;
    private static final int SLASH_COOLDOWN_TICKS = 7 * 20;
    private static final double SLASH_RANGE = 6.0;
    private static final double SLASH_HALF_WIDTH = 3.5;
    private static final double SLASH_VERTICAL_RANGE = 2.0;
    private static final double SLASH_MIN_DOT = 0.0;
    private static final float SLASH_DAMAGE_MULTIPLIER = 1.5F;
    private static final double DUAL_SLASH_RANGE = 8.0;
    private static final double DUAL_SLASH_HALF_WIDTH = 5.0;
    private static final double DUAL_SLASH_VERTICAL_RANGE = 4.0;
    private static final int SWEEP_PARTICLE_COUNT = 13;
    private static final int STAR_PARTICLE_ROWS = 5;
    private static final int STAR_PARTICLES_PER_ROW = 7;
    private static final int DUAL_SWEEP_PARTICLE_COUNT = 40;
    private static final int DUAL_STAR_PARTICLE_RINGS = 4;
    private static final int DUAL_STAR_PARTICLES_PER_RING = 28;
    private static final int STAR_PARTICLES_PER_SWEEP_POINT = 3;
    private static final double SINGLE_STAR_JITTER_SIDE = 0.32D;
    private static final double SINGLE_STAR_JITTER_FORWARD = 0.38D;
    private static final double SINGLE_STAR_JITTER_VERTICAL = 0.22D;
    private static final double DUAL_STAR_JITTER_RADIAL = 0.40D;
    private static final double DUAL_STAR_JITTER_TANGENTIAL = 0.30D;
    private static final double DUAL_STAR_JITTER_VERTICAL = 0.30D;
    private static final double STAR_PARTICLE_SPEED = 0.09D;
    private static final double STAR_PARTICLE_SPREAD_ANGLE = Math.toRadians(45.0D);
    private static final ResourceLocation ENTITY_REACH_MODIFIER_ID = id("dust_light_blade_entity_reach");
    private static final ResourceLocation BLOCK_REACH_MODIFIER_ID = id("dust_light_blade_block_reach");
    private static final ResourceLocation MAIN_HAND_ARMOR_MODIFIER_ID = id("dust_light_blade_main_hand_armor");
    private static final ResourceLocation MAIN_HAND_ARMOR_TOUGHNESS_MODIFIER_ID = id("dust_light_blade_main_hand_armor_toughness");
    private static final ResourceLocation OFF_HAND_ARMOR_MODIFIER_ID = id("dust_light_blade_off_hand_armor");
    private static final ResourceLocation OFF_HAND_ARMOR_TOUGHNESS_MODIFIER_ID = id("dust_light_blade_off_hand_armor_toughness");

    public DustLightBladeItem(@NotNull Item.Properties properties) {
        super(ModTiers.DUSTLIGHT_BLADE, properties.fireResistant().attributes(createAttributeModifiers()));
    }

    @Override
    public int getEnchantmentValue(@NotNull ItemStack stack) {
        return ModTiers.DUSTLIGHT_BLADE.getEnchantmentValue();
    }

    private static @NotNull ResourceLocation id(@NotNull String path) {
        return ResourceLocation.fromNamespaceAndPath(BorderZero.MOD_ID, path);
    }

    private static @NotNull ItemAttributeModifiers createAttributeModifiers() {
        return ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, ATTACK_DAMAGE, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED,
                        new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, ATTACK_SPEED, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ENTITY_INTERACTION_RANGE,
                        new AttributeModifier(ENTITY_REACH_MODIFIER_ID, REACH_BOOST, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .add(Attributes.BLOCK_INTERACTION_RANGE,
                        new AttributeModifier(BLOCK_REACH_MODIFIER_ID, REACH_BOOST, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ARMOR,
                        new AttributeModifier(MAIN_HAND_ARMOR_MODIFIER_ID, ARMOR_BOOST, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ARMOR_TOUGHNESS,
                        new AttributeModifier(MAIN_HAND_ARMOR_TOUGHNESS_MODIFIER_ID, ARMOR_TOUGHNESS_BOOST, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ARMOR,
                        new AttributeModifier(OFF_HAND_ARMOR_MODIFIER_ID, ARMOR_BOOST, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.OFFHAND)
                .add(Attributes.ARMOR_TOUGHNESS,
                        new AttributeModifier(OFF_HAND_ARMOR_TOUGHNESS_MODIFIER_ID, ARMOR_TOUGHNESS_BOOST, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.OFFHAND)
                .build();
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        ItemStack mainHandStack = player.getMainHandItem();
        ItemStack offHandStack = player.getOffhandItem();
        boolean dualBlade = mainHandStack.is(ModItems.DUST_LIGHT_BLADE.get()) && offHandStack.is(ModItems.DUST_LIGHT_BLADE.get());

        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }

        if (!level.isClientSide) {
            ServerLevel serverLevel = (ServerLevel) level;
            if (dualBlade) {
                performDualSlash(serverLevel, player, mainHandStack, offHandStack);
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.TRIDENT_THUNDER, SoundSource.PLAYERS, 1.0F, 1.0F);
                spawnDualSlashParticles(serverLevel, player);
                mainHandStack.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
                offHandStack.hurtAndBreak(1, player, EquipmentSlot.OFFHAND);
            } else {
                performSlash(serverLevel, player, stack);
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        ModSoundEvents.DUST_LIGHT_BLADE_SLASH.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
                spawnSlashParticles(serverLevel, player);
                stack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
            }
            player.getCooldowns().addCooldown(this, SLASH_COOLDOWN_TICKS);
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private void performSlash(@NotNull ServerLevel level, @NotNull Player player, @NotNull ItemStack stack) {
        Vec3 horizontalLook = player.getLookAngle().multiply(1.0, 0.0, 1.0).normalize();
        if (horizontalLook.lengthSqr() < 1.0E-7) {
            horizontalLook = Vec3.directionFromRotation(0.0F, player.getYRot()).multiply(1.0, 0.0, 1.0).normalize();
        }
        Vec3 look = horizontalLook;

        AABB area = player.getBoundingBox()
                .inflate(SLASH_RANGE, SLASH_VERTICAL_RANGE, SLASH_RANGE)
                .expandTowards(look.scale(SLASH_RANGE));
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, area,
                target -> isValidSlashTarget(player, target, look));

        for (LivingEntity target : targets) {
            var damageSource = player.damageSources().playerAttack(player);
            float damage = calculateSlashDamage(level, player, stack, target);
            if (target.hurt(damageSource, damage)) {
                EnchantmentHelper.doPostAttackEffectsWithItemSource(level, target, damageSource, stack);
            }
        }
    }

    private void performDualSlash(@NotNull ServerLevel level, @NotNull Player player, @NotNull ItemStack mainHandStack, @NotNull ItemStack offHandStack) {
        AABB area = player.getBoundingBox().inflate(DUAL_SLASH_RANGE, DUAL_SLASH_VERTICAL_RANGE, DUAL_SLASH_RANGE);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, area,
                target -> isValidDualSlashTarget(player, target));

        for (LivingEntity target : targets) {
            var damageSource = player.damageSources().playerAttack(player);
            float damage = calculateDualSlashDamage(level, player, mainHandStack, offHandStack, target);
            if (target.hurt(damageSource, damage)) {
                EnchantmentHelper.doPostAttackEffectsWithItemSource(level, target, damageSource, mainHandStack);
                EnchantmentHelper.doPostAttackEffectsWithItemSource(level, target, damageSource, offHandStack);
            }
        }
    }

    private boolean isValidSlashTarget(@NotNull Player player, @NotNull LivingEntity target, @NotNull Vec3 look) {
        if (target == player || !target.isAlive() || target.isSpectator() || !player.canAttack(target)) {
            return false;
        }

        Vec3 offset = target.position().subtract(player.position());
        double horizontalDistanceSqr = offset.x * offset.x + offset.z * offset.z;
        if (horizontalDistanceSqr > SLASH_RANGE * SLASH_RANGE || Math.abs(offset.y) > SLASH_VERTICAL_RANGE + target.getBbHeight()) {
            return false;
        }

        Vec3 horizontalOffset = new Vec3(offset.x, 0.0, offset.z);
        double horizontalDistance = horizontalOffset.length();
        if (horizontalDistance < 1.0E-7) {
            return true;
        }

        double forwardDistance = horizontalOffset.normalize().dot(look);
        double sideDistance = Math.sqrt(horizontalDistanceSqr - Math.pow(horizontalOffset.dot(look), 2.0));
        return forwardDistance >= SLASH_MIN_DOT && sideDistance <= SLASH_HALF_WIDTH;
    }

    private boolean isValidDualSlashTarget(@NotNull Player player, @NotNull LivingEntity target) {
        if (target == player || !target.isAlive() || target.isSpectator() || !player.canAttack(target)) {
            return false;
        }

        Vec3 offset = target.position().subtract(player.position());
        double horizontalDistanceSqr = offset.x * offset.x + offset.z * offset.z;
        return horizontalDistanceSqr <= DUAL_SLASH_RANGE * DUAL_SLASH_RANGE
                && Math.abs(offset.y) <= DUAL_SLASH_VERTICAL_RANGE + target.getBbHeight();
    }

    private float calculateSlashDamage(@NotNull ServerLevel level, @NotNull Player player, @NotNull ItemStack stack, @NotNull LivingEntity target) {
        float baseDamage = DISPLAYED_ATTACK_DAMAGE * SLASH_DAMAGE_MULTIPLIER;
        return EnchantmentHelper.modifyDamage(level, stack, target, player.damageSources().playerAttack(player), baseDamage);
    }

    private float calculateDualSlashDamage(@NotNull ServerLevel level, @NotNull Player player, @NotNull ItemStack mainHandStack, @NotNull ItemStack offHandStack, @NotNull LivingEntity target) {
        var damageSource = player.damageSources().playerAttack(player);
        float mainHandDamage = EnchantmentHelper.modifyDamage(level, mainHandStack, target, damageSource, DISPLAYED_ATTACK_DAMAGE);
        float offHandDamage = EnchantmentHelper.modifyDamage(level, offHandStack, target, damageSource, DISPLAYED_ATTACK_DAMAGE);
        return mainHandDamage + offHandDamage;
    }

    private void spawnSlashParticles(@NotNull ServerLevel level, @NotNull Player player) {
        Vec3 look = player.getLookAngle().multiply(1.0, 0.0, 1.0).normalize();
        if (look.lengthSqr() < 1.0E-7) {
            look = Vec3.directionFromRotation(0.0F, player.getYRot()).multiply(1.0, 0.0, 1.0).normalize();
        }

        long attackId = StarParticleTrace.beginAttack("right_click", "single", look);

        Vec3 right = new Vec3(-look.z, 0.0, look.x).normalize();
        Vec3 start = player.position().add(0.0, 0.25, 0.0);
        Vec3 up = new Vec3(0.0D, 1.0D, 0.0D);
        Vec3 starDirection = right.scale(Math.cos(STAR_PARTICLE_SPREAD_ANGLE))
                .add(up.scale(Math.sin(STAR_PARTICLE_SPREAD_ANGLE)))
                .normalize();
        Vec3 starVelocity = starDirection.scale(STAR_PARTICLE_SPEED);

        for (int i = 0; i < SWEEP_PARTICLE_COUNT; i++) {
            double progress = SWEEP_PARTICLE_COUNT == 1 ? 0.5D : i / (double) (SWEEP_PARTICLE_COUNT - 1);
            double sideOffset = (progress - 0.5D) * SLASH_HALF_WIDTH * 2.0D;
            double forwardOffset = 1.0D + Math.sin(progress * Math.PI) * 2.0D;
            Vec3 point = start.add(look.scale(forwardOffset)).add(right.scale(sideOffset));

            StarParticleTrace.logServerParticle(
                    attackId,
                    "dust_light_blade.sweep_attack",
                    point,
                    1,
                    0.0D,
                    0.0D,
                    0.0D,
                    0.0D
            );

            level.sendParticles(
                    ParticleTypes.SWEEP_ATTACK,
                    point.x,
                    point.y,
                    point.z,
                    1,
                    0.0D,
                    0.0D,
                    0.0D,
                    0.0D
            );

            for (int starIndex = 0; starIndex < STAR_PARTICLES_PER_SWEEP_POINT; starIndex++) {
                Vec3 starPoint = point
                        .add(right.scale(randomOffset(level, SINGLE_STAR_JITTER_SIDE)))
                        .add(look.scale(randomOffset(level, SINGLE_STAR_JITTER_FORWARD)))
                        .add(up.scale(randomOffset(level, SINGLE_STAR_JITTER_VERTICAL)));
                sendDirectedStarParticle(
                        level,
                        attackId,
                        "dust_light_blade.directed_star.single",
                        starPoint,
                        starVelocity
                );
            }
        }
    }

    private void spawnDualSlashParticles(@NotNull ServerLevel level, @NotNull Player player) {
        Vec3 center = player.position();
        Vec3 look = player.getLookAngle().multiply(1.0, 0.0, 1.0).normalize();
        if (look.lengthSqr() < 1.0E-7) {
            look = Vec3.directionFromRotation(0.0F, player.getYRot()).multiply(1.0, 0.0, 1.0).normalize();
        }
        long attackId = StarParticleTrace.beginAttack("right_click", "dual", look);
        Vec3 right = new Vec3(-look.z, 0.0D, look.x).normalize();
        Vec3 up = new Vec3(0.0D, 1.0D, 0.0D);
        Vec3 starVelocity = right.scale(Math.cos(STAR_PARTICLE_SPREAD_ANGLE))
                .add(up.scale(Math.sin(STAR_PARTICLE_SPREAD_ANGLE)))
                .normalize()
                .scale(STAR_PARTICLE_SPEED);

        for (int i = 0; i < DUAL_SWEEP_PARTICLE_COUNT; i++) {
            double progress = i / (double) DUAL_SWEEP_PARTICLE_COUNT;
            double angle = progress * Math.PI * 2.0D;
            Vec3 direction = new Vec3(Math.cos(angle), 0.0D, Math.sin(angle));
            double radius = 1.5D + Math.sin(progress * Math.PI * 4.0D) * 0.5D + DUAL_SLASH_HALF_WIDTH * 0.65D;
            Vec3 point = center.add(direction.scale(radius)).add(0.0D, 0.35D, 0.0D);

            StarParticleTrace.logServerParticle(
                    attackId,
                    "dust_light_blade.sweep_attack.dual",
                    point,
                    1,
                    0.0D,
                    0.0D,
                    0.0D,
                    0.0D
            );

            level.sendParticles(
                    ParticleTypes.SWEEP_ATTACK,
                    point.x,
                    point.y,
                    point.z,
                    1,
                    0.0D,
                    0.0D,
                    0.0D,
                    0.0D
            );

            Vec3 tangent = new Vec3(-direction.z, 0.0D, direction.x);
            for (int starIndex = 0; starIndex < STAR_PARTICLES_PER_SWEEP_POINT; starIndex++) {
                Vec3 starPoint = point
                        .add(direction.scale(randomOffset(level, DUAL_STAR_JITTER_RADIAL)))
                        .add(tangent.scale(randomOffset(level, DUAL_STAR_JITTER_TANGENTIAL)))
                        .add(up.scale(randomOffset(level, DUAL_STAR_JITTER_VERTICAL)));
                sendDirectedStarParticle(
                        level,
                        attackId,
                        "dust_light_blade.directed_star.dual",
                        starPoint,
                        starVelocity
                );
            }
        }
    }

    private static void sendDirectedStarParticle(
            @NotNull ServerLevel level,
            long attackId,
            @NotNull String source,
            @NotNull Vec3 point,
            @NotNull Vec3 velocity
    ) {
        StarParticleTrace.logServerParticle(
                attackId,
                source,
                point,
                0,
                velocity.x,
                velocity.y,
                velocity.z,
                1.0D
        );

        level.sendParticles(
                ModParticles.DUST_LIGHT_BLADE_PARTICLE.get(),
                point.x,
                point.y,
                point.z,
                0,
                velocity.x,
                velocity.y,
                velocity.z,
                1.0D
        );
    }

    private static double randomOffset(@NotNull ServerLevel level, double amplitude) {
        return (level.random.nextDouble() * 2.0D - 1.0D) * amplitude;
    }
}


