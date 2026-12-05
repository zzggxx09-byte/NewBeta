package com.newbeta.newbeta;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ItemHealBag extends Item {

    // false = витрачає тільки стільки сердець, скільки треба до повного здоров'я
    // true  = витрачає всі серця з мішечка за один клік
    private static final boolean USE_ALL_AT_ONCE = false;

    public ItemHealBag() {
        super();
        this.setMaxStackSize(1);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote) return stack;

        if (player.isSneaking()) {
            // Shift + ПКМ: відкрити мішечок
            player.openGui(NewBeta.instance, GuiHandler.HEAL_BAG, world, 0, 0, 0);
        } else {
            // ПКМ: використати серця з мішечка
            useHearts(stack, world, player);
        }
        return stack;
    }

    private void useHearts(ItemStack bag, World world, EntityPlayer player) {
        if (!USE_ALL_AT_ONCE && player.getHealth() >= player.getMaxHealth()) return;

        InventoryHealBag inv = new InventoryHealBag(bag);
        boolean used = false;

        for (int i = 0; i < inv.getSizeInventory(); i++) {
            if (!USE_ALL_AT_ONCE && player.getHealth() >= player.getMaxHealth()) break;

            ItemStack s = inv.getStackInSlot(i);
            if (s != null && s.getItem() == ModItems.heart) {
                player.heal(ItemHeart.HEAL_AMOUNT);
                inv.setInventorySlotContents(i, null);
                used = true;
            }
        }

        if (used) {
            world.playSoundAtEntity(player, "random.pop", 0.5F, 1.0F);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        int count = new InventoryHealBag(stack).countHearts();
        list.add("Hearts: " + count + "/" + InventoryHealBag.SIZE);
    }
}
