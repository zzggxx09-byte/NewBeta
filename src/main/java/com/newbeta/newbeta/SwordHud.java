package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import org.lwjgl.opengl.GL11;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

@SideOnly(Side.CLIENT)
public class SwordHud {

    private static final int FRAMES = 1;       // кадрів у текстурі (в ряд зліва направо)
    private static final float HEIGHT = 0.60F; // висота меча: частка висоти екрана
    private static final float POS_X = 0.70F;  // центр по ширині: 0 = зліва, 1 = справа
    private static final int OFFSET_Y = 0;     // більше = нижче

    // ширина і висота кожної текстури; {0, 0} = файлу немає
    private final Map<ResourceLocation, int[]> sizes = new HashMap<ResourceLocation, int[]>();

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Pre event) {
        if (event.type != RenderGameOverlayEvent.ElementType.HOTBAR) return;

        Minecraft mc = Minecraft.getMinecraft();
        EntityClientPlayerMP player = mc.thePlayer;
        if (player == null || mc.gameSettings.thirdPersonView != 0
                || player.isPlayerSleeping()) return;

        ItemStack stack = player.getHeldItem();
        if (stack == null || !(MinecraftForgeClient.getItemRenderer(
                stack, ItemRenderType.EQUIPPED_FIRST_PERSON) instanceof SwordRenderer)) return;

        // Своя текстура для меча, інакше спільна sword.png
        String name = Item.itemRegistry.getNameForObject(stack.getItem());
        name = name.substring(name.indexOf(':') + 1);
        ResourceLocation texture = new ResourceLocation("newbeta", "textures/weapons/" + name + ".png");
        int[] size = getSize(mc, texture);
        if (size[0] == 0) {
            texture = new ResourceLocation("newbeta", "textures/weapons/sword.png");
            size = getSize(mc, texture);
            if (size[0] == 0) return;
        }

        float screenW = event.resolution.getScaledWidth();
        float screenH = event.resolution.getScaledHeight();
        float h = screenH * HEIGHT;
        float w = h * (size[0] / (float) FRAMES) / size[1];
        float x = screenW * POS_X - w / 2.0F;
        float y = screenH - h + OFFSET_Y;

        int frame = SwordAnim.getFrame(FRAMES);
        double u0 = frame / (double) FRAMES;
        double u1 = (frame + 1) / (double) FRAMES;
        float light = getLight(mc.theWorld, player);

        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glColor4f(light, light, light, 1.0F);
        mc.getTextureManager().bindTexture(texture);

        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        t.addVertexWithUV(x, y + h, -90.0D, u0, 1.0D);
        t.addVertexWithUV(x + w, y + h, -90.0D, u1, 1.0D);
        t.addVertexWithUV(x + w, y, -90.0D, u1, 0.0D);
        t.addVertexWithUV(x, y, -90.0D, u0, 0.0D);
        t.draw();

        GL11.glPopAttrib();
    }

    private int[] getSize(Minecraft mc, ResourceLocation texture) {
        int[] size = sizes.get(texture);
        if (size != null) return size;

        size = new int[]{0, 0};
        try {
            InputStream in = mc.getResourceManager().getResource(texture).getInputStream();
            try {
                BufferedImage image = ImageIO.read(in);
                size = new int[]{image.getWidth(), image.getHeight()};
            } finally {
                in.close();
            }
        } catch (Exception ignored) {
            // текстури ще немає
        }
        sizes.put(texture, size);
        return size;
    }

    // Щоб меч темнів у темряві
    private float getLight(World world, EntityClientPlayerMP player) {
        int value = world.getLightBrightnessForSkyBlocks(
                MathHelper.floor_double(player.posX),
                MathHelper.floor_double(player.posY),
                MathHelper.floor_double(player.posZ), 0);
        float sky = world.provider.lightBrightnessTable[(value >> 20) & 15];
        float block = world.provider.lightBrightnessTable[(value >> 4) & 15];
        return Math.max(0.1F, Math.max(block, sky * world.getSunBrightness(1.0F)));
    }
}
