package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.client.event.RenderLivingEvent;

@SideOnly(Side.CLIENT)
public class ZombieArmsClient {

    private static final float RAISED = 0.8F; // поза піднятих рук

    @SubscribeEvent
    public void onRender(RenderLivingEvent.Pre event) {
        if (!(event.entity instanceof EntityZombie)) return;
        EntityZombie zombie = (EntityZombie) event.entity;

        NBTTagCompound data = zombie.getEntityData();
        long now = Minecraft.getSystemTime();
        long dt = now - data.getLong("NewBetaArmsTime");
        data.setLong("NewBetaArmsTime", now);

        float arms = data.getFloat("NewBetaArms");
        byte state = zombie.getDataWatcher()
                .getWatchableObjectByte(ZombieHandler.ARMS_WATCHER);
        boolean up = state == 1;
        if (!up && arms <= 0.0F) return;

        // підйом 150 мс, удар 60 мс, спокійне опускання 300 мс
        float moveMs = up ? 150.0F : (state == 2 ? 60.0F : 300.0F);
        float step = RAISED * Math.min(dt, 50L) / moveMs;
        arms = up ? Math.min(RAISED, arms + step) : Math.max(0.0F, arms - step);
        data.setFloat("NewBetaArms", arms);

        zombie.swingProgress = arms;
        zombie.prevSwingProgress = arms;
    }
}
