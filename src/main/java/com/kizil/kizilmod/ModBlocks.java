package com.kizil.kizilmod;

import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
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

    private static BlockBehaviour.Properties bushProps() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.PLANT)
                .noCollission()
                .instabreak()
                .sound(SoundType.SWEET_BERRY_BUSH)
                .pushReaction(PushReaction.DESTROY);
    }

    /** Нижний блок высокого куста: палка без плодов. */
    public static final RegistryObject<Block> KIZIL_STEM = BLOCKS.register("kizil_stem",
            () -> new KizilStemBlock(bushProps()));

    /** Средний куст (этап 2 — верхний, этап 3 — средний). */
    public static final RegistryObject<Block> KIZIL_BUSH_MID = BLOCKS.register("kizil_bush_mid",
            () -> new KizilUpperBushBlock(bushProps()));

    /** Самый верхний куст (этап 3). */
    public static final RegistryObject<Block> KIZIL_BUSH_TOP = BLOCKS.register("kizil_bush_top",
            () -> new KizilUpperBushBlock(bushProps()));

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
            () -> new FlammableLogBlock(BlockBehaviour.Properties.of()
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

    // ---- кизиловые доски и деревянные изделия ----

    /** Тип дерева для табличек (текстура entity/signs/kizil.png). */
    public static final WoodType KIZIL_WOOD_TYPE = WoodType.register(new WoodType("kizil:kizil", BlockSetType.OAK));

    private static BlockBehaviour.Properties woodProps() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .strength(2.0F, 3.0F)
                .sound(SoundType.WOOD)
                .ignitedByLava();
    }

    public static final RegistryObject<Block> KIZIL_PLANKS = BLOCKS.register("kizil_planks",
            () -> new FlammableBlock(woodProps()));

    public static final RegistryObject<Block> KIZIL_DOOR = BLOCKS.register("kizil_door",
            () -> new FlammableDoorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(3.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()
                    .ignitedByLava()
                    .pushReaction(PushReaction.DESTROY), BlockSetType.OAK));

    public static final RegistryObject<Block> KIZIL_TRAPDOOR = BLOCKS.register("kizil_trapdoor",
            () -> new FlammableTrapDoorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(3.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()
                    .isValidSpawn((state, level, pos, type) -> false)
                    .ignitedByLava(), BlockSetType.OAK));

    public static final RegistryObject<Block> KIZIL_SIGN = BLOCKS.register("kizil_sign",
            () -> new KizilStandingSignBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .forceSolidOn()
                    .noCollission()
                    .strength(1.0F)
                    .sound(SoundType.WOOD)
                    .ignitedByLava(), KIZIL_WOOD_TYPE));

    public static final RegistryObject<Block> KIZIL_WALL_SIGN = BLOCKS.register("kizil_wall_sign",
            () -> new KizilWallSignBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .forceSolidOn()
                    .noCollission()
                    .strength(1.0F)
                    .sound(SoundType.WOOD)
                    .ignitedByLava(), KIZIL_WOOD_TYPE));

    /** Укреплённый кизиляк: прочнее обычного. */
    public static final RegistryObject<Block> FORTIFIED_KIZIL_BLOCK = BLOCKS.register("fortified_kizil_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .requiresCorrectToolForDrops()
                    .strength(4.0F, 12.0F)
                    .sound(SoundType.STONE)));

    // ---- консервашка ----

    public static final RegistryObject<Block> CANNER = BLOCKS.register("canner",
            () -> new CannerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .requiresCorrectToolForDrops()
                    .strength(3.5F)
                    .sound(SoundType.METAL)));
}
