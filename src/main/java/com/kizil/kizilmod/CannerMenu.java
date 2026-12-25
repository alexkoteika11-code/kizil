package com.kizil.kizilmod;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;

public class CannerMenu extends AbstractContainerMenu {
    private final ContainerLevelAccess access;
    private final ContainerData data;

    /** Клиентская сторона. */
    public CannerMenu(int id, Inventory inventory, FriendlyByteBuf buf) {
        this(id, inventory, new ItemStackHandler(7), new SimpleContainerData(3),
                ContainerLevelAccess.create(inventory.player.level(), buf.readBlockPos()));
    }

    /** Серверная сторона. */
    public CannerMenu(int id, Inventory inventory, CannerBlockEntity be) {
        this(id, inventory, be.items, be.data,
                ContainerLevelAccess.create(be.getLevel(), be.getBlockPos()));
    }

    private CannerMenu(int id, Inventory inventory, ItemStackHandler handler, ContainerData data,
                       ContainerLevelAccess access) {
        super(ModMenus.CANNER.get(), id);
        this.access = access;
        this.data = data;

        // сетка 2x2
        addSlot(new SlotItemHandler(handler, 0, 53, 17));
        addSlot(new SlotItemHandler(handler, 1, 71, 17));
        addSlot(new SlotItemHandler(handler, 2, 53, 35));
        addSlot(new SlotItemHandler(handler, 3, 71, 35));
        // топливо (красная пыль) и результат
        addSlot(new SlotItemHandler(handler, CannerBlockEntity.FUEL, 140, 26));
        addSlot(new SlotItemHandler(handler, CannerBlockEntity.OUTPUT, 62, 70) {
            @Override
            public void onTake(Player player, ItemStack stack) {
                access.execute((level, pos) -> {
                    if (!level.isClientSide) {
                        level.playSound(null, pos, ModSounds.TAKING_TIN_CAN.get(),
                                net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 1.0F);
                    }
                });
                super.onTake(player, stack);
            }
        });
        addSlot(new SlotItemHandler(handler, CannerBlockEntity.WATER_IN, 140, 48));

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 94 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 8 + col * 18, 152));
        }
        addDataSlots(data);
    }

    public int getProgress() {
        return data.get(0);
    }

    public int getWater() {
        return data.get(2);
    }

    public boolean isWorking() {
        return data.get(1) == 1;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id == 0) {
            access.execute((level, pos) -> {
                if (level.getBlockEntity(pos) instanceof CannerBlockEntity be) {
                    be.start();
                }
            });
            return true;
        }
        return false;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (slot == null || !slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < 7) {
            if (!moveItemStackTo(stack, 7, 43, true)) {
                return ItemStack.EMPTY;
            }
        } else {
            boolean moved = false;
            if (stack.is(Items.WATER_BUCKET)) {
                moved = moveItemStackTo(stack, CannerBlockEntity.WATER_IN, CannerBlockEntity.WATER_IN + 1, false);
            }
            if (!moved && stack.is(Items.REDSTONE)) {
                moved = moveItemStackTo(stack, CannerBlockEntity.FUEL, CannerBlockEntity.FUEL + 1, false);
            }
            if (!moved && !moveItemStackTo(stack, 0, 4, false)) {
                return ItemStack.EMPTY;
            }
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == copy.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.CANNER.get());
    }
}
