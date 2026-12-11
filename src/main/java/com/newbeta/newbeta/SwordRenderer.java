package com.newbeta.newbeta;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;

@SideOnly(Side.CLIENT)
public class SwordAnim {

    private static final long DURATION_MS = 500L;

    // Як рухається меч:
    // 0 = півоберт 180° і різке повернення (як було)
    // 1 = півоберт туди й назад (ручка не лишається вгорі)
    // 2 = повний оберт 360° (закінчується в звичайній позі)
    private static final int SHAPE = 2;

    private static long startMs = -1L;

    public static void start() {
        startMs = Minecraft.getSystemTime();
    }

    public static boolean isActive() {
        return startMs >= 0L && Minecraft.getSystemTime() - startMs < DURATION_MS;
    }

    private static float smooth(float t) {
        return t * t * (3.0F - 2.0F * t);
    }

    public static float angle() {
        if (!isActive()) return 0.0F;
        float t = (Minecraft.getSystemTime() - startMs) / (float) DURATION_MS;

        switch (SHAPE) {
            case 0:
                return 180.0F * smooth(t);
            case 1:
                float u = t < 0.5F ? t * 2.0F : (1.0F - t) * 2.0F;
                return 180.0F * smooth(u);
            default:
                return 360.0F * smooth(t);
        }
    }
}
