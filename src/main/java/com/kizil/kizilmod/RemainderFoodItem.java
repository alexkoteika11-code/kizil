package com.kizil.kizilmod;

import java.util.function.Supplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Еда, после которой остаётся пустая посуда (миска, ведро). */
public class RemainderFoodItem extends Item {
    private final Supplier<Item> remainder;

    public RemainderFoodItem(Properties properties, Supplier<Item> remainder) {
        super(properties);
        this.remainder = remainder;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (entity instanceof Player player && player.getAbilities().instabuild) {
            return result;
        }
        return new ItemStack(remainder.get());
    }
}
