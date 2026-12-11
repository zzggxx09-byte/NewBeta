package com.newbeta.newbeta;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;

@SideOnly(Side.CLIENT)
public class SwordAnim {

    private static final long DURATION_MS = 500L;
    private static long startMs = -1L;

    public static void start() {
        startMs = Minecraft.getSystemTime();
    }

    public static boolean isActive() {
        return startMs >= 0L && Minecraft.getSystemTime() - startMs < DURATION_MS;
    }

    // Кут від 0 до 180 градусів
    public static float angle() {
        if (!isActive()) return 0.0F;
        float t = (Minecraft.getSystemTime() - startMs) / (float) DURATION_MS;
        t = t * t * (3.0F - 2.0F * t);
        return 180.0F * t;
    }
}
