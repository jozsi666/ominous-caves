package com.ominouscaves.registry;

import com.mojang.serialization.MapCodec;
import com.ominouscaves.OminousCavesMod;
import com.ominouscaves.worldgen.OminousOreBiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class ModBiomeModifiers {
    public static final DeferredRegister<MapCodec<? extends BiomeModifier>> BIOME_MODIFIER_SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, OminousCavesMod.MODID);

    public static final DeferredHolder<MapCodec<? extends BiomeModifier>, MapCodec<OminousOreBiomeModifier>> SPREAD_ORES =
            BIOME_MODIFIER_SERIALIZERS.register("spread_ores", () -> OminousOreBiomeModifier.CODEC);
}