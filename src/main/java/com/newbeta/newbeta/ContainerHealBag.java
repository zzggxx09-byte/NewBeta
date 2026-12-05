package com.newbeta.newbeta;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerHealBag extends Container {

    private final InventoryHealBag bagInv;
    private final int hotbarIndex;
    private final int bagSlotId;

    public ContainerHealBag(EntityPlayer player, ItemStack bagStack) {
        this.bagInv = new InventoryHealBag(bagStack);
        this.hotbarIndex = player.inventory.currentItem;
        this.bagSlotId = 36 + hotbarIndex; // слот мішечка в списку слотів вікна

        // 9 слотів мішечка (тільки Heart)
        for (int i = 0; i < 9; i++) {
            addSlotToContainer(new SlotHeart(bagInv, i, 8 + i * 18, 18));
        }
        // Інвентар гравця
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlotToContainer(new Slot(player.inventory, col + row * 9 + 9, 8 + col * 18, 49 + row * 18));
            }
        }
        // Панель швидкого доступу
        for (int col = 0; col < 9; col++) {
            addSlotToContainer(new Slot(player.inventory, col, 8 + col * 18, 107));
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        ItemStack held = player.inventory.getCurrentItem();
        return player.inventory.currentItem == hotbarIndex
                && held != null && held.getItem() == ModItems.healBag;
    }

    // Не даємо переміщувати сам мішечок, поки він відкритий
    @Override
    public ItemStack slotClick(int slotId, int button, int mode, EntityPlayer player) {
        if (slotId == bagSlotId) return null;
        if (mode == 2 && button == hotbarIndex) return null; // обмін клавішею 1-9
        return super.slotClick(slotId, button, mode, player);
    }

    // Shift-клік: тільки Heart можуть потрапити в мішечок
    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        ItemStack result = null;
        Slot slot = (Slot) this.inventorySlots.get(index);

        if (slot != null && slot.getHasStack()) {
            ItemStack stack = slot.getStack();
            result = stack.copy();

            if (index < 9) {
                // З мішечка в інвентар
                if (!this.mergeItemStack(stack, 9, 45, true)) return null;
            } else {
                // З інвентаря в мішечок
                if (stack.getItem() != ModItems.heart) return null;
                if (!this.mergeItemStack(stack, 0, 9, false)) return null;
            }

            if (stack.stackSize == 0) {
                slot.putStack(null);
            } else {
                slot.onSlotChanged();
            }
        }
        return result;
    }

    @Override
    public void onContainerClosed(EntityPlayer player) {
        super.onContainerClosed(player);
        bagInv.markDirty();
    }

    // Слот, що приймає тільки Heart
    private static class SlotHeart extends Slot {
        SlotHeart(IInventory inv, int index, int x, int y) {
            super(inv, index, x, y);
        }

        @Override
        public boolean isItemValid(ItemStack stack) {
            return stack != null && stack.getItem() == ModItems.heart;
        }
    }
}
