package com.kizil.kizilmod;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Кизил-остриё: при полном натяжении лука около 19 урона (9,5 сердец). */
public class KizilArrow extends AbstractArrow {
    private static final double BASE_DAMAGE = 6.3D;

    public KizilArrow(EntityType<? extends KizilArrow> type, Level level) {
        super(type, level);
        this.setBaseDamage(BASE_DAMAGE);
    }

    public KizilArrow(Level level, LivingEntity shooter) {
        super(ModEntities.KIZIL_ARROW.get(), shooter, level);
        this.setBaseDamage(BASE_DAMAGE);
    }

    @Override
    protected ItemStack getPickupItem() {
        return new ItemStack(ModItems.KIZIL_ARROW.get());
    }
}
