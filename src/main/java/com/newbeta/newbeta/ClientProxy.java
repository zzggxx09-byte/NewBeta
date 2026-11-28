package com.newbeta.newbeta;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.entity.RenderSnowball;

@SideOnly(Side.CLIENT)
public class ClientProxy {

    public static void init() {
        RenderingRegistry.registerEntityRenderingHandler(EntityBomb.class, new RenderSnowball(ModItems.bomb));
        FMLCommonHandler.instance().bus().register(new CreativeFilter());
    }
}
