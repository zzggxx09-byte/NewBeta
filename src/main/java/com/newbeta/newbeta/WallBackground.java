package com.newbeta.newbeta;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import cpw.mods.fml.relauncher.ReflectionHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class WallBackground {

    private static final int TILE = 32;       // розмір блока на екрані
    private static final long SPEED = 4000L;  // мс на один блок, більше = повільніше

    private static ResourceLocation texture;

    // Стіни: assets/newbeta/textures/gui/walls/1.png, 2.png, 3.png ...
    private static ResourceLocation pick(Minecraft mc) {
        List<ResourceLocation> walls = new ArrayList<ResourceLocation>();

        for (int i = 1; ; i++) {
            ResourceLocation wall = new ResourceLocation(
                    NewBeta.MODID, "textures/gui/walls/" + i + ".png");
            try {
                mc.getResourceManager().getResource(wall).getInputStream().close();
                walls.add(wall);
            } catch (IOException e) {
                break; // файли закінчилися
            }
        }

        if (walls.isEmpty()) {
            return new ResourceLocation("textures/blocks/cobblestone.png");
        }
        return walls.get(new Random().nextInt(walls.size()));
    }

    // Замінює земляний фон у всіх меню, списках і на екрані завантаження
    private static void applyToMenus(ResourceLocation wall) {
        try {
            Field field = ReflectionHelper.findField(
                    Gui.class, "optionsBackground", "field_110325_k");

            Field modifiers = Field.class.getDeclaredField("modifiers");
            modifiers.setAccessible(true);
            modifiers.setInt(field, field.getModifiers() & ~Modifier.FINAL);

            field.set(null, wall);
        } catch (Exception e) {
            NewBeta.LOGGER.error("NewBeta: не вдалося замінити фон меню.", e);
        }
    }

    public static void draw(Minecraft mc, int width, int height) {
        if (texture == null) {
            texture = pick(mc);
            applyToMenus(texture);
        }

        mc.getTextureManager().bindTexture(texture);
        GL11.glColor4f(1F, 1F, 1F, 1F);

        double offset = (Minecraft.getSystemTime() % SPEED) / (double) SPEED * TILE;

        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        for (int x = 0; x < width; x += TILE) {
            for (double y = offset - TILE; y < height; y += TILE) {
                t.addVertexWithUV(x, y + TILE, 0, 0, 1);
                t.addVertexWithUV(x + TILE, y + TILE, 0, 1, 1);
                t.addVertexWithUV(x + TILE, y, 0, 1, 0);
                t.addVertexWithUV(x, y, 0, 0, 0);
            }
        }
        t.draw();
    }
}
