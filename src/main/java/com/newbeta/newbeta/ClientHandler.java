package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraftforge.client.GuiIngameForge;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

@SideOnly(Side.CLIENT)
public class ClientHandler {

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Pre event) {
        // Ховаємо смужку голоду і смужку досвіду (з числом рівня)
        if (event.type == RenderGameOverlayEvent.ElementType.FOOD
                || event.type == RenderGameOverlayEvent.ElementType.EXPERIENCE) {
            event.setCanceled(true);
        }

        // Опускаємо сердечки (і броню над ними) до панелі швидкого доступу
        // Ванільна висота 39, у Beta 32. Праву сторону теж, щоб бульбашки повітря були на рівні сердець
        if (event.type == RenderGameOverlayEvent.ElementType.ARMOR) {
            GuiIngameForge.left_height = 32;
            GuiIngameForge.right_height = 32;
        }
    }
}
