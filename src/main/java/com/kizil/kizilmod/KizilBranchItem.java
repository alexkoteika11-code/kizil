package com.kizil.kizilmod;

import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;

/** Ветвь кизила: сажает куст, горит как обычная палка (100 тиков). */
public class KizilBranchItem extends ItemNameBlockItem {
    public KizilBranchItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public int getBurnTime(ItemStack itemStack, RecipeType<?> recipeType) {
        return 100;
    }
}
