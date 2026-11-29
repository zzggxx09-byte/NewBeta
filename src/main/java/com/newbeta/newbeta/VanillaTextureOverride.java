package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.event.TextureStitchEvent;

import java.lang.reflect.Field;

public class VanillaTextureOverride {

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public void onTextureStitch(TextureStitchEvent.Post event) {
        if (event.map.getTextureType() != 1) {
            return; // 1 = текстури предметів (items)
        }

        replaceIcon(Items.wooden_axe, event.map, NewBeta.MODID + ":wooden_axe");
        replaceIcon(Items.wooden_hoe, event.map, NewBeta.MODID + ":wooden_hoe");
        replaceIcon(Items.wooden_shovel, event.map, NewBeta.MODID + ":wooden_shovel");
        replaceIcon(Items.wooden_pickaxe, event.map, NewBeta.MODID + ":wooden_pickaxe");
        replaceIcon(Items.wooden_sword, event.map, NewBeta.MODID + ":wooden_sword");
    }

    @SideOnly(Side.CLIENT)
    private void replaceIcon(Item item, IIconRegister register, String textureName) {
        if (item == null) {
            return;
        }
        IIcon newIcon = register.registerIcon(textureName);
        item.itemIcon = newIcon;

        // Для деяких інструментів іконка може зберігатися в окремому полі класу (наприклад, field_150997_a у ItemHoe)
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
