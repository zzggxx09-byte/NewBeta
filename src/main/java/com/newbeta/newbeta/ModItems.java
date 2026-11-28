package com.newbeta.newbeta;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

public class ModItems {

    public static Item plantFiber;

    public static void init() {
        plantFiber = new Item()
                .setUnlocalizedName("plant_fiber")
                .setTextureName(NewBeta.MODID + ":plant_fiber")
                .setCreativeTab(CreativeTabs.tabMaterials);

        GameRegistry.registerItem(plantFiber, "plant_fiber");
    }
}
