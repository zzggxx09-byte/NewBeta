package com.newbeta.newbeta;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.IRecipe;

public class ContentFilter {

    // Блоки, які видаляємо повністю (будь-який метадейта)
    private static Block[] hiddenBlocks() {
        return new Block[] {
                // дошки: сходи інших порід (дубові лишаються)
                Blocks.spruce_stairs, Blocks.birch_stairs, Blocks.jungle_stairs,
                Blocks.acacia_stairs, Blocks.dark_oak_stairs,
                // фарбоване скло
                Blocks.stained_glass, Blocks.stained_glass_pane,
                // теракота
                Blocks.hardened_clay, Blocks.stained_hardened_clay,
                // кварц
                Blocks.quartz_ore, Blocks.quartz_block, Blocks.quartz_stairs
        };
    }

    private static Set<Item> hiddenItems;

    private static Set<Item> hiddenItems() {
        if (hiddenItems == null) {
            hiddenItems = new HashSet<Item>();
            for (Block b : hiddenBlocks()) {
                Item item = Item.getItemFromBlock(b);
                if (item != null) hiddenItems.add(item);
            }
        }
        return hiddenItems;
    }

    // Видалення рецептів: крафт і випалювання
    @SuppressWarnings("unchecked")
    public static void removeRecipes() {
        // повністю
        for (Item item : hiddenItems()) {
            remove(item);
        }
        // усі ванільні дошки (потім додамо одну свою)
        remove(Item.getItemFromBlock(Blocks.planks));
        // деревяні плити інших порід (meta 1-5), дубова (0) лишається
        remove(Item.getItemFromBlock(Blocks.wooden_slab), 1, 2, 3, 4, 5);
        // кварцова плита (meta 7 у stone_slab)
        remove(Item.getItemFromBlock(Blocks.stone_slab), 7);

        // випалювання: теракота з глини
        Map smelting = FurnaceRecipes.smelting().getSmeltingList();
        Iterator it = smelting.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry e = (Map.Entry) it.next();
            ItemStack out = (ItemStack) e.getValue();
            if (out != null && hiddenItems().contains(out.getItem())) {
                it.remove();
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static void remove(Item item, int... metas) {
        if (item == null) return;
        List<IRecipe> list = (List<IRecipe>) CraftingManager.getInstance().getRecipeList();
        Iterator<IRecipe> it = list.iterator();
        while (it.hasNext()) {
            ItemStack out = it.next().getRecipeOutput();
            if (out == null || out.getItem() != item) continue;
            if (metas.length == 0 || contains(metas, out.getItemDamage())) {
                it.remove();
            }
        }
    }

    private static boolean contains(int[] arr, int v) {
        for (int a : arr) if (a == v) return true;
        return false;
    }

    // Приховати цілі блоки з креативу
    public static void hideFromCreative() {
        for (Block b : hiddenBlocks()) {
            b.setCreativeTab(null);
            Item item = Item.getItemFromBlock(b);
            if (item != null) item.setCreativeTab(null);
        }
    }

    // Чи треба прибрати цей предмет зі списку креативу (використовує CreativeFilter)
    public static boolean isHiddenInCreative(ItemStack stack) {
        if (stack == null) return false;
        Item item = stack.getItem();
        if (item == null) return false;
        int meta = stack.getItemDamage();

        if (hiddenItems().contains(item)) return true;
        if (item == Item.getItemFromBlock(Blocks.planks)) return meta >= 1 && meta <= 5;
        if (item == Item.getItemFromBlock(Blocks.wooden_slab)) return meta >= 1 && meta <= 5;
        if (item == Item.getItemFromBlock(Blocks.stone_slab)) return meta == 7;
        return false;
    }
  }
