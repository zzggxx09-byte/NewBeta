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

    // Де рукоять у звичайному стані (x вправо, y вгору, z до гравця)
    private static final float GRIP_X = 0.56F;
    private static final float GRIP_Y = -0.57F;
    private static final float GRIP_Z = -0.70F;

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return type == ItemRenderType.EQUIPPED
                || type == ItemRenderType.EQUIPPED_FIRST_PERSON;
    }

    @Override
    public boolean shouldUseRenderHelper(
            ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        return false;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
        IIcon icon = stack.getIconIndex();
        if (icon == null) return;

        GL11.glPushMatrix();
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);

        if (type == ItemRenderType.EQUIPPED_FIRST_PERSON
                && SwordAnim.isFirstPersonActive()) {
            applySwing(SwordAnim.firstPersonProgress());
        }

        ItemRenderer.renderItemIn2D(
                Tessellator.instance,
                icon.getMaxU(), icon.getMinV(),
                icon.getMinU(), icon.getMaxV(),
                icon.getIconWidth(), icon.getIconHeight(),
                0.0625F);

        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glPopMatrix();
    }

    private void applySwing(float p) {
        float w;    // 0 = звичайна поза, 1 = бойова
        float yaw;  // мінус = лезо вправо, плюс = вліво
        float x;    // положення рукояті

        if (p < 0.22F) {            // замах вправо
            float t = smooth(p / 0.22F);
            w = t;
            yaw = -70.0F;
            x = 0.70F;
        } else if (p < 0.65F) {     // удар справа наліво
            float t = smooth((p - 0.22F) / 0.43F);
            w = 1.0F;
            yaw = lerp(-70.0F, 80.0F, t);
            x = lerp(0.70F, 0.0F, t);
        } else {                    // повернення
            float t = smooth((p - 0.65F) / 0.35F);
            w = 1.0F - t;
            yaw = 80.0F;
            x = 0.0F;
        }

        // Скасовуємо перетворення Forge
        GL11.glTranslatef(0.9375F, 0.0625F, 0.0F);
        GL11.glRotatef(-335.0F, 0.0F, 0.0F, 1.0F);
        GL11.glRotatef(-50.0F, 0.0F, 1.0F, 0.0F);
        GL11.glScalef(1.0F / 1.5F, 1.0F / 1.5F, 1.0F / 1.5F);
        GL11.glTranslatef(0.0F, 0.3F, 0.0F);

        // Скасовуємо ванільні перетворення
        GL11.glScalef(2.5F, 2.5F, 2.5F);
        GL11.glRotatef(-45.0F, 0.0F, 1.0F, 0.0F);
        GL11.glTranslatef(-0.56F, 0.52F, 0.72F);

        // Наш рух відносно екрана
        GL11.glTranslatef(
                lerp(GRIP_X, x, w),
                lerp(GRIP_Y, -0.38F, w),
                lerp(GRIP_Z, -0.75F, w));
        GL11.glRotatef(yaw * w, 0.0F, 1.0F, 0.0F);    // розмах
        GL11.glRotatef(-80.0F * w, 1.0F, 0.0F, 0.0F); // лезо вперед
        GL11.glRotatef(90.0F * w, 0.0F, 1.0F, 0.0F);  // клинок плазом
        GL11.glRotatef(-21.0F * w, 1.0F, 0.0F, 0.0F); // вирівнювання
        GL11.glTranslatef(-GRIP_X, -GRIP_Y, -GRIP_Z);

        // Повертаємо ванільні перетворення
        GL11.glTranslatef(0.56F, -0.52F, -0.72F);
        GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
        GL11.glScalef(0.4F, 0.4F, 0.4F);

        // Повертаємо перетворення Forge
        GL11.glTranslatef(0.0F, -0.3F, 0.0F);
        GL11.glScalef(1.5F, 1.5F, 1.5F);
        GL11.glRotatef(50.0F, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(335.0F, 0.0F, 0.0F, 1.0F);
        GL11.glTranslatef(-0.9375F, -0.0625F, 0.0F);
    }

    private static float smooth(float t) {
        t = Math.min(1.0F, Math.max(0.0F, t));
        return t * t * (3.0F - 2.0F * t);
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }
}
