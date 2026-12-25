package com.kizil.kizilmod;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Общая логика куста кизила, растущего столбцом до 3 блоков (как тростник).
 * Столбец состоит из блоков: нижний (куст этапа 1 или ствол) + верхние кусты.
 * Нижний блок — "часы": раз в сутки (цикл) вызывает {@link #cycle}.
 */
public abstract class KizilPlantBlock extends BushBlock implements BonemealableBlock {
    public static final IntegerProperty AGE = BlockStateProperties.AGE_1;
    /** Один цикл роста = одни игровые сутки. */
    public static final int CYCLE_TICKS = 24000;

    protected KizilPlantBlock(Properties properties) {
        super(properties);
    }

    /** Нижний блок столбца? */
    protected abstract boolean isBase();

    /** Один цикл (сутки): созревание ягод и рост вверх. Вызывается только на нижнем блоке. */
    protected abstract void cycle(ServerLevel level, BlockPos base, BlockState baseState);

    /** Можно ли продвинуть растение костной мукой. */
    protected boolean canAdvance(LevelReader level, BlockPos base, BlockState baseState) {
        return hasUnripe(level, base);
    }

    // ---------------- столбец ----------------

    protected static boolean isMember(BlockState state) {
        return state.getBlock() instanceof KizilPlantBlock;
    }

    protected static BlockPos findBase(BlockGetter level, BlockPos pos) {
        BlockPos p = pos;
        while (isMember(level.getBlockState(p.below()))) {
            p = p.below();
        }
        return p;
    }

    protected static void ripenAll(LevelAccessor level, BlockPos base) {
        for (BlockPos p = base; isMember(level.getBlockState(p)); p = p.above()) {
            BlockState s = level.getBlockState(p);
            if (s.hasProperty(AGE) && s.getValue(AGE) == 0) {
                level.setBlock(p, s.setValue(AGE, 1), Block.UPDATE_CLIENTS);
            }
        }
    }

    protected static void unripeAll(LevelAccessor level, BlockPos base) {
        for (BlockPos p = base; isMember(level.getBlockState(p)); p = p.above()) {
            BlockState s = level.getBlockState(p);
            if (s.hasProperty(AGE) && s.getValue(AGE) == 1) {
                level.setBlock(p, s.setValue(AGE, 0), Block.UPDATE_CLIENTS);
            }
        }
    }

    protected static int countRipe(BlockGetter level, BlockPos base) {
        int n = 0;
        for (BlockPos p = base; isMember(level.getBlockState(p)); p = p.above()) {
            BlockState s = level.getBlockState(p);
            if (s.hasProperty(AGE) && s.getValue(AGE) == 1) {
                n++;
            }
        }
        return n;
    }

    protected static boolean hasUnripe(BlockGetter level, BlockPos base) {
        for (BlockPos p = base; isMember(level.getBlockState(p)); p = p.above()) {
            BlockState s = level.getBlockState(p);
            if (s.hasProperty(AGE) && s.getValue(AGE) == 0) {
                return true;
            }
        }
        return false;
    }

    /** Гарантирует, что у нижнего блока запланирован следующий цикл. */
    protected static void ensureScheduled(ServerLevel level, BlockPos pos) {
        Block block = level.getBlockState(pos).getBlock();
        if (!level.getBlockTicks().hasScheduledTick(pos, block)) {
            level.scheduleTick(pos, block, CYCLE_TICKS);
        }
    }

    // ---------------- тики ----------------

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (isBase()) {
            cycle(level, pos, state);
            ensureScheduled(level, pos);
        } else if (!state.canSurvive(level, pos)) {
            level.destroyBlock(pos, true);
        }
    }

    /** Страховка: кусты из генерации мира не имеют запланированного тика — планируем при случайном тике. */
    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return isBase();
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (isBase()) {
            ensureScheduled(level, pos);
        }
    }

    // ---------------- сбор урожая ----------------

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        BlockPos base = findBase(level, pos);
        int ripe = countRipe(level, base);
        if (ripe == 0) {
            return InteractionResult.PASS;
        }
        if (player.getItemInHand(hand).is(Items.BONE_MEAL)
                && isValidBonemealTarget(level, pos, state, level.isClientSide)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            int berries = 0;
            for (int i = 0; i < ripe; i++) {
                berries += 1 + level.random.nextInt(4); // 1..4 за каждый плодоносящий блок
            }
            popResource(level, pos, new ItemStack(ModItems.KIZIL.get(), berries));
            if (level.random.nextFloat() < 0.2f) { // 20% шанс получить ветвь
                popResource(level, pos, new ItemStack(ModItems.KIZIL_BRANCH.get()));
            }
            if (level.random.nextFloat() < 0.04f) { // 4% шанс получить кизилище
                popResource(level, pos, new ItemStack(ModItems.KIZILISCHE.get()));
            }
            level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS,
                    1.0f, 0.8f + level.random.nextFloat() * 0.4f);
            unripeAll(level, base);
            if (level instanceof ServerLevel serverLevel) {
                ensureScheduled(serverLevel, base);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return new ItemStack(ModItems.KIZIL_BRANCH.get());
    }

    // ---------------- костная мука: засчитывается как один цикл роста ----------------

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, boolean isClient) {
        BlockPos base = findBase(level, pos);
        BlockState baseState = level.getBlockState(base);
        return baseState.getBlock() instanceof KizilPlantBlock block && block.canAdvance(level, base, baseState);
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        BlockPos base = findBase(level, pos);
        BlockState baseState = level.getBlockState(base);
        if (baseState.getBlock() instanceof KizilPlantBlock block) {
            block.cycle(level, base, baseState);
            ensureScheduled(level, base);
        }
    }
}
