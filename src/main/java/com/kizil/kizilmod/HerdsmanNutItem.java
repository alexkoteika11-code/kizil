package com.kizil.kizilmod;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Орех скотопаса: возвращает миску, даёт +4 сердца и силу II, но вызывает несварение на 30 секунд. */
public class HerdsmanNutItem extends Item {
    private static final int DURATION = 30 * 20;

    public HerdsmanNutItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide) {
            entity.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, DURATION, 1));   // +4 сердца
            entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, DURATION, 1)); // сила II
            entity.addEffect(new MobEffectInstance(ModEffects.INDIGESTION.get(), DURATION, 0));
        }
        if (entity instanceof Player player && player.getAbilities().instabuild) {
            return result;
        }
        return new ItemStack(Items.BOWL);
    }
}
