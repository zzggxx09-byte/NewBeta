
package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.WorldServer;
import net.minecraft.server.integrated.IntegratedServer;

import net.minecraftforge.client.event.GuiScreenEvent;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

@SideOnly(Side.CLIENT)
public class PeacefulTransitionHandler {

    private static final long DURATION = 180000L;

    private static final String BUTTON_TEXT = "Peaceful in ";

    private static boolean pending = false;
    private static long endTime = 0L;

    // Перехоплення кнопки складності
    @SubscribeEvent
    public void onButtonClick(GuiScreenEvent.ActionPerformedEvent.Pre event) {

        if (!(event.gui instanceof GuiOptions)) return;

        if (event.button.id !=
                GameSettings.Options.DIFFICULTY.returnEnumOrdinal()) {
            return;
        }

        Minecraft mc = Minecraft.getMinecraft();

        if (mc.theWorld == null || mc.thePlayer == null) return;

        if (mc.theWorld.getWorldInfo().isHardcoreModeEnabled()) return;

        if (pending) {
            event.setCanceled(true);
            return;
        }

        int nextId =
                (mc.gameSettings.difficulty.getDifficultyId() + 1) & 3;

        if (EnumDifficulty.getDifficultyEnum(nextId)
                != EnumDifficulty.PEACEFUL) {
            return;
        }

        if (mc.getIntegratedServer() == null) return;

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

        long remaining = endTime - System.currentTimeMillis();

        if (remaining < 0) remaining = 0;

        long seconds = (remaining + 999L) / 1000L;

        String time = String.format(
                "%d:%02d",
                seconds / 60,
                seconds % 60
        );

        GuiOptions gui = (GuiOptions) event.gui;

        for (Object obj : getButtons(gui)) {

            if (!(obj instanceof GuiButton)) continue;

            GuiButton button = (GuiButton) obj;

            if (button.id ==
                    GameSettings.Options.DIFFICULTY.returnEnumOrdinal()) {

                button.enabled = false;
                button.displayString = BUTTON_TEXT + time;
            }
        }
    }

    // Доступ до списку кнопок
    private List getButtons(GuiOptions gui) {

        try {
            Field field =
                    net.minecraft.client.gui.GuiScreen.class
                            .getDeclaredField("buttonList");

            field.setAccessible(true);

            return (List) field.get(gui);

        } catch (Exception e) {

            NewBeta.LOGGER.error(
                    "Cannot access difficulty button", e
            );

            return Collections.emptyList();
        }
    }

    // Таймер та зміна складності
    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {

        if (event.phase != TickEvent.Phase.END) return;
        if (!pending) return;

        Minecraft mc = Minecraft.getMinecraft();

        // Скидання при виході зі світу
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

        // Зміна складності серверних світів
        WorldServer[] worlds = server.worldServers;

        for (WorldServer world : worlds) {

            if (world != null) {
                world.difficultySetting = EnumDifficulty.PEACEFUL;
            }
        }

        // Синхронізація клієнта
        mc.gameSettings.difficulty = EnumDifficulty.PEACEFUL;

        mc.theWorld.difficultySetting = EnumDifficulty.PEACEFUL;

        mc.gameSettings.saveOptions();

        // Повідомлення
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
