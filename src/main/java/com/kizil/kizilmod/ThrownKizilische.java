package com.kizil.kizilmod;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Брошенное кизилище: 10 урона (5 сердец), при попадании или ударе о блок выпадает мега семечко. */
public class ThrownKizilische extends ThrowableItemProjectile {
    public ThrownKizilische(EntityType<? extends ThrownKizilische> type, Level level) {
        super(type, level);
    }

    public ThrownKizilische(Level level, LivingEntity owner) {
        super(ModEntities.KIZILISCHE.get(), owner, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.KIZILISCHE.get();
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        result.getEntity().hurt(this.damageSources().thrown(this, this.getOwner()), 10.0F);
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide) {
            Vec3 p = result.getLocation();
            this.level().addFreshEntity(new ItemEntity(this.level(), p.x, p.y, p.z,
                    new ItemStack(ModItems.MEGA_SEED.get())));
            this.discard();
        }
    }
}
