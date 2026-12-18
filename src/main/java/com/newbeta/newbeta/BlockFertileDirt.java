package com.newbeta.newbeta;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.EnumPlantType;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.util.ForgeDirection;

// Родюча земля: насіння пшениці садиться одразу, блок не змінюється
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

    // Тримає польові культури і вважається зволоженою (ростуть швидше)
    @Override
    public boolean canSustainPlant(IBlockAccess world, int x, int y, int z,
                                   ForgeDirection direction, IPlantable plantable) {
        if (plantable.getPlantType(world, x, y + 1, z) == EnumPlantType.Crop) {
            return true;
        }
        return super.canSustainPlant(world, x, y, z, direction, plantable);
    }

    @Override
    public boolean isFertile(World world, int x, int y, int z) {
        return true;
    }

    // ПКМ з насінням пшениці по верху блока
    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player,
                                    int side, float hitX, float hitY, float hitZ) {
        ItemStack held = player.getCurrentEquippedItem();
        if (held == null || held.getItem() != Items.wheat_seeds || side != 1) return false;
        if (!world.isAirBlock(x, y + 1, z)) return false;

        if (!world.isRemote) {
            world.setBlock(x, y + 1, z, ModBlocks.fertileWheat, 0, 3);
            world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "dig.gravel", 1.0F, 1.0F);

            if (!player.capabilities.isCreativeMode) {
                held.stackSize--;
            }
        }
        return true;
    }
}
