package com.antatis.borderzero.item;

import com.antatis.borderzero.inventory.ShoulderMountedIronLauncherContainer;
import com.antatis.borderzero.menu.ShoulderMountedIronLauncherMenu;
import com.antatis.borderzero.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.ChatFormatting;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.entity.projectile.ThrownEgg;
import net.minecraft.world.entity.projectile.ThrownExperienceBottle;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;
import java.util.ArrayList;
import java.util.List;

public class ShoulderMountedIronLauncherItem extends Item {
    public static final int AMMO_SLOT_COUNT = 6;
    private static final int FIRE_INTERVAL_TICKS = 5;
    private static final int EMPTY_FIRE_INTERVAL_TICKS = 10;
    private static final int ENTITY_FIRE_INTERVAL_TICKS = 20;
    private static final int DISPENSER_FIRE_EVENT = 1000;
    private static final int DISPENSER_FAIL_EVENT = 1001;
    private static final float LAUNCH_VELOCITY = 3.0F;
    private static final float ACCURATE_INACCURACY = 0.0F;
    private static final float DEFAULT_PROJECTILE_INACCURACY = 0.5F;
    private static final float TNT_INACCURACY = 2.0F;
    private static final float DEFAULT_ENTITY_INACCURACY = 4.0F;
    public static final String IMPACT_TNT_TAG = "BorderZeroImpactTnt";
    public static final String IMPACT_TNT_GRACE_TAG = "BorderZeroImpactTntGrace";
    public static final float ENTITY_LAUNCH_VELOCITY = 2.4F;

    public ShoulderMountedIronLauncherItem(@NotNull Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }

        if (!hasAmmo(level, stack)) {
            playEmptyFire(level, player, stack);
            return InteractionResultHolder.consume(stack);
        }

        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(@NotNull Level level, @NotNull LivingEntity livingEntity, @NotNull ItemStack stack, int remainingUseTicks) {
        if (level.isClientSide || !(livingEntity instanceof Player player)) {
            return;
        }

        if (player.getCooldowns().isOnCooldown(this)) {
            return;
        }

        if (!fire(level, player, stack)) {
            playEmptyFire(level, player, stack);
            player.stopUsingItem();
        }
    }

    @Override
    public int getUseDuration(@NotNull ItemStack stack, @NotNull LivingEntity livingEntity) {
        return 72000;
    }

    @Override
    public @NotNull UseAnim getUseAnimation(@NotNull ItemStack stack) {
        return UseAnim.NONE;
    }

    public boolean shouldCauseReequipAnimation(@NotNull ItemStack oldStack, @NotNull ItemStack newStack, boolean slotChanged) {
        if (slotChanged) {
            return true;
        }

        return oldStack.getItem() != newStack.getItem();
    }

    @Override
    public void initializeClient(@NotNull Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override
            public @Nullable HumanoidModel.ArmPose getArmPose(@NotNull LivingEntity entityLiving, @NotNull InteractionHand hand, @NotNull ItemStack itemStack) {
                if (hand == InteractionHand.OFF_HAND
                        && (!entityLiving.isUsingItem() || entityLiving.getUsedItemHand() != hand)) {
                    return null;
                }

                return HumanoidModel.ArmPose.CROSSBOW_HOLD;
            }

            @Override
            public boolean applyForgeHandTransform(
                    @NotNull PoseStack poseStack,
                    @NotNull LocalPlayer player,
                    @NotNull HumanoidArm arm,
                    @NotNull ItemStack itemInHand,
                    float partialTick,
                    float equipProcess,
                    float swingProcess
            ) {
                if (!player.isUsingItem() || player.getUseItem() != itemInHand) {
                    return false;
                }

                int side = arm == HumanoidArm.RIGHT ? 1 : -1;
                poseStack.translate(side * 0.56F, -0.52F + equipProcess * -0.6F, -0.72F);
                return true;
            }
        });
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        HolderLookup.Provider registries = context.registries();
        List<ItemStack> contents = registries == null ? List.of() : getAmmoContents(stack, registries);

        if (contents.isEmpty()) {
            tooltip.add(Component.translatable("tooltip.border_zero.shoulder_mounted_iron_launcher.contents_empty")
                    .withStyle(ChatFormatting.GRAY));
            return;
        }

        tooltip.add(Component.translatable("tooltip.border_zero.shoulder_mounted_iron_launcher.contents")
                .withStyle(ChatFormatting.GRAY));

        for (ItemStack ammo : contents) {
            tooltip.add(Component.literal("  ")
                    .append(Component.translatable(
                            "tooltip.border_zero.shoulder_mounted_iron_launcher.contents_entry",
                            ammo.getCount(),
                            ammo.getHoverName()
                    ))
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    public static boolean isSupportedAmmo(@NotNull ItemStack stack) {
        return !stack.isEmpty() && (
                stack.getItem() instanceof ArrowItem
                        || stack.is(Items.SNOWBALL)
                        || stack.is(Items.EGG)
                        || stack.is(Items.EXPERIENCE_BOTTLE)
                        || stack.is(Items.SPLASH_POTION)
                        || stack.is(Items.LINGERING_POTION)
                        || stack.is(Items.FIREWORK_ROCKET)
                        || stack.is(Items.FIRE_CHARGE)
                        || stack.is(Items.TNT)
                        || stack.is(Items.ARMOR_STAND)
                        || isBoat(stack)
                        || stack.getItem() instanceof SpawnEggItem
        );
    }

    public static void openMenu(@NotNull ServerPlayer player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(stack.getItem() instanceof ShoulderMountedIronLauncherItem)) {
            return;
        }

        player.openMenu(
                new SimpleMenuProvider(
                        (containerId, inventory, menuPlayer) -> new ShoulderMountedIronLauncherMenu(containerId, inventory, hand),
                        Component.translatable("container.border_zero.shoulder_mounted_iron_launcher")
                ),
                buffer -> buffer.writeEnum(hand)
        );
    }

    private static boolean hasAmmo(@NotNull Level level, @NotNull ItemStack launcherStack) {
        return new ShoulderMountedIronLauncherContainer(launcherStack, level.registryAccess()).findFirstAmmoSlot() >= 0;
    }

    private static @NotNull List<ItemStack> getAmmoContents(@NotNull ItemStack launcherStack, @NotNull HolderLookup.Provider registries) {
        ShoulderMountedIronLauncherContainer container = new ShoulderMountedIronLauncherContainer(launcherStack, registries);
        List<ItemStack> contents = new ArrayList<>();

        for (int slot = 0; slot < AMMO_SLOT_COUNT; slot++) {
            ItemStack stack = container.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }

            mergeAmmo(contents, stack);
        }

        return contents;
    }

    private static void mergeAmmo(@NotNull List<ItemStack> contents, @NotNull ItemStack stack) {
        for (ItemStack existing : contents) {
            if (ItemStack.isSameItemSameComponents(existing, stack)) {
                existing.grow(stack.getCount());
                return;
            }
        }

        contents.add(stack.copy());
    }

    private static boolean fire(@NotNull Level level, @NotNull Player player, @NotNull ItemStack launcherStack) {
        ShoulderMountedIronLauncherContainer container = new ShoulderMountedIronLauncherContainer(launcherStack, level.registryAccess());
        int ammoSlot = container.findFirstAmmoSlot();
        if (ammoSlot < 0) {
            return false;
        }

        ItemStack ammoStack = container.getItem(ammoSlot);
        int fireIntervalTicks = getFireIntervalTicks(ammoStack);
        boolean fired = fireAmmo(level, player, ammoStack);
        if (!fired) {
            return false;
        }

        if (!player.getAbilities().instabuild) {
            ammoStack.shrink(1);
            container.setItem(ammoSlot, ammoStack);
        }

        playDispenserFire(level, player);
        player.getCooldowns().addCooldown(launcherStack.getItem(), fireIntervalTicks);
        player.awardStat(Stats.ITEM_USED.get(launcherStack.getItem()));
        return true;
    }

    private static void playDispenserFire(@NotNull Level level, @NotNull Player player) {
        level.levelEvent(DISPENSER_FIRE_EVENT, player.blockPosition(), 0);
    }

    private static void playEmptyFire(@NotNull Level level, @NotNull Player player, @NotNull ItemStack launcherStack) {
        if (level.isClientSide || player.getCooldowns().isOnCooldown(launcherStack.getItem())) {
            return;
        }

        level.levelEvent(DISPENSER_FAIL_EVENT, player.blockPosition(), 0);
        player.getCooldowns().addCooldown(launcherStack.getItem(), EMPTY_FIRE_INTERVAL_TICKS);
    }

    private static int getFireIntervalTicks(@NotNull ItemStack ammoStack) {
        return isEntityAmmo(ammoStack) ? ENTITY_FIRE_INTERVAL_TICKS : FIRE_INTERVAL_TICKS;
    }

    private static boolean isEntityAmmo(@NotNull ItemStack ammoStack) {
        return ammoStack.is(Items.TNT)
                || ammoStack.is(Items.ARMOR_STAND)
                || isBoat(ammoStack)
                || ammoStack.getItem() instanceof SpawnEggItem;
    }

    private static boolean fireAmmo(@NotNull Level level, @NotNull Player player, @NotNull ItemStack ammoStack) {
        Item item = ammoStack.getItem();
        float inaccuracy = getLaunchInaccuracy(ammoStack);

        if (item instanceof ArrowItem arrowItem) {
            AbstractArrow arrow = arrowItem.createArrow(level, ammoStack, player, null);
            arrow.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, LAUNCH_VELOCITY, inaccuracy);
            if (player.getAbilities().instabuild) {
                arrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
            }
            level.addFreshEntity(arrow);
            return true;
        }

        if (ammoStack.is(Items.SNOWBALL)) {
            return fireProjectile(level, player, new Snowball(level, player), LAUNCH_VELOCITY, inaccuracy);
        }

        if (ammoStack.is(Items.EGG)) {
            return fireProjectile(level, player, new ThrownEgg(level, player), LAUNCH_VELOCITY, inaccuracy);
        }

        if (ammoStack.is(Items.EXPERIENCE_BOTTLE)) {
            return fireProjectile(level, player, new ThrownExperienceBottle(level, player), LAUNCH_VELOCITY * 1.25F, inaccuracy);
        }

        if (ammoStack.is(Items.SPLASH_POTION) || ammoStack.is(Items.LINGERING_POTION)) {
            ThrownPotion potion = new ThrownPotion(level, player);
            potion.setItem(ammoStack.copyWithCount(1));
            return fireProjectile(level, player, potion, LAUNCH_VELOCITY * 1.25F, inaccuracy);
        }

        if (ammoStack.is(Items.FIREWORK_ROCKET)) {
            Vec3 spawn = player.getEyePosition().add(player.getLookAngle().scale(0.5D));
            FireworkRocketEntity firework = new FireworkRocketEntity(level, ammoStack.copyWithCount(1), player, spawn.x, spawn.y, spawn.z, true);
            firework.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, LAUNCH_VELOCITY, inaccuracy);
            level.addFreshEntity(firework);
            return true;
        }

        if (ammoStack.is(Items.FIRE_CHARGE)) {
            Vec3 spawn = player.getEyePosition().add(player.getLookAngle().scale(0.5D));
            Vec3 direction = player.getLookAngle();
            SmallFireball fireball = new SmallFireball(level, spawn.x, spawn.y, spawn.z, direction);
            fireball.setOwner(player);
            fireball.setItem(ammoStack.copyWithCount(1));
            fireball.setDeltaMovement(applyInaccuracy(player, direction, inaccuracy).scale(LAUNCH_VELOCITY));
            level.addFreshEntity(fireball);
            return true;
        }

        if (ammoStack.is(Items.TNT)) {
            return fireTnt(level, player);
        }

        if (ammoStack.is(Items.ARMOR_STAND)) {
            return spawnArmorStand(level, player, ammoStack);
        }

        if (isBoat(ammoStack)) {
            return spawnBoat(level, player, ammoStack);
        }

        if (item instanceof SpawnEggItem spawnEggItem && level instanceof ServerLevel serverLevel) {
            Vec3 spawn = player.position().add(player.getLookAngle().scale(2.0D));
            EntityType<?> entityType = spawnEggItem.getType(ammoStack);
            Entity entity = entityType.spawn(serverLevel, ammoStack, player, blockPosFor(spawn), MobSpawnType.SPAWN_EGG, false, false);
            if (entity != null) {
                entity.setDeltaMovement(applyInaccuracy(player, player.getLookAngle(), inaccuracy).scale(ENTITY_LAUNCH_VELOCITY));
            }
            return entity != null;
        }

        return false;
    }

    private static boolean fireProjectile(@NotNull Level level, @NotNull Player player, @NotNull Projectile projectile, float velocity, float inaccuracy) {
        projectile.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, velocity, inaccuracy);
        level.addFreshEntity(projectile);
        return true;
    }

    private static float getLaunchInaccuracy(@NotNull ItemStack ammoStack) {
        if (ammoStack.is(ModItems.SHINING_CRYSTAL_ARROW.get())
                || ammoStack.is(ModItems.CHARGED_SHINING_CRYSTAL_ARROW.get())
                || ammoStack.is(Items.FIRE_CHARGE)) {
            return ACCURATE_INACCURACY;
        }

        if (ammoStack.is(Items.TNT)) {
            return TNT_INACCURACY;
        }

        if (isEntityAmmo(ammoStack)) {
            return DEFAULT_ENTITY_INACCURACY;
        }

        return DEFAULT_PROJECTILE_INACCURACY;
    }

    private static @NotNull Vec3 applyInaccuracy(@NotNull Player player, @NotNull Vec3 direction, float inaccuracy) {
        if (inaccuracy <= 0.0F) {
            return direction.normalize();
        }

        double spread = 0.0172275D * inaccuracy;
        return direction.normalize().add(
                player.getRandom().triangle(0.0D, spread),
                player.getRandom().triangle(0.0D, spread),
                player.getRandom().triangle(0.0D, spread)
        ).normalize();
    }

    private static boolean fireTnt(@NotNull Level level, @NotNull Player player) {
        Vec3 spawn = player.getEyePosition().add(player.getLookAngle().scale(1.0D));
        PrimedTnt tnt = new PrimedTnt(level, spawn.x, spawn.y, spawn.z, player);
        tnt.setDeltaMovement(applyInaccuracy(player, player.getLookAngle(), getLaunchInaccuracy(new ItemStack(Items.TNT)))
                .scale(ENTITY_LAUNCH_VELOCITY)
                .add(player.getDeltaMovement()));
        tnt.getPersistentData().putBoolean(IMPACT_TNT_TAG, true);
        tnt.getPersistentData().putInt(IMPACT_TNT_GRACE_TAG, 2);
        level.addFreshEntity(tnt);
        level.playSound(null, tnt.getX(), tnt.getY(), tnt.getZ(), SoundEvents.TNT_PRIMED, SoundSource.PLAYERS, 1.0F, 1.0F);
        return true;
    }

    private static boolean spawnArmorStand(@NotNull Level level, @NotNull Player player, @NotNull ItemStack ammoStack) {
        Vec3 spawn = player.position().add(player.getLookAngle().scale(2.0D));
        ArmorStand armorStand = new ArmorStand(level, spawn.x, spawn.y, spawn.z);
        armorStand.setYRot(player.getYRot());
        armorStand.setDeltaMovement(applyInaccuracy(player, player.getLookAngle(), getLaunchInaccuracy(ammoStack)).scale(ENTITY_LAUNCH_VELOCITY));
        EntityType.updateCustomEntityTag(level, player, armorStand, ammoStack.getOrDefault(DataComponents.ENTITY_DATA, CustomData.EMPTY));
        level.addFreshEntity(armorStand);
        return true;
    }

    private static boolean spawnBoat(@NotNull Level level, @NotNull Player player, @NotNull ItemStack ammoStack) {
        Vec3 spawn = player.position().add(player.getLookAngle().scale(2.0D));
        boolean chestBoat = isChestBoat(ammoStack);
        net.minecraft.world.entity.vehicle.Boat boat = chestBoat
                ? new net.minecraft.world.entity.vehicle.ChestBoat(level, spawn.x, spawn.y, spawn.z)
                : new net.minecraft.world.entity.vehicle.Boat(level, spawn.x, spawn.y, spawn.z);
        boat.setVariant(getBoatType(ammoStack));
        boat.setYRot(player.getYRot());
        boat.setDeltaMovement(applyInaccuracy(player, player.getLookAngle(), getLaunchInaccuracy(ammoStack)).scale(ENTITY_LAUNCH_VELOCITY));
        level.addFreshEntity(boat);
        return true;
    }

    private static boolean isBoat(@NotNull ItemStack stack) {
        return stack.is(Items.OAK_BOAT)
                || stack.is(Items.SPRUCE_BOAT)
                || stack.is(Items.BIRCH_BOAT)
                || stack.is(Items.JUNGLE_BOAT)
                || stack.is(Items.ACACIA_BOAT)
                || stack.is(Items.CHERRY_BOAT)
                || stack.is(Items.DARK_OAK_BOAT)
                || stack.is(Items.MANGROVE_BOAT)
                || stack.is(Items.BAMBOO_RAFT)
                || isChestBoat(stack);
    }

    private static boolean isChestBoat(@NotNull ItemStack stack) {
        return stack.is(Items.OAK_CHEST_BOAT)
                || stack.is(Items.SPRUCE_CHEST_BOAT)
                || stack.is(Items.BIRCH_CHEST_BOAT)
                || stack.is(Items.JUNGLE_CHEST_BOAT)
                || stack.is(Items.ACACIA_CHEST_BOAT)
                || stack.is(Items.CHERRY_CHEST_BOAT)
                || stack.is(Items.DARK_OAK_CHEST_BOAT)
                || stack.is(Items.MANGROVE_CHEST_BOAT)
                || stack.is(Items.BAMBOO_CHEST_RAFT);
    }

    private static @NotNull net.minecraft.world.entity.vehicle.Boat.Type getBoatType(@NotNull ItemStack stack) {
        if (stack.is(Items.SPRUCE_BOAT) || stack.is(Items.SPRUCE_CHEST_BOAT)) {
            return net.minecraft.world.entity.vehicle.Boat.Type.SPRUCE;
        }
        if (stack.is(Items.BIRCH_BOAT) || stack.is(Items.BIRCH_CHEST_BOAT)) {
            return net.minecraft.world.entity.vehicle.Boat.Type.BIRCH;
        }
        if (stack.is(Items.JUNGLE_BOAT) || stack.is(Items.JUNGLE_CHEST_BOAT)) {
            return net.minecraft.world.entity.vehicle.Boat.Type.JUNGLE;
        }
        if (stack.is(Items.ACACIA_BOAT) || stack.is(Items.ACACIA_CHEST_BOAT)) {
            return net.minecraft.world.entity.vehicle.Boat.Type.ACACIA;
        }
        if (stack.is(Items.CHERRY_BOAT) || stack.is(Items.CHERRY_CHEST_BOAT)) {
            return net.minecraft.world.entity.vehicle.Boat.Type.CHERRY;
        }
        if (stack.is(Items.DARK_OAK_BOAT) || stack.is(Items.DARK_OAK_CHEST_BOAT)) {
            return net.minecraft.world.entity.vehicle.Boat.Type.DARK_OAK;
        }
        if (stack.is(Items.MANGROVE_BOAT) || stack.is(Items.MANGROVE_CHEST_BOAT)) {
            return net.minecraft.world.entity.vehicle.Boat.Type.MANGROVE;
        }
        if (stack.is(Items.BAMBOO_RAFT) || stack.is(Items.BAMBOO_CHEST_RAFT)) {
            return net.minecraft.world.entity.vehicle.Boat.Type.BAMBOO;
        }

        return net.minecraft.world.entity.vehicle.Boat.Type.OAK;
    }

    private static @NotNull net.minecraft.core.BlockPos blockPosFor(@NotNull Vec3 position) {
        return net.minecraft.core.BlockPos.containing(position.x, position.y, position.z);
    }
}

