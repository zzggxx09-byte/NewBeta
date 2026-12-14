package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.ForgeHooks;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class ClientHandler extends Gui {

    private static final float SCALE = 1.15F; // розмір іконок
    private static final int PER_ROW = 4;    // сердець у ряду
    private static final int BUBBLES = 4;    // кількість бульбашок

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Pre event) {
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer player = mc.thePlayer;
        if (player == null) return;

        int width = event.resolution.getScaledWidth();
        int height = event.resolution.getScaledHeight();

        float scale = SCALE;
        int size = Math.round(9 * scale);
        int left = width / 2 - 91;                          // лівий край хотбара
        int right = width / 2 + 91 - Math.round(33 * scale); // правий край (4 іконки)
        int y = height - 22 - 2 - size; // одразу над хотбаром

        switch (event.type) {
            case FOOD:
            case EXPERIENCE:
                event.setCanceled(true);
                break;
            case HEALTH:
                event.setCanceled(true);
                drawHearts(mc, player, left, y, scale);
                break;
            case ARMOR:
                event.setCanceled(true);
                drawArmor(mc, player, right, y, scale);
                break;
            case AIR:
                event.setCanceled(true);
                if (player.isInsideOfMaterial(Material.water)) {
                    int rows = heartRows(player);
                    drawAir(mc, player, left, y - rows * (size + 1) - 1, scale);
                }
                break;
            default:
                break;
        }
    }

    private int heartCount(EntityPlayer player) {
        return MathHelper.ceiling_float_int(player.getMaxHealth() / 2.0F)
                + MathHelper.ceiling_float_int(player.getAbsorptionAmount() / 2.0F);
    }

    private int heartRows(EntityPlayer player) {
        return (heartCount(player) + PER_ROW - 1) / PER_ROW;
    }

    private void begin(Minecraft mc, int x, int y, float scale) {
        mc.getTextureManager().bindTexture(Gui.icons);
        GL11.glPushMatrix();
        GL11.glTranslatef(x, y, 0.0F);
        GL11.glScalef(scale, scale, 1.0F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
    }

    private void end() {
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glPopMatrix();
    }

    private void drawHearts(Minecraft mc, EntityPlayer player,
                            int x, int y, float scale) {
        int health = MathHelper.ceiling_float_int(player.getHealth());
        int healthHearts = MathHelper.ceiling_float_int(player.getMaxHealth() / 2.0F);
        int absorb = MathHelper.ceiling_float_int(player.getAbsorptionAmount());
        int total = heartCount(player);

        boolean flash = player.hurtResistantTime >= 10
                && player.hurtResistantTime / 3 % 2 == 1;
        int v = mc.theWorld.getWorldInfo().isHardcoreModeEnabled() ? 45 : 0;

        int u = 52;                                           // звичайні
        if (player.isPotionActive(Potion.poison)) u = 88;     // отрута
        else if (player.isPotionActive(Potion.wither)) u = 124;

        begin(mc, x, y, scale);
        for (int i = 0; i < total; i++) {
            int hx = (i % PER_ROW) * 8;
            int hy = -(i / PER_ROW) * 10;

            // мало здоров'я: серця тремтять
            if (health <= 4) {
                hy += (player.ticksExisted / 2 + i * 3) % 2;
            }

            drawTexturedModalRect(hx, hy, flash ? 25 : 16, v, 9, 9);

            if (i < healthHearts) {
                if (i * 2 + 1 < health) {
                    drawTexturedModalRect(hx, hy, u, v, 9, 9);
                } else if (i * 2 + 1 == health) {
                    drawTexturedModalRect(hx, hy, u + 9, v, 9, 9);
                }
            } else {
                int a = (i - healthHearts) * 2 + 1;
                if (a < absorb) {
                    drawTexturedModalRect(hx, hy, 160, v, 9, 9);
                } else if (a == absorb) {
                    drawTexturedModalRect(hx, hy, 169, v, 9, 9);
                }
            }
        }
        end();
    }

    private void drawArmor(Minecraft mc, EntityPlayer player,
                           int x, int y, float scale) {
        int armor = ForgeHooks.getTotalArmorValue(player);
        if (armor <= 0) return;

        // Тільки для показу: 20 ванільних очок = 8 наших (4 іконки)
        armor = Math.max(1, Math.min(8, Math.round(armor * 8 / 20.0F)));

        begin(mc, x, y, scale);
        for (int i = 0; i < 4; i++) {
            int u = i * 2 + 1 < armor ? 34 : (i * 2 + 1 == armor ? 25 : 16);
            drawTexturedModalRect(i * 8, 0, u, 9, 9, 9);
        }
        end();
    }

    private void drawAir(Minecraft mc, EntityPlayer player,
                         int x, int y, float scale) {
        int air = player.getAir();
        int full = MathHelper.ceiling_double_int((air - 2) * (double) BUBBLES / 300.0D);
        int all = MathHelper.ceiling_double_int(air * (double) BUBBLES / 300.0D);

        begin(mc, x, y, scale);
        for (int i = 0; i < all; i++) {
            drawTexturedModalRect(i * 8, 0, i < full ? 16 : 25, 18, 9, 9);
        }
        end();
    }
}
