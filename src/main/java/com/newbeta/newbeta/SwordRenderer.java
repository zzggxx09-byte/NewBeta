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

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return SwordAnim.isActive()
                && (type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON);
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        return false;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
        EntityLivingBase entity = (data != null && data.length > 1 && data[1] instanceof EntityLivingBase)
                ? (EntityLivingBase) data[1] : null;

        float rawAngle = (entity == Minecraft.getMinecraft().thePlayer) ? SwordAnim.angle() : 0.0F;

        // Перетворюємо кут у плавний рух: 0 -> 1 -> 0 (меч змахує і повертається назад)
        float t = Math.max(0.0F, Math.min(1.0F, Math.abs(rawAngle) / 90.0F));
        float swing = (float) Math.sin(t * Math.PI);

        IIcon icon = stack.getIconIndex();

        GL11.glEnable(GL12.GL_RESCALE_NORMAL);

        // Зсув під час удару (можна підкрутити ці числа під себе)
        GL11.glTranslatef(0.18F * swing, -0.14F * swing, 0.08F * swing);

        // Поворот навколо точки ближче до руків'я, щоб не крутився як спінер
        GL11.glTranslatef(0.15F, 0.15F, 0.0F);
        GL11.glRotatef(swing * 75.0F, 0.0F, 0.0F, 1.0F);
        GL11.glRotatef(-swing * 35.0F, 1.0F, 0.0F, 0.0F);
        GL11.glTranslatef(-0.15F, -0.15F, 0.0F);

        ItemRenderer.renderItemIn2D(Tessellator.instance,
                icon.getMaxU(), icon.getMinV(), icon.getMinU(), icon.getMaxV(),
                icon.getIconWidth(), icon.getIconHeight(), 0.0625F);

        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
    }
}
