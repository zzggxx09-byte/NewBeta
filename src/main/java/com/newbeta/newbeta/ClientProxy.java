package com.newbeta.newbeta;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.entity.RenderSnowball;
import net.minecraftforge.common.MinecraftForge;

@SideOnly(Side.CLIENT)
public class ClientProxy {

    public static void init() {
        // Бомба: відображення в польоті
        RenderingRegistry.registerEntityRenderingHandler(EntityBomb.class, new RenderSnowball(ModItems.bomb));

        // Фільтр списку креативу (прибрані блоки й варіанти)
        FMLCommonHandler.instance().bus().register(new CreativeFilter());

        // Ховає смужку голоду
        MinecraftForge.EVENT_BUS.register(new ClientHandler());
    }
}
