package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;

@SideOnly(Side.CLIENT)
public class CreativeFilter {

    private Field listField;
    private boolean listSearched = false;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        GuiScreen screen = Minecraft.getMinecraft().currentScreen;
        if (!(screen instanceof GuiContainerCreative)) return;

        Container container = ((GuiContainerCreative) screen).inventorySlots;
        List list = getItemList(container);
        if (list == null) return;

        boolean changed = false;
        Iterator it = list.iterator();
        while (it.hasNext()) {
            Object o = it.next();
            if (o instanceof ItemStack && ContentFilter.isHiddenInCreative((ItemStack) o)) {
                it.remove();
                changed = true;
            }
        }
        if (changed) refresh(container);
    }

    // Список предметів креативу (знаходимо за типом, щоб не залежати від імен)
    private List getItemList(Container container) {
        try {
            if (!listSearched) {
                listSearched = true;
                for (Field f : container.getClass().getDeclaredFields()) {
                    if (List.class.isAssignableFrom(f.getType())) {
                        f.setAccessible(true);
                        listField = f;
                        break;
                    }
                }
            }
            if (listField == null) return null;
            return (List) listField.get(container);
        } catch (Exception e) {
            return null;
        }
    }

    // Перемалювати слоти після видалення
    private void refresh(Container container) {
        try {
            for (Method m : container.getClass().getDeclaredMethods()) {
                Class<?>[] p = m.getParameterTypes();
                if (p.length == 1 && p[0] == float.class
                        && (m.getName().equals("scrollTo") || m.getName().equals("func_148329_a"))) {
                    m.setAccessible(true);
                    m.invoke(container, 0.0F);
                    return;
                }
            }
        } catch (Exception ignored) {
        }
    }
}
