package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import org.lwjgl.opengl.GL11;

public class FogHandler {

    private static final float FOG_START = 0.25F; // менше = туман починається ближче
    private static final float FOG_END = 1.0F;    // менше = туман густіший удалині
    private static final float SKY_END = 0.8F;    // туман неба біля горизонту
    private static final float SKY_TINT = 0.18F;  // більше = туман синіший

    @SubscribeEvent
    public void onRenderFog(EntityViewRenderEvent.RenderFogEvent event) {
        if (event.block.getMaterial().isLiquid()) return;

        // У Незері лишаємо ваніль
        if (event.entity.worldObj.provider.dimensionId != 0) return;

        float far = event.farPlaneDistance;
        GL11.glFogi(GL11.GL_FOG_MODE, GL11.GL_LINEAR);

        if (event.fogMode < 0) {
            // Небо: у 1.6.4 туман тут ішов від самого гравця
            GL11.glFogf(GL11.GL_FOG_START, 0.0F);
            GL11.glFogf(GL11.GL_FOG_END, far * SKY_END);
        } else {
            GL11.glFogf(GL11.GL_FOG_START, far * FOG_START);
            GL11.glFogf(GL11.GL_FOG_END, far * FOG_END);
        }
    }

    // У 1.6.4 туман був ближчий за кольором до неба
    @SubscribeEvent
    public void onFogColors(EntityViewRenderEvent.FogColors event) {
        if (event.block.getMaterial().isLiquid()) return;

        World world = event.entity.worldObj;
        if (world.provider.dimensionId != 0) return;

        float partial = (float) event.renderPartialTicks;
        Vec3 sky = world.getSkyColor(event.entity, partial);
        Vec3 fog = world.getFogColor(partial);

        // Зберігаємо яскравість, щоб у печерах і вночі не світліло
        double base = fog.xCoord + fog.yCoord + fog.zCoord;
        if (base < 0.01D) return;
        float light = (float) Math.min(1.0D,
                (event.red + event.green + event.blue) / base);

        event.red += ((float) sky.xCoord * light - event.red) * SKY_TINT;
        event.green += ((float) sky.yCoord * light - event.green) * SKY_TINT;
        event.blue += ((float) sky.zCoord * light - event.blue) * SKY_TINT;
    }
}
