package com.newbeta.newbeta;

import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

public class WoodRepairRecipe implements IRecipe {

    // Скільки дошок потрібно, щоб відремонтувати інструмент повністю
    private static final int PLANKS_FOR_FULL_REPAIR = 3;

    private static boolean isWoodTool(ItemStack stack) {
        Item item = stack.getItem();
        String material = null;
        if (item instanceof ItemTool) {
            material = ((ItemTool) item).getToolMaterialName();
        } else if (item instanceof ItemSword) {
            material = ((ItemSword) item).getToolMaterialName();
        } else if (item instanceof ItemHoe) {
            material = ((ItemHoe) item).getToolMaterialName();
        }
        return "WOOD".equals(material);
    }

    private static boolean isPlank(ItemStack stack) {
        int plankId = OreDictionary.getOreID("plankWood");
        for (int id : OreDictionary.getOreIDs(stack)) {
            if (id == plankId) return true;
        }
        return false;
    }

    private static ItemStack findTool(InventoryCrafting inv) {
        for (int i = 0; i < inv.getSizeInventory(); i++) {
            ItemStack s = inv.getStackInSlot(i);
            if (s != null && isWoodTool(s)) return s;
        }
        return null;
    }

    // Повертає кількість дошок, якщо розкладка вірна, інакше 0
    private static int check(InventoryCrafting inv) {
        ItemStack tool = null;
        int planks = 0;
        for (int i = 0; i < inv.getSizeInventory(); i++) {
            ItemStack s = inv.getStackInSlot(i);
            if (s == null) continue;
            if (isWoodTool(s)) {
                if (tool != null) return 0; // тільки один інструмент
                tool = s;
            } else if (isPlank(s)) {
                planks++;
            } else {
                return 0; // стороннє в сітці
            }
        }
        if (tool == null || !tool.isItemDamaged()) return 0;
        if (planks < 1 || planks > PLANKS_FOR_FULL_REPAIR) return 0;
        return planks;
    }

    @Override
    public boolean matches(InventoryCrafting inv, World world) {
        return check(inv) > 0;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inv) {
        int planks = check(inv);
        ItemStack tool = findTool(inv);
        if (planks == 0 || tool == null) return null;

        ItemStack result = tool.copy();
        int perPlank = (tool.getMaxDamage() + PLANKS_FOR_FULL_REPAIR - 1) / PLANKS_FOR_FULL_REPAIR;
        int newDamage = Math.max(0, tool.getItemDamage() - perPlank * planks);
        result.setItemDamage(newDamage);
        return result;
    }

    @Override
    public int getRecipeSize() {
        return 4;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return new ItemStack(Items.wooden_pickaxe);
    }
}
