package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.event.RenderPlayerEvent;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class BackpackBackRenderHandler {

    @SubscribeEvent
    public void onRenderPlayerSpecials(RenderPlayerEvent.Specials.Post event) {
        EntityPlayer player = event.entityPlayer;
        ItemStack stack = findEquippedBackpack(player);
        if (stack == null) return;

        IIcon icon = stack.getIconIndex();
        if (icon == null) return;

        GL11.glPushMatrix();

        // Прив'язка до тулуба гравця (враховує ходьбу і присідання)
        event.renderer.modelBipedMain.bipedBody.postRender(0.0625F);

        // Центруємо 16x16 спрайт по центру спини
        float scale = 0.65F;
        GL11.glTranslatef(0.0F, 0.62F, 0.14F);
        GL11.glScalef(-scale, -scale, scale);
        GL11.glTranslatef(-0.5F, -0.5F, 0.0F);

        Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.locationItemsTexture);
        Tessellator tess = Tessellator.instance;
        ItemRenderer.renderItemIn2D(
                tess,
                icon.getMaxU(),
                icon.getMinV(),
                icon.getMinU(),
                icon.getMaxV(),
                icon.getIconWidth(),
                icon.getIconHeight(),
                0.0625F
        );

        GL11.glPopMatrix();
    }

    private ItemStack findEquippedBackpack(EntityPlayer player) {
        if (player == null) return null;
        ItemStack chest = player.inventory.armorInventory[2];
        if (chest != null && chest.getItem() == ItemBackpack.backpack) {
            return chest;
        }
        return null;
    }
}
