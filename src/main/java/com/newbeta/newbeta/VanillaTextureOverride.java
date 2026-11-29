package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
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
            IIcon poppyIcon = icons.get("poppy");
            if (poppyIcon != null) {
                replacePoppyIcon(poppyIcon);
            }
        } else if (event.map.getTextureType() == 1) {
            applyItemIcon(Items.wooden_axe, icons.get("wooden_axe"));
            applyItemIcon(Items.wooden_hoe, icons.get("wooden_hoe"));
            applyItemIcon(Items.wooden_shovel, icons.get("wooden_shovel"));
            applyItemIcon(Items.wooden_pickaxe, icons.get("wooden_pickaxe"));
            applyItemIcon(Items.wooden_sword, icons.get("wooden_sword"));
        }
    }

    @SideOnly(Side.CLIENT)
    private void replacePoppyIcon(IIcon poppyIcon) {
        BlockFlower redFlower = Blocks.red_flower;
        for (Field field : BlockFlower.class.getDeclaredFields()) {
            if (field.getType() == IIcon[].class) {
                try {
                    field.setAccessible(true);
                    IIcon[] arr = (IIcon[]) field.get(redFlower);
                    if (arr != null && arr.length > 0) {
                        arr[0] = poppyIcon;
                    }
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
