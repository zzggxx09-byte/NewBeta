package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class SwordCrosshair {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation("newbeta", "textures/gui/sword_crosshair.png");

    private static final int SIZE = 16;              // розмір на екрані
    private static final double SWORD_REACH = 2.0D;  // як у SwordCooldown

    @SubscribeEvent
    public void onCrosshair(RenderGameOverlayEvent.Pre event) {
        if (event.type != RenderGameOverlayEvent.ElementType.CROSSHAIRS) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (!canHit(mc)) return;

        event.setCanceled(true); // ховаємо звичайний приціл

        int x = (event.resolution.getScaledWidth() - SIZE) / 2;
        int y = (event.resolution.getScaledHeight() - SIZE) / 2;

        mc.getTextureManager().bindTexture(TEXTURE);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        Gui.func_146110_a(x, y, 0.0F, 0.0F, SIZE, SIZE, SIZE, SIZE);
        GL11.glDisable(GL11.GL_BLEND);

        // повертаємо стандартну текстуру для решти HUD
        mc.getTextureManager().bindTexture(Gui.icons);
    }

    private static boolean canHit(Minecraft mc) {
        EntityPlayer player = mc.thePlayer;
        if (player == null) return false;

        ItemStack held = player.getCurrentEquippedItem();
        if (held == null || !(held.getItem() instanceof ItemSword)) return false;
        if (SwordCooldown.onCooldown(player)) return false;

        MovingObjectPosition hit = mc.objectMouseOver;
        if (hit == null
                || hit.typeOfHit != MovingObjectPosition.MovingObjectType.ENTITY) {
            return false;
        }

        Entity target = hit.entityHit;
        if (!(target instanceof EntityLivingBase) || !target.isEntityAlive()) {
            return false;
        }

        double eyeY = player.boundingBox.minY + 1.62D;
        AxisAlignedBB box = target.boundingBox;
        double dx = player.posX - Math.max(box.minX, Math.min(player.posX, box.maxX));
        double dy = eyeY - Math.max(box.minY, Math.min(eyeY, box.maxY));
        double dz = player.posZ - Math.max(box.minZ, Math.min(player.posZ, box.maxZ));

        return dx * dx + dy * dy + dz * dz <= SWORD_REACH * SWORD_REACH;
    }
}
