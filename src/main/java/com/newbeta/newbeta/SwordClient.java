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

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;

        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player == null) return;

        ItemStack held = player.getCurrentEquippedItem();
        if (held == null || !(held.getItem() instanceof ItemSword)) return;

        SwordAnim.updateSound();

        // У статичній позі меч не махається
        if (SwordAnim.isPosing(player)) {
            player.isSwingInProgress = false;
            player.swingProgressInt = 0;
            player.swingProgress = 0.0F;
            player.prevSwingProgress = 0.0F;
        }
    }
}
