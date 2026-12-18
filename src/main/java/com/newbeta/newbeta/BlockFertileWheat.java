package com.newbeta.newbeta;

import net.minecraft.block.Block;
import net.minecraft.block.BlockCrops;
import net.minecraft.init.Blocks;

// Пшениця, що росте на Fertile Dirt (виглядає й дає урожай як ванільна)
public class BlockFertileWheat extends BlockCrops {

    public BlockFertileWheat() {
        super();
        this.setBlockName("fertile_wheat");
        this.setBlockTextureName("wheat"); // ванільні текстури wheat_stage_0..7
    }

    // Де може рости: Fertile Dirt і звичайна грядка
    @Override
    protected boolean canPlaceBlockOn(Block ground) {
        return ground == ModBlocks.fertileDirt || ground == Blocks.farmland;
    }
}
