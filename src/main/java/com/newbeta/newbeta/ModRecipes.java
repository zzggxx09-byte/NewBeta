package com.newbeta.newbeta;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.ShapedRecipes;

public class ModRecipes {

    public static void init() {
        addWithFiber(new ItemStack(ModItems.cobbleSword),   "C", "C", "S");
        addWithFiber(new ItemStack(ModItems.cobblePickaxe), "CCC", " S ", " S ");
        addWithFiber(new ItemStack(ModItems.cobbleAxe),     "CC", "CS", " S");
        addWithFiber(new ItemStack(ModItems.cobbleHoe),     "CC", " S", " S");

        GameRegistry.addRecipe(new WoodRepairRecipe());
    }

    private static ItemStack stackFor(char c) {
        if (c == 'C') return new ItemStack(Blocks.cobblestone);
        if (c == 'S') return new ItemStack(Items.stick);
        return null;
    }

    // Реєструє рецепт для всіх позицій фігури в сітці 3x3
    // і для кожного вільного слота, куди можна покласти Plant Fiber
    private static void addWithFiber(ItemStack result, String... rows) {
        int h = rows.length;
        int w = rows[0].length();
        for (int oy = 0; oy <= 3 - h; oy++) {
            for (int ox = 0; ox <= 3 - w; ox++) {
                ItemStack[] base = new ItemStack[9];
                for (int r = 0; r < h; r++) {
                    for (int c = 0; c < w; c++) {
                        base[(oy + r) * 3 + ox + c] = stackFor(rows[r].charAt(c));
                    }
                }
                for (int i = 0; i < 9; i++) {
                    if (base[i] == null) {
                        ItemStack[] grid = base.clone();
                        grid[i] = new ItemStack(ModItems.plantFiber);
                        GameRegistry.addRecipe(new ShapedRecipes(3, 3, grid, result.copy()));
                    }
                }
            }
        }
    }
}
