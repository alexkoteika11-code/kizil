package com.kizil.kizilmod;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SignItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, KizilMod.MODID);

    // nutrition считается в половинках "ножек": 1 = пол единицы, 4 единицы = 8.

    /** Ветвь кизила: ею сажается куст. */
    public static final RegistryObject<Item> KIZIL_BRANCH = ITEMS.register("kizil_branch",
            () -> new KizilBranchItem(ModBlocks.KIZIL_BUSH.get(), new Item.Properties()));

    /** Цикорий: сажается как цветок; если съесть — смерть. */
    public static final RegistryObject<Item> CHICORY = ITEMS.register("chicory",
            () -> new ChicoryItem(ModBlocks.CHICORY.get(), new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(1).saturationMod(0.1f).alwaysEat().build())));

    /** Кизил: пол единицы голода. */
    public static final RegistryObject<Item> KIZIL = ITEMS.register("kizil",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(1).saturationMod(0.1f).build())));

    /** Сушёный кизил: 2 единицы, быстро, регенерация 3 с. */
    public static final RegistryObject<Item> DRIED_KIZIL = ITEMS.register("dried_kizil",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(4).saturationMod(0.3f).fast()
                            .effect(new MobEffectInstance(MobEffects.REGENERATION, 3 * 20, 0), 1.0f)
                            .build())));

    /** Кизил со шкварками: 3 единицы, быстро, регенерация 6 с. */
    public static final RegistryObject<Item> KIZIL_WITH_CRACKLINGS = ITEMS.register("kizil_with_cracklings",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(6).saturationMod(0.5f).fast()
                            .effect(new MobEffectInstance(MobEffects.REGENERATION, 6 * 20, 0), 1.0f)
                            .build())));

    /** Кизиловые чипсы: 4 единицы, регенерация 10 с + сила 30 с. */
    public static final RegistryObject<Item> KIZIL_CHIPS = ITEMS.register("kizil_chips",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(8).saturationMod(0.6f)
                            .effect(new MobEffectInstance(MobEffects.REGENERATION, 10 * 20, 0), 1.0f)
                            .effect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 30 * 20, 0), 1.0f)
                            .build())));

    /** Церковный гематоген: 1,5 единицы голода, регенерация 1 минута. */
    public static final RegistryObject<Item> CHURCH_HEMATOGEN = ITEMS.register("church_hematogen",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(3).saturationMod(0.3f)
                            .effect(new MobEffectInstance(MobEffects.REGENERATION, 60 * 20, 0), 1.0f)
                            .build())));

    /** Овсяный монастырский сухарь на пару: голод не восстанавливает, даёт защиту 60 с. */
    public static final RegistryObject<Item> STEAMED_MONASTIC_OAT_RUSK = ITEMS.register("steamed_monastic_oat_rusk",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(0).saturationMod(0.0f).alwaysEat()
                            .effect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60 * 20, 0), 1.0f)
                            .build())));

    /** Мороженое «Солёный сквашеный кизил» (консерва): 2 ножки, регенерация 1 с, тошнота 1 с, скорость 6 с. */
    public static final RegistryObject<Item> KIZIL_ICECREAM = ITEMS.register("kizil_icecream",
            () -> new CannedFoodItem(new Item.Properties(), 4, 0.3f, 20, java.util.List.of(
                    () -> new MobEffectInstance(MobEffects.CONFUSION, 20, 0),
                    () -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 6 * 20, 0)),
                    ModSounds.OPEN_ICECREAM::get));

    // ---------------- новое ----------------

    private static RegistryObject<Item> blockItem(String name, RegistryObject<Block> block) {
        return ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    /** Ржаной кирпич: получается из печи (жарка монастырского сухаря). */
    public static final RegistryObject<Item> RUSK_BRICK = ITEMS.register("rusk_brick",
            () -> new Item(new Item.Properties()));

    /** Кизилище: бросается как яйцо, 5 сердец урона, роняет мега семечко. */
    public static final RegistryObject<Item> KIZILISCHE = ITEMS.register("kizilische",
            () -> new KizilischeItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> MEGA_SEED = ITEMS.register("mega_seed",
            () -> new Item(new Item.Properties()));

    /** Кизил-остриё: стрела, 9,5 сердец урона. */
    public static final RegistryObject<Item> KIZIL_ARROW = ITEMS.register("kizil_arrow",
            () -> new KizilArrowItem(new Item.Properties()));

    /** Бычий цепень: если съесть — несварение на час. */
    public static final RegistryObject<Item> BEEF_TAPEWORM = ITEMS.register("beef_tapeworm",
            () -> new TapewormItem(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(0).saturationMod(0.0f).alwaysEat().build())));

    /** Кутя: 3 единицы голода, тошнота 5 с, возвращает миску. */
    public static final RegistryObject<Item> KUTYA = ITEMS.register("kutya",
            () -> new RemainderFoodItem(new Item.Properties().stacksTo(1)
                    .food(new FoodProperties.Builder()
                            .nutrition(6).saturationMod(0.6f)
                            .effect(new MobEffectInstance(MobEffects.CONFUSION, 5 * 20, 0), 1.0f)
                            .build()),
                    () -> Items.BOWL));

    /** Большая кастрюля сладкой кути: весь голод, тошнота 30 с, возвращает ведро. */
    public static final RegistryObject<Item> LARGE_SWEET_KUTYA = ITEMS.register("large_sweet_kutya",
            () -> new RemainderFoodItem(new Item.Properties().stacksTo(1)
                    .food(new FoodProperties.Builder()
                            .nutrition(20).saturationMod(0.6f)
                            .effect(new MobEffectInstance(MobEffects.CONFUSION, 30 * 20, 0), 1.0f)
                            .build()),
                    () -> Items.BUCKET));

    /** Орех скотопаса: богатырский паёк. Возвращает миску, несварение 30 с, +4 сердца, сила II 30 с. */
    public static final RegistryObject<Item> HERDSMAN_NUT = ITEMS.register("herdsman_nut",
            () -> new HerdsmanNutItem(new Item.Properties().stacksTo(1)
                    .food(new FoodProperties.Builder()
                            .nutrition(12).saturationMod(0.8f).alwaysEat().build())));

    // блоки
    public static final RegistryObject<Item> RUSK_BRICKS = blockItem("rusk_bricks", ModBlocks.RUSK_BRICKS);
    public static final RegistryObject<Item> RUSK_BRICK_STAIRS = blockItem("rusk_brick_stairs", ModBlocks.RUSK_BRICK_STAIRS);
    public static final RegistryObject<Item> RUSK_BRICK_SLAB = blockItem("rusk_brick_slab", ModBlocks.RUSK_BRICK_SLAB);
    public static final RegistryObject<Item> RUSK_BRICK_FENCE = blockItem("rusk_brick_fence", ModBlocks.RUSK_BRICK_FENCE);
    public static final RegistryObject<Item> KIZIL_BLOCK = blockItem("kizil_block", ModBlocks.KIZIL_BLOCK);
    public static final RegistryObject<Item> KIZIL_LOG = blockItem("kizil_log", ModBlocks.KIZIL_LOG);
    public static final RegistryObject<Item> KIZIL_LEAVES = blockItem("kizil_leaves", ModBlocks.KIZIL_LEAVES);
    public static final RegistryObject<Item> KIZIL_PLANKS = blockItem("kizil_planks", ModBlocks.KIZIL_PLANKS);
    public static final RegistryObject<Item> KIZIL_DOOR = ITEMS.register("kizil_door",
            () -> new DoubleHighBlockItem(ModBlocks.KIZIL_DOOR.get(), new Item.Properties()));
    public static final RegistryObject<Item> KIZIL_TRAPDOOR = blockItem("kizil_trapdoor", ModBlocks.KIZIL_TRAPDOOR);
    public static final RegistryObject<Item> KIZIL_SIGN = ITEMS.register("kizil_sign",
            () -> new SignItem(new Item.Properties().stacksTo(16),
                    ModBlocks.KIZIL_SIGN.get(), ModBlocks.KIZIL_WALL_SIGN.get()));
    public static final RegistryObject<Item> FORTIFIED_KIZIL_BLOCK = blockItem("fortified_kizil_block", ModBlocks.FORTIFIED_KIZIL_BLOCK);
    public static final RegistryObject<Item> CANNER = blockItem("canner", ModBlocks.CANNER);

    // ---- консервы (открываются «натягиванием», 3 порции) ----

    /** Хумус: 2,5 ножки голода. */
    public static final RegistryObject<Item> HUMUS = ITEMS.register("humus",
            () -> new CannedFoodItem(new Item.Properties(), 5, 1.0f, 0, ModSounds.OPEN_HUMMUS::get));

    /** Хумус с кизилом и посыпкой: 3 ножки, регенерация 2 с. */
    public static final RegistryObject<Item> HUMUS_KIZIL = ITEMS.register("humus_kizil",
            () -> new CannedFoodItem(new Item.Properties(), 6, 0.8f, 2 * 20, ModSounds.OPEN_HUMMUS::get));

    /** Конфитюр: 1 ножка, регенерация 6 с. */
    public static final RegistryObject<Item> JELLY = ITEMS.register("jelly",
            () -> new CannedFoodItem(new Item.Properties(), 2, 0.6f, 6 * 20, ModSounds.OPEN_JELLY::get));
}
