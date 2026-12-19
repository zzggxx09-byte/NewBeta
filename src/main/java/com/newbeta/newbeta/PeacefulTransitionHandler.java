package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.gui.GuiOptionButton;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.Tessellator;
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

    private static final long DURATION_TICKS = 20L * 60L * 3L; // 3 хвилини (3600 тіків)

    // Окремі текстури 9x9:
    // src/main/resources/assets/newbeta/textures/gui/heart_full.png
    // src/main/resources/assets/newbeta/textures/gui/heart_half.png
    // src/main/resources/assets/newbeta/textures/gui/heart_empty.png
    private static final ResourceLocation TEX_HEART_FULL =
            new ResourceLocation(NewBeta.MODID, "textures/gui/heart_full.png");
    private static final ResourceLocation TEX_HEART_HALF =
            new ResourceLocation(NewBeta.MODID, "textures/gui/heart_half.png");
    private static final ResourceLocation TEX_HEART_EMPTY =
            new ResourceLocation(NewBeta.MODID, "textures/gui/heart_empty.png");

    private static boolean pending = false;
    private static long remainingTicks = 0L;
    private static boolean prevMouseDown = false;

    private boolean isGamePaused(Minecraft mc) {
        if (mc.isIntegratedServerRunning() && mc.currentScreen instanceof GuiIngameMenu) {
            return true;
        }
        IntegratedServer srv = mc.getIntegratedServer();
        return srv != null && srv.getServerPaused();
    }

    @SubscribeEvent
    public void onDrawScreenPost(GuiScreenEvent.DrawScreenEvent.Post event) {
        if (!(event.gui instanceof GuiOptions)) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null || mc.thePlayer == null) return;
        if (mc.theWorld.getWorldInfo().isHardcoreModeEnabled()) return;

        GuiButton diffBtn = findDifficultyButton((GuiOptions) event.gui);
        if (diffBtn == null) return;

        boolean mouseDown = Mouse.isButtonDown(0);
        if (mouseDown && !prevMouseDown && isMouseOver(diffBtn, event.mouseX, event.mouseY)) {
            if (!pending && mc.gameSettings.difficulty != EnumDifficulty.PEACEFUL) {
                pending = true;
                remainingTicks = DURATION_TICKS;
                NewBeta.LOGGER.info("[PeacefulTransition] Started 3:00 tick timer");
            }
        }
        prevMouseDown = mouseDown;

        if (pending) {
            long totalSec = (remainingTicks + 19L) / 20L;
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
            remainingTicks = 0L;
            return;
        }

        // На паузі не відлічуємо
        if (isGamePaused(mc)) return;

        if (remainingTicks > 0L) {
            remainingTicks--;
            return;
        }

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
    }

    @SubscribeEvent
    public void onRenderOverlayPre(RenderGameOverlayEvent.Pre event) {
        if (event.type != RenderGameOverlayEvent.ElementType.HEALTH) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null || mc.thePlayer == null) return;
        if (mc.theWorld.difficultySetting != EnumDifficulty.PEACEFUL) return;

        event.setCanceled(true);

        int width = event.resolution.getScaledWidth();
        int height = event.resolution.getScaledHeight();

        int left = width / 2 - 91;
        int top = height - 39;

        float hp = mc.thePlayer.getHealth();
        float maxHp = mc.thePlayer.getMaxHealth();
        int totalHearts = Math.max(1, (int) Math.ceil(maxHp / 2.0F));
        int fullHearts = (int) Math.floor(hp / 2.0F);
        boolean hasHalf = (hp - fullHearts * 2.0F) >= 1.0F;

        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1F, 1F, 1F, 1F);

        for (int i = 0; i < totalHearts; i++) {
            int row = i / 10;
            int col = i % 10;
            int x = left + col * 8;
            int y = top - row * 10;

            drawQuad(mc, TEX_HEART_EMPTY, x, y, 9, 9);

            if (i < fullHearts) {
                drawQuad(mc, TEX_HEART_FULL, x, y, 9, 9);
            } else if (i == fullHearts && hasHalf) {
                drawQuad(mc, TEX_HEART_HALF, x, y, 9, 9);
            }
        }

        GL11.glDisable(GL11.GL_BLEND);
        mc.getTextureManager().bindTexture(Gui.icons);
    }

    private void drawQuad(Minecraft mc, ResourceLocation tex, int x, int y, int w, int h) {
        mc.getTextureManager().bindTexture(tex);
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        t.addVertexWithUV(x, y + h, 0, 0, 1);
        t.addVertexWithUV(x + w, y + h, 0, 1, 1);
        t.addVertexWithUV(x + w, y, 0, 1, 0);
        t.addVertexWithUV(x, y, 0, 0, 0);
        t.draw();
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
