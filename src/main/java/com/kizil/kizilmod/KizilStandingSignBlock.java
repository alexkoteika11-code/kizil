package com.kizil.kizilmod;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WoodType;

/** Напольная кизиловая табличка (со своим блок-сущностью). */
public class KizilStandingSignBlock extends StandingSignBlock {
    public KizilStandingSignBlock(Properties properties, WoodType type) {
        super(properties, type);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new KizilSignBlockEntity(pos, state);
    }
}
