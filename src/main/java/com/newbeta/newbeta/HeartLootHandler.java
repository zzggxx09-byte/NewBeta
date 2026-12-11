package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;

public class HeartLootHandler {

    private static final String TAG_FRESH_LOOT = "FreshLoot";

    @SubscribeEvent
    public void onLivingDrops(LivingDropsEvent event) {
        if (event.entityLiving.worldObj.isRemote) {
            return;
        }

        // Якщо серце вже падає з моба — ставимо мітку свіжого луту
        boolean alreadyHasHeart = false;
        for (EntityItem drop : event.drops) {
            ItemStack stack = drop.getEntityItem();
            if (stack != null && stack.getItem() instanceof ItemHeart) {
                alreadyHasHeart = true;
                ensureFreshLootTag(stack);
            }
        }

        // Якщо серця ще немає в дропі — додаємо 1 штуку зі 100% шансом
        if (!alreadyHasHeart && event.entityLiving.getMaxHealth() > 0) {
            ItemStack heartStack = new ItemStack(ModItems.heart, 1);
            ensureFreshLootTag(heartStack);

            EntityItem drop = new EntityItem(
                event.entityLiving.worldObj,
                event.entityLiving.posX,
                event.entityLiving.posY,
                event.entityLiving.posZ,
                heartStack
            );
            drop.delayBeforeCanPickup = 10;
            event.drops.add(drop);
        }
    }

    @SubscribeEvent
    public void onItemPickup(EntityItemPickupEvent event) {
        if (event.item == null || event.item.getEntityItem() == null) {
            return;
        }

        ItemStack stack = event.item.getEntityItem();
        if (!(stack.getItem() instanceof ItemHeart)) {
            return;
        }

        NBTTagCompound tag = stack.getTagCompound();
        boolean isFreshLoot = tag != null && tag.getBoolean(TAG_FRESH_LOOT);

        // Знімаємо мітку при першому підборі — після викидання автохіл вже не спрацює
        if (tag != null) {
            tag.setBoolean(TAG_FRESH_LOOT, false);
        }

        EntityPlayer player = event.entityPlayer;
        if (isFreshLoot && player.getHealth() < player.getMaxHealth()) {
            if (!player.worldObj.isRemote) {
                player.heal(ItemHeart.HEAL_AMOUNT);
            }
            player.worldObj.playSoundAtEntity(player, "random.pop", 0.5F, 1.0F);

            stack.stackSize = 0;
            event.item.setDead();
            event.setCanceled(true);
        }
    }

    private void ensureFreshLootTag(ItemStack stack) {
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            stack.setTagCompound(tag);
        }
        tag.setBoolean(TAG_FRESH_LOOT, true);
    }
}
