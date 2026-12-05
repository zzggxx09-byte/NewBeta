package com.newbeta.newbeta;

import cpw.mods.fml.common.network.IGuiHandler;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class GuiHandler implements IGuiHandler {

    public static final int HEAL_BAG = 0;

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        if (id == HEAL_BAG) {
            ItemStack held = player.getCurrentEquippedItem();
            if (held != null && held.getItem() == ModItems.healBag) {
                return new ContainerHealBag(player, held);
            }
        }
        return null;
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        if (id == HEAL_BAG) {
            ItemStack held = player.getCurrentEquippedItem();
            if (held != null && held.getItem() == ModItems.healBag) {
                return new GuiHealBag(player, held);
            }
        }
        return null;
    }
}
