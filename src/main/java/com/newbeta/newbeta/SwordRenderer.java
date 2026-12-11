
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
        return type == ItemRenderType.EQUIPPED
                || type == ItemRenderType.EQUIPPED_FIRST_PERSON;
    }

    @Override
    public boolean shouldUseRenderHelper(
            ItemRenderType type,
            ItemStack item,
            ItemRendererHelper helper) {
        return false;
    }

    @Override
    public void renderItem(
            ItemRenderType type,
            ItemStack stack,
            Object... data) {

        IIcon icon = stack.getIconIndex();

        if (icon == null) {
            return;
        }

        GL11.glPushMatrix();
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);

        if (type == ItemRenderType.EQUIPPED_FIRST_PERSON
                && SwordAnim.isFirstPersonActive()) {

            float p = SwordAnim.firstPersonProgress();

            float yaw;
            float roll;
            float x;
            float y;

            // ФАЗА 1: ПІДГОТОВКА
            if (p < 0.22F) {

                float t = smooth(p / 0.22F);

                yaw = lerp(0.0F, -50.0F, t);
                roll = lerp(0.0F, 9.0F, t);

                x = lerp(0.0F, 0.12F, t);
                y = lerp(0.0F, -0.015F, t);

            }

            // ФАЗА 2: ШИРОКИЙ ГОРИЗОНТАЛЬНИЙ УДАР
            else if (p < 0.72F) {

                float t = smooth((p - 0.22F) / 0.50F);

                yaw = lerp(-50.0F, 65.0F, t);
                roll = lerp(9.0F, -5.0F, t);

                x = lerp(0.12F, -0.10F, t);
                y = lerp(-0.015F, 0.025F, t);

            }

            // ФАЗА 3: ПОВЕРНЕННЯ
            else {

                float t = smooth((p - 0.72F) / 0.28F);

                yaw = lerp(65.0F, 0.0F, t);
                roll = lerp(-5.0F, 0.0F, t);

                x = lerp(-0.10F, 0.0F, t);
                y = lerp(0.025F, 0.0F, t);
            }

            // Застосування руху
            GL11.glTranslatef(x, y, 0.0F);

            // Основний горизонтальний поворот
            GL11.glRotatef(yaw, 0.0F, 1.0F, 0.0F);

            // Невеликий нахил меча
            GL11.glRotatef(roll, 0.0F, 0.0F, 1.0F);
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

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }
}
