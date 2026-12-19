package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.ai.EntityAITempt;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemSeeds;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.player.EntityInteractEvent;

// Свині й кури приваблюються і розмножуються колоском пшениці (Wheat)
public class AnimalFeedHandler {

    // Приваблювання: замість моркви / насіння вони йдуть за пшеницею
    @SubscribeEvent
    public void onJoin(EntityJoinWorldEvent event) {
        if (event.world.isRemote) return;
        if (!(event.entity instanceof EntityPig || event.entity instanceof EntityChicken)) return;

        EntityCreature animal = (EntityCreature) event.entity;

        List<EntityAIBase> toRemove = new ArrayList<EntityAIBase>();
        for (Object o : animal.tasks.taskEntries) {
            EntityAITasks.EntityAITaskEntry entry = (EntityAITasks.EntityAITaskEntry) o;
            if (entry.action instanceof EntityAITempt) {
                toRemove.add(entry.action);
            }
        }
        for (EntityAIBase ai : toRemove) {
            animal.tasks.removeTask(ai);
        }

        if (animal instanceof EntityPig) {
            animal.tasks.addTask(4, new EntityAITempt(animal, 1.2D, Items.wheat, false));
        } else {
            animal.tasks.addTask(3, new EntityAITempt(animal, 1.0D, Items.wheat, false));
        }
    }

    // Годування: пшениця запускає розмноження, стара їжа вимкнена
    @SubscribeEvent
    public void onInteract(EntityInteractEvent event) {
        boolean pig = event.target instanceof EntityPig;
        boolean chicken = event.target instanceof EntityChicken;
        if (!pig && !chicken) return;

        EntityPlayer player = event.entityPlayer;
        ItemStack held = player.getCurrentEquippedItem();
        if (held == null) return;

        boolean oldFood = pig
                ? held.getItem() == Items.carrot
                : held.getItem() instanceof ItemSeeds;
        if (oldFood) {
            event.setCanceled(true);
            return;
        }
        if (held.getItem() != Items.wheat) return;

        event.setCanceled(true);
        if (player.worldObj.isRemote) return;

        EntityAnimal animal = (EntityAnimal) event.target;
        int age = animal.getGrowingAge();

        if (age == 0 && !animal.isInLove()) {
            animal.func_146082_f(player); // режим кохання
            consume(player, held);
        } else if (animal.isChild()) {
            // Малюка пшениця прискорює ріст, як у ванілі
            int grow = (int) ((float) (-age / 20) * 0.1F);
            animal.setGrowingAge(Math.min(0, age + grow * 20));
            consume(player, held);
        }
    }

    private void consume(EntityPlayer player, ItemStack held) {
        if (player.capabilities.isCreativeMode) return;
        held.stackSize--;
        if (held.stackSize <= 0) {
            player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
        }
    }
}
