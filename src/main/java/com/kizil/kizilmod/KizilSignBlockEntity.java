package com.kizil.kizilmod;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class KizilSignBlockEntity extends SignBlockEntity {
    public KizilSignBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.KIZIL_SIGN.get(), pos, state);
    }
}
