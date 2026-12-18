package com.newbeta.newbeta;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;

public class ModBlocks {

    public static Block charredWood;
    public static Block fertileDirt;
    public static Block fertileGrass;

    public static void init() {
        charredWood = new BlockCharredWood();
        GameRegistry.registerBlock(charredWood, "charred_wood");

        fertileDirt = new BlockFertileDirt();
        GameRegistry.registerBlock(fertileDirt, "fertile_dirt");

        fertileGrass = new BlockFertileGrass();
        GameRegistry.registerBlock(fertileGrass, "fertile_grass");
    }
}
