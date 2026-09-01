package com.antatis.borderzero.registry;

import com.antatis.borderzero.BorderZero;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import org.jetbrains.annotations.NotNull;
public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(Registries.BLOCK, BorderZero.MOD_ID);

    public static final DeferredHolder<Block, Block> SHINING_CRYSTAL_ORE =
            BLOCKS.register("shining_crystal_ore", () -> new Block(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.DIAMOND_ORE)
                            .strength(3.0F, 3.0F)
                            .requiresCorrectToolForDrops()
            ));

    public static void register(@NotNull IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}



