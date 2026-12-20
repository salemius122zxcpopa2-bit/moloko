package com.example.milkengine;

import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MilkEngineMod.MODID);

    public static final DeferredItem<net.minecraft.world.item.BlockItem> MILK_ENGINE =
            ITEMS.registerSimpleBlockItem("milk_engine", ModBlocks.MILK_ENGINE);
}
