package com.ominouscaves.worldgen;

import com.mojang.serialization.MapCodec;
import com.ominouscaves.OminousCavesMod;
import com.ominouscaves.registry.ModBiomeModifiers;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;

import java.util.ArrayList;
import java.util.List;

public class OminousOreBiomeModifier implements BiomeModifier {

    public static final OminousOreBiomeModifier INSTANCE = new OminousOreBiomeModifier();
    public static final MapCodec<OminousOreBiomeModifier> CODEC = MapCodec.unit(INSTANCE);
    private static final ResourceLocation TARGET_BIOME =
            ResourceLocation.fromNamespaceAndPath(OminousCavesMod.MODID, "ominous_caves");

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase != Phase.AFTER_EVERYTHING) return;
        if (!biome.is(TARGET_BIOME)) return;

        List<Holder<PlacedFeature>> ores = builder.getGenerationSettings()
                .getFeatures(GenerationStep.Decoration.UNDERGROUND_ORES);

        List<Holder<PlacedFeature>> expanded = new ArrayList<>();
        for (Holder<PlacedFeature> holder : ores) {
            PlacedFeature original = holder.value();
            if (original.feature().value().config() instanceof OreConfiguration) {
                PlacedFeature fullHeightOre = new PlacedFeature(
                        original.feature(),
                        List.of(
                                CountPlacement.of(16),
                                InSquarePlacement.spread(),
                                HeightRangePlacement.uniform(
                                        VerticalAnchor.aboveBottom(10),
                                        VerticalAnchor.belowTop(10)
                                ),
                                BiomeFilter.biome()
                        )
                );
                expanded.add(Holder.direct(fullHeightOre));
            }
        }
        ores.addAll(expanded);
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
        return ModBiomeModifiers.SPREAD_ORES.get();
    }
}