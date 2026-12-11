package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import java.util.Iterator;

public class ToolDamageNerfHandler {

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        if (event.entityLiving.worldObj.isRemote) {
            return;
        }

        if (!(event.source.getEntity() instanceof EntityPlayer)) {
            return;
        }

        EntityPlayer player = (EntityPlayer) event.source.getEntity();
        ItemStack held = player.getHeldItem();
        if (held == null) {
            return;
        }

        Item item = held.getItem();

        if (item instanceof ItemSword) {
            return;
        }

        if (item instanceof ItemTool || item instanceof ItemHoe || item instanceof ItemShears) {
            event.ammount = 2.0F;
        }
    }

    @SubscribeEvent
    public void onItemTooltip(ItemTooltipEvent event) {
        if (event.itemStack == null) {
            return;
        }

        Item item = event.itemStack.getItem();
        if (item instanceof ItemSword) {
            return;
        }

        if (item instanceof ItemTool || item instanceof ItemHoe || item instanceof ItemShears) {
            Iterator<String> it = event.toolTip.iterator();
            while (it.hasNext()) {
                String line = it.next();
                if (line != null && (line.contains("Attack Damage") || line.contains("атаки"))) {
                    it.remove();
                }
            }
            event.toolTip.add("\u00A79+2 Attack Damage");
        }
    }
}
