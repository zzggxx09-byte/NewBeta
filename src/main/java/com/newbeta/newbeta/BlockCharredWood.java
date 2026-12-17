package com.newbeta.newbeta;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

// Обвуглене дерево: не горить, має окремий верх/низ і боки, при ламанні з шансом 20% дає деревне вугілля
public class BlockCharredWood extends Block {

    private static final float COAL_CHANCE = 0.2F;

    @SideOnly(Side.CLIENT)
    private IIcon sideIcon;

    @SideOnly(Side.CLIENT)
    private IIcon topIcon;

    public BlockCharredWood() {
        super(Material.wood);
        this.setHardness(2.0F);
        this.setResistance(5.0F);
        this.setStepSound(Block.soundTypeWood);
        this.setBlockName("charred_wood");
        this.setCreativeTab(CreativeTabs.tabBlock);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        // Якщо бокову текстуру назвеш charred_wood_side.png — підстав її замість charred_wood
        this.sideIcon = reg.registerIcon(NewBeta.MODID + ":charred_wood_side");
        this.topIcon = reg.registerIcon(NewBeta.MODID + ":charred_wood_top");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        // side: 0 = низ (DOWN), 1 = верх (UP), 2..5 = боки
        if (side == 0 || side == 1) {
            return this.topIcon;
        }
        return this.sideIcon;
    }

    // Сам блок не випадає, тільки шанс на деревне вугілля
    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z,
                                         int metadata, int fortune) {
        ArrayList<ItemStack> drops = new ArrayList<ItemStack>();
        if (world.rand.nextFloat() < COAL_CHANCE) {
            drops.add(new ItemStack(Items.coal, 1, 1)); // 1 = деревне вугілля
        }
        return drops;
    }
}
