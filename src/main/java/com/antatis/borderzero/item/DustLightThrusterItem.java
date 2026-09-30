package com.antatis.borderzero.item;

import com.antatis.borderzero.debug.StarParticleTrace;
import com.antatis.borderzero.registry.ModItems;
import com.antatis.borderzero.registry.ModParticles;
import com.antatis.borderzero.registry.ModEnchantments;
import com.antatis.borderzero.util.ItemStackDataHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.SlotContext;

import java.util.List;

public class DustLightThrusterItem extends CuriosItem {
    public static final String FUEL_TAG = "BorderZeroDustLightThrusterFuel";
    public static final String FUEL_USE_TICKS_TAG = "BorderZeroDustLightThrusterFuelUseTicks";
    public static final String JUMP_DOWN_TAG = "BorderZeroDustLightThrusterJumpDown";
    public static final String LAST_BOOST_TICK_TAG = "BorderZeroDustLightThrusterLastBoostTick";

    public static final int BASE_MAX_FUEL = 3600;
    public static final int FUEL_PER_HIGH_CAPACITY_LEVEL = 3600;
    public static final int FUEL_PER_DUST = 300;
    private static final int TICKS_PER_FUEL = 20;
    private static final double VANILLA_FIREWORK_TARGET_SPEED = 1.5D;
    private static final double TARGET_SPEED_MULTIPLIER = 2.0D;
    private static final double TARGET_SPEED = VANILLA_FIREWORK_TARGET_SPEED * TARGET_SPEED_MULTIPLIER;
    private static final double VANILLA_ALIGNMENT_PUSH = 0.1D;
    private static final double VANILLA_CORRECTION_FACTOR = 0.5D;
    private static final int BAR_COLOR = Mth.color(0.2F, 0.75F, 1.0F);

    public DustLightThrusterItem(@NotNull Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    protected void equipmentTick(@NotNull LivingEntity livingEntity) {
    }

    @Override
    public void curioTick(@NotNull SlotContext slotContext, @NotNull ItemStack stack) {
        LivingEntity livingEntity = slotContext.entity();
        if (livingEntity.level().isClientSide || !(livingEntity instanceof ServerPlayer player)) {
            return;
        }

        boostIfActive(player, stack);
    }

    @Override
    public boolean overrideOtherStackedOnMe(
            @NotNull ItemStack stack,
            @NotNull ItemStack other,
            @NotNull Slot slot,
            @NotNull ClickAction action,
            @NotNull Player player,
            @NotNull SlotAccess access
    ) {
        if (action != ClickAction.PRIMARY || !slot.allowModification(player)) {
            return false;
        }

        if (!other.is(ModItems.ENERGY_STORING_LIGHT_DUST.get())) {
            return false;
        }

        int fuel = getFuel(stack);
        int maxFuel = getMaxFuel(stack);
        if (fuel >= maxFuel) {
            return false;
        }

        setFuel(stack, Math.min(maxFuel, fuel + FUEL_PER_DUST));
        other.shrink(1);
        player.playSound(SoundEvents.BUNDLE_INSERT, 0.8F, 1.0F);
        return true;
    }

    @Override
    public boolean isBarVisible(@NotNull ItemStack stack) {
        return getFuel(stack) > 0;
    }

    @Override
    public int getBarWidth(@NotNull ItemStack stack) {
        return Math.round(13.0F * (float)getFuel(stack) / (float)getMaxFuel(stack));
    }

    @Override
    public int getBarColor(@NotNull ItemStack stack) {
        return BAR_COLOR;
    }

    @Override
    public void appendHoverText(
            @NotNull ItemStack stack,
            @NotNull TooltipContext context,
            @NotNull List<Component> tooltip,
            @NotNull TooltipFlag flag
    ) {
        tooltip.add(Component.translatable(
                "tooltip.border_zero.dust_light_thruster.fuel",
                getFuel(stack),
                getMaxFuel(stack)
        ).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.border_zero.dust_light_thruster.charge")
                .withStyle(ChatFormatting.GRAY));
    }

    public static void setJumpDown(@NotNull ServerPlayer player, boolean jumpDown) {
        player.getPersistentData().putBoolean(JUMP_DOWN_TAG, jumpDown);
    }

    public static int getFuel(@NotNull ItemStack stack) {
        return Mth.clamp(ItemStackDataHelper.getInt(stack, FUEL_TAG), 0, getMaxFuel(stack));
    }

    public static int getMaxFuel(@NotNull ItemStack stack) {
        int highCapacityLevel = ModEnchantments.getLevel(stack, ModEnchantments.HIGH_CAPACITY);
        return BASE_MAX_FUEL + highCapacityLevel * FUEL_PER_HIGH_CAPACITY_LEVEL;
    }

    public static boolean addFuel(@NotNull ItemStack stack, int amount) {
        if (amount <= 0) {
            return false;
        }

        int fuel = getFuel(stack);
        int maxFuel = getMaxFuel(stack);
        if (fuel >= maxFuel) {
            return false;
        }

        setFuel(stack, Math.min(maxFuel, fuel + amount));
        return true;
    }

    public static boolean hasFuelForBoost(@NotNull Player player, @NotNull ItemStack stack) {
        return player.getAbilities().instabuild || getFuel(stack) > 0;
    }

    public static void applyBoost(@NotNull LivingEntity livingEntity) {
        Vec3 look = livingEntity.getLookAngle();
        Vec3 movement = livingEntity.getDeltaMovement();
        livingEntity.setDeltaMovement(movement.add(
                look.x * VANILLA_ALIGNMENT_PUSH + (look.x * TARGET_SPEED - movement.x) * VANILLA_CORRECTION_FACTOR,
                look.y * VANILLA_ALIGNMENT_PUSH + (look.y * TARGET_SPEED - movement.y) * VANILLA_CORRECTION_FACTOR,
                look.z * VANILLA_ALIGNMENT_PUSH + (look.z * TARGET_SPEED - movement.z) * VANILLA_CORRECTION_FACTOR
        ));
        livingEntity.hasImpulse = true;
    }

    private static void setFuel(@NotNull ItemStack stack, int fuel) {
        int clampedFuel = Mth.clamp(fuel, 0, getMaxFuel(stack));
        ItemStackDataHelper.putInt(stack, FUEL_TAG, clampedFuel);
        if (clampedFuel <= 0) {
            ItemStackDataHelper.putInt(stack, FUEL_USE_TICKS_TAG, 0);
        }
    }

    private static void boostIfActive(@NotNull ServerPlayer player, @NotNull ItemStack stack) {
        if (player.isSpectator() || !player.isFallFlying() || !player.getPersistentData().getBoolean(JUMP_DOWN_TAG)) {
            resetFuelUseTicks(stack);
            return;
        }

        if (!hasFuelForBoost(player, stack)) {
            resetFuelUseTicks(stack);
            return;
        }

        long gameTime = player.level().getGameTime();
        if (player.getPersistentData().getLong(LAST_BOOST_TICK_TAG) == gameTime) {
            return;
        }
        player.getPersistentData().putLong(LAST_BOOST_TICK_TAG, gameTime);

        applyBoost(player);
        spawnThrusterParticles(player, player.getLookAngle());

        if (!player.getAbilities().instabuild) {
            consumeFuelTick(stack);
        }
    }

    private static void consumeFuelTick(@NotNull ItemStack stack) {
        int useTicks = ItemStackDataHelper.getInt(stack, FUEL_USE_TICKS_TAG) + 1;
        if (useTicks < TICKS_PER_FUEL) {
            ItemStackDataHelper.putInt(stack, FUEL_USE_TICKS_TAG, useTicks);
            return;
        }

        ItemStackDataHelper.putInt(stack, FUEL_USE_TICKS_TAG, 0);
        setFuel(stack, getFuel(stack) - 1);
    }

    private static void resetFuelUseTicks(@NotNull ItemStack stack) {
        if (ItemStackDataHelper.hasCustomData(stack)) {
            ItemStackDataHelper.putInt(stack, FUEL_USE_TICKS_TAG, 0);
        }
    }

    private static void spawnThrusterParticles(@NotNull ServerPlayer player, @NotNull Vec3 look) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        double x = player.getX() - look.x * 0.8D;
        double y = player.getY() + 0.75D - look.y * 0.25D;
        double z = player.getZ() - look.z * 0.8D;
        StarParticleTrace.logServerParticle(
                0L,
                "dust_light_thruster.shining_star",
                new Vec3(x, y, z),
                3,
                0.12D,
                0.12D,
                0.12D,
                0.02D
        );

        serverLevel.sendParticles(
                ModParticles.SHINING_STAR_PARTICLE.get(),
                x,
                y,
                z,
                3,
                0.12D,
                0.12D,
                0.12D,
                0.02D
        );
    }

    @Override
    public boolean isEnchantable(@NotNull ItemStack stack) {
        return stack.getCount() == 1;
    }

    @Override
    public int getEnchantmentValue(@NotNull ItemStack stack) {
        return 0;
    }

    @Override
    public boolean supportsEnchantment(@NotNull ItemStack stack, @NotNull Holder<Enchantment> enchantment) {
        return enchantment.is(ModEnchantments.HIGH_CAPACITY)
                || enchantment.is(ModEnchantments.SELF_CHARGING)
                || super.supportsEnchantment(stack, enchantment);
    }
}
