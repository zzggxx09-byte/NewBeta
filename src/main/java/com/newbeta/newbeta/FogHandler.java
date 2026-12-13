package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import org.lwjgl.opengl.GL11;

public class FogHandler {

    @SubscribeEvent
    public void onRenderFog(EntityViewRenderEvent.RenderFogEvent event) {
        if (event.block.getMaterial().isLiquid()) {
            return;
        }

        float farPlane = event.farPlaneDistance;

        // Лінійний режим без "димної" експоненти; старт не впритул, але раніше за дефолтні ~0.75
        GL11.glFogi(GL11.GL_FOG_MODE, GL11.GL_LINEAR);
        GL11.glFogf(GL11.GL_FOG_START, farPlane * 0.45F);
        GL11.glFogf(GL11.GL_FOG_END, farPlane * 0.90F);
    }
}
