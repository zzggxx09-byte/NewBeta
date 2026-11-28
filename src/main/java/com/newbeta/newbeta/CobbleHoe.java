package com.newbeta.newbeta;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class CobbleHoe extends ItemHoe {

    public CobbleHoe(ToolMaterial material) {
        super(material);
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
        boolean tilled = super.onItemUse(stack, player, world, x, y, z, side, hitX, hitY, hitZ);
        if (tilled && !world.isRemote) Unstable.damage(stack, player);
        return tilled;
    }
}
