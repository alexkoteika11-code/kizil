package com.kizil.kizilmod;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, KizilMod.MODID);

    // nutrition считается в половинках "куриных ножек": 1 = пол единицы, 4 единицы = 8.

    /** Обычный кизил: пол единицы голода, обычная скорость. Сажается на землю. */
    public static final RegistryObject<Item> KIZIL = ITEMS.register("kizil",
            () -> new ItemNameBlockItem(ModBlocks.KIZIL_BUSH.get(), new Item.Properties()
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
}
