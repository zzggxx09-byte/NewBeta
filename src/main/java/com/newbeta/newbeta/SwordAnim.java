package com.newbeta.newbeta;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;

@SideOnly(Side.CLIENT)
public class SwordAnim {

    private static final long SWING_MS = 300L;
    private static final long SOUND_DELAY_MS = 0L;   // без затримки

    private static long startMs = -1L;
    private static boolean soundPlayed = true;

    public static void start() {
        startMs = Minecraft.getSystemTime();
        soundPlayed = false;
    }

    // Скільки часу минуло від початку удару
    public static long getElapsed() {
        return startMs < 0 ? Long.MAX_VALUE : Minecraft.getSystemTime() - startMs;
    }

    // Використовує SwordClient
    public static boolean isPosing(EntityPlayer player) {
        return player != null
                && SwordCooldown.onCooldown(player)
                && getElapsed() >= SWING_MS;
    }

    // Викликається кожен кадр із SwordClient
    public static void updateSound() {
        if (soundPlayed || getElapsed() < SOUND_DELAY_MS) return;
        soundPlayed = true;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null && mc.theWorld != null) {
            float pitch = 0.95F + mc.theWorld.rand.nextFloat() * 0.10F;
            mc.theWorld.playSound(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ,
                    "random.bow", 1.0F, pitch, false);
        }
    }
}
