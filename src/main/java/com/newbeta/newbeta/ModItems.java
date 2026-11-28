package com.newbeta.newbeta;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.EnumHelper;

public class ModItems {

    public static Item plantFiber;
    public static Item cobbleSword;
    public static Item cobblePickaxe;
    public static Item cobbleAxe;
    public static Item cobbleHoe;

    public static Item.ToolMaterial COBBLE_UNSTABLE;

    public static void init() {
        plantFiber = new Item()
                .setUnlocalizedName("plant_fiber")
                .setTextureName(NewBeta.MODID + ":plant_fiber")
                .setCreativeTab(CreativeTabs.tabMaterials);
        GameRegistry.registerItem(plantFiber, "plant_fiber");

        // Як у каменю: рівень 1, 131 міцності, швидкість 4, шкода 1, зачарування 5
        COBBLE_UNSTABLE = EnumHelper.addToolMaterial("COBBLE_UNSTABLE", 1, 131, 4.0F, 1.0F, 5);
        COBBLE_UNSTABLE.setRepairItem(new ItemStack(Blocks.cobblestone));

        cobbleSword = new CobbleSword(COBBLE_UNSTABLE)
                .setUnlocalizedName("cobblestone_sword")
                .setTextureName(NewBeta.MODID + ":cobblestone_sword")
                .setCreativeTab(CreativeTabs.tabCombat);
        GameRegistry.registerItem(cobbleSword, "cobblestone_sword");

        cobblePickaxe = new CobblePickaxe(COBBLE_UNSTABLE)
                .setUnlocalizedName("cobblestone_pickaxe")
                .setTextureName(NewBeta.MODID + ":cobblestone_pickaxe")
                .setCreativeTab(CreativeTabs.tabTools);
        GameRegistry.registerItem(cobblePickaxe, "cobblestone_pickaxe");

        cobbleAxe = new CobbleAxe(COBBLE_UNSTABLE)
                .setUnlocalizedName("cobblestone_axe")
                .setTextureName(NewBeta.MODID + ":cobblestone_axe")
                .setCreativeTab(CreativeTabs.tabTools);
        GameRegistry.registerItem(cobbleAxe, "cobblestone_axe");

                cobbleHoe = new CobbleHoe(COBBLE_UNSTABLE)
                .setUnlocalizedName("cobblestone_hoe")
                .setTextureName(NewBeta.MODID + ":cobblestone_hoe")
                .setCreativeTab(CreativeTabs.tabTools);
        GameRegistry.registerItem(cobbleHoe, "cobblestone_hoe");
    }
}
