package com.antatis.borderzero.event;

final class EffectClearCommandRemoval {
    private static final String EFFECT_COMMANDS_CLASS = "net.minecraft.server.commands.EffectCommands";

    private EffectClearCommandRemoval() {
    }

    static boolean isEffectClearCommandRemoval() {
        for (StackTraceElement element : Thread.currentThread().getStackTrace()) {
            if (EFFECT_COMMANDS_CLASS.equals(element.getClassName())) {
                return true;
            }
        }

        return false;
    }
}
