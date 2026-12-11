package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import com.newbeta.newbeta.ai.CustomCalmPanicAI;


import java.util.Iterator;

public class AnimalAIEventHandler {

    @SubscribeEvent
    public void onEntityJoinWorld(EntityJoinWorldEvent event) {
        if (event.world.isRemote) return; // Працюємо тільки на серверній стороні

        if (event.entity instanceof EntityAnimal) {
            EntityAnimal animal = (EntityAnimal) event.entity;
            int panicPriority = -1;

            // Шукаємо і видаляємо ванільний EntityAIPanic
            Iterator<EntityAITasks.EntityAITaskEntry> iterator = animal.tasks.taskEntries.iterator();
            while (iterator.hasNext()) {
                EntityAITasks.EntityAITaskEntry entry = iterator.next();
                if (entry.action instanceof EntityAIPanic) {
                    panicPriority = entry.priority;
                    iterator.remove();
                    break;
                }
            }

            // Якщо у тварини була паніка, ставимо нашу замість неї з тим самим пріоритетом
            if (panicPriority != -1) {
                animal.tasks.addTask(panicPriority, new CustomCalmPanicAI(animal, 1.35D));
            }
        }
    }
}
