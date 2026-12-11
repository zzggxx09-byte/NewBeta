package com.newbeta.newbeta;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

@SideOnly(Side.CLIENT)
public class SwordRenderer implements IItemRenderer {

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        return false;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
        IIcon icon = stack.getIconIndex();
        if (icon == null) {
            return;
        }

        GL11.glPushMatrix();
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);

        if (type == ItemRenderType.EQUIPPED_FIRST_PERSON && SwordAnim.isActive()) {
            float p = SwordAnim.progress();
            float t = p < 0.6F ? smooth(p / 0.6F) : (1.0F - smooth((p - 0.6F) / 0.4F));

            // М'який зсув у кадрі без уколу вгору за екран
            GL11.glTranslatef(-0.18F * t, -0.06F * t, 0.05F * t);

            // Від'ємний Z опускає/горизонталізує замість удару в небо, Y веде вбік
            GL11.glRotatef(-35.0F * t, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(30.0F * t, 0.0F, 1.0F, 0.0F);
        }

        ItemRenderer.renderItemIn2D(
                Tessellator.instance,
                icon.getMaxU(),
                icon.getMinV(),
                icon.getMinU(),
                icon.getMaxV(),
                icon.getIconWidth(),
                icon.getIconHeight(),
                0.0625F
        );

        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glPopMatrix();
    }

    private static float smooth(float t) {
        t = Math.min(1.0F, Math.max(0.0F, t));
        return t * t * (3.0F - 2.0F * t);
    }
}
