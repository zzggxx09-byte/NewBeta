package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.world.EnumDifficulty;
import net.minecraftforge.event.world.WorldEvent;

public class DifficultyHandler {

    @SubscribeEvent
    public void onWorldLoad(WorldEvent.Load event) {
        if (event.world.isRemote) return;
        EnumDifficulty d = event.world.difficultySetting;
        if (d == EnumDifficulty.EASY || d == EnumDifficulty.HARD) {
            event.world.difficultySetting = EnumDifficulty.NORMAL;
        }
    }
}
