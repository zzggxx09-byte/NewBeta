
package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.WorldServer;
import net.minecraft.server.integrated.IntegratedServer;

import net.minecraftforge.client.event.GuiScreenEvent;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Collections;

@SideOnly(Side.CLIENT)
public class PeacefulTransitionHandler {

    private static final long DURATION = 180000L;
    private static final String BUTTON_TEXT = "Peaceful in ";

    private static boolean pending = false;
    private static long endTime = 0L;

    private static final int DIFFICULTY_BUTTON_ID =
            GameSettings.Options.DIFFICULTY.ordinal();

    // Перехоплення натискання кнопки
    @SubscribeEvent
    public void onButtonClick(GuiScreenEvent.ActionPerformedEvent.Pre event) {

        if (!(event.gui instanceof GuiOptions)) return;

        if (event.button.id != DIFFICULTY_BUTTON_ID) return;

        Minecraft mc = Minecraft.getMinecraft();

        if (mc.theWorld == null || mc.thePlayer == null) return;
        if (mc.getIntegratedServer() == null) return;

        if (pending) {
            event.setCanceled(true);
            return;
        }

        if (mc.theWorld.getWorldInfo().isHardcoreModeEnabled()) return;

        int nextId =
                (mc.gameSettings.difficulty.getDifficultyId() + 1) % 4;

        if (EnumDifficulty.getDifficultyEnum(nextId)
                != EnumDifficulty.PEACEFUL) {
            return;
        }

        pending = true;
        endTime = System.currentTimeMillis() + DURATION;

        event.button.enabled = false;
        event.button.displayString = BUTTON_TEXT + "3:00";

        event.setCanceled(true);
    }

    // Оновлення напису кнопки
    @SubscribeEvent
    public void onDraw(GuiScreenEvent.DrawScreenEvent.Pre event) {

        if (!pending || !(event.gui instanceof GuiOptions)) return;

        long remaining = Math.max(0L, endTime - System.currentTimeMillis());
        long seconds = (remaining + 999L) / 1000L;

        String time = String.format(
                "%d:%02d",
                seconds / 60,
                seconds % 60
        );

        for (Object obj : getButtons(event.gui)) {

            if (!(obj instanceof GuiButton)) continue;

            GuiButton button = (GuiButton) obj;

            if (button.id == DIFFICULTY_BUTTON_ID) {
                button.enabled = false;
                button.displayString = BUTTON_TEXT + time;
            }
        }
    }

    private List getButtons(GuiScreen gui) {
        try {
            Field field = GuiScreen.class.getDeclaredField("buttonList");
            field.setAccessible(true);
            return (List) field.get(gui);
        } catch (Exception e) {
            NewBeta.LOGGER.error("Cannot access GUI buttons", e);
            return Collections.emptyList();
        }
    }

    // Таймер
    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {

        if (event.phase != TickEvent.Phase.END || !pending) return;

        Minecraft mc = Minecraft.getMinecraft();

        if (mc.theWorld == null || mc.thePlayer == null) {
            reset();
            return;
        }

        if (System.currentTimeMillis() < endTime) return;

        IntegratedServer server = mc.getIntegratedServer();

        if (server == null) {
            reset();
            return;
        }

        for (WorldServer world : server.worldServers) {
            if (world != null) {
                world.difficultySetting = EnumDifficulty.PEACEFUL;
            }
        }

        mc.gameSettings.difficulty = EnumDifficulty.PEACEFUL;
        mc.theWorld.difficultySetting = EnumDifficulty.PEACEFUL;

        mc.gameSettings.saveOptions();

        mc.thePlayer.addChatMessage(
                new ChatComponentText(
                        "Game difficulty changed to peaceful"
                )
        );

        reset();
    }

    private static void reset() {
        pending = false;
        endTime = 0L;
    }
}
