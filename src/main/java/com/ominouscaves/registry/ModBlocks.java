package com.ominouscaves.registry;

import com.ominouscaves.OminousCavesMod;
import com.ominouscaves.block.OminousPortalBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(OminousCavesMod.MODID);

    public static final DeferredBlock<Block> OMINOUS_PORTAL = BLOCKS.register(
            "ominous_portal",
            () -> new OminousPortalBlock(BlockBehaviour.Properties.of()
                    .noCollission()
                    .strength(-1.0F)
                    .sound(SoundType.GLASS)
                    .lightLevel(state -> 15)
                    .pushReaction(PushReaction.BLOCK)
                    .noLootTable())
    );
}