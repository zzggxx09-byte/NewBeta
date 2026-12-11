package com.newbeta.newbeta;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

@SideOnly(Side.CLIENT)
public class SwordRenderer implements IItemRenderer {

    // 2-й кадр (градуси -> радіани)
    private static final float F2_X = (float) Math.toRadians(-7.1071);
    private static final float F2_Y = (float) Math.toRadians(7.053);
    private static final float F2_Z = (float) Math.toRadians(44.5615);

    // 3-й кадр (градуси -> радіани)
    private static final float F3_X = (float) Math.toRadians(93.6935);
    private static final float F3_Y = (float) Math.toRadians(17.7385);
    private static final float F3_Z = (float) Math.toRadians(76.3326);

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
        EntityLivingBase entity = (data.length > 1 && data[1] instanceof EntityLivingBase)
                ? (EntityLivingBase) data[1]
                : Minecraft.getMinecraft().thePlayer;

        if (entity != null && type == ItemRenderType.EQUIPPED) {
            applyRightArmAngles(entity);
        }

        IIcon icon = stack.getIconIndex();
        if (icon == null) {
            return;
        }

        GL11.glEnable(GL12.GL_RESCALE_NORMAL);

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
    }

    private void applyRightArmAngles(EntityLivingBase entity) {
        Render render = RenderManager.instance.getEntityRenderObject(entity);
        if (!(render instanceof RenderPlayer)) {
            return;
        }

        ModelBiped model = ((RenderPlayer) render).modelBipedMain;
        if (model == null) {
            return;
        }

        float p = getProgress(entity);
        if (p <= 0.0F) {
            return;
        }

        float rx;
        float ry;
        float rz;

        if (p < 0.25F) {
            float t = p / 0.25F;
            rx = lerp(0.0F, F2_X, t);
            ry = lerp(0.0F, F2_Y, t);
            rz = lerp(0.0F, F2_Z, t);
        } else if (p < 0.50F) {
            float t = (p - 0.25F) / 0.25F;
            rx = lerp(F2_X, F3_X, t);
            ry = lerp(F2_Y, F3_Y, t);
            rz = lerp(F2_Z, F3_Z, t);
        } else if (p < 0.75F) {
            float t = (p - 0.50F) / 0.25F;
            rx = lerp(F3_X, F2_X, t);
            ry = lerp(F3_Y, F2_Y, t);
            rz = lerp(F3_Z, F2_Z, t);
        } else {
            float t = (p - 0.75F) / 0.25F;
            rx = lerp(F2_X, 0.0F, t);
            ry = lerp(F2_Y, 0.0F, t);
            rz = lerp(F2_Z, 0.0F, t);
        }

        model.bipedRightArm.rotateAngleX = rx;
        model.bipedRightArm.rotateAngleY = ry;
        model.bipedRightArm.rotateAngleZ = rz;
    }

    private float getProgress(EntityLivingBase entity) {
        float swing = entity.getSwingProgress(1.0F);
        if (swing > 0.0F) {
            return swing;
        }
        float normalized = Math.abs(SwordAnim.angle()) / 90.0F;
        return Math.min(1.0F, Math.max(0.0F, normalized));
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }
}
