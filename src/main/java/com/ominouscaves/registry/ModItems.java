package com.ominouscaves.registry;

import com.ominouscaves.OminousCavesMod;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(OminousCavesMod.MODID);

    public static final DeferredItem<Item> OMINOUS_CRYSTAL_PRECURSOR = ITEMS.registerSimpleItem(
            "ominous_crystal_precursor",
            new Item.Properties().rarity(Rarity.RARE)
    );

    public static final DeferredItem<Item> OMINOUS_CRYSTAL = ITEMS.registerSimpleItem(
            "ominous_crystal",
            new Item.Properties().rarity(Rarity.EPIC).fireResistant()
    );
}