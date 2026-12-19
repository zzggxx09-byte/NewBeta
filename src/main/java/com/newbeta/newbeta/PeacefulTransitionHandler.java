package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiOptionButton;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.WorldServer;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

@SideOnly(Side.CLIENT)
public class PeacefulTransitionHandler {

    private static final long DURATION_MS = 180_000L; // 3 хвилини
    private static final ResourceLocation PEACEFUL_HEARTS =
            new ResourceLocation(NewBeta.MODID, "textures/gui/peaceful_hearts.png");

    private static boolean pending = false;
    private static long endTimeMs = 0L;
    private static boolean prevMouseDown = false;

    @SubscribeEvent
    public void onDrawScreenPost(GuiScreenEvent.DrawScreenEvent.Post event) {
        if (!(event.gui instanceof GuiOptions)) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null || mc.thePlayer == null) return;
        if (mc.theWorld.getWorldInfo().isHardcoreModeEnabled()) return;

        GuiButton diffBtn = findDifficultyButton((GuiOptions) event.gui);
        if (diffBtn == null) return;

        // Обробка кліку по кнопці Difficulty (надійніше за ActionPerformedEvent.Pre у частині 1.7.10)
        boolean mouseDown = Mouse.isButtonDown(0);
        if (mouseDown && !prevMouseDown && isMouseOver(diffBtn, event.mouseX, event.mouseY)) {
            if (pending) {
                prevMouseDown = mouseDown;
                return;
            }
            if (mc.gameSettings.difficulty != EnumDifficulty.PEACEFUL) {
                pending = true;
                endTimeMs = System.currentTimeMillis() + DURATION_MS;
                NewBeta.LOGGER.info("[PeacefulTransition] Started 3:00 timer");
            }
        }
        prevMouseDown = mouseDown;

        if (pending) {
            long remaining = Math.max(0L, endTimeMs - System.currentTimeMillis());
            long totalSec = (remaining + 999L) / 1000L;
            diffBtn.enabled = false;
            diffBtn.displayString = String.format("Peaceful in %d:%02d", totalSec / 60L, totalSec % 60L);
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !pending) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null || mc.thePlayer == null) {
            pending = false;
            return;
        }

        if (System.currentTimeMillis() < endTimeMs) return;

        applyPeaceful(mc);
        pending = false;
    }

    private void applyPeaceful(Minecraft mc) {
        IntegratedServer server = mc.getIntegratedServer();
        if (server != null && server.worldServers != null) {
            for (WorldServer world : server.worldServers) {
                if (world != null) {
                    world.difficultySetting = EnumDifficulty.PEACEFUL;
                }
            }
        }

        mc.gameSettings.difficulty = EnumDifficulty.PEACEFUL;
        if (mc.theWorld != null) {
            mc.theWorld.difficultySetting = EnumDifficulty.PEACEFUL;
        }
        mc.gameSettings.saveOptions();

        if (mc.thePlayer != null) {
            mc.thePlayer.addChatMessage(new ChatComponentText("Game difficulty changed to peaceful"));
        }
        NewBeta.LOGGER.info("[PeacefulTransition] Difficulty changed to PEACEFUL");
    }

    @SubscribeEvent
    public void onRenderOverlayPre(RenderGameOverlayEvent.Pre event) {
        if (event.type != RenderGameOverlayEvent.ElementType.HEALTH) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null || mc.thePlayer == null) return;
        if (mc.theWorld.difficultySetting != EnumDifficulty.PEACEFUL) return;

        mc.getTextureManager().bindTexture(PEACEFUL_HEARTS);
        GL11.glColor4f(1F, 1F, 1F, 1F);
    }

    private GuiButton findDifficultyButton(GuiOptions gui) {
        for (Object obj : getButtonList(gui)) {
            if (obj instanceof GuiOptionButton) {
                GuiOptionButton btn = (GuiOptionButton) obj;
                if (btn.returnEnumOptions() == GameSettings.Options.DIFFICULTY) {
                    return btn;
                }
            } else if (obj instanceof GuiButton) {
                GuiButton btn = (GuiButton) obj;
                if (btn.id == GameSettings.Options.DIFFICULTY.ordinal()) {
                    return btn;
                }
            }
        }
        return null;
    }

    private boolean isMouseOver(GuiButton btn, int mouseX, int mouseY) {
        return mouseX >= btn.xPosition
                && mouseY >= btn.yPosition
                && mouseX < btn.xPosition + btn.width
                && mouseY < btn.yPosition + btn.height;
    }

    @SuppressWarnings("unchecked")
    private List<Object> getButtonList(GuiScreen gui) {
        try {
            Field f = GuiScreen.class.getDeclaredField("buttonList");
            f.setAccessible(true);
            return (List<Object>) f.get(gui);
        } catch (Exception ignored) {
            try {
                Field f = GuiScreen.class.getDeclaredField("field_146292_n");
                f.setAccessible(true);
                return (List<Object>) f.get(gui);
            } catch (Exception e) {
                return Collections.emptyList();
            }
        }
    }
}
