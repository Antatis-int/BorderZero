package com.antatis.borderzero.client;

import com.antatis.borderzero.item.PrototypeShieldProjectorItem;
import com.antatis.borderzero.shield.LyraPrototypeShieldStatus;
import com.antatis.borderzero.shield.NanoShieldStatus;
import com.antatis.borderzero.shield.PrototypeShieldLogic;
import com.antatis.borderzero.util.ItemStackDataHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.Optional;

import org.jetbrains.annotations.NotNull;
public final class PrototypeShieldProjectorHudOverlay {
    private static final int BAR_WIDTH = 82;
    private static final int BAR_HEIGHT = 8;
    private static final int TEXT_GAP = 4;
    private static final int LEFT_MARGIN = 4;
    private static final int BOTTOM_MARGIN = 24;
    private static final int BORDER_COLOR = 0xCCBDF7FF;
    private static final int BACKGROUND_COLOR = 0x88000000;
    private static final int FILL_COLOR = 0xFF66E8FF;
    private static final int LYRA_FILL_COLOR = 0xFFC266FF;
    private static final int LYRA_TEXT_COLOR = 0xFFE7C8FF;
    private static final int NANO_FILL_COLOR = 0xFFAEB8BB;
    private static final int NANO_TEXT_COLOR = 0xFFCDD5D7;
    private static final int FLASH_FILL_COLOR = 0xFFFFFFFF;
    private static final int TEXT_COLOR = 0xFFCCF8FF;
    private static final int SHADOW_COLOR = 0x66000000;
    private static final int ROW_GAP = 2;
    private static final int FLASH_COUNT = 3;
    private static final int FLASH_ON_TICKS = 3;
    private static final int FLASH_OFF_TICKS = 3;
    private static final int FLASH_TOTAL_TICKS = FLASH_COUNT * (FLASH_ON_TICKS + FLASH_OFF_TICKS);

    private static float lastProjectorShield = -1.0F;
    private static int projectorFlashTicks;
    private static float lastLyraShield = -1.0F;
    private static int lyraFlashTicks;
    private static float lastNanoShield = -1.0F;
    private static int nanoFlashTicks;

    public static final LayeredDraw.Layer OVERLAY = (guiGraphics, deltaTracker) -> {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || minecraft.level == null || minecraft.options.hideGui) {
            resetFlashState();
            return;
        }

        Optional<ItemStack> projector = findProjector(player);
        boolean showLyra = LyraPrototypeShieldStatus.isClientEnabled();
        boolean showNano = NanoShieldStatus.isClientEnabled();
        if (projector.isEmpty() && !showLyra && !showNano) {
            resetFlashState();
            return;
        }

        Font font = minecraft.font;
        int x = LEFT_MARGIN;
        int screenHeight = minecraft.getWindow().getGuiScaledHeight();
        int y = screenHeight - BOTTOM_MARGIN;
        long gameTime = minecraft.level.getGameTime();

        if (projector.isPresent()) {
            ItemStack stack = projector.get();
            float shieldValue = PrototypeShieldProjectorItem.getShieldValue(stack);
            projectorFlashTicks = updateFlash(shieldValue, lastProjectorShield, projectorFlashTicks);
            lastProjectorShield = shieldValue;

            int shield = Math.round(shieldValue);
            int maxShield = Math.round(PrototypeShieldProjectorItem.MAX_SHIELD);
            String text = getProjectorShieldText(stack, gameTime, shield, maxShield);
            drawShieldBar(guiGraphics, font, text, shieldValue, PrototypeShieldProjectorItem.MAX_SHIELD,
                    x, y, FILL_COLOR, TEXT_COLOR, projectorFlashTicks);
            y += BAR_HEIGHT + ROW_GAP;
        } else {
            lastProjectorShield = -1.0F;
            projectorFlashTicks = 0;
        }

        if (showLyra) {
            float shieldValue = LyraPrototypeShieldStatus.getClientShieldValue();
            lyraFlashTicks = updateFlash(shieldValue, lastLyraShield, lyraFlashTicks);
            lastLyraShield = shieldValue;

            int shield = Math.round(shieldValue);
            int maxShield = Math.round(PrototypeShieldLogic.MAX_SHIELD);
            String text = getLyraShieldText(gameTime, shield, maxShield);
            drawShieldBar(guiGraphics, font, text, shieldValue, PrototypeShieldLogic.MAX_SHIELD,
                    x, y, LYRA_FILL_COLOR, LYRA_TEXT_COLOR, lyraFlashTicks);
            y += BAR_HEIGHT + ROW_GAP;
        } else {
            lastLyraShield = -1.0F;
            lyraFlashTicks = 0;
        }

        if (showNano) {
            float shieldValue = NanoShieldStatus.getClientShieldValue();
            nanoFlashTicks = updateFlash(shieldValue, lastNanoShield, nanoFlashTicks);
            lastNanoShield = shieldValue;

            String text = getNanoShieldText(gameTime, shieldValue);
            drawShieldBar(guiGraphics, font, text, shieldValue, NanoShieldStatus.MAX_SHIELD,
                    x, y, NANO_FILL_COLOR, NANO_TEXT_COLOR, nanoFlashTicks);
        } else {
            lastNanoShield = -1.0F;
            nanoFlashTicks = 0;
        }
    };

    private PrototypeShieldProjectorHudOverlay() {
    }

    private static @NotNull Optional<ItemStack> findProjector(@NotNull Player player) {
        return CuriosApi.getCuriosInventory(player)
                .flatMap(handler -> handler.findFirstCurio(
                        stack -> stack.getItem() instanceof PrototypeShieldProjectorItem
                ))
                .map(slotResult -> slotResult.stack());
    }

    private static int updateFlash(float shieldValue, float lastShield, int flashTicks) {
        if (lastShield >= 0.0F && shieldValue < lastShield) {
            flashTicks = FLASH_TOTAL_TICKS;
        }

        if (flashTicks > 0) {
            flashTicks--;
        }

        return flashTicks;
    }

    private static @NotNull String getProjectorShieldText(@NotNull ItemStack stack, long gameTime, int shield, int maxShield) {
        if (shield > 0 || !ItemStackDataHelper.hasCustomData(stack)) {
            return shield + " / " + maxShield;
        }

        long depletedUntil = ItemStackDataHelper.getLong(stack, PrototypeShieldProjectorItem.DEPLETED_UNTIL_TAG);
        long remainingTicks = depletedUntil - gameTime;
        if (remainingTicks <= 0L) {
            return shield + " / " + maxShield;
        }

        long remainingSeconds = (remainingTicks + 19L) / 20L;
        return shield + " / " + maxShield + "  " + remainingSeconds + "s";
    }

    private static @NotNull String getLyraShieldText(long gameTime, int shield, int maxShield) {
        if (shield > 0) {
            return shield + " / " + maxShield;
        }

        long remainingTicks = LyraPrototypeShieldStatus.getClientDepletedUntil() - gameTime;
        if (remainingTicks <= 0L) {
            return shield + " / " + maxShield;
        }

        long remainingSeconds = (remainingTicks + 19L) / 20L;
        return shield + " / " + maxShield + "  " + remainingSeconds + "s";
    }

    private static @NotNull String getNanoShieldText(long gameTime, float shieldValue) {
        String shield = formatShieldValue(shieldValue);
        String maxShield = formatShieldValue(NanoShieldStatus.MAX_SHIELD);
        if (shieldValue > 0.0F) {
            return shield + " / " + maxShield;
        }

        long remainingTicks = NanoShieldStatus.getClientDepletedUntil() - gameTime;
        if (remainingTicks <= 0L) {
            return shield + " / " + maxShield;
        }

        long remainingSeconds = (remainingTicks + 19L) / 20L;
        return shield + " / " + maxShield + "  " + remainingSeconds + "s";
    }

    private static @NotNull String formatShieldValue(float value) {
        if (Math.abs(value - Math.round(value)) < 0.001F) {
            return Integer.toString(Math.round(value));
        }

        return String.format(java.util.Locale.ROOT, "%.1f", value);
    }

    private static void drawShieldBar(
            @NotNull GuiGraphics guiGraphics,
            @NotNull Font font,
            @NotNull String text,
            float shieldValue,
            float maxShieldValue,
            int x,
            int y,
            int fillColor,
            int textColor,
            int flashTicks
    ) {
        float ratio = Mth.clamp(shieldValue / maxShieldValue, 0.0F, 1.0F);
        int innerWidth = BAR_WIDTH - 2;
        int fillWidth = Math.round(innerWidth * ratio);
        int visibleFillColor = isFlashVisible(flashTicks) ? FLASH_FILL_COLOR : fillColor;

        guiGraphics.fill(x, y, x + BAR_WIDTH, y + BAR_HEIGHT, BORDER_COLOR);
        guiGraphics.fill(x + 1, y + 1, x + BAR_WIDTH - 1, y + BAR_HEIGHT - 1, BACKGROUND_COLOR);
        if (fillWidth > 0) {
            guiGraphics.fill(x + 1, y + 1, x + 1 + fillWidth, y + BAR_HEIGHT - 1, visibleFillColor);
        }

        int textX = x + BAR_WIDTH + TEXT_GAP;
        guiGraphics.drawString(font, text, textX + 1, y, SHADOW_COLOR, false);
        guiGraphics.drawString(font, text, textX, y, textColor, false);
    }

    private static boolean isFlashVisible(int flashTicks) {
        if (flashTicks <= 0) {
            return false;
        }

        int flashCycleTicks = FLASH_ON_TICKS + FLASH_OFF_TICKS;
        int elapsedFlashTicks = FLASH_TOTAL_TICKS - flashTicks;
        return elapsedFlashTicks % flashCycleTicks < FLASH_ON_TICKS;
    }

    private static void resetFlashState() {
        lastProjectorShield = -1.0F;
        projectorFlashTicks = 0;
        lastLyraShield = -1.0F;
        lyraFlashTicks = 0;
        lastNanoShield = -1.0F;
        nanoFlashTicks = 0;
    }
}

