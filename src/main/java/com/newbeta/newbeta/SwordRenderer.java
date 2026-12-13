package com.newbeta.newbeta;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

@SideOnly(Side.CLIENT)
public class SwordRenderer implements IItemRenderer {

    // Статична поза під час кулдауну
    private static final float POSE_X = 0.45F;   // більше = правіше
    private static final float POSE_Y = -0.40F;  // більше = вище
    private static final float POSE_Z = -0.75F;  // ближче до 0 = ближче до гравця
    private static final float POSE_YAW = 80.0F; // 90 = строго горизонтально вліво

    // Де рукоять у звичайному стані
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
                && SwordAnim.isPosing(Minecraft.getMinecraft().thePlayer)) {
            applyPose();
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

    private void applyPose() {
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

        // Поза відносно екрана
        GL11.glTranslatef(POSE_X, POSE_Y, POSE_Z);
        GL11.glRotatef(POSE_YAW, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-80.0F, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-21.0F, 1.0F, 0.0F, 0.0F);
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
}
