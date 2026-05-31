package com.antatis.borderzero.item;

import com.antatis.borderzero.registry.ModSoundEvents;
import com.antatis.borderzero.registry.ModParticles;
import com.antatis.borderzero.registry.ModTiers;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.UUID;

public class DustLightBladeItem extends SwordItem {
    private static final double ATTACK_DAMAGE = 9.0;
    private static final float DISPLAYED_ATTACK_DAMAGE = 10.0F;
    private static final double ATTACK_SPEED = -2.4;
    private static final double REACH_BOOST = 1.0;
    private static final int SLASH_COOLDOWN_TICKS = 7 * 20;
    private static final double SLASH_RANGE = 6.0;
    private static final double SLASH_HALF_WIDTH = 3.5;
    private static final double SLASH_VERTICAL_RANGE = 2.0;
    private static final double SLASH_MIN_DOT = 0.0;
    private static final float SLASH_DAMAGE_MULTIPLIER = 1.5F;
    private static final int SWEEP_PARTICLE_COUNT = 13;
    private static final int STAR_PARTICLE_ROWS = 5;
    private static final int STAR_PARTICLES_PER_ROW = 7;
    private static final UUID ENTITY_REACH_MODIFIER_ID = UUID.fromString("a1c7f18c-62bb-4b48-9f64-9f1ad5e8ad62");
    private static final UUID BLOCK_REACH_MODIFIER_ID = UUID.fromString("f2fb59f5-bd47-461d-95bc-aed79b094848");

    private final Multimap<Attribute, AttributeModifier> defaultModifiers;

    public DustLightBladeItem(Item.Properties properties) {
        super(ModTiers.DUSTLIGHT_BLADE, 5, -2.4F, properties.fireResistant());

        ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
        builder.put(Attributes.ATTACK_DAMAGE,
                new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier", ATTACK_DAMAGE, AttributeModifier.Operation.ADDITION));
        builder.put(Attributes.ATTACK_SPEED,
                new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Weapon modifier", ATTACK_SPEED, AttributeModifier.Operation.ADDITION));
        builder.put(ForgeMod.ENTITY_REACH.get(),
                new AttributeModifier(ENTITY_REACH_MODIFIER_ID, "Dust Light Blade Entity Reach", REACH_BOOST, AttributeModifier.Operation.ADDITION));
        builder.put(ForgeMod.BLOCK_REACH.get(),
                new AttributeModifier(BLOCK_REACH_MODIFIER_ID, "Dust Light Blade Block Reach", REACH_BOOST, AttributeModifier.Operation.ADDITION));
        this.defaultModifiers = builder.build();
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot equipmentSlot) {
        return equipmentSlot == EquipmentSlot.MAINHAND ? this.defaultModifiers : super.getDefaultAttributeModifiers(equipmentSlot);
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }

        if (!level.isClientSide && hand == InteractionHand.MAIN_HAND) {
            performSlash((ServerLevel) level, player, stack);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSoundEvents.DUST_LIGHT_BLADE_SLASH.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
            spawnSlashParticles((ServerLevel) level, player);
            player.getCooldowns().addCooldown(this, SLASH_COOLDOWN_TICKS);
            stack.hurtAndBreak(1, player, user -> user.broadcastBreakEvent(hand));
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private void performSlash(ServerLevel level, Player player, ItemStack stack) {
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
            float damage = calculateSlashDamage(stack, target);
            if (target.hurt(player.damageSources().playerAttack(player), damage)) {
                EnchantmentHelper.doPostHurtEffects(target, player);
                EnchantmentHelper.doPostDamageEffects(player, target);
            }
        }
    }

    private boolean isValidSlashTarget(Player player, LivingEntity target, Vec3 look) {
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

    private float calculateSlashDamage(ItemStack stack, LivingEntity target) {
        return (DISPLAYED_ATTACK_DAMAGE + EnchantmentHelper.getDamageBonus(stack, target.getMobType())) * SLASH_DAMAGE_MULTIPLIER;
    }

    private void spawnSlashParticles(ServerLevel level, Player player) {
        Vec3 look = player.getLookAngle().multiply(1.0, 0.0, 1.0).normalize();
        if (look.lengthSqr() < 1.0E-7) {
            look = Vec3.directionFromRotation(0.0F, player.getYRot()).multiply(1.0, 0.0, 1.0).normalize();
        }

        Vec3 right = new Vec3(-look.z, 0.0, look.x).normalize();
        Vec3 start = player.position().add(0.0, 0.25, 0.0);
        for (int i = 0; i < SWEEP_PARTICLE_COUNT; i++) {
            double progress = SWEEP_PARTICLE_COUNT == 1 ? 0.5D : i / (double) (SWEEP_PARTICLE_COUNT - 1);
            double sideOffset = (progress - 0.5D) * SLASH_HALF_WIDTH * 2.0D;
            double forwardOffset = 1.0D + Math.sin(progress * Math.PI) * 2.0D;
            Vec3 point = start.add(look.scale(forwardOffset)).add(right.scale(sideOffset));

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
        }

        Vec3 starVelocity = look.scale(0.08D).add(right.scale(0.04D)).add(0.0D, 0.015D, 0.0D);
        for (int row = 0; row < STAR_PARTICLE_ROWS; row++) {
            double rowProgress = STAR_PARTICLE_ROWS == 1 ? 0.5D : row / (double) (STAR_PARTICLE_ROWS - 1);
            double forwardOffset = 1.25D + rowProgress * (SLASH_RANGE - 1.25D);
            double rowWidth = Math.min(SLASH_HALF_WIDTH, 1.0D + rowProgress * (SLASH_HALF_WIDTH - 1.0D));
            for (int column = 0; column < STAR_PARTICLES_PER_ROW; column++) {
                double progress = STAR_PARTICLES_PER_ROW == 1 ? 0.5D : column / (double) (STAR_PARTICLES_PER_ROW - 1);
                double sideOffset = (progress - 0.5D) * rowWidth * 2.0D;
                double yOffset = 0.95D + row * 0.18D + level.random.nextDouble() * 0.35D;
                Vec3 point = player.position()
                        .add(0.0D, yOffset, 0.0D)
                        .add(look.scale(forwardOffset + (level.random.nextDouble() - 0.5D) * 0.35D))
                        .add(right.scale(sideOffset + (level.random.nextDouble() - 0.5D) * 0.3D));

                level.sendParticles(
                        ModParticles.SHINING_STAR_PARTICLE.get(),
                        point.x,
                        point.y,
                        point.z,
                        1,
                        starVelocity.x,
                        starVelocity.y,
                        starVelocity.z,
                        0.0D
                );
            }
        }
    }
}
