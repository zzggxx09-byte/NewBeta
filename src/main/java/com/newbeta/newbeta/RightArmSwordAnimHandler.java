package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RightArmSwordAnimHandler {

    // 2-й кадр (градуси -> радіани)
    private static final float F2_X = (float) Math.toRadians(-7.1071);
    private static final float F2_Y = (float) Math.toRadians(7.053);
    private static final float F2_Z = (float) Math.toRadians(44.5615);

    // 3-й кадр (градуси -> радіани)
    private static final float F3_X = (float) Math.toRadians(93.6935);
    private static final float F3_Y = (float) Math.toRadians(17.7385);
    private static final float F3_Z = (float) Math.toRadians(76.3326);

    // Помножник сили повороту від 1-ї особи (підлаштуй, якщо треба плавніше/різкіше)
    private static final float FIRST_PERSON_SCALE = 0.65F;

    @SubscribeEvent
    public void onRenderPlayerSpecialsPre(RenderPlayerEvent.Specials.Pre event) {
        if (!SwordAnim.isActive()) {
            return;
        }

        EntityPlayer player = event.entityPlayer;
        if (player == null || player.getCurrentEquippedItem() == null) {
            return;
        }

        float p = SwordAnim.progress();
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

        event.renderer.modelBipedMain.bipedRightArm.rotateAngleX = rx;
        event.renderer.modelBipedMain.bipedRightArm.rotateAngleY = ry;
        event.renderer.modelBipedMain.bipedRightArm.rotateAngleZ = rz;
    }

    @SubscribeEvent
    public void onRenderHand(RenderHandEvent event) {
        if (!SwordAnim.isActive()) {
            return;
        }

        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player == null || player.getCurrentEquippedItem() == null) {
            return;
        }

        float p = SwordAnim.progress();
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

        float degX = (float) Math.toDegrees(rx) * FIRST_PERSON_SCALE;
        float degY = (float) Math.toDegrees(ry) * FIRST_PERSON_SCALE;
        float degZ = (float) Math.toDegrees(rz) * FIRST_PERSON_SCALE;

        GL11.glTranslatef(0.35F, -0.25F, -0.4F);
        GL11.glRotatef(degX, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(degY, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(degZ, 0.0F, 0.0F, 1.0F);
        GL11.glTranslatef(-0.35F, 0.25F, 0.4F);
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }
}
