package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.ReflectionHelper;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.GuiScreenEvent;

import java.util.Iterator;

public class CreativeTabCustomizer {

    public static void applyIconChanges() {
        // Блоки -> блок трави (Grass Block)
        replaceTab(CreativeTabs.tabBlock, new ItemStack(Blocks.grass));

        // Декор -> кульбаба / жовта квітка (Dandelion)
        replaceTab(CreativeTabs.tabDecorations, new ItemStack(Blocks.yellow_flower, 1, 0));

        // Транспорт -> вагонетка (Minecart)
        replaceTab(CreativeTabs.tabTransport, new ItemStack(Items.minecart));

        // Вкладка з відром лави (де моби / яйця призову) -> яйце призову кріпера (meta 50)
        replaceTab(CreativeTabs.tabMisc, new ItemStack(Items.spawn_egg, 1, 50));

        // Матеріали -> алмаз (Diamond)
        replaceTab(CreativeTabs.tabMaterials, new ItemStack(Items.diamond));

        // Інструменти -> алмазна кирка (Diamond Pickaxe)
        replaceTab(CreativeTabs.tabTools, new ItemStack(Items.diamond_pickaxe));

        // Вкладка з мечами -> компас (Compass)
        replaceTab(CreativeTabs.tabCombat, new ItemStack(Items.compass));
    }

    private static void replaceTab(final CreativeTabs original, final ItemStack customIcon) {
        if (original == null) {
            return;
        }

        final int index = original.getTabIndex();
        final String label = getTabLabelSafe(original);

        CreativeTabs replacement = new CreativeTabs(index, label) {
            @Override
            public Item getTabIconItem() {
                return customIcon.getItem();
            }

            @Override
            public ItemStack getIconItemStack() {
                return customIcon.copy();
            }
        };

        CreativeTabs.creativeTabArray[index] = replacement;
    }

    private static String getTabLabelSafe(CreativeTabs tab) {
        try {
            return ReflectionHelper.getPrivateValue(CreativeTabs.class, tab, "tabLabel", "field_78034_o");
        } catch (Exception e) {
            return "tab_" + tab.getTabIndex();
        }
    }

    @SubscribeEvent
    @SuppressWarnings("unchecked")
    public void onGuiInit(GuiScreenEvent.InitGuiEvent.Post event) {
        if (!(event.gui instanceof GuiContainerCreative)) {
            return;
        }

        Iterator<GuiButton> iterator = event.buttonList.iterator();
        while (iterator.hasNext()) {
            GuiButton button = iterator.next();
            if (button == null || button.id >= CreativeTabs.creativeTabArray.length) {
                continue;
            }

            CreativeTabs tab = CreativeTabs.creativeTabArray[button.id];
            if (tab == CreativeTabs.tabFood || tab == CreativeTabs.tabBrewing) {
                button.visible = false;
                button.enabled = false;
            }
        }
    }
}
