package com.newbeta.newbeta;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.world.World;

public class FlintKnife extends ItemSword {

    public FlintKnife(ToolMaterial material) {
        super(material);
    }

    @Override
    public boolean onBlockDestroyed(ItemStack stack, World world, Block block, int x, int y, int z, EntityLivingBase entity) {
        boolean result = super.onBlockDestroyed(stack, world, block, x, y, z, entity);
        // Трава має нульову твердість, тому ванільний меч її не зношується. Ніж зношується на 1.
        if (!world.isRemote && block == Blocks.tallgrass) {
            stack.damageItem(1, entity);
        }
        return result;
    }
}
