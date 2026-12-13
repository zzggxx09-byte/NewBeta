package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;

public class HeartLootHandler {

    private static final String TAG_FRESH_LOOT = "FreshLoot";

    // Свіже серце з моба (викликає DropHandler)
    public static ItemStack createFreshHeart() {
        ItemStack stack = new ItemStack(ModItems.heart, 1);
        NBTTagCompound tag = new NBTTagCompound();
        tag.setBoolean(TAG_FRESH_LOOT, true);
        stack.setTagCompound(tag);
        return stack;
    }

    @SubscribeEvent
    public void onItemPickup(EntityItemPickupEvent event) {
        if (event.item == null || event.item.getEntityItem() == null) return;

        ItemStack stack = event.item.getEntityItem();
        if (!(stack.getItem() instanceof ItemHeart)) return;

        NBTTagCompound tag = stack.getTagCompound();
        boolean fresh = tag != null && tag.getBoolean(TAG_FRESH_LOOT);

        // Після першого дотику серце вже не свіже
        if (tag != null) tag.setBoolean(TAG_FRESH_LOOT, false);

        EntityPlayer player = event.entityPlayer;
        if (fresh && player.getHealth() < player.getMaxHealth()) {
            if (!player.worldObj.isRemote) {
                player.heal(ItemHeart.HEAL_AMOUNT);
            }
            player.worldObj.playSoundAtEntity(player, "random.pop", 0.5F, 1.0F);

            stack.stackSize = 0;
            event.item.setDead();
            event.setCanceled(true);
        }
    }
}
