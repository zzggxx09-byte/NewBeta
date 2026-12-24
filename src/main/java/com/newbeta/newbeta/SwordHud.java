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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@SideOnly(Side.CLIENT)
public class SwordHud {

    // Скільки мілісекунд тримається один кадр (менше = швидше)
    private static final long WALK_MS = 120L;
    private static final long USE_MS = 80L;     // ламання і взаємодія
    private static final long ATTACK_MS = 60L;  // удар по мобу

    private static final float HEIGHT = 1.0F;   // 1.0 = від низу до самого верху
    private static final int OFFSET_X = 0;      // більше = правіше
    private static final int OFFSET_Y = 0;      // більше = нижче

    private long walkStart = -1L;
    private long useStart = -1L;

    // ширина і висота кожної текстури; {0, 0} = файлу немає
    private final Map<ResourceLocation, int[]> sizes = new HashMap<ResourceLocation, int[]>();
    private final Map<String, List<ResourceLocation>> animations =
            new HashMap<String, List<ResourceLocation>>();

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

        // Своя текстура для меча, інакше спільна sword
        String name = Item.itemRegistry.getNameForObject(stack.getItem());
        name = name.substring(name.indexOf(':') + 1);
        if (getSize(mc, location(name))[0] == 0) name = "sword";

        ResourceLocation texture = chooseFrame(mc, player, name);
        int[] size = getSize(mc, texture);
        if (size[0] == 0) return;

        float screenW = event.resolution.getScaledWidth();
        float screenH = event.resolution.getScaledHeight();
        float h = screenH * HEIGHT;
        float w = h * size[0] / size[1];
        float x = screenW - w + OFFSET_X;
        float y = screenH - h + OFFSET_Y;
        float light = getLight(mc.theWorld, player);

        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glColor4f(light, light, light, 1.0F);
        mc.getTextureManager().bindTexture(texture);

        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        t.addVertexWithUV(x, y + h, -90.0D, 0.0D, 1.0D);
        t.addVertexWithUV(x + w, y + h, -90.0D, 1.0D, 1.0D);
        t.addVertexWithUV(x + w, y, -90.0D, 1.0D, 0.0D);
        t.addVertexWithUV(x, y, -90.0D, 0.0D, 0.0D);
        t.draw();

        GL11.glPopAttrib();
    }

    // Пріоритет: удар, потім взаємодія, потім ходьба, потім спокій
    private ResourceLocation chooseFrame(Minecraft mc, EntityClientPlayerMP player, String name) {
        long now = Minecraft.getSystemTime();

        List<ResourceLocation> attack = getFrames(mc, name + "_attack");
        long attackTime = SwordAnim.getElapsed();
        if (attackTime < attack.size() * ATTACK_MS) {
            useStart = -1L;
            return attack.get((int) (attackTime / ATTACK_MS));
        }

        List<ResourceLocation> use = getFrames(mc, name + "_use");
        boolean using = player.isSwingInProgress && !SwordCooldown.onCooldown(player);
        if (using && useStart < 0) useStart = now;
        if (useStart >= 0 && !use.isEmpty()) {
            long time = now - useStart;
            long duration = use.size() * USE_MS;
            // почата анімація догравається до кінця
            if (time < duration || using) {
                return use.get((int) (time % duration / USE_MS));
            }
        }
        if (!using) useStart = -1L;

        List<ResourceLocation> walk = getFrames(mc, name + "_walk");
        double dx = player.posX - player.prevPosX;
        double dz = player.posZ - player.prevPosZ;
        boolean walking = player.onGround && dx * dx + dz * dz > 0.001D;
        if (!walking) {
            walkStart = -1L;
        } else if (!walk.isEmpty()) {
            if (walkStart < 0) walkStart = now;
            return walk.get((int) ((now - walkStart) / WALK_MS % walk.size()));
        }

        return location(name);
    }

    // Шукає файли prefix_1, prefix_2, ... поки вони є
    private List<ResourceLocation> getFrames(Minecraft mc, String prefix) {
        List<ResourceLocation> frames = animations.get(prefix);
        if (frames != null) return frames;

        frames = new ArrayList<ResourceLocation>();
        for (int i = 1; ; i++) {
            ResourceLocation frame = location(prefix + "_" + i);
            if (getSize(mc, frame)[0] == 0) break;
            frames.add(frame);
        }
        animations.put(prefix, frames);
        return frames;
    }

    private ResourceLocation location(String file) {
        return new ResourceLocation("newbeta", "textures/weapons/" + file + ".png");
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
            // такого файлу немає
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
