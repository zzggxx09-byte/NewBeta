package com.newbeta.newbeta;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

public class InventoryHealBag implements IInventory {

    public static final int SIZE = 9;

    private final ItemStack bag;
    private final ItemStack[] slots = new ItemStack[SIZE];

    public InventoryHealBag(ItemStack bag) {
        this.bag = bag;
        if (bag.hasTagCompound()) {
            NBTTagList list = bag.getTagCompound().getTagList("Hearts", 10);
            for (int i = 0; i < list.tagCount(); i++) {
                NBTTagCompound tag = list.getCompoundTagAt(i);
                int slot = tag.getByte("Slot") & 255;
                if (slot < SIZE) {
                    slots[slot] = ItemStack.loadItemStackFromNBT(tag);
                }
            }
        }
    }

    public int countHearts() {
        int count = 0;
        for (ItemStack s : slots) {
            if (s != null && s.getItem() == ModItems.heart) count += s.stackSize;
        }
        return count;
    }

    // Записуємо вміст у NBT самого мішечка
    private void save() {
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < SIZE; i++) {
            if (slots[i] != null) {
                NBTTagCompound tag = new NBTTagCompound();
                tag.setByte("Slot", (byte) i);
                slots[i].writeToNBT(tag);
                list.appendTag(tag);
            }
        }
        if (!bag.hasTagCompound()) {
            bag.setTagCompound(new NBTTagCompound());
        }
        bag.getTagCompound().setTag("Hearts", list);
    }

    @Override
    public int getSizeInventory() {
        return SIZE;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return slots[slot];
    }

    @Override
    public ItemStack decrStackSize(int slot, int amount) {
        if (slots[slot] == null) return null;
        ItemStack result;
        if (slots[slot].stackSize <= amount) {
            result = slots[slot];
            slots[slot] = null;
        } else {
            result = slots[slot].splitStack(amount);
            if (slots[slot].stackSize == 0) slots[slot] = null;
        }
        markDirty();
        return result;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int slot) {
        return null;
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        slots[slot] = stack;
        if (stack != null && stack.stackSize > getInventoryStackLimit()) {
            stack.stackSize = getInventoryStackLimit();
        }
        markDirty();
    }

    @Override
    public String getInventoryName() {
        return "Heal Bag";
    }

    @Override
    public boolean hasCustomInventoryName() {
        return false;
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public void markDirty() {
        save();
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        return true;
    }

    @Override
    public void openInventory() {
    }

    @Override
    public void closeInventory() {
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return stack != null && stack.getItem() == ModItems.heart;
    }
            }
