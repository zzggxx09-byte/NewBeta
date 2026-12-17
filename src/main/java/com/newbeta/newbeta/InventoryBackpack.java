package com.newbeta.newbeta;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

// Вміст рюкзака: 27 слотів, зберігається в самому предметі
public class InventoryBackpack implements IInventory {

    private static final String TAG = "BackpackItems";
    private static final int SIZE = 27;

    private final EntityPlayer player;
    private final ItemStack backpack;
    private final ItemStack[] items = new ItemStack[SIZE];

    public InventoryBackpack(EntityPlayer player, ItemStack backpack) {
        this.player = player;
        this.backpack = backpack;

        NBTTagCompound root = backpack.getTagCompound();
        if (root != null && root.hasKey(TAG)) {
            NBTTagList list = root.getTagList(TAG, 10);
            for (int i = 0; i < list.tagCount(); i++) {
                NBTTagCompound tag = list.getCompoundTagAt(i);
                int slot = tag.getByte("Slot") & 255;
                if (slot < SIZE) items[slot] = ItemStack.loadItemStackFromNBT(tag);
            }
        }
    }

    public static void open(EntityPlayerMP player, ItemStack backpack) {
        player.displayGUIChest(new InventoryBackpack(player, backpack));
    }

    // Що не можна класти всередину
    private static boolean allowed(ItemStack stack) {
        if (stack == null) return true;
        Object item = stack.getItem();
        return !(item instanceof ItemBackpack)
                && !(item instanceof ItemHeart)
                && !(item instanceof ItemHealBag);
    }

    private void save() {
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < SIZE; i++) {
            if (items[i] != null) {
                NBTTagCompound tag = new NBTTagCompound();
                tag.setByte("Slot", (byte) i);
                items[i].writeToNBT(tag);
                list.appendTag(tag);
            }
        }
        NBTTagCompound root = backpack.getTagCompound();
        if (root == null) {
            root = new NBTTagCompound();
            backpack.setTagCompound(root);
        }
        root.setTag(TAG, list);
    }

    @Override
    public int getSizeInventory() {
        return SIZE;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return items[slot];
    }

    @Override
    public ItemStack decrStackSize(int slot, int amount) {
        if (items[slot] == null) return null;

        ItemStack result;
        if (items[slot].stackSize <= amount) {
            result = items[slot];
            items[slot] = null;
        } else {
            result = items[slot].splitStack(amount);
            if (items[slot].stackSize == 0) items[slot] = null;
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
        // Заборонений предмет (наприклад, через Shift) повертаємо гравцю
        if (!allowed(stack)) {
            if (!player.inventory.addItemStackToInventory(stack)) {
                player.dropPlayerItemWithRandomChoice(stack, false);
            }
            return;
        }
        items[slot] = stack;
        if (stack != null && stack.stackSize > getInventoryStackLimit()) {
            stack.stackSize = getInventoryStackLimit();
        }
        markDirty();
    }

    @Override
    public String getInventoryName() {
        return "Backpack";
    }

    @Override
    public boolean hasCustomInventoryName() {
        return true;
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public void markDirty() {
        save();
    }

    // Рюкзак має лишатися в руці або на гравці, інакше вікно перестає працювати
    @Override
    public boolean isUseableByPlayer(EntityPlayer p) {
        return backpack == p.getCurrentEquippedItem()
                || backpack == p.inventory.armorInventory[2];
    }

    @Override
    public void openInventory() {
    }

    @Override
    public void closeInventory() {
        save();
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return allowed(stack);
    }
}
