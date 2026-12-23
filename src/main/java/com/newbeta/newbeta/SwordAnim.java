package com.newbeta.newbeta;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;

@SideOnly(Side.CLIENT)
public class SwordAnim {

    public static void start() {
    }

    public static boolean isPosing(EntityPlayer player) {
        return false;
    }

    public static void updateSound() {
    }
}
