package com.newbeta.newbeta;

import cpw.mods.fml.common.registry.GameRegistry;
import java.util.Iterator;
import java.util.List;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

public class ModRecipes {

    public static void init() {
        // 0. Видалення рецептів зі списку і приховування з креативу
        ContentFilter.removeRecipes();
        ContentFilter.hideFromCreative();

        // Blue Orchid -> лазурит (замість світло-синього барвника)
        replaceBlueOrchidRecipe();

        // 1. Спочатку видаляємо ванільні рецепти (порядок важливий!)
        removeRecipesFor(
                Items.wooden_sword, Items.wooden_pickaxe, Items.wooden_axe,
                Items.wooden_shovel, Items.wooden_hoe,
                Items.stone_sword, Items.stone_pickaxe, Items.stone_axe,
                Items.stone_shovel, Items.stone_hoe);

        // Ванільна броня більше не крафтиться
        removeRecipesFor(
                Items.leather_helmet, Items.leather_chestplate,
                Items.leather_leggings, Items.leather_boots,
                Items.iron_helmet, Items.iron_chestplate,
                Items.iron_leggings, Items.iron_boots,
                Items.golden_helmet, Items.golden_chestplate,
                Items.golden_leggings, Items.golden_boots,
                Items.diamond_helmet, Items.diamond_chestplate,
                Items.diamond_leggings, Items.diamond_boots);

        // 2. Cobblestone інструменти (булижник + палиці, без Plant Fiber)
        GameRegistry.addShapedRecipe(new ItemStack(ModItems.cobbleSword),
                "C", "C", "S",
                'C', Blocks.cobblestone, 'S', Items.stick);
        GameRegistry.addShapedRecipe(new ItemStack(ModItems.cobblePickaxe),
                "CCC", " S ", " S ",
                'C', Blocks.cobblestone, 'S', Items.stick);
        GameRegistry.addShapedRecipe(new ItemStack(ModItems.cobbleAxe),
                "CC", "CS", " S",
                'C', Blocks.cobblestone, 'S', Items.stick);
        GameRegistry.addShapedRecipe(new ItemStack(ModItems.cobbleHoe),
                "CC", " S", " S",
                'C', Blocks.cobblestone, 'S', Items.stick);

        // 3. Дерев'яні інструменти (дошки + палиці + Plant Fiber)
        addWithFiber(new ItemStack(Items.wooden_sword),   "P", "P", "S");
        addWithFiber(new ItemStack(Items.wooden_pickaxe), "PPP", " S ", " S ");
        addWithFiber(new ItemStack(Items.wooden_axe),     "PP", "PS", " S");
        addWithFiber(new ItemStack(Items.wooden_shovel),  "P", "S", "S");
        addWithFiber(new ItemStack(Items.wooden_hoe),     "PP", " S", " S");

        // 4. Кремінні інструменти (кремінь + палиці + Plant Fiber)
        addWithFiber(new ItemStack(ModItems.flintSword),   "F", "F", "S");
        addWithFiber(new ItemStack(ModItems.flintPickaxe), "FFF", " S ", " S ");
        addWithFiber(new ItemStack(ModItems.flintAxe),     "FF", "FS", " S");
        addWithFiber(new ItemStack(ModItems.flintShovel),  "F", "S", "S");
        addWithFiber(new ItemStack(ModItems.flintHoe),     "FF", " S", " S");

        // 5. Fiber Bow і Wooden Arrow
        // Лук: як ванільний, але замість нитки Plant Fiber
        GameRegistry.addShapedRecipe(new ItemStack(ModItems.fiberBow),
                " SF", "S F", " SF",
                'S', Items.stick, 'F', ModItems.plantFiber);
        // Стріла: палиця + пір'я (в будь-яких слотах) -> 4 стріли
        GameRegistry.addShapelessRecipe(new ItemStack(ModItems.woodenArrow, 4),
                Items.stick, Items.feather);

        // 6. Digging Stick: дві колоди одна на одній (будь-які), тільки якщо їжа ввімкнена
        if (ModConfig.foodEnabled) {
            GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModItems.diggingStick),
                    "L", "L", 'L', "logWood"));
        }

        // 7. Bomb: TNT в центрі, булижник з боків і знизу, нитка зверху -> 8 бомб
        GameRegistry.addShapedRecipe(new ItemStack(ModItems.bomb, 8),
                " S ", "CTC", " C ",
                'S', Items.string, 'T', Blocks.tnt, 'C', Blocks.cobblestone);

        // 8. Flint Knife: кремінь над палицею + Plant Fiber в будь-який вільний слот
        addWithFiber(new ItemStack(ModItems.flintKnife), "F", "S");

        // 9. Будь-яка колода -> 4 Oak Planks (Wood Planks)
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(Blocks.planks, 4, 0), "logWood"));

        // Heal Bag: Heart в центрі, нитка зверху, решта шкіра
        GameRegistry.addShapedRecipe(new ItemStack(ModItems.healBag),
                "LSL", "LHL", "LLL",
                'L', Items.leather, 'S', Items.string, 'H', ModItems.heart);

        // 10. Ремонт дерев'яних інструментів дошками
        GameRegistry.addRecipe(new WoodRepairRecipe());

        // Рюкзак: сундук по центру, 8 шкіри навколо
        GameRegistry.addShapedRecipe(new ItemStack(ItemBackpack.backpack),
                "LLL", "LCL", "LLL",
                'L', Items.leather, 'C', Blocks.chest);

        // Рятувальний жилет: шкіра з боків (2 зверху, 2 посередині), оранжева шерсть (метадата 1) — 1 по центру, 3 знизу
        GameRegistry.addShapedRecipe(new ItemStack(ItemLifeVest.lifeVest),
                "L L", "LWL", "WWW",
                'L', Items.leather, 'W', new ItemStack(Blocks.wool, 1, 1));

        // 11. Броня: як нагрудник
        GameRegistry.addShapedRecipe(new ItemStack(ItemArmorSet.leather),
                "M M", "MMM", "MMM", 'M', Items.leather);
        GameRegistry.addShapedRecipe(new ItemStack(ItemArmorSet.chain),
                "M M", "MMM", "MMM", 'M', Items.iron_ingot);
        GameRegistry.addShapedRecipe(new ItemStack(ItemArmorSet.golden),
                "M M", "MMM", "MMM", 'M', Items.gold_ingot);

        // Залізна й алмазна: середній ряд із блоків
        GameRegistry.addShapedRecipe(new ItemStack(ItemArmorSet.iron),
                "M M", "BBB", "MMM", 'M', Items.iron_ingot, 'B', Blocks.iron_block);
        GameRegistry.addShapedRecipe(new ItemStack(ItemArmorSet.diamond),
                "M M", "BBB", "MMM", 'M', Items.diamond, 'B', Blocks.diamond_block);
    }

    @SuppressWarnings("unchecked")
    private static void replaceBlueOrchidRecipe() {
        List<IRecipe> list = (List<IRecipe>) CraftingManager.getInstance().getRecipeList();
        Iterator<IRecipe> it = list.iterator();

        while (it.hasNext()) {
            IRecipe recipe = it.next();
            ItemStack out = recipe.getRecipeOutput();
            if (out == null) continue;

            if (out.getItem() == Items.dye && out.getItemDamage() == 12) {
                if (recipe instanceof ShapelessOreRecipe) {
                    ShapelessOreRecipe ore = (ShapelessOreRecipe) recipe;
                    for (Object input : ore.getInput()) {
                        if (matchesBlueOrchid(input)) {
                            it.remove();
                            break;
                        }
                    }
                } else if (recipe instanceof ShapedOreRecipe) {
                    ShapedOreRecipe ore = (ShapedOreRecipe) recipe;
                    for (Object input : ore.getInput()) {
                        if (matchesBlueOrchid(input)) {
                            it.remove();
                            break;
                        }
                    }
                }
            }
        }

        GameRegistry.addShapelessRecipe(
                new ItemStack(Items.dye, 1, 4),
                new ItemStack(Blocks.red_flower, 1, 1)
        );
    }

    private static boolean matchesBlueOrchid(Object input) {
        if (input instanceof ItemStack) {
            ItemStack s = (ItemStack) input;
            return s.getItem() == Item.getItemFromBlock(Blocks.red_flower) && s.getItemDamage() == 1;
        }
        if (input instanceof List) {
            for (Object o : (List<?>) input) {
                if (matchesBlueOrchid(o)) return true;
            }
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    private static void removeRecipesFor(Item... items) {
        List<IRecipe> list = (List<IRecipe>) CraftingManager.getInstance().getRecipeList();
        Iterator<IRecipe> it = list.iterator();
        while (it.hasNext()) {
            ItemStack out = it.next().getRecipeOutput();
            if (out == null) continue;
            for (Item item : items) {
                if (out.getItem() == item) {
                    it.remove();
                    break;
                }
            }
        }
    }

    private static ItemStack stackFor(char c) {
        if (c == 'C') return new ItemStack(Blocks.cobblestone);
        if (c == 'F') return new ItemStack(Items.flint);
        if (c == 'P') return new ItemStack(Blocks.planks, 1, 32767); // будь-які дошки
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
