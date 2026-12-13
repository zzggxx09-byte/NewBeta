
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

        GL11.glFogi(GL11.GL_FOG_MODE, GL11.GL_LINEAR);

        // Minecraft 1.6.4 style fog
        GL11.glFogf(GL11.GL_FOG_START, far * 0.25F);
        GL11.glFogf(GL11.GL_FOG_END, far);
    }

    @SubscribeEvent
    public void onFogColors(EntityViewRenderEvent.FogColors event) {

        if (event.block.getMaterial().isLiquid()) {
            return;
        }

        // Preserve vanilla sky and biome fog colors.
    }
}
