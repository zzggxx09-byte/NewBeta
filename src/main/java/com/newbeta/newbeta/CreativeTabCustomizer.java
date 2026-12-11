package com.newbeta.newbeta;

import cpw.mods.fml.relauncher.ReflectionHelper;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class CreativeTabCustomizer {

    public static void applyIconChanges() {
        // Блоки -> блок трави (Grass Block)
        replaceTabKeepItems(CreativeTabs.tabBlock, new ItemStack(Blocks.grass));

        // Декорації -> картина
        replaceTabKeepItems(CreativeTabs.tabDecorations, new ItemStack(Items.painting));

        // Транспорт -> вагонетка (Minecart)
        replaceTabKeepItems(CreativeTabs.tabTransport, new ItemStack(Items.minecart));

        // Різне -> яйце призову кріпера (meta 50)
        replaceTabKeepItems(CreativeTabs.tabMisc, new ItemStack(Items.spawn_egg, 1, 50));

        // Матеріали -> алмаз (Diamond)
        replaceTabKeepItems(CreativeTabs.tabMaterials, new ItemStack(Items.diamond));

        // Інструменти -> алмазна кирка (Diamond Pickaxe)
        replaceTabKeepItems(CreativeTabs.tabTools, new ItemStack(Items.diamond_pickaxe));

        // Бій -> компас (Compass)
        replaceTabKeepItems(CreativeTabs.tabCombat, new ItemStack(Items.compass));

        // Повністю прибираємо вкладки Food і Brewing (робити ПІСЛЯ заміни іконок)
        removeTabs(CreativeTabs.tabFood, CreativeTabs.tabBrewing);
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

    // Прибирає вкладки зі списку гри і зсуває нумерацію решти
    private static void removeTabs(CreativeTabs... toRemove) {
        List<CreativeTabs> kept = new ArrayList<CreativeTabs>();
        for (CreativeTabs tab : CreativeTabs.creativeTabArray) {
            if (tab == null) continue;
            boolean remove = false;
            for (CreativeTabs r : toRemove) {
                if (tab == r) remove = true;
            }
            if (!remove) kept.add(tab);
        }

        CreativeTabs[] newArray = new CreativeTabs[kept.size()];
        for (int i = 0; i < kept.size(); i++) {
            CreativeTabs tab = kept.get(i);
            // Номер вкладки зберігається в приватному полі, виставляємо новий
            ReflectionHelper.setPrivateValue(CreativeTabs.class, tab, i, "tabIndex", "field_78033_n");
            newArray[i] = tab;
        }
        CreativeTabs.creativeTabArray = newArray;
    }

    private static String getTabLabelSafe(CreativeTabs tab) {
        try {
            return ReflectionHelper.getPrivateValue(CreativeTabs.class, tab, "tabLabel", "field_78034_o");
        } catch (Exception e) {
            return "tab_" + tab.getTabIndex();
        }
    }
}
