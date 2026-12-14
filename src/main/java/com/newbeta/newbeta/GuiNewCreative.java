package com.newbeta.newbeta;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.lwjgl.input.Mouse;

// Креативне меню: один список з повзунком
@SideOnly(Side.CLIENT)
public class GuiNewCreative extends GuiContainer {

    private static final int COLS = 8;
    private static final int ROWS = 9;

    private static final int GRID_X = 8;
    private static final int GRID_Y = 18;
    private static final int HOTBAR_Y = 185;

    private static final int BAR_X = 155;
    private static final int BAR_W = 14;
    private static final int BAR_H = ROWS * 18;
    private static final int KNOB_H = 17;

    private int scrollRow = 0;
    private boolean dragging = false;

    public GuiNewCreative(EntityPlayer player) {
        super(new CreativeContainer(player.inventory));
        this.xSize = 176;
        this.ySize = 210;
        this.allowUserInput = true;
    }

    private CreativeContainer container() {
        return (CreativeContainer) this.inventorySlots;
    }

    @Override
    public void initGui() {
        super.initGui();
        container().scrollTo(scrollRow);
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        // Режим гри змінився: відкриваємо звичайний інвентар
        if (!this.mc.playerController.isInCreativeMode()) {
            this.mc.displayGuiScreen(new GuiInventory(this.mc.thePlayer));
        }
    }

    @Override
    public void onGuiClosed() {
        this.mc.thePlayer.inventory.setItemStack(null);
        super.onGuiClosed();
    }

    // ----- Кліки -----

    @Override
    protected void handleMouseClick(Slot slot, int slotId, int button, int mode) {
        if (mode == 5 || mode == 6) return;

        InventoryPlayer inv = this.mc.thePlayer.inventory;
        ItemStack carried = inv.getItemStack();

        // Клік поза вікном: викинути предмет
        if (slot == null) {
            if (slotId == -999 && carried != null) {
                this.mc.thePlayer.dropPlayerItemWithRandomChoice(carried, true);
                this.mc.playerController.sendPacketDropItem(carried);
                inv.setItemStack(null);
            }
            return;
        }

        if (slot.inventory == container().list) {
            clickList(slot.getStack(), inv, carried, button, mode);
        } else {
            clickHotbar(slot.getSlotIndex(), inv, carried, button, mode);
        }
    }

    private void clickList(ItemStack shown, InventoryPlayer inv, ItemStack carried,
                           int button, int mode) {
        // Клавіші 1-9: стак одразу в хотбар
        if (mode == 2) {
            if (shown != null && button >= 0 && button < 9) {
                ItemStack stack = shown.copy();
                stack.stackSize = stack.getMaxStackSize();
                setHotbar(inv, button, stack);
            }
            return;
        }

        if (carried != null) {
            // Той самий предмет: +1, інакше прибрати з курсора
            if (shown != null && carried.isItemEqual(shown)
                    && ItemStack.areItemStackTagsEqual(carried, shown) && button == 0) {
                if (mode == 1) {
                    carried.stackSize = carried.getMaxStackSize();
                } else if (carried.stackSize < carried.getMaxStackSize()) {
                    carried.stackSize++;
                }
            } else {
                inv.setItemStack(null);
            }
        } else if (shown != null) {
            ItemStack stack = shown.copy();
            // Shift або середня кнопка: повний стак
            stack.stackSize = (mode == 1 || mode == 3) ? stack.getMaxStackSize() : 1;
            inv.setItemStack(stack);
        }
    }

    private void clickHotbar(int index, InventoryPlayer inv, ItemStack carried,
                             int button, int mode) {
        ItemStack current = inv.mainInventory[index];

        if (mode == 1) {                       // Shift: очистити слот
            setHotbar(inv, index, null);
            return;
        }
        if (mode == 2) {                       // обмін клавішею 1-9
            if (button >= 0 && button < 9) {
                ItemStack other = inv.mainInventory[button];
                setHotbar(inv, button, current);
                setHotbar(inv, index, other);
            }
            return;
        }
        if (mode != 0) return;

        boolean same = carried != null && current != null
                && carried.isItemEqual(current)
                && ItemStack.areItemStackTagsEqual(carried, current);

        if (same) {                            // докласти в стак
            int room = current.getMaxStackSize() - current.stackSize;
            int move = Math.min(room, button == 0 ? carried.stackSize : 1);
            current.stackSize += move;
            carried.stackSize -= move;
            if (carried.stackSize <= 0) inv.setItemStack(null);
            setHotbar(inv, index, current);
        } else {                               // взяти / покласти / поміняти
            setHotbar(inv, index, carried);
            inv.setItemStack(current);
        }
    }

    private void setHotbar(InventoryPlayer inv, int index, ItemStack stack) {
        inv.mainInventory[index] = stack;
        this.mc.playerController.sendSlotPacket(stack, 36 + index);
    }

    // ----- Повзунок -----

    @Override
    public void handleMouseInput() {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) {
            setScroll(scrollRow + (wheel > 0 ? -1 : 1));
        }
    }

    private void setScroll(int row) {
        scrollRow = Math.max(0, Math.min(container().maxScroll(), row));
        container().scrollTo(scrollRow);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        boolean down = Mouse.isButtonDown(0);
        int bx = this.guiLeft + BAR_X;
        int by = this.guiTop + GRID_Y;

        // Зона дотику ширша за сам повзунок, щоб було зручно пальцем
        if (down && mouseX >= bx - 2 && mouseX < bx + BAR_W + 10
                && mouseY >= by && mouseY < by + BAR_H) {
            dragging = true;
        }
        if (!down) dragging = false;

        if (dragging && container().maxScroll() > 0) {
            float t = (mouseY - by - KNOB_H / 2.0F) / (BAR_H - KNOB_H);
            setScroll(Math.round(t * container().maxScroll()));
        }
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    // ----- Малювання -----

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        int x = this.guiLeft;
        int y = this.guiTop;

        // Панель
        drawRect(x, y, x + xSize, y + ySize, 0xFF000000);
        drawRect(x + 1, y + 1, x + xSize - 1, y + ySize - 1, 0xFFFFFFFF);
        drawRect(x + 3, y + 3, x + xSize - 1, y + ySize - 1, 0xFF555555);
        drawRect(x + 3, y + 3, x + xSize - 3, y + ySize - 3, 0xFFC6C6C6);

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                drawBox(x + GRID_X - 1 + c * 18, y + GRID_Y - 1 + r * 18, 18, 18);
            }
        }
        for (int c = 0; c < 9; c++) {
            drawBox(x + GRID_X - 1 + c * 18, y + HOTBAR_Y - 1, 18, 18);
        }

        // Повзунок
        drawBox(x + BAR_X, y + GRID_Y - 1, BAR_W, BAR_H);
        int max = container().maxScroll();
        int knobY = y + GRID_Y + (max == 0 ? 0 : scrollRow * (BAR_H - KNOB_H - 2) / max);
        int knobX = x + BAR_X + 1;
        drawRect(knobX, knobY, knobX + BAR_W - 2, knobY + KNOB_H, 0xFF555555);
        drawRect(knobX, knobY, knobX + BAR_W - 3, knobY + KNOB_H - 1, 0xFFFFFFFF);
        drawRect(knobX + 1, knobY + 1, knobX + BAR_W - 3, knobY + KNOB_H - 1, 0xFFC6C6C6);
    }

    private void drawBox(int x, int y, int w, int h) {
        drawRect(x, y, x + w, y + h, 0xFFFFFFFF);
        drawRect(x, y, x + w - 1, y + h - 1, 0xFF373737);
        drawRect(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF8B8B8B);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        this.fontRendererObj.drawString("Item Selection", GRID_X, 6, 0x404040);
    }

    // ----- Контейнер -----

    private static class CreativeContainer extends Container {

        final InventoryBasic list = new InventoryBasic("creative", true, COLS * ROWS);
        private final List<ItemStack> all = new ArrayList<ItemStack>();

        CreativeContainer(InventoryPlayer player) {
            collectItems();

            for (int r = 0; r < ROWS; r++) {
                for (int c = 0; c < COLS; c++) {
                    addSlotToContainer(new Slot(list, c + r * COLS,
                            GRID_X + c * 18, GRID_Y + r * 18));
                }
            }
            for (int c = 0; c < 9; c++) {
                addSlotToContainer(new Slot(player, c, GRID_X + c * 18, HOTBAR_Y));
            }
            scrollTo(0);
        }

        // Усі предмети, які мають креативну вкладку
        @SuppressWarnings("unchecked")
        private void collectItems() {
            for (Object o : Item.itemRegistry) {
                Item item = (Item) o;
                if (item == null || item.getCreativeTab() == null) continue;

                List<ItemStack> variants = new ArrayList<ItemStack>();
                item.getSubItems(item, item.getCreativeTab(), variants);

                // Той самий фільтр, що й для видалених предметів
                for (ItemStack stack : variants) {
                    if (!ContentFilter.isHiddenInCreative(stack)) {
                        all.add(stack);
                    }
                }
            }
        }

        int maxScroll() {
            return Math.max(0, (all.size() + COLS - 1) / COLS - ROWS);
        }

        void scrollTo(int row) {
            for (int i = 0; i < COLS * ROWS; i++) {
                int index = row * COLS + i;
                list.setInventorySlotContents(i, index < all.size() ? all.get(index) : null);
            }
        }

        @Override
        public boolean canInteractWith(EntityPlayer player) {
            return true;
        }

        // Без "розтягування" стаку по слотах
        public boolean canDragIntoSlot(Slot slot) {
            return false;
        }

        @Override
        public ItemStack transferStackInSlot(EntityPlayer player, int index) {
            return null;
        }
    }
            }
                                              
