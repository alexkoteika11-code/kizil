package com.kizil.kizilmod;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModRecipes {
    public static final DeferredRegister<RecipeType<?>> TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, KizilMod.MODID);
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, KizilMod.MODID);

    public static final RegistryObject<RecipeType<CanningRecipe>> CANNING_TYPE =
            TYPES.register("canning", () -> new RecipeType<CanningRecipe>() {
                @Override
                public String toString() {
                    return KizilMod.MODID + ":canning";
                }
            });

    public static final RegistryObject<RecipeSerializer<CanningRecipe>> CANNING_SERIALIZER =
            SERIALIZERS.register("canning", CanningRecipe.Serializer::new);
}
