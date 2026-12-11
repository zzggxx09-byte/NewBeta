package com.newbeta.newbeta;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;

@SideOnly(Side.CLIENT)
public class SwordAnim {

    // Тривалість анімації третьої особи
    private static final long DURATION_MS = 500L;

    // Окрема тривалість першої особи
    private static final long FIRST_PERSON_DURATION_MS = 700L;

    private static long startMs = -1L;

    public static void start() {
        startMs = Minecraft.getSystemTime();

        // Звук удару мечем
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null && mc.theWorld != null) {
            float pitch = 0.95F + mc.theWorld.rand.nextFloat() * 0.10F;
            mc.theWorld.playSound(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ,
                    "newbeta:sword_slash", 1.0F, pitch, false);
        }
    }

    // Третя особа — без змін
    public static boolean isActive() {
        return startMs >= 0L &&
                Minecraft.getSystemTime() - startMs < DURATION_MS;
    }

    public static float progress() {
        if (!isActive()) return 0.0F;

        float t = (Minecraft.getSystemTime() - startMs)
                / (float) DURATION_MS;

        return Math.min(1.0F, Math.max(0.0F, t));
    }

    // Перша особа
    public static boolean isFirstPersonActive() {
        return startMs >= 0L &&
                Minecraft.getSystemTime() - startMs
                        < FIRST_PERSON_DURATION_MS;
    }

    public static float firstPersonProgress() {
        if (!isFirstPersonActive()) return 0.0F;

        float t = (Minecraft.getSystemTime() - startMs)
                / (float) FIRST_PERSON_DURATION_MS;

        return Math.min(1.0F, Math.max(0.0F, t));
    }

    private static float smooth(float t) {
        t = Math.min(1.0F, Math.max(0.0F, t));
        return t * t * (3.0F - 2.0F * t);
    }

    public static float angle() {
        if (!isActive()) return 0.0F;

        return 360.0F * smooth(progress());
    }
}
