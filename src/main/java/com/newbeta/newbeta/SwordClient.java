package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;

@SideOnly(Side.CLIENT)
public class SwordClient {

    private boolean wasSwinging = false;

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;

        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer player = mc.thePlayer;
        if (player == null) {
            wasSwinging = false;
            return;
        }

        ItemStack held = player.getCurrentEquippedItem();
        boolean holdingSword = held != null && held.getItem() instanceof ItemSword;

        if (holdingSword) {
            // Ловимо початок змаху до того, як обнулимо поля нижче
            if (player.isSwingInProgress && !wasSwinging) {
                float pitch = 0.95F + player.worldObj.rand.nextFloat() * 0.10F;
                player.playSound("newbeta:sword_slash", 1.0F, pitch);
                wasSwinging = true;
            } else if (!player.isSwingInProgress) {
                wasSwinging = false;
            }

            player.isSwingInProgress = false;
            player.swingProgressInt = 0;
            player.swingProgress = 0.0F;
            player.prevSwingProgress = 0.0F;
        } else {
            wasSwinging = false;
        }
    }
}
