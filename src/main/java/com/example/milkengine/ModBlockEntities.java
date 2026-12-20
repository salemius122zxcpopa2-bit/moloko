package com.example.milkengine;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MilkEngineMod.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MilkEngineBlockEntity>> MILK_ENGINE =
            BLOCK_ENTITIES.register("milk_engine", () ->
                    BlockEntityType.Builder.of(MilkEngineBlockEntity::new, ModBlocks.MILK_ENGINE.get()).build(null));
}
