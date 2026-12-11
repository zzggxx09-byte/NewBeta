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

import java.util.List;

public class CreativeTabCustomizer {

    public static void applyIconChanges() {
        // Блоки -> блок трави (Grass Block)
        replaceTabKeepItems(CreativeTabs.tabBlock, new ItemStack(Blocks.grass));

        // Замість жовтої квітки — наприклад, картина або висока квітка
        replaceTabKeepItems(CreativeTabs.tabDecorations, new ItemStack(Items.painting));
        
        // Транспорт -> вагонетка (Minecart)
        replaceTabKeepItems(CreativeTabs.tabTransport, new ItemStack(Items.minecart));

        // Вкладка з відром лави (де моби / яйця призову) -> яйце призову кріпера (meta 50)
        replaceTabKeepItems(CreativeTabs.tabMisc, new ItemStack(Items.spawn_egg, 1, 50));

        // Матеріали -> алмаз (Diamond)
        replaceTabKeepItems(CreativeTabs.tabMaterials, new ItemStack(Items.diamond));

        // Інструменти -> алмазна кирка (Diamond Pickaxe)
        replaceTabKeepItems(CreativeTabs.tabTools, new ItemStack(Items.diamond_pickaxe));

        // Вкладка з мечами -> компас (Compass)
        replaceTabKeepItems(CreativeTabs.tabCombat, new ItemStack(Items.compass));
    }

    private static void replaceTabKeepItems(final CreativeTabs original, final ItemStack customIcon) {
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

            @Override
            @SuppressWarnings("unchecked")
            public void displayAllReleventItems(List itemList) {
                original.displayAllReleventItems(itemList);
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

    private boolean isHiddenTab(CreativeTabs tab) {
        return tab == CreativeTabs.tabFood || tab == CreativeTabs.tabBrewing;
    }

    @SubscribeEvent
    @SuppressWarnings("unchecked")
    public void onGuiInit(GuiScreenEvent.InitGuiEvent.Post event) {
        if (!(event.gui instanceof GuiContainerCreative)) {
            return;
        }

        for (Object obj : event.buttonList) {
            if (!(obj instanceof GuiButton)) {
                continue;
            }
            GuiButton button = (GuiButton) obj;
            if (button.id >= 0 && button.id < CreativeTabs.creativeTabArray.length) {
                CreativeTabs tab = CreativeTabs.creativeTabArray[button.id];
                if (isHiddenTab(tab)) {
                    button.visible = false;
                    button.enabled = false;
                }
            }
        }
    }

    @SubscribeEvent
    public void onActionPerformed(GuiScreenEvent.ActionPerformedEvent.Pre event) {
        if (!(event.gui instanceof GuiContainerCreative) || event.button == null) {
            return;
        }

        int id = event.button.id;
        if (id >= 0 && id < CreativeTabs.creativeTabArray.length) {
            CreativeTabs tab = CreativeTabs.creativeTabArray[id];
            if (isHiddenTab(tab)) {
                event.setCanceled(true);
            }
        }
    }
}
