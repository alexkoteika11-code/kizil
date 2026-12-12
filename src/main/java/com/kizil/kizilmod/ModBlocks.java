package com.kizil.kizilmod;

import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, KizilMod.MODID);

    private static BlockBehaviour.Properties brickProps() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_BROWN)
                .requiresCorrectToolForDrops()
                .strength(2.0F, 6.0F);
    }

    // ---- растения ----

    public static final RegistryObject<Block> KIZIL_BUSH = BLOCKS.register("kizil_bush",
            () -> new KizilBushBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .noCollission()
                    .instabreak()
                    .sound(SoundType.SWEET_BERRY_BUSH)
                    .pushReaction(PushReaction.DESTROY)));

    public static final RegistryObject<Block> CHICORY = BLOCKS.register("chicory",
            () -> new FlowerBlock(MobEffects.REGENERATION, 8, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .noCollission()
                    .instabreak()
                    .sound(SoundType.GRASS)
                    .offsetType(BlockBehaviour.OffsetType.XZ)
                    .pushReaction(PushReaction.DESTROY)));

    // ---- ржано-кирпичная стена и производные ----

    public static final RegistryObject<Block> RUSK_BRICKS = BLOCKS.register("rusk_bricks",
            () -> new Block(brickProps()));

    public static final RegistryObject<Block> RUSK_BRICK_STAIRS = BLOCKS.register("rusk_brick_stairs",
            () -> new StairBlock(() -> RUSK_BRICKS.get().defaultBlockState(), brickProps()));

    public static final RegistryObject<Block> RUSK_BRICK_SLAB = BLOCKS.register("rusk_brick_slab",
            () -> new SlabBlock(brickProps()));

    public static final RegistryObject<Block> RUSK_BRICK_FENCE = BLOCKS.register("rusk_brick_fence",
            () -> new FenceBlock(brickProps()));

    // ---- кизиляк (кизиловый блок): звук и прочность как у булыжника ----

    public static final RegistryObject<Block> KIZIL_BLOCK = BLOCKS.register("kizil_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .requiresCorrectToolForDrops()
                    .strength(2.0F, 6.0F)
                    .sound(SoundType.STONE)));

    // ---- дерево ----

    public static final RegistryObject<Block> KIZIL_LOG = BLOCKS.register("kizil_log",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(2.0F)
                    .sound(SoundType.WOOD)
                    .ignitedByLava()));

    public static final RegistryObject<Block> KIZIL_LEAVES = BLOCKS.register("kizil_leaves",
            () -> new KizilLeavesBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .strength(0.2F)
                    .randomTicks()
                    .sound(SoundType.GRASS)
                    .noOcclusion()
                    .isValidSpawn((state, level, pos, type) -> false)
                    .isSuffocating((state, level, pos) -> false)
                    .isViewBlocking((state, level, pos) -> false)
                    .ignitedByLava()
                    .pushReaction(PushReaction.DESTROY)));
}
