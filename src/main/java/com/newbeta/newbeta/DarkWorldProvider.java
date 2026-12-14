package com.newbeta.newbeta;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.world.WorldProviderSurface;
import net.minecraftforge.common.DimensionManager;

// Звичайний світ, але з темнішим освітленням
public class DarkWorldProvider extends WorldProviderSurface {

    private static final double DARKNESS = 1.4D; // 1.0 = ваніль, більше = темніші тіні
    private static final float NIGHT = 0.08F;    // яскравість ночі (ваніль 0.2)

    // Замінюємо провайдер звичайного світу (викликати один раз в init)
    public static void register() {
        DimensionManager.unregisterProviderType(0);
        DimensionManager.registerProviderType(0, DarkWorldProvider.class, true);
    }

    // Яскравість для кожного рівня світла від 0 до 15
    @Override
    protected void generateLightBrightnessTable() {
        for (int i = 0; i <= 15; i++) {
            float f = 1.0F - i / 15.0F;
            float vanilla = (1.0F - f) / (f * 3.0F + 1.0F);
            this.lightBrightnessTable[i] = (float) Math.pow(vanilla, DARKNESS);
        }
    }

    // Темніша ніч, день без змін
    @Override
    @SideOnly(Side.CLIENT)
    public float getSunBrightness(float partialTicks) {
        float vanilla = super.getSunBrightness(partialTicks); // від 0.2 до 1.0
        float t = Math.max(0.0F, (vanilla - 0.2F) / 0.8F);
        return NIGHT + t * (1.0F - NIGHT);
    }
}
