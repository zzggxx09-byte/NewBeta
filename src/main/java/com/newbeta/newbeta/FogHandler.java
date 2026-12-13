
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

        GL11.glFogi(GL11.GL_FOG_MODE, GL11.GL_LINEAR);

        // Стиль туману Minecraft 1.6.4
        GL11.glFogf(GL11.GL_FOG_START, farPlane * 0.35F);
        GL11.glFogf(GL11.GL_FOG_END, farPlane * 0.75F);
    }

    @SubscribeEvent
    public void onFogColors(EntityViewRenderEvent.FogColors event) {

        if (event.block.getMaterial().isLiquid()) {
            return;
        }

        // Не змінюємо оригінальний колір неба та біому
        // Залишаємо природний колір ванільного туману
    }
}
