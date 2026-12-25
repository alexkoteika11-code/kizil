package com.kizil.kizilmod;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Нижний блок высокого куста кизила: палка без плодов. Следит за ростом всего столбца. */
public class KizilStemBlock extends KizilPlantBlock {
    /** 2 — высота 2 блока, 3 — готов к третьему блоку, 4 — высота 3 блока (максимум). */
    public static final IntegerProperty GROWTH = IntegerProperty.create("growth", 2, 4);
    private static final VoxelShape SHAPE = Block.box(5, 0, 5, 11, 16, 11);

    public KizilStemBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(GROWTH, 2));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(GROWTH);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    @Override
    protected boolean isBase() {
        return true;
    }

    @Override
    protected boolean canAdvance(LevelReader level, BlockPos base, BlockState baseState) {
        return baseState.getValue(GROWTH) < 4 || hasUnripe(level, base);
    }

    @Override
    protected void cycle(ServerLevel level, BlockPos pos, BlockState state) {
        ripenAll(level, pos);
        int growth = state.getValue(GROWTH);
        if (growth == 2) {
            level.setBlock(pos, state.setValue(GROWTH, 3), Block.UPDATE_CLIENTS);
        } else if (growth == 3) {
            BlockPos top = pos.above(2);
            if (isMember(level.getBlockState(pos.above())) && level.getBlockState(top).isAir()) {
                // этап 3: сверху вырастает ещё один куст
                level.setBlock(top, ModBlocks.KIZIL_BUSH_TOP.get().defaultBlockState()
                        .setValue(AGE, 1), Block.UPDATE_ALL);
                level.setBlock(pos, state.setValue(GROWTH, 4), Block.UPDATE_CLIENTS);
            }
        }
    }
}
