package com.kizil.kizilmod;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Бычий цепень: если съесть — несварение на час. */
public class TapewormItem extends Item {
    public static final int DURATION = 60 * 60 * 20;

    public TapewormItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide) {
            entity.addEffect(new MobEffectInstance(ModEffects.INDIGESTION.get(), DURATION, 0));
        }
        return result;
    }
}
