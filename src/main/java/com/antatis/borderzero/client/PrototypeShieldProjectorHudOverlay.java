package com.antatis.borderzero.client;

import com.antatis.borderzero.item.PrototypeShieldProjectorItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.Optional;

public final class PrototypeShieldProjectorHudOverlay {
    private static final int BAR_WIDTH = 82;
    private static final int BAR_HEIGHT = 8;
    private static final int TEXT_GAP = 4;
    private static final int RIGHT_MARGIN = 4;
    private static final int BOTTOM_MARGIN = 24;
    private static final int BORDER_COLOR = 0xCCBDF7FF;
    private static final int BACKGROUND_COLOR = 0x88000000;
    private static final int FILL_COLOR = 0xFF66E8FF;
    private static final int FLASH_FILL_COLOR = 0xFFFFFFFF;
    private static final int TEXT_COLOR = 0xFFCCF8FF;
    private static final int SHADOW_COLOR = 0x66000000;
    private static final int FLASH_COUNT = 3;
    private static final int FLASH_ON_TICKS = 3;
    private static final int FLASH_OFF_TICKS = 3;
    private static final int FLASH_TOTAL_TICKS = FLASH_COUNT * (FLASH_ON_TICKS + FLASH_OFF_TICKS);

    private static float lastShield = -1.0F;
    private static int flashTicks;

    public static final IGuiOverlay OVERLAY = (gui, guiGraphics, partialTick, screenWidth, screenHeight) -> {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || minecraft.level == null || minecraft.options.hideGui) {
            lastShield = -1.0F;
            flashTicks = 0;
            return;
        }

        Optional<ItemStack> projector = findProjector(player);
        if (projector.isEmpty()) {
            lastShield = -1.0F;
            flashTicks = 0;
            return;
        }

        ItemStack stack = projector.get();
        float shieldValue = PrototypeShieldProjectorItem.getShieldValue(stack);
        updateFlash(shieldValue);

        int shield = Math.round(shieldValue);
        int maxShield = Math.round(PrototypeShieldProjectorItem.MAX_SHIELD);
        String text = getShieldText(stack, minecraft.level.getGameTime(), shield, maxShield);

        Font font = minecraft.font;
        int totalWidth = BAR_WIDTH + TEXT_GAP + font.width(text);
        int x = screenWidth - totalWidth - RIGHT_MARGIN;
        int y = screenHeight - BOTTOM_MARGIN;
        drawShieldBar(guiGraphics, font, text, shieldValue, x, y);
    };

    private PrototypeShieldProjectorHudOverlay() {
    }

    private static Optional<ItemStack> findProjector(Player player) {
        return CuriosApi.getCuriosInventory(player)
                .resolve()
                .flatMap(handler -> handler.findFirstCurio(
                        stack -> stack.getItem() instanceof PrototypeShieldProjectorItem
                ))
                .map(slotResult -> slotResult.stack());
    }

    private static void updateFlash(float shieldValue) {
        if (lastShield >= 0.0F && shieldValue < lastShield) {
            flashTicks = FLASH_TOTAL_TICKS;
        }
        lastShield = shieldValue;

        if (flashTicks > 0) {
            flashTicks--;
        }
    }

    private static String getShieldText(ItemStack stack, long gameTime, int shield, int maxShield) {
        if (shield > 0 || !stack.hasTag()) {
            return shield + " / " + maxShield;
        }

        long depletedUntil = stack.getTag().getLong(PrototypeShieldProjectorItem.DEPLETED_UNTIL_TAG);
        long remainingTicks = depletedUntil - gameTime;
        if (remainingTicks <= 0L) {
            return shield + " / " + maxShield;
        }

        long remainingSeconds = (remainingTicks + 19L) / 20L;
        return shield + " / " + maxShield + "  " + remainingSeconds + "s";
    }

    private static void drawShieldBar(
            GuiGraphics guiGraphics,
            Font font,
            String text,
            float shieldValue,
            int x,
            int y
    ) {
        float ratio = Mth.clamp(shieldValue / PrototypeShieldProjectorItem.MAX_SHIELD, 0.0F, 1.0F);
        int innerWidth = BAR_WIDTH - 2;
        int fillWidth = Math.round(innerWidth * ratio);
        int fillColor = isFlashVisible() ? FLASH_FILL_COLOR : FILL_COLOR;

        guiGraphics.fill(x, y, x + BAR_WIDTH, y + BAR_HEIGHT, BORDER_COLOR);
        guiGraphics.fill(x + 1, y + 1, x + BAR_WIDTH - 1, y + BAR_HEIGHT - 1, BACKGROUND_COLOR);
        if (fillWidth > 0) {
            guiGraphics.fill(x + 1, y + 1, x + 1 + fillWidth, y + BAR_HEIGHT - 1, fillColor);
        }

        int textX = x + BAR_WIDTH + TEXT_GAP;
        guiGraphics.drawString(font, text, textX + 1, y, SHADOW_COLOR, false);
        guiGraphics.drawString(font, text, textX, y, TEXT_COLOR, false);
    }

    private static boolean isFlashVisible() {
        if (flashTicks <= 0) {
            return false;
        }

        int flashCycleTicks = FLASH_ON_TICKS + FLASH_OFF_TICKS;
        int elapsedFlashTicks = FLASH_TOTAL_TICKS - flashTicks;
        return elapsedFlashTicks % flashCycleTicks < FLASH_ON_TICKS;
    }
}
