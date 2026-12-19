package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.EventPriority;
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
import org.lwjgl.opengl.GL11;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

@SideOnly(Side.CLIENT)
public class PeacefulTransitionHandler {

    private static final long DURATION_TICKS = 20L * 60L * 3L; // 3 хвилини (3600 тіків)

    private static final ResourceLocation TEX_HEART_FULL =
            new ResourceLocation(NewBeta.MODID, "textures/gui/heart_full.png");
    private static final ResourceLocation TEX_HEART_HALF =
            new ResourceLocation(NewBeta.MODID, "textures/gui/heart_half.png");
    private static final ResourceLocation TEX_HEART_EMPTY =
            new ResourceLocation(NewBeta.MODID, "textures/gui/heart_empty.png");

    // Мають збігатися з ClientHandler (розмір і кількість сердець у ряду)
    private static final float HUD_SCALE = 1.25F;
    private static final int HEARTS_PER_ROW = 4;

    private static boolean pending = false;
    private static long remainingTicks = 0L;
    private static boolean lockedByUs = false;
    private static EnumDifficulty lastDifficulty = null;

    private boolean isGamePaused(Minecraft mc) {
        if (mc.isGamePaused()) {
            return true;
        }
        return mc.isIntegratedServerRunning() && mc.currentScreen instanceof GuiIngameMenu;
    }

    // В одиночній грі істина це налаштування гри, а не застарілий клієнтський світ
    private boolean isPeacefulActive(Minecraft mc) {
        if (mc.isIntegratedServerRunning()) {
            return mc.gameSettings != null && mc.gameSettings.difficulty == EnumDifficulty.PEACEFUL;
        }
        return mc.theWorld != null && mc.theWorld.difficultySetting == EnumDifficulty.PEACEFUL;
    }

    private static boolean isDifficultyButton(GuiButton btn) {
        if (btn instanceof GuiOptionButton) {
            return ((GuiOptionButton) btn).returnEnumOptions() == GameSettings.Options.DIFFICULTY;
        }
        return btn != null && btn.id == GameSettings.Options.DIFFICULTY.ordinal();
    }

    // Клік по кнопці складності: якщо наступний рівень Peaceful, не даємо його одразу,
    // а запускаємо таймер
    @SubscribeEvent
    public void onActionPerformedPre(GuiScreenEvent.ActionPerformedEvent.Pre event) {
        if (!(event.gui instanceof GuiOptions) || !isDifficultyButton(event.button)) return;

        Minecraft mc = Minecraft.getMinecraft();
        NewBeta.LOGGER.info("[PeacefulTransition] click on difficulty button, current="
                + mc.gameSettings.difficulty + ", integrated=" + mc.isIntegratedServerRunning());

        if (mc.theWorld == null || mc.thePlayer == null) return;
        if (!mc.isIntegratedServerRunning()) return;
        if (mc.theWorld.getWorldInfo().isHardcoreModeEnabled()) return;

        if (pending) {
            event.setCanceled(true);
            return;
        }

        int next = (mc.gameSettings.difficulty.getDifficultyId() + 1) & 3;
        if (next == EnumDifficulty.PEACEFUL.getDifficultyId()) {
            event.setCanceled(true);
            pending = true;
            remainingTicks = DURATION_TICKS;
            NewBeta.LOGGER.info("[PeacefulTransition] Started 3:00 tick timer");
        }
    }

    // Підпис і сірий вигляд кнопки, поки йде відлік
    @SubscribeEvent
    public void onDrawScreenPre(GuiScreenEvent.DrawScreenEvent.Pre event) {
        if (!(event.gui instanceof GuiOptions)) return;

        GuiButton diffBtn = findDifficultyButton((GuiOptions) event.gui);
        if (diffBtn == null) return;

        if (pending) {
            long totalSec = (remainingTicks + 19L) / 20L;
            diffBtn.enabled = false;
            diffBtn.displayString = String.format("Peaceful in %d:%02d", totalSec / 60L, totalSec % 60L);
            lockedByUs = true;
        } else if (lockedByUs) {
            // Таймер закінчився: повертаємо кнопку
            Minecraft mc = Minecraft.getMinecraft();
            diffBtn.enabled = true;
            diffBtn.displayString = mc.gameSettings.getKeyBinding(GameSettings.Options.DIFFICULTY);
            lockedByUs = false;
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null || mc.thePlayer == null) {
            pending = false;
            remainingTicks = 0L;
            lastDifficulty = null;
            return;
        }

        // Запасний шлях: якщо складність все ж стала Peaceful без таймера,
        // повертаємо попередню і запускаємо відлік
        if (mc.isIntegratedServerRunning() && mc.gameSettings != null
                && !mc.theWorld.getWorldInfo().isHardcoreModeEnabled()) {
            EnumDifficulty cur = mc.gameSettings.difficulty;
            if (!pending && lastDifficulty != null
                    && lastDifficulty != EnumDifficulty.PEACEFUL
                    && cur == EnumDifficulty.PEACEFUL) {
                mc.gameSettings.difficulty = lastDifficulty;
                cur = lastDifficulty;
                pending = true;
                remainingTicks = DURATION_TICKS;
                NewBeta.LOGGER.info("[PeacefulTransition] Started 3:00 tick timer (fallback)");
            }
            lastDifficulty = cur;
        }

        // Тримаємо клієнтський світ у відповідності з налаштуванням (одиночна гра)
        if (mc.isIntegratedServerRunning() && mc.gameSettings != null
                && mc.theWorld.difficultySetting != mc.gameSettings.difficulty) {
            mc.theWorld.difficultySetting = mc.gameSettings.difficulty;
        }

        if (!pending) return;
        if (isGamePaused(mc)) return;

        if (remainingTicks > 0L) {
            remainingTicks--;
            return;
        }

        applyPeaceful(mc);
        pending = false;
        lastDifficulty = EnumDifficulty.PEACEFUL;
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
            // Звук XP при переході в мирний режим
            mc.thePlayer.playSound("random.levelup", 1.0F, 1.0F);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onRenderOverlayPre(RenderGameOverlayEvent.Pre event) {
        if (event.type != RenderGameOverlayEvent.ElementType.HEALTH) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null || mc.thePlayer == null) return;
        if (!isPeacefulActive(mc)) return;

        event.setCanceled(true);
        drawPeacefulHearts(mc, event.resolution.getScaledWidth(), event.resolution.getScaledHeight());
    }

    private void drawPeacefulHearts(Minecraft mc, int width, int height) {
        int size = Math.round(9 * HUD_SCALE);
        int left = width / 2 - 91;          // лівий край хотбара
        int top = height - 22 - 2 - size;   // одразу над хотбаром

        float hp = mc.thePlayer.getHealth();
        float maxHp = mc.thePlayer.getMaxHealth();
        int totalHearts = Math.max(1, (int) Math.ceil(maxHp / 2.0F));
        int fullHearts = (int) Math.floor(hp / 2.0F);
        boolean hasHalf = (hp - fullHearts * 2.0F) >= 1.0F;

        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT);
        GL11.glPushMatrix();
        GL11.glTranslatef(left, top, 0.0F);
        GL11.glScalef(HUD_SCALE, HUD_SCALE, 1.0F);

        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glColor4f(1F, 1F, 1F, 1F);

        for (int i = 0; i < totalHearts; i++) {
            int x = (i % HEARTS_PER_ROW) * 8;
            int y = -(i / HEARTS_PER_ROW) * 10;

            // Тремтіння, коли лишилося пів серця
            if (hp <= 1.0F) {
                y += (mc.thePlayer.ticksExisted / 2 + i * 3) % 2;
            }

            drawQuad(mc, TEX_HEART_EMPTY, x, y, 9, 9);

            if (i < fullHearts) {
                drawQuad(mc, TEX_HEART_FULL, x, y, 9, 9);
            } else if (i == fullHearts && hasHalf) {
                drawQuad(mc, TEX_HEART_HALF, x, y, 9, 9);
            }
        }

        GL11.glPopMatrix();
        GL11.glPopAttrib();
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
            if (obj instanceof GuiButton && isDifficultyButton((GuiButton) obj)) {
                return (GuiButton) obj;
            }
        }
        return null;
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
