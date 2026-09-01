package com.antatis.borderzero.registry;

import com.antatis.borderzero.BorderZero;
import com.mojang.logging.LogUtils;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.NotNull;
public class ModRegistryChecks {
    private static final Logger LOGGER = LogUtils.getLogger();

    private ModRegistryChecks() {
    }

    public static void verifyRequiredEntries() {
        List<String> missingEntries = new ArrayList<>();

        requireItem(ModItems.SHINING_CRYSTAL_ARROW, missingEntries);
        requireItem(ModItems.CHARGED_SHINING_CRYSTAL_ARROW, missingEntries);
        requireEffect(ModEffects.REGENERATE_MELTDOWN, missingEntries);
        requireEffect(ModEffects.ENDER_MELTDOWN, missingEntries);
        requireEffect(ModEffects.BLACK_WHITENING, missingEntries);

        if (!missingEntries.isEmpty()) {
            throw new IllegalStateException("Missing required Border Zero registry entries: "
                    + String.join(", ", missingEntries)
                    + ". Make sure the server is running the same rebuilt Border Zero jar as the client.");
        }

        LOGGER.info("Verified required Border Zero registry entries for {}", BorderZero.MOD_ID);
    }

    public static <R, T extends R> @NotNull T requirePresent(@NotNull DeferredHolder<R, T> registryObject) {
        if (!registryObject.isBound()) {
            throw new IllegalStateException("Missing required Border Zero registry entry: "
                    + registryObject.getId()
                    + ". Make sure the server is running the same rebuilt Border Zero jar as the client.");
        }

        return registryObject.get();
    }

    private static void requireItem(@NotNull DeferredHolder<Item, Item> item, @NotNull List<String> missingEntries) {
        requireRegistryObject(item, missingEntries);
    }

    private static void requireEffect(@NotNull DeferredHolder<MobEffect, MobEffect> effect, @NotNull List<String> missingEntries) {
        requireRegistryObject(effect, missingEntries);
    }

    private static void requireRegistryObject(
            @NotNull DeferredHolder<?, ?> registryObject,
            @NotNull List<String> missingEntries
    ) {
        if (!registryObject.isBound()) {
            missingEntries.add(registryObject.getId().toString());
        }
    }
}



