package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.BlockFlower;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.event.TextureStitchEvent;

import java.lang.reflect.Field;

public class VanillaTextureOverride {

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public void onTextureStitch(TextureStitchEvent.Post event) {
        if (event.map.getTextureType() == 0) {
            replacePoppyIcon(event.map, NewBeta.MODID + ":poppy");
        } else if (event.map.getTextureType() == 1) {
            replaceItemIcon(Items.wooden_axe, event.map, NewBeta.MODID + ":wooden_axe");
            replaceItemIcon(Items.wooden_hoe, event.map, NewBeta.MODID + ":wooden_hoe");
            replaceItemIcon(Items.wooden_shovel, event.map, NewBeta.MODID + ":wooden_shovel");
            replaceItemIcon(Items.wooden_pickaxe, event.map, NewBeta.MODID + ":wooden_pickaxe");
            replaceItemIcon(Items.wooden_sword, event.map, NewBeta.MODID + ":wooden_sword");
        }
    }

    @SideOnly(Side.CLIENT)
    private void replacePoppyIcon(IIconRegister register, String textureName) {
        IIcon poppyIcon = register.registerIcon(textureName);
        BlockFlower redFlower = Blocks.red_flower;

        for (Field field : BlockFlower.class.getDeclaredFields()) {
            if (field.getType() == IIcon[].class) {
                try {
                    field.setAccessible(true);
                    IIcon[] icons = (IIcon[]) field.get(redFlower);
                    if (icons != null && icons.length > 0) {
                        icons[0] = poppyIcon;
                    }
                } catch (Exception ignored) {
                }
            }
        }
    }

    @SideOnly(Side.CLIENT)
    private void replaceItemIcon(Item item, IIconRegister register, String textureName) {
        if (item == null) {
            return;
        }
        IIcon newIcon = register.registerIcon(textureName);

        for (Field field : Item.class.getDeclaredFields()) {
            if (field.getType() == IIcon.class) {
                try {
                    field.setAccessible(true);
                    field.set(item, newIcon);
                } catch (Exception ignored) {
                }
            }
        }

        for (Field field : item.getClass().getDeclaredFields()) {
            if (field.getType() == IIcon.class) {
                try {
                    field.setAccessible(true);
                    field.set(item, newIcon);
                } catch (Exception ignored) {
                }
            }
        }
    }
}
