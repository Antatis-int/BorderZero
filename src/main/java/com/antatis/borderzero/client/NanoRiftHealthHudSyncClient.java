package com.antatis.borderzero.client;

import com.mojang.logging.LogUtils;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.lang.reflect.Field;

@OnlyIn(Dist.CLIENT)
public final class NanoRiftHealthHudSyncClient {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Field LAST_HEALTH = findGuiField("lastHealth", "f_92973_", "O");
    private static final Field DISPLAY_HEALTH = findGuiField("displayHealth", "f_92974_", "P");
    private static final Field LAST_HEALTH_TIME = findGuiField("lastHealthTime", "f_92975_", "Q");
    private static final Field HEALTH_BLINK_TIME = findGuiField("healthBlinkTime", "f_92976_", "R");
    private static boolean hudRefreshWarningLogged = false;

    private NanoRiftHealthHudSyncClient() {
    }

    public static void refresh(float health) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }

        minecraft.player.setHealth(health);
        resetPlayerHealthDisplay(minecraft.gui, health);
    }

    private static void resetPlayerHealthDisplay(Gui gui, float health) {
        if (LAST_HEALTH == null
                || DISPLAY_HEALTH == null
                || LAST_HEALTH_TIME == null
                || HEALTH_BLINK_TIME == null) {
            logHudRefreshWarning();
            return;
        }

        int displayedHealth = Mth.ceil(health);
        long now = Util.getMillis();

        try {
            LAST_HEALTH.setInt(gui, displayedHealth);
            DISPLAY_HEALTH.setInt(gui, displayedHealth);
            LAST_HEALTH_TIME.setLong(gui, now);
            HEALTH_BLINK_TIME.setLong(gui, 0L);
        } catch (IllegalAccessException | IllegalArgumentException exception) {
            logHudRefreshWarning(exception);
        }
    }

    private static @Nullable Field findGuiField(String mappedName, String srgName, String officialName) {
        Field field = tryFindGuiFieldBySrgName(srgName);
        if (field == null) {
            field = tryFindGuiFieldByName(mappedName);
        }
        if (field == null) {
            field = tryFindGuiFieldByName(officialName);
        }
        return field;
    }

    private static @Nullable Field tryFindGuiFieldBySrgName(String name) {
        try {
            return accessible(ObfuscationReflectionHelper.findField(Gui.class, name));
        } catch (RuntimeException exception) {
            return null;
        }
    }

    private static @Nullable Field tryFindGuiFieldByName(String name) {
        try {
            return accessible(Gui.class.getDeclaredField(name));
        } catch (NoSuchFieldException exception) {
            return null;
        }
    }

    private static Field accessible(Field field) {
        field.setAccessible(true);
        return field;
    }

    private static void logHudRefreshWarning() {
        if (!hudRefreshWarningLogged) {
            hudRefreshWarningLogged = true;
            LOGGER.warn("Nano rift corrosion could not refresh the cached client health HUD fields");
        }
    }

    private static void logHudRefreshWarning(Exception exception) {
        if (!hudRefreshWarningLogged) {
            hudRefreshWarningLogged = true;
            LOGGER.warn("Nano rift corrosion could not refresh the cached client health HUD fields", exception);
        }
    }
}

