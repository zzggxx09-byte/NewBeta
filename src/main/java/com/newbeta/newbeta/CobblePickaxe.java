package com.newbeta.newbeta;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class CobblePickaxe extends ItemPickaxe {

    public CobblePickaxe(ToolMaterial material) {
        super(material);
    }

    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
        boolean result = super.hitEntity(stack, target, attacker);
        if (!attacker.worldObj.isRemote) Unstable.damage(stack, attacker);
        return result;
    }

    @Override
    public boolean onBlockDestroyed(ItemStack stack, World world, Block block, int x, int y, int z, EntityLivingBase entity) {
        boolean result = super.onBlockDestroyed(stack, world, block, x, y, z, entity);
        if (!world.isRemote && block.getBlockHardness(world, x, y, z) != 0.0F) Unstable.damage(stack, entity);
        return result;
    }
}
