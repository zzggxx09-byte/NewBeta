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

        // Чисто біля гравця (старт відсунутий), але глибше й щільніше за ваніль у глибину
        GL11.glFogi(GL11.GL_FOG_MODE, GL11.GL_LINEAR);
        GL11.glFogf(GL11.GL_FOG_START, farPlane * 0.52F);
        GL11.glFogf(GL11.GL_FOG_END, farPlane * 0.92F);
    }

    @SubscribeEvent
    public void onFogColors(EntityViewRenderEvent.FogColors event) {
        if (event.block.getMaterial().isLiquid()) {
            return;
        }

        // Легка глибина без "димної" сірості й без затемнення в кашу
        event.red *= 0.93F;
        event.green *= 0.95F;
        event.blue *= 1.00F;
    }
}
