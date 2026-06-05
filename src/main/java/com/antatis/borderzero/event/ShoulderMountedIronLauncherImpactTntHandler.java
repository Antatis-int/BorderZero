package com.antatis.borderzero.event;

import com.antatis.borderzero.item.ShoulderMountedIronLauncherItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.UUID;

public class ShoulderMountedIronLauncherImpactTntHandler {
    private final Set<UUID> trackedTnt = new HashSet<>();

    @SubscribeEvent
    public void onEntityJoinLevel(@NotNull EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || !(event.getEntity() instanceof PrimedTnt tnt)) {
            return;
        }

        if (tnt.getPersistentData().getBoolean(ShoulderMountedIronLauncherItem.IMPACT_TNT_TAG)) {
            this.trackedTnt.add(tnt.getUUID());
        }
    }

    @SubscribeEvent
    public void onServerTick(@NotNull TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || this.trackedTnt.isEmpty()) {
            return;
        }

        Iterator<UUID> iterator = this.trackedTnt.iterator();
        while (iterator.hasNext()) {
            UUID uuid = iterator.next();
            PrimedTnt tnt = findTnt(event.getServer().getAllLevels(), uuid);
            if (tnt == null || !tnt.isAlive()) {
                iterator.remove();
                continue;
            }

            if (tickImpactTnt(tnt)) {
                iterator.remove();
            }
        }
    }

    private static boolean tickImpactTnt(@NotNull PrimedTnt tnt) {
        CompoundTag data = tnt.getPersistentData();
        if (!data.getBoolean(ShoulderMountedIronLauncherItem.IMPACT_TNT_TAG)) {
            return true;
        }

        int graceTicks = data.getInt(ShoulderMountedIronLauncherItem.IMPACT_TNT_GRACE_TAG);
        if (graceTicks > 0) {
            data.putInt(ShoulderMountedIronLauncherItem.IMPACT_TNT_GRACE_TAG, graceTicks - 1);
            return false;
        }

        if (!tnt.onGround() && tnt.getDeltaMovement().lengthSqr() >= 0.04D) {
            return false;
        }

        Level level = tnt.level();
        tnt.discard();
        level.explode(tnt, tnt.getX(), tnt.getY(0.0625D), tnt.getZ(), 4.0F, Level.ExplosionInteraction.TNT);
        return true;
    }

    private static PrimedTnt findTnt(@NotNull Iterable<ServerLevel> levels, @NotNull UUID uuid) {
        for (ServerLevel level : levels) {
            if (level.getEntity(uuid) instanceof PrimedTnt tnt) {
                return tnt;
            }
        }

        return null;
    }
}
