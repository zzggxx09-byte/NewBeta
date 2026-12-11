package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;

public class ZombieHandler {

    @SubscribeEvent
    public void onEntityJoin(EntityJoinWorldEvent event) {
        if (event.world.isRemote) return;
        if (!(event.entity instanceof EntityZombie)) return;

        EntityZombie zombie = (EntityZombie) event.entity;

        // Прибираємо ванільні атаки (по гравцю й по жителю)
        List<EntityAIBase> toRemove = new ArrayList<EntityAIBase>();
        for (Object o : zombie.tasks.taskEntries) {
            EntityAITasks.EntityAITaskEntry entry = (EntityAITasks.EntityAITaskEntry) o;
            if (entry.action instanceof EntityAIAttackOnCollide) {
                toRemove.add(entry.action);
            }
        }
        for (EntityAIBase ai : toRemove) {
            zombie.tasks.removeTask(ai);
        }

        // Ставимо свою атаку із замахом
        zombie.tasks.addTask(2, new EntityAIWindupAttack(zombie, 1.0D));
    }
}
