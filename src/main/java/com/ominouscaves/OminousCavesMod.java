package com.ominouscaves;

import com.ominouscaves.registry.ModAttachments;
import com.ominouscaves.registry.ModBiomeModifiers;
import com.ominouscaves.registry.ModBlocks;
import com.ominouscaves.registry.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

@Mod(OminousCavesMod.MODID)
public class OminousCavesMod {
    public static final String MODID = "ominouscaves";

    public static final ResourceKey<Level> OMINOUS_CAVES_KEY = ResourceKey.create(
            Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath(MODID, "ominous_caves")
    );

    public OminousCavesMod(IEventBus modEventBus) {
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModAttachments.ATTACHMENT_TYPES.register(modEventBus);
        ModBiomeModifiers.BIOME_MODIFIER_SERIALIZERS.register(modEventBus);
        modEventBus.addListener(this::addCreative);
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(ModItems.OMINOUS_CRYSTAL_PRECURSOR);
            event.accept(ModItems.OMINOUS_CRYSTAL);
        }
    }
}