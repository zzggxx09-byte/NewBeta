package com.newbeta.newbeta;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

@SideOnly(Side.CLIENT)
public class SwordRenderer implements IItemRenderer {

    // Тип півобороту (змінюйте це число):
    // 0 = навколо клинка (як було, меч "встає" перед обличчям)
    // 1 = в площині меча (як стрілка годинника)
    // 2 = перекидання вперед-назад
    // 3 = поворот навколо вертикалі
    private static final int MODE = 1;

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        // Підміняємо відображення тільки поки триває анімація удару
        return SwordAnim.isActive()
                && (type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON);
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        return false;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
        EntityLivingBase entity = (EntityLivingBase) data[1];
        float angle = (entity == Minecraft.getMinecraft().thePlayer) ? SwordAnim.angle() : 0.0F;

        IIcon icon = stack.getIconIndex();

        // Така сама поза, як у ванільного меча
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glTranslatef(0.0F, -0.3F, 0.0F);
        GL11.glScalef(1.5F, 1.5F, 1.5F);
        GL11.glRotatef(50.0F, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(335.0F, 0.0F, 0.0F, 1.0F);
        GL11.glTranslatef(-0.9375F, -0.0625F, 0.0F);

        // Півоберт навколо центру меча
        float ax = 0.0F;
        float ay = 0.0F;
        float az = 0.0F;
        switch (MODE) {
            case 0:
                ax = 1.0F;
                ay = 1.0F;
                break;
            case 1:
                az = 1.0F;
                break;
            case 2:
                ax = 1.0F;
                break;
            default:
                ay = 1.0F;
                break;
        }

        GL11.glTranslatef(0.5F, 0.5F, -0.03125F);
        GL11.glRotatef(angle, ax, ay, az);
        GL11.glTranslatef(-0.5F, -0.5F, 0.03125F);

        ItemRenderer.renderItemIn2D(Tessellator.instance,
                icon.getMaxU(), icon.getMinV(), icon.getMinU(), icon.getMaxV(),
                icon.getIconWidth(), icon.getIconHeight(), 0.0625F);

        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
    }
}
