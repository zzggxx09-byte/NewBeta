package com.newbeta.newbeta;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

// Родюча земля: насіння пшениці й гарбуза садиться одразу
public class BlockFertileDirt extends Block {

    // Звук кроків = звук ламання землі
    public static final Block.SoundType SOUND = new Block.SoundType("gravel", 1.0F, 1.0F) {
        @Override
        public String getStepResourcePath() {
            return "dig.gravel";
        }
    };

    public BlockFertileDirt() {
        super(Material.ground);
        this.setHardness(0.5F);
        this.setStepSound(SOUND);
        this.setBlockName("fertile_dirt");
        this.setBlockTextureName(NewBeta.MODID + ":fertile_dirt");
        this.setCreativeTab(CreativeTabs.tabBlock);
        this.setHarvestLevel("shovel", 0);
    }

    // ПКМ з насінням по верху блока
    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player,
                                    int side, float hitX, float hitY, float hitZ) {
        ItemStack held = player.getCurrentEquippedItem();
        if (held == null || side != 1) return false;

        Block crop;
        if (held.getItem() == Items.wheat_seeds) {
            crop = Blocks.wheat;
        } else if (held.getItem() == Items.pumpkin_seeds) {
            crop = Blocks.pumpkin_stem;
        } else {
            return false;
        }

        if (!world.isAirBlock(x, y + 1, z)) return false;

        if (!world.isRemote) {
            // Земля одразу стає вологою грядкою, зверху росте рослина
            world.setBlock(x, y, z, Blocks.farmland, 7, 3);
            world.setBlock(x, y + 1, z, crop, 0, 3);
            world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "dig.gravel", 1.0F, 1.0F);

            if (!player.capabilities.isCreativeMode) {
                held.stackSize--;
            }
        }
        return true;
    }
}
