package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.entity.EntityLiving;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingEvent;

@SideOnly(Side.CLIENT)
public class StunParticles {

    @SubscribeEvent
    public void onUpdate(LivingEvent.LivingUpdateEvent event) {
        if (!(event.entityLiving instanceof EntityLiving)) return;
        EntityLiving mob = (EntityLiving) event.entityLiving;
        if (!mob.worldObj.isRemote || mob.ticksExisted % 2 != 0) return;
        if (mob.getDataWatcher()
                .getWatchableObjectByte(StunHandler.STUN_WATCHER) != 1) return;

        // Три зірочки по колу над головою
        for (int i = 0; i < 3; i++) {
            double a = mob.ticksExisted * 0.25D + i * Math.PI * 2.0D / 3.0D;
            double r = mob.width * 0.7D;
            Minecraft.getMinecraft().effectRenderer.addEffect(new Star(mob.worldObj,
                    mob.posX + Math.cos(a) * r,
                    mob.boundingBox.maxY + 0.2D,
                    mob.posZ + Math.sin(a) * r));
        }
    }

    private static class Star extends EntityFX {

        Star(World world, double x, double y, double z) {
            super(world, x, y, z);
            motionX = motionY = motionZ = 0.0D;
            particleMaxAge = 6;
            particleScale = 1.2F;
            noClip = true;
            setRBGColorF(1.0F, 0.85F, 0.1F);
            setParticleTextureIndex(65);
        }

        @Override
        public void onUpdate() {
            prevPosX = posX;
            prevPosY = posY;
            prevPosZ = posZ;
            if (particleAge++ >= particleMaxAge) setDead();
        }
    }
}
