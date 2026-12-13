package com.ominouscaves.registry;

import com.ominouscaves.OminousCavesMod;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, OminousCavesMod.MODID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> DEPTH_LAYER =
            ATTACHMENT_TYPES.register("depth_layer", () ->
                    AttachmentType.builder(() -> 0).serialize(Codec.INT).build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<BlockPos>> RETURN_POS =
            ATTACHMENT_TYPES.register("return_pos", () ->
                    AttachmentType.builder(() -> BlockPos.ZERO).serialize(BlockPos.CODEC).build());
}