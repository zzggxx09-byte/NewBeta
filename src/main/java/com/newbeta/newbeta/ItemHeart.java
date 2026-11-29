package com.newbeta.newbeta;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ItemHeart extends Item {

    // Скільки здоров'я відновлює (2.0 = одне серце)
    private static final float HEAL_AMOUNT = 2.0F;

    public ItemHeart() {
        super();
        this.setMaxStackSize(1);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        // Не витрачаємо, якщо здоров'я вже повне
        if (player.getHealth() < player.getMaxHealth()) {
            if (!world.isRemote) {
                player.heal(HEAL_AMOUNT);
            }
            world.playSoundAtEntity(player, "random.pop", 0.5F, 1.0F);

            if (!player.capabilities.isCreativeMode) {
                --stack.stackSize;
            }
        }
        return stack;
    }
}
