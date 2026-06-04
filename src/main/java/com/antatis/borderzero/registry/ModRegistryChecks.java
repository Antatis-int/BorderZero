package com.antatis.borderzero.registry;

import com.antatis.borderzero.BorderZero;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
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

    public static <T> @NotNull T requirePresent(@NotNull RegistryObject<T> registryObject) {
        if (!registryObject.isPresent()) {
            throw new IllegalStateException("Missing required Border Zero registry entry: "
                    + registryObject.getId()
                    + ". Make sure the server is running the same rebuilt Border Zero jar as the client.");
        }

        return registryObject.get();
    }

    private static void requireItem(@NotNull RegistryObject<Item> item, @NotNull List<String> missingEntries) {
        requireRegistryObject(item, ForgeRegistries.ITEMS.getKey(item.orElse(null)), missingEntries);
    }

    private static void requireEffect(@NotNull RegistryObject<MobEffect> effect, @NotNull List<String> missingEntries) {
        requireRegistryObject(effect, ForgeRegistries.MOB_EFFECTS.getKey(effect.orElse(null)), missingEntries);
    }

    private static <T> void requireRegistryObject(
            @NotNull RegistryObject<T> registryObject,
            @NotNull ResourceLocation registeredName,
            @NotNull List<String> missingEntries
    ) {
        if (!registryObject.isPresent() || registeredName == null || !registeredName.equals(registryObject.getId())) {
            missingEntries.add(registryObject.getId().toString());
        }
    }
}
