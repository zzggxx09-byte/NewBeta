package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiOptionButton;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.world.EnumDifficulty;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;

@SideOnly(Side.CLIENT)
public class DifficultyClient {

    private static void normalize() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings == null) return;
        EnumDifficulty d = mc.gameSettings.difficulty;
        if (d == EnumDifficulty.EASY || d == EnumDifficulty.HARD) {
            mc.gameSettings.difficulty = EnumDifficulty.NORMAL;
            mc.gameSettings.saveOptions();
        }
    }

    // Старі збережені Easy/Hard стають Standard при вході у світ
    @SubscribeEvent
    public void onJoin(EntityJoinWorldEvent event) {
        if (!event.world.isRemote) return;
        if (event.entity != Minecraft.getMinecraft().thePlayer) return;
        normalize();
    }

    // Те саме перед відкриттям налаштувань
    @SubscribeEvent
    public void onInitGui(GuiScreenEvent.InitGuiEvent.Pre event) {
        if (event.gui instanceof GuiOptions) normalize();
    }

    // Кнопка складності: тільки Peaceful <-> Standard
    @SubscribeEvent
    public void onButton(GuiScreenEvent.ActionPerformedEvent.Pre event) {
        if (!(event.gui instanceof GuiOptions)) return;
        if (!(event.button instanceof GuiOptionButton)) return;
        if (((GuiOptionButton) event.button).returnEnumOptions() != GameSettings.Options.DIFFICULTY) return;

        event.setCanceled(true);
        Minecraft mc = Minecraft.getMinecraft();
        mc.gameSettings.difficulty = (mc.gameSettings.difficulty == EnumDifficulty.PEACEFUL)
                ? EnumDifficulty.NORMAL : EnumDifficulty.PEACEFUL;
        mc.gameSettings.saveOptions();
        event.button.displayString = mc.gameSettings.getKeyBinding(GameSettings.Options.DIFFICULTY);
    }
}
