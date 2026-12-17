package com.newbeta.newbeta;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.input.Keyboard;

@SideOnly(Side.CLIENT)
public class BackpackClient {

    private final KeyBinding openKey =
            new KeyBinding("key.backpack", Keyboard.KEY_B, "key.categories.newbeta");

    public void init() {
        ClientRegistry.registerKeyBinding(openKey);
        FMLCommonHandler.instance().bus().register(this);
        MinecraftForge.EVENT_BUS.register(this);
    }

    // Клавіша B
    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent event) {
        if (openKey.isPressed()) {
            BackpackNetwork.CHANNEL.sendToServer(new BackpackNetwork.OpenMessage());
        }
    }

    // Не звужуємо екран від сповільнення рюкзака (як від зілля)
    @SubscribeEvent
    public void onFov(FOVUpdateEvent event) {
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player == null) return;

        IAttributeInstance speed =
                player.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
        if (speed.getModifier(BackpackHandler.SLOW_ID) == null) return;

        double walk = player.capabilities.getWalkSpeed();
        double with = speed.getAttributeValue();
        double without = with / (1.0D + BackpackHandler.SLOW);

        double fWith = (with / walk + 1.0D) / 2.0D;
        double fWithout = (without / walk + 1.0D) / 2.0D;
        event.newfov = (float) (event.fov * fWithout / fWith);
    }
}
