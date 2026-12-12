package com.newbeta.newbeta;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Iterator;
import net.minecraft.client.renderer.entity.RenderSnowball;
import net.minecraft.item.Item;
import net.minecraft.item.ItemSword;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.common.MinecraftForge;

@SideOnly(Side.CLIENT)
public class ClientProxy {

    public static void init() {
        // Бомба: відображення в польоті
        RenderingRegistry.registerEntityRenderingHandler(EntityBomb.class, new RenderSnowball(ModItems.bomb));

        // Фільтр списку креативу
        FMLCommonHandler.instance().bus().register(new CreativeFilter());

        // HUD (смужки голоду й досвіду, висота сердець)
        MinecraftForge.EVENT_BUS.register(new ClientHandler());

        MinecraftForge.EVENT_BUS.register(new RightArmSwordAnimHandler());

        MinecraftForge.EVENT_BUS.register(new DifficultyClient());

        // Приціл меча
        MinecraftForge.EVENT_BUS.register(new SwordCrosshair());

        // Мечі: власний рендер і анімація удару
        IItemRenderer swordRenderer = new SwordRenderer();
        Iterator it = Item.itemRegistry.iterator();
        while (it.hasNext()) {
            Object o = it.next();
            if (o instanceof ItemSword) {
                MinecraftForgeClient.registerItemRenderer((Item) o, swordRenderer);
            }
        }
        FMLCommonHandler.instance().bus().register(new SwordClient());
    }
}
