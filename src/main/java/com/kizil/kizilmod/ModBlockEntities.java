package com.kizil.kizilmod;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, KizilMod.MODID);

    public static final RegistryObject<BlockEntityType<KizilSignBlockEntity>> KIZIL_SIGN =
            BLOCK_ENTITIES.register("kizil_sign", () -> BlockEntityType.Builder.of(
                    KizilSignBlockEntity::new, ModBlocks.KIZIL_SIGN.get(), ModBlocks.KIZIL_WALL_SIGN.get()).build(null));

    public static final RegistryObject<BlockEntityType<CannerBlockEntity>> CANNER =
            BLOCK_ENTITIES.register("canner", () -> BlockEntityType.Builder.of(
                    CannerBlockEntity::new, ModBlocks.CANNER.get()).build(null));
}
