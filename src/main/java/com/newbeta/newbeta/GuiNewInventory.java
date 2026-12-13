package com.newbeta.newbeta;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class GuiNewInventory extends GuiInventory {

    private static final ResourceLocation BACKGROUND =
            new ResourceLocation("textures/gui/container/inventory.png");

    // Чорне вікно з гравцем (координати всередині вікна інвентарю)
    private static final int WINDOW_LEFT = 7;
    private static final int WINDOW_TOP = 7;
    private static final int WINDOW_RIGHT = 61;
    private static final int WINDOW_BOTTOM = 79;

    // Спеціальний слот броні (куди малюється предмет)
    private static final int SLOT_X = 64;
    private static final int SLOT_Y = 62;

    public GuiNewInventory(EntityPlayer player) {
        super(player);
    }

    @Override
    public void initGui() {
        super.initGui();

        // Слоти: 5 шолом, 6 нагрудник, 7 штани, 8 черевики
        for (int i = 5; i <= 8; i++) {
            Slot slot = (Slot) this.inventorySlots.inventorySlots.get(i);
            if (i == 6) {
                slot.xDisplayPosition = SLOT_X;
                slot.yDisplayPosition = SLOT_Y;
            } else {
                slot.xDisplayPosition = -10000; // ховаємо
                slot.yDisplayPosition = -10000;
            }
        }
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        int x = this.guiLeft;
        int y = this.guiTop;

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager().bindTexture(BACKGROUND);
        this.drawTexturedModalRect(x, y, 0, 0, this.xSize, this.ySize);

        // Замальовуємо старі слоти броні та чорне вікно
        drawRect(x + 6, y + 6, x + 85, y + 81, 0xFFC6C6C6);

        // Нове чорне вікно з рамкою
        drawRect(x + WINDOW_LEFT, y + WINDOW_TOP, x + WINDOW_RIGHT, y + WINDOW_BOTTOM, 0xFFFFFFFF);
        drawRect(x + WINDOW_LEFT, y + WINDOW_TOP, x + WINDOW_RIGHT - 1, y + WINDOW_BOTTOM - 1, 0xFF373737);
        drawRect(x + WINDOW_LEFT + 1, y + WINDOW_TOP + 1, x + WINDOW_RIGHT - 1, y + WINDOW_BOTTOM - 1, 0xFF000000);

        // Рамка спеціального слота (беремо з ванільної текстури)
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager().bindTexture(BACKGROUND);
        this.drawTexturedModalRect(x + SLOT_X - 1, y + SLOT_Y - 1, 7, 7, 18, 18);

        // Гравець
        int playerX = x + (WINDOW_LEFT + WINDOW_RIGHT) / 2;
        int playerY = y + 75;
        GuiInventory.func_147046_a(playerX, playerY, 30,
                playerX - mouseX, playerY - 50 - mouseY, this.mc.thePlayer);
    }
}
