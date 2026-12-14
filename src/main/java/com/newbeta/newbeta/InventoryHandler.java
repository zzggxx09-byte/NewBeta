package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

public class InventoryHandler {

    // Замість ванільних вікон відкриваємо свої
    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public void onGuiOpen(GuiOpenEvent event) {
        if (event.gui == null) return;
        Minecraft mc = Minecraft.getMinecraft();

        if (event.gui instanceof GuiContainerCreative) {
            event.gui = new GuiNewCreative(mc.thePlayer);
        } else if (event.gui.getClass() == GuiInventory.class) {
            event.gui = mc.playerController.isInCreativeMode()
                    ? new GuiNewCreative(mc.thePlayer)
                    : new GuiNewInventory(mc.thePlayer);
        }
    }

    // Шолом, штани й черевики повертаємо в інвентар, бо їхні слоти сховані
    @SubscribeEvent
    public void onUpdate(LivingEvent.LivingUpdateEvent event) {
        if (!(event.entityLiving instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) event.entityLiving;
        if (player.worldObj.isRemote) return;

        // armorInventory: 0 черевики, 1 штани, 2 нагрудник, 3 шолом
        for (int i = 0; i < 4; i++) {
            ItemStack stack = player.inventory.armorInventory[i];
            if (i == 2 || stack == null) continue;

            player.inventory.armorInventory[i] = null;
            if (!player.inventory.addItemStackToInventory(stack)) {
                player.dropPlayerItemWithRandomChoice(stack, false);
            }
        }
    }
}
