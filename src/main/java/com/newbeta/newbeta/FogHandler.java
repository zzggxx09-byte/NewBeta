package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.potion.Potion;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import org.lwjgl.opengl.GL11;

public class FogHandler {

    @SubscribeEvent
    public void onFogDensity(EntityViewRenderEvent.FogDensity event) {
        if (event.block.getMaterial().isLiquid() || event.entity.isPotionActive(Potion.blindness)) {
            return;
        }

        event.density = 0.035F;
        event.setCanceled(true);
    }

    @SubscribeEvent
    public void onRenderFog(EntityViewRenderEvent.RenderFogEvent event) {
        if (event.block.getMaterial().isLiquid()) {
            return;
        }

        float farPlane = event.farPlaneDistance;
        GL11.glFogf(GL11.GL_FOG_START, farPlane * 0.25F);
        GL11.glFogf(GL11.GL_FOG_END, farPlane * 0.95F);
    }

    @SubscribeEvent
    public void onFogColors(EntityViewRenderEvent.FogColors event) {
        event.red *= 0.85F;
        event.green *= 0.88F;
        event.blue *= 0.95F;
    }
}
