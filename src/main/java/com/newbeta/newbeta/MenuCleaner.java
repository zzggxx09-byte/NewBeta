package com.newbeta.newbeta;

import cpw.mods.fml.common.ObfuscationReflectionHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiOptionSlider;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiVideoSettings;
import net.minecraft.client.gui.FontRenderer;

import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.GuiScreenEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

import java.util.Iterator;
import java.util.List;
import java.util.Locale;

@SideOnly(Side.CLIENT)
public class MenuCleaner {

    // ==========================================
    // GUI OPEN
    // ==========================================

    @SubscribeEvent
    public void onGuiOpen(GuiOpenEvent event) {

        if (event.gui != null &&
                event.gui.getClass() == GuiMainMenu.class) {

            event.gui = new CleanMainMenu();
        }
    }

    // ==========================================
    // GUI INIT
    // ==========================================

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

    // ==========================================
    // MAIN MENU
    // ==========================================

    
private void setupMainMenu(
        List<GuiButton> buttons,
        GuiScreen gui) {

    // Remove Quit Game and Language button
    removeButtons(
            buttons,
            new int[]{4, 5},
            new String[]{
                    "quit game",
                    "language"
            }
    );

    int centerX = gui.width / 2;
    int startY = gui.height / 4 + 48;

    // Three wide buttons
    int buttonWidth = 200;
    int buttonHeight = 20;
    int rowStep = 24;

    // Singleplayer
    GuiButton singleplayer = findButton(buttons, 1);

    if (singleplayer != null) {
        singleplayer.width = buttonWidth;
        singleplayer.height = buttonHeight;
        singleplayer.xPosition = centerX - buttonWidth / 2;
        singleplayer.yPosition = startY;
    }

    // Multiplayer
    GuiButton multiplayer = findButton(buttons, 2);

    if (multiplayer != null) {
        multiplayer.width = buttonWidth;
        multiplayer.height = buttonHeight;
        multiplayer.xPosition = centerX - buttonWidth / 2;
        multiplayer.yPosition = startY + rowStep;
    }

    // Options
    GuiButton options = findButton(buttons, 0);

    if (options != null) {
        options.width = buttonWidth;
        options.height = buttonHeight;
        options.xPosition = centerX - buttonWidth / 2;
        options.yPosition = startY + rowStep * 2;
    }
}
    // ==========================================
    // OPTIONS
    // ==========================================

    private void setupOptions(
            List<GuiButton> buttons,
            GuiScreen gui) {

        // Remove unwanted buttons

        removeButtons(
                buttons,
                new int[]{},
                new String[]{
                        "snooper",
                        "super secret",
                        "broadcast"
                }
        );

        int leftX = gui.width / 2 - 155;

        int rightX = gui.width / 2 + 5;

        // Vanilla-style top row

        int topY = gui.height / 6;

        GuiButton fov = findButtonByText(buttons, "fov");

        GuiButton difficulty =
                findButtonByText(buttons, "difficulty");

        if (fov != null) {

            fov.xPosition = leftX;
            fov.yPosition = topY;
        }

        if (difficulty != null) {

            difficulty.xPosition = rightX;
            difficulty.yPosition = topY;
        }

        // Vanilla-style spacing below FOV

        int startY = topY + 64;

        int rowStep = 24;

        // LEFT COLUMN
        // 1. Music & Sounds
        // 2. Video Settings
        // 3. Controls

        placeButton(
                buttons,
                "music",
                leftX,
                startY
        );

        placeButton(
                buttons,
                "video",
                leftX,
                startY + rowStep
        );

        placeButton(
                buttons,
                "controls",
                leftX,
                startY + rowStep * 2
        );

        // RIGHT COLUMN
        // 1. Language
        // 2. Resource Packs
        // 3. Multiplayer Settings

        placeButton(
                buttons,
                "language",
                rightX,
                startY
        );

        placeButton(
                buttons,
                "resource pack",
                rightX,
                startY + rowStep
        );

        placeButton(
                buttons,
                "multiplayer",
                rightX,
                startY + rowStep * 2
        );

        // Done button at bottom center

        GuiButton done = findDoneButton(buttons);

        if (done != null) {

            done.xPosition = gui.width / 2 - done.width / 2;

            done.yPosition = gui.height - 28;
        }
    }

    // ==========================================
    // VIDEO SETTINGS
    // ==========================================

    private void setupVideoSettings(
            List<GuiButton> buttons,
            GuiScreen gui) {

        // Remove unwanted settings and sliders

        removeButtons(
                buttons,
                new int[]{},
                new String[]{
                        "mipmap",
                        "anisotropic",
                        "anaglyph",
                        "fullscreen",
                        "vsync",
                        "v-sync"
                }
        );

        // Keep Done at the bottom center

        GuiButton done = findDoneButton(buttons);

        if (done != null) {

            done.xPosition = gui.width / 2 - done.width / 2;

            done.yPosition = gui.height - 28;
        }
    }

    // ==========================================
    // PLACE BUTTON
    // ==========================================

    private void placeButton(
            List<GuiButton> buttons,
            String text,
            int x,
            int y) {

        GuiButton button = findButtonByText(buttons, text);

        if (button != null) {

            button.xPosition = x;

            button.yPosition = y;
        }
    }

    // ==========================================
    // FIND BUTTONS
    // ==========================================

    private GuiButton findButton(
            List<GuiButton> buttons,
            int id) {

        for (GuiButton button : buttons) {

            if (button != null && button.id == id) {
                return button;
            }
        }

        return null;
    }

    private GuiButton findButtonByText(
            List<GuiButton> buttons,
            String text) {

        for (GuiButton button : buttons) {

            if (button == null || button.displayString == null) {
                continue;
            }

            String value = button.displayString.toLowerCase(Locale.ROOT);

            if (value.contains(text.toLowerCase(Locale.ROOT))) {
                return button;
            }
        }

        return null;
    }

    private GuiButton findDoneButton(
            List<GuiButton> buttons) {

        for (GuiButton button : buttons) {

            if (button == null) {
                continue;
            }

            if (button.id == 200) {
                return button;
            }

            if (button.displayString != null &&
                    button.displayString.equalsIgnoreCase("Done")) {

                return button;
            }
        }

        return null;
    }

    // ==========================================
    // REMOVE BUTTONS
    // ==========================================

    private void removeButtons(
            List<GuiButton> buttons,
            int[] ids,
            String[] textMatches) {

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
                    break;
                }
            }

            if (!remove && button.displayString != null) {

                String text =
                        button.displayString.toLowerCase(Locale.ROOT);

                for (String match : textMatches) {

                    if (text.contains(match.toLowerCase(Locale.ROOT))) {

                        remove = true;
                        break;
                    }
                }
            }

            if (remove) {
                iterator.remove();
            }
        }
    }

    // ==========================================
    // BUTTON LIST REFLECTION
    // ==========================================

    @SuppressWarnings("unchecked")
    private List<GuiButton> getButtonList(GuiScreen gui) {

        if (gui == null) {
            return null;
        }

        try {

            return (List<GuiButton>)
                    ObfuscationReflectionHelper.getPrivateValue(
                            GuiScreen.class,
                            gui,
                            "buttonList",
                            "field_146292_n"
                    );

        } catch (Exception e) {

            e.printStackTrace();

            return null;
        }
    }

    // ==========================================
    // CUSTOM MAIN MENU
    // ==========================================

    @SideOnly(Side.CLIENT)
    public static class CleanMainMenu extends GuiMainMenu {

        // Hide unwanted edge text

        @Override
        public void drawString(
                FontRenderer renderer,
                String text,
                int x,
                int y,
                int color) {

            if (text != null) {

                String lower = text.toLowerCase(Locale.ROOT);

                if (lower.contains("minecraft 1.7")
                        || lower.contains("mcp")
                        || lower.contains("fml")
                        || lower.contains("forge")
                        || lower.contains("mods loaded")
                        || lower.contains("copyright")
                        || lower.contains("mojang")
                        || lower.contains("do not distribute")) {

                    return;
                }
            }

            super.drawString(renderer, text, x, y, color);
        }

        // Draw NewBeta Mod

        
@Override
public void drawScreen(
        int mouseX,
        int mouseY,
        float partialTicks) {

    super.drawScreen(mouseX, mouseY, partialTicks);

    String brand = "NewBeta 0.0.1a";

    // Cover original Minecraft version text
    drawRect(
            0,
            this.height - 12,
            120,
            this.height,
            0x90000000
    );

    // Cover original Mojang copyright text
    drawRect(
            this.width - 195,
            this.height - 12,
            this.width,
            this.height,
            0x90000000
    );

    // New branding on bottom left
    this.drawString(
            this.fontRendererObj,
            brand,
            2,
            this.height - 10,
            0xFFFFFF
    );
  }
}
}
