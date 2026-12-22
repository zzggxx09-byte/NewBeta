package com.newbeta.newbeta;

import cpw.mods.fml.common.ObfuscationReflectionHelper;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiVideoSettings;
import net.minecraft.util.ResourceLocation;

import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.GuiScreenEvent;

import org.lwjgl.opengl.GL11;

import java.util.Iterator;
import java.util.List;
import java.util.Locale;

@SideOnly(Side.CLIENT)
public class MenuCleaner {

    @SubscribeEvent
    public void onGuiOpen(GuiOpenEvent event) {
        if (event.gui != null && event.gui.getClass() == GuiMainMenu.class) {
            event.gui = new CleanMainMenu();
        }
    }

    @SubscribeEvent
    public void onInitGui(GuiScreenEvent.InitGuiEvent.Post event) {
        GuiScreen gui = event.gui;
        List<GuiButton> buttons = getButtonList(gui);

        if (buttons == null) {
            return;
        }

        if (gui instanceof CleanMainMenu) {
            setupMainMenu(buttons, gui);
        } else if (gui instanceof GuiOptions) {
            setupOptions(buttons, gui);
        } else if (gui instanceof GuiVideoSettings) {
            setupVideoSettings(buttons, gui);
        }
    }

    private void setupMainMenu(List<GuiButton> buttons, GuiScreen gui) {
        // Quit, Language, Mods, Realms
        removeButtons(buttons, new int[]{4, 5, 6, 14},
                new String[]{"quit game", "language"});

        int x = gui.width / 2 - 100;
        int startY = gui.height / 4 + 48;
        int[] ids = {1, 2, 0}; // Singleplayer, Multiplayer, Options

        for (int i = 0; i < ids.length; i++) {
            GuiButton button = findButton(buttons, ids[i]);
            if (button != null) {
                button.width = 200;
                button.height = 20;
                button.xPosition = x;
                button.yPosition = startY + i * 24;
            }
        }
    }

    private void setupOptions(List<GuiButton> buttons, GuiScreen gui) {
        removeButtons(buttons, new int[]{},
                new String[]{"snooper", "super secret", "broadcast"});

        int leftX = gui.width / 2 - 155;
        int rightX = gui.width / 2 + 5;
        int topY = gui.height / 6;

        placeButton(buttons, "fov", leftX, topY);
        placeButton(buttons, "difficulty", rightX, topY);

        int startY = topY + 64;

        placeButton(buttons, "music", leftX, startY);
        placeButton(buttons, "video", leftX, startY + 24);
        placeButton(buttons, "controls", leftX, startY + 48);

        placeButton(buttons, "language", rightX, startY);
        placeButton(buttons, "resource pack", rightX, startY + 24);
        placeButton(buttons, "multiplayer", rightX, startY + 48);

        placeDone(buttons, gui);
    }

    private void setupVideoSettings(List<GuiButton> buttons, GuiScreen gui) {
        removeButtons(buttons, new int[]{}, new String[]{
                "mipmap", "anisotropic", "anaglyph", "fullscreen", "vsync", "v-sync"});
        placeDone(buttons, gui);
    }

    private void placeDone(List<GuiButton> buttons, GuiScreen gui) {
        GuiButton done = findButton(buttons, 200);
        if (done != null) {
            done.xPosition = gui.width / 2 - done.width / 2;
            done.yPosition = gui.height - 28;
        }
    }

    private void placeButton(List<GuiButton> buttons, String text, int x, int y) {
        for (GuiButton button : buttons) {
            if (button != null && button.displayString != null
                    && button.displayString.toLowerCase(Locale.ROOT).contains(text)) {
                button.xPosition = x;
                button.yPosition = y;
                return;
            }
        }
    }

    private GuiButton findButton(List<GuiButton> buttons, int id) {
        for (GuiButton button : buttons) {
            if (button != null && button.id == id) {
                return button;
            }
        }
        return null;
    }

    private void removeButtons(List<GuiButton> buttons, int[] ids, String[] textMatches) {
        Iterator<GuiButton> iterator = buttons.iterator();

        while (iterator.hasNext()) {
            GuiButton button = iterator.next();
            if (button == null) {
                continue;
            }

            boolean remove = false;

            for (int id : ids) {
                if (button.id == id) {
                    remove = true;
                }
            }

            if (button.displayString != null) {
                String text = button.displayString.toLowerCase(Locale.ROOT);
                for (String match : textMatches) {
                    if (text.contains(match)) {
                        remove = true;
                    }
                }
            }

            if (remove) {
                iterator.remove();
            }
        }
    }

    @SuppressWarnings("unchecked")
    private List<GuiButton> getButtonList(GuiScreen gui) {
        if (gui == null) {
            return null;
        }

        try {
            return (List<GuiButton>) ObfuscationReflectionHelper.getPrivateValue(
                    GuiScreen.class, gui, "buttonList", "field_146292_n");
        } catch (Exception e) {
            NewBeta.LOGGER.error("NewBeta: не вдалося отримати кнопки.", e);
            return null;
        }
    }

    @SideOnly(Side.CLIENT)
    public static class CleanMainMenu extends GuiMainMenu {

        private static final ResourceLocation LOGO =
                new ResourceLocation(NewBeta.MODID, "textures/gui/title/minecraft.png");

        @Override
        public void drawScreen(int mouseX, int mouseY, float partialTicks) {
            WallBackground.draw(mc, width, height);
            drawRect(0, 0, width, height, 0x60000000); // затемнення

            GL11.glColor4f(1F, 1F, 1F, 1F);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            mc.getTextureManager().bindTexture(LOGO);
            int x = width / 2 - 137;
            drawTexturedModalRect(x, 30, 0, 0, 155, 44);
            drawTexturedModalRect(x + 155, 30, 0, 45, 155, 44);

            for (Object button : buttonList) {
                ((GuiButton) button).drawButton(mc, mouseX, mouseY);
            }

            drawString(fontRendererObj, "NewBeta 0.0.1a", 2, height - 10, 0xFFFFFF);
        }
    }
}
