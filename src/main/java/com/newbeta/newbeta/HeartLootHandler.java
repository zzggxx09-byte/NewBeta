package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;

public class HeartLootHandler {

    private static final String TAG_FRESH_LOOT = "FreshLoot";

    // 100% шанс дропу 1 серця з мобів/тварин (за потреби підправ умову під себе)
    @SubscribeEvent
    public void onLivingDrops(LivingDropsEvent event) {
        if (event.entityLiving.worldObj.isRemote) {
            return;
        }

        if (event.entityLiving instanceof IMob || event.entityLiving instanceof EntityAnimal) {
            ItemStack heartStack = new ItemStack(NewBeta.itemHeart, 1); // Перевір назву поля предмета у NewBeta
            NBTTagCompound tag = new NBTTagCompound();
            tag.setBoolean(TAG_FRESH_LOOT, true);
            heartStack.setTagCompound(tag);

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

        // Одразу позначаємо, що серце вже торкалося підбору — повторне підняття після викидання не захілить
        if (tag != null) {
            tag.setBoolean(TAG_FRESH_LOOT, false);
        }

        EntityPlayer player = event.entityPlayer;
        if (isFreshLoot && player.getHealth() < player.getMaxHealth()) {
            if (!player.worldObj.isRemote) {
                player.heal(ItemHeart.HEAL_AMOUNT);
            }
            player.worldObj.playSoundAtEntity(player, "random.pop", 0.5F, 1.0F);

            // Знищуємо предмет і скасовуємо додавання в інвентар (працює і при повному інвентарі)
            stack.stackSize = 0;
            event.item.setDead();
            event.setCanceled(true);
        }
    }
}
