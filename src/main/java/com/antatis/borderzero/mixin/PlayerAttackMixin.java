package com.antatis.borderzero.mixin;

import com.antatis.borderzero.registry.ModItems;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(Player.class)
public abstract class PlayerAttackMixin {
    @Unique
    private boolean borderZero$customSweepActive;

    @Inject(method = {"attack", "m_5706_"}, at = @At("HEAD"), remap = false)
    private void borderZero$prepareCustomSweep(Entity target, CallbackInfo callback) {
        Player player = (Player) (Object) this;
        this.borderZero$customSweepActive = player.getMainHandItem().is(ModItems.DUST_LIGHT_BLADE.get());
    }

    @Inject(method = {"attack", "m_5706_"}, at = @At("RETURN"), remap = false)
    private void borderZero$clearCustomSweep(Entity target, CallbackInfo callback) {
        this.borderZero$customSweepActive = false;
    }

    @Redirect(
            method = {"attack", "m_5706_"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;m_45976_(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"
            ),
            remap = false
    )
    private <T extends Entity> List<T> borderZero$disableVanillaSweep(
            Level level,
            Class<T> entityClass,
            AABB area
    ) {
        if (this.borderZero$customSweepActive && entityClass == LivingEntity.class) {
            return List.of();
        }
        return level.getEntitiesOfClass(entityClass, area);
    }

    @Redirect(
            method = {"attack", "m_5706_"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;m_6263_(Lnet/minecraft/world/entity/player/Player;DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"
            ),
            remap = false
    )
    private void borderZero$disableVanillaSweepSound(
            Level level,
            Player source,
            double x,
            double y,
            double z,
            SoundEvent sound,
            SoundSource sourceType,
            float volume,
            float pitch
    ) {
        if (this.borderZero$customSweepActive && sound == SoundEvents.PLAYER_ATTACK_SWEEP) {
            return;
        }
        level.playSound(source, x, y, z, sound, sourceType, volume, pitch);
    }

    @Redirect(
            method = {"attack", "m_5706_"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Player;m_36346_()V"
            ),
            remap = false
    )
    private void borderZero$disableVanillaSweepParticles(Player player) {
        if (!this.borderZero$customSweepActive) {
            player.sweepAttack();
        }
    }
}
