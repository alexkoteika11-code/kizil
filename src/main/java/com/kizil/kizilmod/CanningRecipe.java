package com.kizil.kizilmod;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;

/** Рецепт консервашки: набор ингредиентов (до 4, порядок не важен) + красная пыль. */
public class CanningRecipe implements Recipe<SimpleContainer> {
    private final ResourceLocation id;
    private final NonNullList<Ingredient> ingredients;
    private final ItemStack result;
    private final int redstone;

    public CanningRecipe(ResourceLocation id, NonNullList<Ingredient> ingredients, ItemStack result, int redstone) {
        this.id = id;
        this.ingredients = ingredients;
        this.result = result;
        this.redstone = redstone;
    }

    public ItemStack getResult() {
        return result.copy();
    }

    public int getRedstone() {
        return redstone;
    }

    @Override
    public boolean matches(SimpleContainer container, Level level) {
        java.util.List<ItemStack> stacks = new java.util.ArrayList<>();
        for (int i = 0; i < container.getContainerSize(); i++) {
            if (!container.getItem(i).isEmpty()) {
                stacks.add(container.getItem(i));
            }
        }
        if (stacks.size() != ingredients.size()) {
            return false;
        }
        return match(0, stacks, new boolean[stacks.size()]);
    }

    private boolean match(int index, java.util.List<ItemStack> stacks, boolean[] used) {
        if (index == ingredients.size()) {
            return true;
        }
        for (int i = 0; i < stacks.size(); i++) {
            if (!used[i] && ingredients.get(index).test(stacks.get(i))) {
                used[i] = true;
                if (match(index + 1, stacks, used)) {
                    return true;
                }
                used[i] = false;
            }
        }
        return false;
    }

    @Override
    public ItemStack assemble(SimpleContainer container, RegistryAccess access) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess access) {
        return result;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return ingredients;
    }

    @Override
    public boolean isSpecial() {
        return true; // не показывать в ванильной книге рецептов
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.CANNING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.CANNING_TYPE.get();
    }

    public static class Serializer implements RecipeSerializer<CanningRecipe> {
        @Override
        public CanningRecipe fromJson(ResourceLocation id, JsonObject json) {
            JsonArray array = GsonHelper.getAsJsonArray(json, "ingredients");
            NonNullList<Ingredient> list = NonNullList.create();
            for (JsonElement element : array) {
                list.add(Ingredient.fromJson(element));
            }
            if (list.isEmpty() || list.size() > 4) {
                throw new com.google.gson.JsonParseException("canning recipe needs 1-4 ingredients");
            }
            ItemStack result = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result"));
            int redstone = GsonHelper.getAsInt(json, "redstone", 1);
            return new CanningRecipe(id, list, result, redstone);
        }

        @Override
        public CanningRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            int size = buf.readVarInt();
            NonNullList<Ingredient> list = NonNullList.withSize(size, Ingredient.EMPTY);
            for (int i = 0; i < size; i++) {
                list.set(i, Ingredient.fromNetwork(buf));
            }
            ItemStack result = buf.readItem();
            int redstone = buf.readVarInt();
            return new CanningRecipe(id, list, result, redstone);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, CanningRecipe recipe) {
            buf.writeVarInt(recipe.ingredients.size());
            for (Ingredient ingredient : recipe.ingredients) {
                ingredient.toNetwork(buf);
            }
            buf.writeItem(recipe.result);
            buf.writeVarInt(recipe.redstone);
        }
    }
}
