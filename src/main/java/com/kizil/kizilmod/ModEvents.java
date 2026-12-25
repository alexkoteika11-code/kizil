package com.kizil.kizilmod;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.CandleCakeBlock;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = KizilMod.MODID)
public class ModEvents {

    /** Из коровы с шансом 15% выпадает бычий цепень. */
    @SubscribeEvent
    public static void onCowDrops(LivingDropsEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.getType() == EntityType.COW && !entity.level().isClientSide
                && entity.getRandom().nextFloat() < 0.15F) {
            event.getDrops().add(new ItemEntity(entity.level(), entity.getX(), entity.getY(), entity.getZ(),
                    new ItemStack(ModItems.BEEF_TAPEWORM.get())));
        }
    }

    /** Несварение: нельзя есть (пить можно). */
    @SubscribeEvent
    public static void onUseStart(LivingEntityUseItemEvent.Start event) {
        if (event.getEntity().hasEffect(ModEffects.INDIGESTION.get())) {
            ItemStack stack = event.getItem();
            if (stack.isEdible() && stack.getUseAnimation() == UseAnim.EAT) {
                event.setCanceled(true);
            }
        }
    }

    /** Несварение: торт тоже есть нельзя. */
    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getEntity().hasEffect(ModEffects.INDIGESTION.get())) {
            Block block = event.getLevel().getBlockState(event.getPos()).getBlock();
            if ((block instanceof CakeBlock || block instanceof CandleCakeBlock)
                    && !event.getEntity().isShiftKeyDown()) {
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.FAIL);
            }
        }
    }
}
