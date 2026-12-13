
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

        float far = event.farPlaneDistance;

        GL11.glFogi(GL11.GL_FOG_MODE, GL11.GL_EXP2);

        // Глибокий, плавний туман
        GL11.glFogf(GL11.GL_FOG_DENSITY, 0.018F);
    }

    @SubscribeEvent
    public void onFogColors(EntityViewRenderEvent.FogColors event) {

        if (event.block.getMaterial().isLiquid()) {
            return;
        }

        // Зберігаємо природний колір неба
    }
}
