package com.newbeta.newbeta;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;

public class ModBlocks {

    public static Block charredWood;

    public static void init() {
        charredWood = new BlockCharredWood();
        GameRegistry.registerBlock(charredWood, "charred_wood");
    }
}
