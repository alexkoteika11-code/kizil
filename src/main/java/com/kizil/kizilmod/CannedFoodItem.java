package com.kizil.kizilmod;

import java.util.List;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/**
 * Консерва: сначала её нужно «открыть» (натянуть как лук), после чего её можно
 * употребить 3 раза мгновенно, без анимации. Остаток порций показывает шкала прочности.
 */
public class CannedFoodItem extends Item {
    public static final int MAX_USES = 3;
    public static final int OPEN_TICKS = 24;

    private final int nutrition;
    private final float saturation;
    /** Длительность регенерации в тиках (0 — без регенерации). */
    private final int regenTicks;
    /** Дополнительные эффекты при каждой порции. */
    private final List<Supplier<MobEffectInstance>> extraEffects;
    /** Звук открытия банки. */
    private final Supplier<SoundEvent> openSound;

    public CannedFoodItem(Properties properties, int nutrition, float saturation, int regenTicks,
                          Supplier<SoundEvent> openSound) {
        this(properties, nutrition, saturation, regenTicks, List.of(), openSound);
    }

    public CannedFoodItem(Properties properties, int nutrition, float saturation, int regenTicks,
                          List<Supplier<MobEffectInstance>> extraEffects, Supplier<SoundEvent> openSound) {
        super(properties.stacksTo(16));
        this.nutrition = nutrition;
        this.saturation = saturation;
        this.regenTicks = regenTicks;
        this.extraEffects = extraEffects;
        this.openSound = openSound;
    }

    private static boolean isOpened(ItemStack stack) {
        return stack.hasTag() && stack.getTag().getBoolean("Opened");
    }

    private static int uses(ItemStack stack) {
        return stack.hasTag() ? stack.getTag().getInt("Uses") : 0;
    }

    /** Закрытые консервы стакаются по 16, открытые — по 1. */
    @Override
    public int getMaxStackSize(ItemStack stack) {
        return isOpened(stack) ? 1 : 16;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return isOpened(stack);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * uses(stack) / MAX_USES);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return Mth.hsvToRgb(uses(stack) / (float) MAX_USES / 3.0F, 1.0F, 1.0F);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return isOpened(stack) ? 0 : OPEN_TICKS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!isOpened(stack)) {
            player.startUsingItem(hand); // «натягиваем» — открываем консерву
            return InteractionResultHolder.consume(stack);
        }
        if (player.hasEffect(ModEffects.INDIGESTION.get())) {
            return InteractionResultHolder.fail(stack);
        }
        if (!level.isClientSide) {
            player.getFoodData().eat(nutrition, saturation);
            if (regenTicks > 0) {
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, regenTicks, 0));
            }
            for (Supplier<MobEffectInstance> effect : extraEffects) {
                player.addEffect(effect.get());
            }
            // звук глотка с разной высотой тона
            level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.SWALLOW.get(),
                    SoundSource.PLAYERS, 1.0F, 0.8F + level.random.nextFloat() * 0.4F);
            if (!player.getAbilities().instabuild) {
                int left = uses(stack) - 1;
                if (left <= 0) {
                    stack.shrink(1);
                } else {
                    stack.getOrCreateTag().putInt("Uses", left);
                }
            }
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        player.getCooldowns().addCooldown(this, 8);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!isOpened(stack)) {
            ItemStack opened = stack;
            if (stack.getCount() > 1) {
                // открываем одну банку из стопки, остальные остаются закрытыми
                opened = stack.copyWithCount(1);
                stack.shrink(1);
            }
            opened.getOrCreateTag().putBoolean("Opened", true);
            opened.getOrCreateTag().putInt("Uses", MAX_USES);
            level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                    openSound.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
            if (opened != stack && !level.isClientSide) {
                if (!(entity instanceof Player player) || !player.getInventory().add(opened)) {
                    entity.spawnAtLocation(opened);
                }
            }
        }
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (isOpened(stack)) {
            tooltip.add(Component.translatable("tooltip.kizil.canned.opened", uses(stack), MAX_USES));
        } else {
            tooltip.add(Component.translatable("tooltip.kizil.canned.closed"));
        }
    }
}
