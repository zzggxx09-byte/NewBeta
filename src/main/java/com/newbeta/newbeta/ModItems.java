package com.newbeta.newbeta;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraftforge.common.util.EnumHelper;


public class ModItems {

    public static Item plantFiber;
    public static Item cobbleSword;
    public static Item cobblePickaxe;
    public static Item cobbleAxe;
    public static Item cobbleHoe;
    public static Item flintSword;
    public static Item flintPickaxe;
    public static Item flintAxe;
    public static Item flintShovel;
    public static Item flintHoe;
    public static Item fiberBow;
    public static Item woodenArrow;
    public static Item diggingStick;
    public static Item.ToolMaterial DIGGING_STICK;
    public static Item bomb;
    public static Item flintKnife;
    public static Item.ToolMaterial FLINT_KNIFE;
    public static Item heart;
    public static Item healBag;

    public static Item.ToolMaterial FLINT;

    public static Item.ToolMaterial COBBLE_UNSTABLE;

    public static void init() {
        plantFiber = new Item()
                .setUnlocalizedName("plant_fiber")
                .setTextureName(NewBeta.MODID + ":plant_fiber")
                .setCreativeTab(CreativeTabs.tabMaterials);
        GameRegistry.registerItem(plantFiber, "plant_fiber");

        // Як у каменю: рівень 1, 131 міцності, швидкість 4, шкода 1, зачарування 5
        COBBLE_UNSTABLE = EnumHelper.addToolMaterial("COBBLE_UNSTABLE", 1,70, 4.0F, 1.0F, 5);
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

        // Кремінь: як у каменю: рівень 1, 131 міцності, швидкість 4, шкода 1
        FLINT = EnumHelper.addToolMaterial("FLINT", 1, 131, 4.0F, 1.0F, 5);
        FLINT.setRepairItem(new ItemStack(Items.flint));

        flintSword = new ItemSword(FLINT)
                .setUnlocalizedName("flint_sword")
                .setTextureName(NewBeta.MODID + ":flint_sword")
                .setCreativeTab(CreativeTabs.tabCombat);
        GameRegistry.registerItem(flintSword, "flint_sword");

        flintPickaxe = new ItemPickaxe(FLINT) {}
                .setUnlocalizedName("flint_pickaxe")
                .setTextureName(NewBeta.MODID + ":flint_pickaxe")
                .setCreativeTab(CreativeTabs.tabTools);
        GameRegistry.registerItem(flintPickaxe, "flint_pickaxe");

        flintAxe = new ItemAxe(FLINT) {}
                .setUnlocalizedName("flint_axe")
                .setTextureName(NewBeta.MODID + ":flint_axe")
                .setCreativeTab(CreativeTabs.tabTools);
        GameRegistry.registerItem(flintAxe, "flint_axe");

        flintShovel = new ItemSpade(FLINT) {}
                .setUnlocalizedName("flint_shovel")
                .setTextureName(NewBeta.MODID + ":flint_shovel")
                .setCreativeTab(CreativeTabs.tabTools);
        GameRegistry.registerItem(flintShovel, "flint_shovel");

        flintHoe = new ItemHoe(FLINT)
                .setUnlocalizedName("flint_hoe")
                .setTextureName(NewBeta.MODID + ":flint_hoe")
                .setCreativeTab(CreativeTabs.tabTools);
        GameRegistry.registerItem(flintHoe, "flint_hoe");

                fiberBow = new FiberBow()
                .setUnlocalizedName("fiber_bow")
                .setTextureName(NewBeta.MODID + ":fiber_bow")
                .setCreativeTab(CreativeTabs.tabCombat);
        GameRegistry.registerItem(fiberBow, "fiber_bow");

        woodenArrow = new Item()
                .setUnlocalizedName("wooden_arrow")
                .setTextureName(NewBeta.MODID + ":wooden_arrow")
                .setCreativeTab(CreativeTabs.tabCombat);
        GameRegistry.registerItem(woodenArrow, "wooden_arrow");

                // Рівень 0, 131 міцності, швидкість 1.4 (рука 1.0, дерев'яна лопата 2.0)
        DIGGING_STICK = EnumHelper.addToolMaterial("DIGGING_STICK", 0, 131, 1.4F, 0.0F, 5);

        diggingStick = new ItemSpade(DIGGING_STICK) {}
                .setUnlocalizedName("digging_stick")
                .setTextureName(NewBeta.MODID + ":digging_stick")
                .setCreativeTab(CreativeTabs.tabTools)
                .setFull3D();
        GameRegistry.registerItem(diggingStick, "digging_stick");

                bomb = new ItemBomb()
                .setUnlocalizedName("bomb")
                .setTextureName(NewBeta.MODID + ":bomb")
                .setCreativeTab(CreativeTabs.tabCombat);
        GameRegistry.registerItem(bomb, "bomb");

                // Ніж: урон 4 (як дерев'яний меч), міцність 35
        FLINT_KNIFE = EnumHelper.addToolMaterial("FLINT_KNIFE", 0, 35, 2.0F, 0.0F, 5);
        FLINT_KNIFE.setRepairItem(new ItemStack(Items.flint));

                flintKnife = new FlintKnife(FLINT_KNIFE)
                .setUnlocalizedName("flint_knife")
                .setTextureName(NewBeta.MODID + ":flint_knife")
                .setCreativeTab(CreativeTabs.tabCombat);
        GameRegistry.registerItem(flintKnife, "flint_knife");

                heart = new ItemHeart()
                .setUnlocalizedName("heart")
                .setTextureName(NewBeta.MODID + ":heart")
                .setCreativeTab(CreativeTabs.tabMisc);
        GameRegistry.registerItem(heart, "heart");

                healBag = new ItemHealBag()
                .setUnlocalizedName("heal_bag")
                .setTextureName(NewBeta.MODID + ":heal_bag")
                .setCreativeTab(CreativeTabs.tabMisc);
        GameRegistry.registerItem(healBag, "heal_bag");

        ItemArmorSet.register();
    }
}
