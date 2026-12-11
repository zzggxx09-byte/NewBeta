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

    // Параметри протяжного горизонтального удару від 1-ї особи
    private static final float SLASH_WIDTH_X = -0.72F;   // довжина горизонтального проходу вліво
    private static final float SLASH_HEIGHT_Y = 0.03F;   // мінімальний зсув по вертикалі, щоб не було вертикального «рубання»
    private static final float SLASH_FORWARD_Z = -0.22F; // винос уперед під час розрізу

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
        float[] angles = evalAngles(p);

        event.renderer.modelBipedMain.bipedRightArm.rotateAngleX = angles[0];
        event.renderer.modelBipedMain.bipedRightArm.rotateAngleY = angles[1];
        event.renderer.modelBipedMain.bipedRightArm.rotateAngleZ = angles[2];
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
        float[] angles = evalAngles(p);

        // Протяжна крива: довша фаза самого розрізу і плавне повернення
        float slashWave = getSlashWave(p);

        // Горизонтальний розворот по Y, легкий нахил леза та приглушений X, щоб удар не «пірнав» вертикально
        float degX = (float) Math.toDegrees(angles[0]) * 0.15F;
        float degY = -(float) Math.toDegrees(angles[1]) * 1.85F - 38.0F * slashWave;
        float degZ = 22.0F * slashWave;

        GL11.glTranslatef(
                SLASH_WIDTH_X * slashWave,
                SLASH_HEIGHT_Y * slashWave,
                SLASH_FORWARD_Z * slashWave
        );
        GL11.glRotatef(degX * slashWave, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(degY * slashWave, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(degZ * slashWave, 0.0F, 0.0F, 1.0F);
    }

    private static float getSlashWave(float p) {
        // 0.0..0.60: протяжний ріжучий рух (0 -> 1)
        // 0.60..1.0: плавне повернення назад (1 -> 0)
        if (p < 0.60F) {
            return smooth(p / 0.60F);
        } else {
            return 1.0F - smooth((p - 0.60F) / 0.40F);
        }
    }

    private static float[] evalAngles(float p) {
        float rx, ry, rz;

        if (p < 0.25F) {
            float t = smooth(p / 0.25F);
            rx = lerp(0.0F, F2_X, t);
            ry = lerp(0.0F, F2_Y, t);
            rz = lerp(0.0F, F2_Z, t);
        } else if (p < 0.50F) {
            float t = smooth((p - 0.25F) / 0.25F);
            rx = lerp(F2_X, F3_X, t);
            ry = lerp(F2_Y, F3_Y, t);
            rz = lerp(F2_Z, F3_Z, t);
        } else if (p < 0.75F) {
            float t = smooth((p - 0.50F) / 0.25F);
            rx = lerp(F3_X, F2_X, t);
            ry = lerp(F3_Y, F2_Y, t);
            rz = lerp(F3_Z, F2_Z, t);
        } else {
            float t = smooth((p - 0.75F) / 0.25F);
            rx = lerp(F2_X, 0.0F, t);
            ry = lerp(F2_Y, 0.0F, t);
            rz = lerp(F2_Z, 0.0F, t);
        }

        return new float[]{rx, ry, rz};
    }

    private static float smooth(float t) {
        t = Math.min(1.0F, Math.max(0.0F, t));
        return t * t * (3.0F - 2.0F * t);
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }
}
