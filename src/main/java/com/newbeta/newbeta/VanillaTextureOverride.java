package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFlower;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.event.TextureStitchEvent;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

public class VanillaTextureOverride {

    private final Map<String, IIcon> icons = new HashMap<String, IIcon>();

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public void onTextureStitchPre(TextureStitchEvent.Pre event) {
        if (event.map.getTextureType() == 0) {
            icons.put("poppy", event.map.registerIcon(NewBeta.MODID + ":poppy"));
            icons.put("blue_orchid", event.map.registerIcon(NewBeta.MODID + ":blue_orchid"));
            icons.put("cobblestone", event.map.registerIcon(NewBeta.MODID + ":cobblestone"));
            icons.put("gravel", event.map.registerIcon(NewBeta.MODID + ":gravel"));
        } else if (event.map.getTextureType() == 1) {
            icons.put("wooden_axe", event.map.registerIcon(NewBeta.MODID + ":wooden_axe"));
            icons.put("wooden_hoe", event.map.registerIcon(NewBeta.MODID + ":wooden_hoe"));
            icons.put("wooden_shovel", event.map.registerIcon(NewBeta.MODID + ":wooden_shovel"));
            icons.put("wooden_pickaxe", event.map.registerIcon(NewBeta.MODID + ":wooden_pickaxe"));
            icons.put("wooden_sword", event.map.registerIcon(NewBeta.MODID + ":wooden_sword"));
        }
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public void onTextureStitchPost(TextureStitchEvent.Post event) {
        if (event.map.getTextureType() == 0) {
            replaceFlowerIcon(Blocks.red_flower, 0, icons.get("poppy"));
            replaceFlowerIcon(Blocks.red_flower, 1, icons.get("blue_orchid")); // Blue Orchid
            applyBlockIcon(Blocks.cobblestone, icons.get("cobblestone"));
            applyBlockIcon(Blocks.gravel, icons.get("gravel"));
        } else if (event.map.getTextureType() == 1) {
            applyItemIcon(Items.wooden_axe, icons.get("wooden_axe"));
            applyItemIcon(Items.wooden_hoe, icons.get("wooden_hoe"));
            applyItemIcon(Items.wooden_shovel, icons.get("wooden_shovel"));
            applyItemIcon(Items.wooden_pickaxe, icons.get("wooden_pickaxe"));
            applyItemIcon(Items.wooden_sword, icons.get("wooden_sword"));
        }
    }

    @SideOnly(Side.CLIENT)
    private void replaceFlowerIcon(BlockFlower flowerBlock, int index, IIcon newIcon) {
        if (flowerBlock == null || newIcon == null) {
            return;
        }
        for (Field field : BlockFlower.class.getDeclaredFields()) {
            if (field.getType() == IIcon[].class) {
                try {
                    field.setAccessible(true);
                    IIcon[] arr = (IIcon[]) field.get(flowerBlock);
                    if (arr != null && index >= 0 && index < arr.length) {
                        arr[index] = newIcon;
                    }
                } catch (Exception ignored) {
                }
            }
        }
    }

    @SideOnly(Side.CLIENT)
    private void applyBlockIcon(Block block, IIcon newIcon) {
        if (block == null || newIcon == null) {
            return;
        }
        for (Field field : Block.class.getDeclaredFields()) {
            if (field.getType() == IIcon.class) {
                try {
                    field.setAccessible(true);
                    field.set(block, newIcon);
                } catch (Exception ignored) {
                }
            }
        }
        for (Field field : block.getClass().getDeclaredFields()) {
            if (field.getType() == IIcon.class) {
                try {
                    field.setAccessible(true);
                    field.set(block, newIcon);
                } catch (Exception ignored) {
                }
            }
        }
    }

    @SideOnly(Side.CLIENT)
    private void applyItemIcon(Item item, IIcon newIcon) {
        if (item == null || newIcon == null) {
            return;
        }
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
