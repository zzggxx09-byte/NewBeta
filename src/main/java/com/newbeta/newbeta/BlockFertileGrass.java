package com.newbeta.newbeta;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

// Родюча трава: лопатою знімається покрив і лишається Fertile Dirt
public class BlockFertileGrass extends Block {

    public static final Block.SoundType SOUND = new Block.SoundType("grass", 1.0F, 1.0F) {
        @Override
        public String getStepResourcePath() {
            return "dig.gravel";
        }
    };

    private IIcon top;
    private IIcon side;
    private IIcon bottom;

    public BlockFertileGrass() {
        super(Material.grass);
        this.setHardness(0.6F);
        this.setStepSound(SOUND);
        this.setBlockName("fertile_grass");
        this.setCreativeTab(CreativeTabs.tabBlock);
        this.setHarvestLevel("shovel", 0);
    }

    @Override
    public void registerBlockIcons(IIconRegister register) {
        top = register.registerIcon(NewBeta.MODID + ":fertile_grass_top");
        side = register.registerIcon(NewBeta.MODID + ":fertile_grass_side");
        bottom = register.registerIcon(NewBeta.MODID + ":fertile_dirt");
    }

    @Override
    public IIcon getIcon(int face, int meta) {
        if (face == 1) return top;
        if (face == 0) return bottom;
        return side;
    }

    // Ламається в Fertile Dirt
    @Override
    public Item getItemDropped(int meta, Random rand, int fortune) {
        return Item.getItemFromBlock(ModBlocks.fertileDirt);
    }

    // Лопата знімає траву
    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player,
                                    int face, float hitX, float hitY, float hitZ) {
        ItemStack held = player.getCurrentEquippedItem();
        if (held == null || !(held.getItem() instanceof ItemSpade)) return false;

        if (!world.isRemote) {
            world.setBlock(x, y, z, ModBlocks.fertileDirt);
            world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "dig.gravel", 1.0F, 1.0F);
            held.damageItem(1, player);
        }
        return true;
    }
}
