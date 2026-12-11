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
            // Довша фаза горизонтального різу (0.70) і плавне повернення (0.30)
            float t = p < 0.70F ? smooth(p / 0.70F) : (1.0F - smooth((p - 0.70F) / 0.30F));

            // Максимальний горизонтальний зсув по X, легкий винос уперед по Z та майже нульова вертикаль по Y
            GL11.glTranslatef(-1.15F * t, -0.04F * t, -0.22F * t);

            // Широкий горизонтальний розворот по Y і помірний нахил по Z для ріжучої лінії
            GL11.glRotatef(115.0F * t, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-20.0F * t, 0.0F, 0.0F, 1.0F);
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
