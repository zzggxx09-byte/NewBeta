package com.newbeta.newbeta;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;

@SideOnly(Side.CLIENT)
public class SwordAnim {

    private static final long DURATION_MS = 500L;              // 3 особа
    private static final long FIRST_PERSON_DURATION_MS = 700L; // 1 особа
    private static final long SOUND_DELAY_MS = 230L;           // затримка звуку

    private static long startMs = -1L;
    private static boolean soundPlayed = true;

    public static void start() {
        startMs = Minecraft.getSystemTime();
        soundPlayed = false;
    }

    // Викликається кожен кадр із SwordClient
    public static void updateSound() {
        if (soundPlayed
                || Minecraft.getSystemTime() - startMs < SOUND_DELAY_MS) return;
        soundPlayed = true;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null && mc.theWorld != null) {
            float pitch = 0.95F + mc.theWorld.rand.nextFloat() * 0.10F;
            mc.theWorld.playSound(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ,
                    "newbeta:sword_slash", 1.0F, pitch, false);
        }
    }

    public static boolean isActive() {
        return startMs >= 0L
                && Minecraft.getSystemTime() - startMs < DURATION_MS;
    }

    public static float progress() {
        if (!isActive()) return 0.0F;
        float t = (Minecraft.getSystemTime() - startMs) / (float) DURATION_MS;
        return Math.min(1.0F, Math.max(0.0F, t));
    }

    public static boolean isFirstPersonActive() {
        return startMs >= 0L
                && Minecraft.getSystemTime() - startMs < FIRST_PERSON_DURATION_MS;
    }

    public static float firstPersonProgress() {
        if (!isFirstPersonActive()) return 0.0F;
        float t = (Minecraft.getSystemTime() - startMs)
                / (float) FIRST_PERSON_DURATION_MS;
        return Math.min(1.0F, Math.max(0.0F, t));
    }

    public static float angle() {
        if (!isActive()) return 0.0F;
        float t = progress();
        return 360.0F * t * t * (3.0F - 2.0F * t);
    }
}
