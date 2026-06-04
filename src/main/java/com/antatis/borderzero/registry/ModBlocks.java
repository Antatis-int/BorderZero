package com.antatis.borderzero.registry;

import com.antatis.borderzero.BorderZero;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import org.jetbrains.annotations.NotNull;
public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, BorderZero.MOD_ID);

    public static final RegistryObject<Block> SHINING_CRYSTAL_ORE =
            BLOCKS.register("shining_crystal_ore", () -> new Block(
                    BlockBehaviour.Properties.copy(Blocks.DIAMOND_ORE)
                            .strength(3.0F, 3.0F)
                            .requiresCorrectToolForDrops()
            ));

    public static void register(@NotNull IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
