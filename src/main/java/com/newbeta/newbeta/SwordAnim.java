package com.newbeta.newbeta;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;

@SideOnly(Side.CLIENT)
public class SwordAnim {

    private static final long SWING_MS = 300L;       // стільки триває звичайний замах
    private static final long SOUND_DELAY_MS = 230L; // затримка звуку

    private static long startMs = -1L;
    private static boolean soundPlayed = true;

    public static void start() {
        startMs = Minecraft.getSystemTime();
        soundPlayed = false;
    }

    // Замах уже минув, а кулдаун ще триває: меч у статичній позі
    public static boolean isPosing(EntityPlayer player) {
        return player != null
                && SwordCooldown.onCooldown(player)
                && Minecraft.getSystemTime() - startMs >= SWING_MS;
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
}
