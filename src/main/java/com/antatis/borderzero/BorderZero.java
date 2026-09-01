package com.antatis.borderzero;

//import com.antatis.borderzero.world.level.dimension.ModDimensionType;
//import com.antatis.borderzero.world.level.dimension.ModLevelStem;
//import com.antatis.borderzero.world.level.dimension.ModNoiseParameters;
//import com.antatis.borderzero.world.level.dimension.ModNoiseSettings;
import com.antatis.borderzero.registry.ModEntities;
import com.antatis.borderzero.registry.ModEnchantments;
import com.antatis.borderzero.registry.ModEffects;
import com.antatis.borderzero.registry.ModEvents;
import com.antatis.borderzero.registry.ModBlocks;
import com.antatis.borderzero.registry.ModCreativeModeTabs;
import com.antatis.borderzero.registry.ModDispenserBehaviors;
import com.antatis.borderzero.registry.ModRegistryChecks;
import com.antatis.borderzero.registry.ModItems;
import com.antatis.borderzero.registry.ModMenuTypes;
import com.antatis.borderzero.registry.ModParticles;
import com.antatis.borderzero.registry.ModSoundEvents;
import com.antatis.borderzero.registry.ModStructurePieceTypes;
import com.antatis.borderzero.registry.ModStructureTypes;
import com.antatis.borderzero.network.ModNetworking;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.ModContainer;
import org.slf4j.Logger;

import java.util.Map;

import org.jetbrains.annotations.NotNull;
// The value here should match an entry in the META-INF/mods.toml file
@Mod(BorderZero.MOD_ID)
public class BorderZero
{
    // Define mod id in a common place for everything to reference
    public static final String MOD_ID = "border_zero";
    // Directly reference a slf4j logger
    private static final Logger LOGGER = LogUtils.getLogger();


    public BorderZero(@NotNull IEventBus modEventBus, @NotNull ModContainer modContainer)
    {
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(ModNetworking::register);

        ModBlocks.register(modEventBus);

        ModItems.register(modEventBus);

        ModSoundEvents.register(modEventBus);

        ModParticles.register(modEventBus);

        ModEnchantments.register(modEventBus);

        ModEffects.register(modEventBus);

        ModCreativeModeTabs.register(modEventBus);

        ModMenuTypes.register(modEventBus);

//        ModDimensionType.register(modEventBus);
//
//        ModLevelStem.register(modEventBus);

//        ModNoiseSettings.register(modEventBus);
//
//        ModNoiseParameters.register(modEventBus);

        ModEntities.register(modEventBus);

        ModStructureTypes.register(modEventBus);

        ModStructurePieceTypes.register(modEventBus);

        ModEvents.registerModBusEvents(modEventBus);

        ModEvents.registerForgeEvents(NeoForge.EVENT_BUS);

        // Register ourselves for server and other game events we are interested in
        NeoForge.EVENT_BUS.register(this);

        // Register the item to a creative tab
        modEventBus.addListener(this::addCreative);

        // Register our mod's config so NeoForge can create and load the file for us
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(@NotNull final FMLCommonSetupEvent event)
    {
        // Some common setup code
        LOGGER.info("HELLO FROM COMMON SETUP");
        event.enqueueWork(() -> {
            ModRegistryChecks.verifyRequiredEntries();
            ModDispenserBehaviors.register();
        });

        if (Config.logDirtBlock)
            LOGGER.info("DIRT BLOCK >> {}", BuiltInRegistries.BLOCK.getKey(Blocks.DIRT));

        LOGGER.info(Config.magicNumberIntroduction + Config.magicNumber);

        Config.items.forEach((item) -> LOGGER.info("ITEM >> {}", item.toString()));
    }

    // Add the example block item to the building blocks tab
    private void addCreative(@NotNull BuildCreativeModeTabContentsEvent event)
    {
        if (event.getTabKey() == CreativeModeTabs.COMBAT)
        {
            event.accept(ModRegistryChecks.requirePresent(ModItems.EYE_OF_TUNER));
            event.accept(ModRegistryChecks.requirePresent(ModItems.SHINING_CRYSTAL_ARROW));
            event.accept(ModRegistryChecks.requirePresent(ModItems.CHARGED_SHINING_CRYSTAL_ARROW));
            event.accept(ModRegistryChecks.requirePresent(ModItems.DUSTLIGHT_HELMET));
            event.accept(ModRegistryChecks.requirePresent(ModItems.DUSTLIGHT_CHESTPLATE));
            event.accept(ModRegistryChecks.requirePresent(ModItems.DUSTLIGHT_LEGGINGS));
            event.accept(ModRegistryChecks.requirePresent(ModItems.DUSTLIGHT_BOOTS));
        }

        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS && !hasOriginLockingBook(event)) {
            // Origin Locking is data-driven in 1.21.1; re-add its creative book with the enchantment JSON migration.
        }
    }

    private static boolean hasOriginLockingBook(@NotNull BuildCreativeModeTabContentsEvent event)
    {
        return event.getSearchEntries().stream()
                .anyMatch(stack -> stack.is(Items.ENCHANTED_BOOK)
                        && ModEnchantments.has(stack, ModEnchantments.ORIGIN_LOCKING));
    }

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(@NotNull ServerStartingEvent event)
    {
        // Do something when the server starts
        LOGGER.info("HELLO from server starting");
    }

    // You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
    @EventBusSubscriber(modid = MOD_ID, value = Dist.CLIENT)
    public static class ClientModEvents
    {
        @SubscribeEvent
        public static void onClientSetup(@NotNull FMLClientSetupEvent event)
        {
            // Some client setup code
            LOGGER.info("HELLO FROM CLIENT SETUP");
            LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
        }
    }
}



