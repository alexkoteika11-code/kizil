package com.kizil.kizilmod;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/** Цикорий: цветок, который можно посадить, но если его съесть — смерть. */
public class ChicoryItem extends ItemNameBlockItem {
    public ChicoryItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide) {
            entity.hurt(level.damageSources().genericKill(), Float.MAX_VALUE);
        }
        return result;
    }
}
