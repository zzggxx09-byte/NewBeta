package com.newbeta.newbeta;

import cpw.mods.fml.common.ObfuscationReflectionHelper;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiOptionSlider;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiVideoSettings;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.GuiScreenEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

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
        List<GuiButton> buttonList = getButtonList(event.gui);
        if (buttonList == null) {
            return;
        }

        if (event.gui instanceof GuiMainMenu) {
            // Прибираємо Minecraft Realms (14) і Mods (6)
            removeButtons(buttonList, new int[]{14, 6}, new String[]{"Realms", "Mods"}, false);
            compactButtons(buttonList, event.gui.height);
        } else if (event.gui instanceof GuiOptions) {
            // Прибираємо Super Secret Settings (8675309), Broadcast (107), Snooper (104)
            removeButtons(
                    buttonList,
                    new int[]{8675309, 107, 104},
                    new String[]{"Super Secret", "Broadcast", "Snooper"},
                    false
            );
            compactButtons(buttonList, event.gui.height);
        } else if (event.gui instanceof GuiVideoSettings) {
            // Видаляємо 3D Anaglyph, Fullscreen, Use VSync, Mipmap Levels, Anisotropic Filtering (і повзунки)
            removeButtons(
                    buttonList,
                    new int[]{5, 17, 18, 23, 24},
                    new String[]{"Anaglyph", "Fullscreen", "VSync", "Mipmap", "Anisotropic"},
                    true
            );
            compactButtons(buttonList, event.gui.height);
        }
    }

    // Зсуваємо кнопки ближче та прибираємо порожні "діри"
    private void compactButtons(List<GuiButton> buttonList, int screenHeight) {
        List<GuiButton> normalButtons = new ArrayList<GuiButton>();
        GuiButton doneOrQuit = null;

        for (GuiButton btn : buttonList) {
            if (btn == null) continue;
            if (btn.id == 200 || btn.id == 2 || "Done".equalsIgnoreCase(btn.displayString) || "Quit Game".equalsIgnoreCase(btn.displayString)) {
                doneOrQuit = btn;
            } else {
                normalButtons.add(btn);
            }
        }

        Collections.sort(normalButtons, new Comparator<GuiButton>() {
            @Override
            public int compare(GuiButton a, GuiButton b) {
                if (a.yPosition != b.yPosition) {
                    return Integer.compare(a.yPosition, b.yPosition);
                }
                return Integer.compare(a.xPosition, b.xPosition);
            }
        });

        int startY = screenHeight / 6 + 24;
        int rowStep = 24;
        int index = 0;

        for (GuiButton btn : normalButtons) {
            int row = index / 2;
            int col = index % 2;
            btn.yPosition = startY + row * rowStep;
            // Зберігаємо ліву/праву колонку, якщо кнопок 2 в ряд
            if (col == 0) {
                btn.xPosition = btn.width < 160 ? (btn.xPosition) : btn.xPosition;
            }
            index++;
        }

        if (doneOrQuit != null) {
            int rowsUsed = (index + 1) / 2;
            doneOrQuit.yPosition = Math.min(screenHeight - 36, startY + rowsUsed * rowStep + 8);
        }
    }

    @SuppressWarnings("unchecked")
    private List<GuiButton> getButtonList(GuiScreen gui) {
        if (gui == null) {
            return null;
        }
        try {
            return (List<GuiButton>) ObfuscationReflectionHelper.getPrivateValue(
                    GuiScreen.class,
                    gui,
                    "buttonList",
                    "field_146292_n"
            );
        } catch (Exception e) {
            return null;
        }
    }

    private void removeButtons(List<GuiButton> buttonList, int[] ids, String[] textMatches, boolean removeMatchingSliders) {
        Iterator<GuiButton> it = buttonList.iterator();
        while (it.hasNext()) {
            GuiButton btn = it.next();
            if (btn == null) {
                continue;
            }
            boolean remove = false;

            for (int id : ids) {
                if (btn.id == id) {
                    remove = true;
                    break;
                }
            }

            if (!remove && btn.displayString != null) {
                String lower = btn.displayString.toLowerCase();
                for (String match : textMatches) {
                    if (lower.contains(match.toLowerCase())) {
                        remove = true;
                        break;
                    }
                }
            }

            if (!remove && removeMatchingSliders && btn instanceof GuiOptionSlider && btn.displayString != null) {
                String lower = btn.displayString.toLowerCase();
                for (String match : textMatches) {
                    if (lower.contains(match.toLowerCase())) {
                        remove = true;
                        break;
                    }
                }
            }

            if (remove) {
                it.remove();
            }
        }
    }

    @SideOnly(Side.CLIENT)
    public static class CleanMainMenu extends GuiMainMenu {
        @Override
        public void drawScreen(int mouseX, int mouseY, float partialTicks) {
            super.drawScreen(mouseX, mouseY, partialTicks);

            // Малюємо напис "NewBeta Mod" у правому нижньому куті трохи вище нижнього краю, щоб не накладався на копірайт
            String brand = "NewBeta Mod";
            this.drawString(
                    this.fontRendererObj,
                    brand,
                    this.width - this.fontRendererObj.getStringWidth(brand) - 6,
                    this.height - 22,
                    0xFFFFFF
            );
        }
    }
}
