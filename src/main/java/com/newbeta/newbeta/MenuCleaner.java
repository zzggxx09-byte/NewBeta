package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiVideoSettings;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.GuiScreenEvent;

import java.util.Iterator;
import java.util.List;

@SideOnly(Side.CLIENT)
public class MenuCleaner {

    // Підміняємо стандартне головне меню на чисту версію без текстів Forge/OptiFine/Mojang по кутах
    @SubscribeEvent
    public void onGuiOpen(GuiOpenEvent event) {
        if (event.gui != null && event.gui.getClass() == GuiMainMenu.class) {
            event.gui = new CleanMainMenu();
        }
    }

    // Прибираємо зайві кнопки у всіх трьох екранах
    @SubscribeEvent
    public void onInitGui(GuiScreenEvent.InitGuiEvent.Post event) {
        if (event.gui instanceof GuiMainMenu) {
            // 14 = Minecraft Realms, 6 = Mods
            removeButtons(event.gui.buttonList, new int[]{14, 6}, new String[]{"Realms", "Mods"});
        } else if (event.gui instanceof GuiOptions) {
            // 8675309 = Super Secret Settings, 107 = Broadcast Settings, 104 = Snooper Settings
            removeButtons(
                    event.gui.buttonList,
                    new int[]{8675309, 107, 104},
                    new String[]{"Super Secret", "Broadcast", "Snooper"}
            );
        } else if (event.gui instanceof GuiVideoSettings) {
            // Перевірка і по ID, і по тексту (важливо через OptiFine)
            removeButtons(
                    event.gui.buttonList,
                    new int[]{5, 17, 18, 23, 24},
                    new String[]{"3D Anaglyph", "Fullscreen", "Use VSync", "Mipmap", "Anisotropic"}
            );
        }
    }

    private void removeButtons(List buttonList, int[] ids, String[] textMatches) {
        Iterator it = buttonList.iterator();
        while (it.hasNext()) {
            GuiButton btn = (GuiButton) it.next();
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

    // Чисте головне меню: залишає панораму, логотип, сплеш і кнопки, але прибирає всі бічні написи
    public static class CleanMainMenu extends GuiMainMenu {
        @Override
        public void drawScreen(int mouseX, int mouseY, float partialTicks) {
            // Малюємо панораму, логотип, сплеш та кнопки без виклику ForgeHooksClient.renderMainMenu
            this.renderSkybox(mouseX, mouseY, partialTicks);

            net.minecraft.client.renderer.Tessellator tessellator = net.minecraft.client.renderer.Tessellator.instance;
            short short1 = 274;
            int k = this.width / 2 - short1 / 2;
            byte b0 = 30;
            this.drawGradientRect(0, 0, this.width, this.height, -2130706433, 16777215);
            this.drawGradientRect(0, 0, this.width, this.height, 0, Integer.MIN_VALUE);

            this.mc.getTextureManager().bindTexture(new net.minecraft.util.ResourceLocation("textures/gui/title/minecraft.png"));
            org.lwjgl.opengl.GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.drawTexturedModalRect(k + 0, b0 + 0, 0, 0, 155, 44);
            this.drawTexturedModalRect(k + 155, b0 + 0, 0, 45, 155, 44);

            tessellator.setColorOpaque_I(-1);

            // Малюємо лише кнопки та лейбли без написів по кутах
            for (int i = 0; i < this.buttonList.size(); ++i) {
                ((GuiButton) this.buttonList.get(i)).drawButton(this.mc, mouseX, mouseY);
            }

            // Додаємо напис "NewBeta Mod" у правому нижньому куті
            String brand = "NewBeta Mod";
            this.drawString(
                    this.fontRendererObj,
                    brand,
                    this.width - this.fontRendererObj.getStringWidth(brand) - 4,
                    this.height - 12,
                    0xFFFFFF
            );
        }
    }
}
