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
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.GuiScreenEvent;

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
        List buttonList = getButtonList(event.gui);
        if (buttonList == null) {
            return;
        }

        if (event.gui instanceof GuiMainMenu) {
            // 14 = Minecraft Realms, 6 = Mods
            removeButtons(buttonList, new int[]{14, 6}, new String[]{"Realms", "Mods"});
        } else if (event.gui instanceof GuiOptions) {
            // 8675309 = Super Secret Settings, 107 = Broadcast Settings, 104 = Snooper Settings
            removeButtons(
                    buttonList,
                    new int[]{8675309, 107, 104},
                    new String[]{"Super Secret", "Broadcast", "Snooper"}
            );
        } else if (event.gui instanceof GuiVideoSettings) {
            removeButtons(
                    buttonList,
                    new int[]{5, 17, 18, 23, 24},
                    new String[]{"3D Anaglyph", "Fullscreen", "Use VSync", "Mipmap", "Anisotropic"}
            );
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

    private void removeButtons(List<GuiButton> buttonList, int[] ids, String[] textMatches) {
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
                for (String match : textMatches) {
                    if (btn.displayString.contains(match)) {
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
            // Малюємо стандартне меню (панорама, логотип, сплеш, кнопки)
            super.drawScreen(mouseX, mouseY, partialTicks);

            // Малюємо чистий плашковий фон під лівим кутом, щоб приховати зайві рядки версій/модів
            drawRect(0, this.height - 62, 260, this.height, 0xFF1E1E1E);

            // Додаємо напис "NewBeta Mod" у правому нижньому куті
            String brand = "NewBeta Mod";
            this.drawString(
                    this.fontRendererObj,
                    brand,
                    this.width - this.fontRendererObj.getStringWidth(brand) - 6,
                    this.height - 12,
                    0xFFFFFF
            );
        }
    }
}
