package com.kizil.kizilmod;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Куст кизила, этап 1: один блок. Через 2 цикла превращается в ствол + куст сверху. */
public class KizilBushBlock extends KizilPlantBlock {
    /** Сколько циклов уже прошло (0..1); на втором цикле куст вырастает вверх. */
    public static final IntegerProperty GROWTH = IntegerProperty.create("growth", 0, 1);
    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 14, 14);

    public KizilBushBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(AGE, 0).setValue(GROWTH, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE, GROWTH);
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
        return true;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
        if (!level.isClientSide && !oldState.is(this)) {
            level.scheduleTick(pos, this, CYCLE_TICKS);
        }
    }

    @Override
    protected void cycle(ServerLevel level, BlockPos pos, BlockState state) {
        int growth = state.getValue(GROWTH) + 1;
        if (growth < 2) {
            level.setBlock(pos, state.setValue(GROWTH, growth).setValue(AGE, 1), Block.UPDATE_CLIENTS);
            return;
        }
        BlockPos up = pos.above();
        if (level.getBlockState(up).isAir()) {
            // этап 2: внизу ствол (палка), на втором блоке куст
            level.setBlock(pos, ModBlocks.KIZIL_STEM.get().defaultBlockState()
                    .setValue(KizilStemBlock.GROWTH, 2), Block.UPDATE_ALL);
            level.setBlock(up, ModBlocks.KIZIL_BUSH_MID.get().defaultBlockState()
                    .setValue(AGE, 1), Block.UPDATE_ALL);
        } else {
            // нет места сверху — остаёмся кустом, ягоды созревают
            level.setBlock(pos, state.setValue(AGE, 1), Block.UPDATE_CLIENTS);
        }
    }
}
