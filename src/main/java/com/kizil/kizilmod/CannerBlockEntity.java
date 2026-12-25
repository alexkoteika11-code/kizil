package com.kizil.kizilmod;

import javax.annotation.Nonnull;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;

/** Хранит 4 входных слота, слот топлива (красная пыль) и слот результата. */
public class CannerBlockEntity extends BlockEntity implements MenuProvider {
    public static final int FUEL = 4;
    public static final int OUTPUT = 5;
    /** Слот для ведра с водой. */
    public static final int WATER_IN = 6;
    /** Одно ведро = 8 крафтов; бак вмещает 2 ведра. */
    public static final int WATER_PER_BUCKET = 8;
    public static final int WATER_CAPACITY = 16;
    /** 3 секунды. */
    public static final int PROCESS_TIME = 60;

    final ItemStackHandler items = new ItemStackHandler(7) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (slot == FUEL) {
                return stack.is(Items.REDSTONE);
            }
            if (slot == WATER_IN) {
                return stack.is(Items.WATER_BUCKET);
            }
            return slot != OUTPUT;
        }
    };

    private int progress;
    private boolean working;
    private int water;
    /** Оставшиеся тики выпуска пара после готовности (не сохраняется). */
    private int steamTimer;

    final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> progress;
                case 1 -> working ? 1 : 0;
                default -> water;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> progress = value;
                case 1 -> working = value == 1;
                default -> water = value;
            }
        }

        @Override
        public int getCount() {
            return 3;
        }
    };

    /** Доступ для воронок: класть можно ингредиенты, пыль и ведро; забирать — только результат и пустое ведро. */
    private final LazyOptional<IItemHandler> hopperAccess = LazyOptional.of(() -> new IItemHandler() {
        @Override
        public int getSlots() {
            return items.getSlots();
        }

        @Nonnull
        @Override
        public ItemStack getStackInSlot(int slot) {
            return items.getStackInSlot(slot);
        }

        @Nonnull
        @Override
        public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) {
            if (slot == OUTPUT) {
                return stack;
            }
            // пыль и вода не должны попадать в ячейки ингредиентов
            if (slot < 4 && (stack.is(Items.REDSTONE) || stack.is(Items.WATER_BUCKET))) {
                return stack;
            }
            return items.insertItem(slot, stack, simulate);
        }

        @Nonnull
        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot == OUTPUT || (slot == WATER_IN && items.getStackInSlot(slot).is(Items.BUCKET))) {
                return items.extractItem(slot, amount, simulate);
            }
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return items.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, @Nonnull ItemStack stack) {
            return items.isItemValid(slot, stack);
        }
    });

    @Nonnull
    @Override
    public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> cap, Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            return hopperAccess.cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        hopperAccess.invalidate();
    }

    public CannerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CANNER.get(), pos, state);
    }

    private CanningRecipe findRecipe() {
        if (level == null) {
            return null;
        }
        SimpleContainer container = new SimpleContainer(4);
        for (int i = 0; i < 4; i++) {
            container.setItem(i, items.getStackInSlot(i));
        }
        return level.getRecipeManager().getRecipeFor(ModRecipes.CANNING_TYPE.get(), container, level).orElse(null);
    }

    private boolean canOutput(CanningRecipe recipe) {
        ItemStack out = items.getStackInSlot(OUTPUT);
        ItemStack result = recipe.getResult();
        return out.isEmpty() || (ItemStack.isSameItemSameTags(out, result)
                && out.getCount() + result.getCount() <= out.getMaxStackSize());
    }

    /** Нажата кнопка «Консервировать». */
    public void start() {
        if (level == null || level.isClientSide || working) {
            return;
        }
        CanningRecipe recipe = findRecipe();
        if (recipe == null || !canOutput(recipe)
                || items.getStackInSlot(FUEL).getCount() < recipe.getRedstone() || water < 1) {
            return;
        }
        working = true;
        progress = 0;
        // звук работы: кульминация (пар) звучит как раз на 3-й секунде
        level.playSound(null, worldPosition, ModSounds.CANNER.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
        setChanged();
    }

    private void finish() {
        working = false;
        progress = 0;
        CanningRecipe recipe = findRecipe();
        if (recipe == null || !canOutput(recipe)
                || items.getStackInSlot(FUEL).getCount() < recipe.getRedstone() || water < 1) {
            setChanged();
            return;
        }
        boolean[] used = new boolean[4];
        for (var ingredient : recipe.getIngredients()) {
            for (int i = 0; i < 4; i++) {
                if (!used[i] && ingredient.test(items.getStackInSlot(i))) {
                    used[i] = true;
                    items.getStackInSlot(i).shrink(1);
                    break;
                }
            }
        }
        items.getStackInSlot(FUEL).shrink(recipe.getRedstone());
        water--;
        ItemStack out = items.getStackInSlot(OUTPUT);
        if (out.isEmpty()) {
            items.setStackInSlot(OUTPUT, recipe.getResult());
        } else {
            out.grow(recipe.getResult().getCount());
        }
        steamTimer = 17; // три выпуска пара: через 1, 9 и 17 тиков
        setChanged();
    }

    private void puffSteam() {
        if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            for (int i = 0; i < 6; i++) {
                double ox = (serverLevel.random.nextDouble() - 0.5) * 0.4;
                double oz = (serverLevel.random.nextDouble() - 0.5) * 0.4;
                serverLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.CAMPFIRE_COSY_SMOKE,
                        worldPosition.getX() + 0.5 + ox, worldPosition.getY() + 1.05, worldPosition.getZ() + 0.5 + oz,
                        0, 0.0, 1.0, 0.0, 0.12);
            }
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CannerBlockEntity be) {
        if (be.steamTimer > 0) {
            be.steamTimer--;
            if (be.steamTimer == 16 || be.steamTimer == 8 || be.steamTimer == 0) {
                be.puffSteam();
            }
        }
        // выливаем воду из ведра в бак
        if (be.items.getStackInSlot(WATER_IN).is(Items.WATER_BUCKET)
                && be.water + WATER_PER_BUCKET <= WATER_CAPACITY) {
            be.water += WATER_PER_BUCKET;
            be.items.setStackInSlot(WATER_IN, new ItemStack(Items.BUCKET));
            level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
            be.setChanged();
        }
        if (be.working) {
            be.progress++;
            if (be.progress >= PROCESS_TIME) {
                be.finish();
            }
            return;
        }
        boolean hasResult = !be.items.getStackInSlot(OUTPUT).isEmpty();
        if (state.getValue(CannerBlock.DONE) != hasResult) {
            level.setBlock(pos, state.setValue(CannerBlock.DONE, hasResult), 3);
        }
    }

    public void dropContents(Level level, BlockPos pos) {
        NonNullList<ItemStack> list = NonNullList.create();
        for (int i = 0; i < items.getSlots(); i++) {
            list.add(items.getStackInSlot(i));
        }
        Containers.dropContents(level, pos, list);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Items", items.serializeNBT());
        tag.putInt("Progress", progress);
        tag.putBoolean("Working", working);
        tag.putInt("Water", water);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        items.deserializeNBT(tag.getCompound("Items"));
        progress = tag.getInt("Progress");
        working = tag.getBoolean("Working");
        water = tag.getInt("Water");
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.kizil.canner");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new CannerMenu(id, inventory, this);
    }
}
