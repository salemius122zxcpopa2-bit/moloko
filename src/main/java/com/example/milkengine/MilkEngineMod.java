package com.example.milkengine;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

@Mod(MilkEngineMod.MODID)
public class MilkEngineMod {
    public static final String MODID = "milkengine";

    public MilkEngineMod(IEventBus modBus) {
        // включаем жидкое молоко NeoForge (тег c:milk)
        NeoForgeMod.enableMilkFluid();

        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);

        modBus.addListener(this::registerCapabilities);
        modBus.addListener(this::addToCreativeTab);
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        // бак двигателя доступен трубам Create со всех сторон
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK,
                ModBlockEntities.MILK_ENGINE.get(),
                (be, side) -> be.getTank());
    }

    private void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(ModItems.MILK_ENGINE.get());
        }
    }
}
