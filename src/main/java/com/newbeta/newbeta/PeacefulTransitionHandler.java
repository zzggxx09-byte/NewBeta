package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiOptionButton;
import net.minecraft.client.gui.GuiOptions;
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

    private static final long DURATION_MS = 180_000L; // 3 хвилини
    private static final int DIFFICULTY_ID = GameSettings.Options.DIFFICULTY.ordinal();

    // Поклади свою текстуру сердець у:
    // src/main/resources/assets/newbeta/textures/gui/peaceful_hearts.png
    private static final ResourceLocation PEACEFUL_HEARTS =
            new ResourceLocation(NewBeta.MODID, "textures/gui/peaceful_hearts.png");

    private static boolean pending = false;
    private static long endTimeMs = 0L;

    @SubscribeEvent
    public void onActionPerformed(GuiScreenEvent.ActionPerformedEvent.Pre event) {
        if (!(event.gui instanceof GuiOptions)) return;
        if (!(event.button instanceof GuiOptionButton)) return;

        GuiOptionButton btn = (GuiOptionButton) event.button;
        if (btn.returnEnumOptions() != GameSettings.Options.DIFFICULTY) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null || mc.thePlayer == null) return;
        if (mc.theWorld.getWorldInfo().isHardcoreModeEnabled()) return;

        // Якщо таймер уже йде — не даємо натискати
        if (pending) {
            event.setCanceled(true);
            return;
        }

        // У 1.7.10 порядок складностей: 0=PEACEFUL, 1=EASY, 2=NORMAL, 3=HARD
        int currentId = mc.gameSettings.difficulty.getDifficultyId();
        int nextId = (currentId + 1) % 4;

        if (EnumDifficulty.getDifficultyEnum(nextId) == EnumDifficulty.PEACEFUL) {
            pending = true;
            endTimeMs = System.currentTimeMillis() + DURATION_MS;

            btn.enabled = false;
            btn.displayString = "Peaceful in 3:00";
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onDrawScreenPost(GuiScreenEvent.DrawScreenEvent.Post event) {
        if (!pending || !(event.gui instanceof GuiOptions)) return;

        long remaining = Math.max(0L, endTimeMs - System.currentTimeMillis());
        long totalSec = (remaining + 999L) / 1000L;
        String formatted = String.format("Peaceful in %d:%02d", totalSec / 60L, totalSec % 60L);

        for (Object obj : getButtonList(event.gui)) {
            if (obj instanceof GuiOptionButton) {
                GuiOptionButton btn = (GuiOptionButton) obj;
                if (btn.returnEnumOptions() == GameSettings.Options.DIFFICULTY || btn.id == DIFFICULTY_ID) {
                    btn.enabled = false;
                    btn.displayString = formatted;
                }
            } else if (obj instanceof GuiButton) {
                GuiButton btn = (GuiButton) obj;
                if (btn.id == DIFFICULTY_ID) {
                    btn.enabled = false;
                    btn.displayString = formatted;
                }
            }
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
    }

    // Заміна текстури сердець у мирному режимі (спрощений оверлей поверх стандартного)
    @SubscribeEvent
    public void onRenderOverlayPre(RenderGameOverlayEvent.Pre event) {
        if (event.type != RenderGameOverlayEvent.ElementType.HEALTH) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null || mc.thePlayer == null) return;
        if (mc.theWorld.difficultySetting != EnumDifficulty.PEACEFUL) return;

        // Якщо хочеш повністю кастомну сітку сердець — заміни стандартний рендер через event.setCanceled(true)
        // і намалюй іконки з PEACEFUL_HEARTS за поточним HP гравця.
        mc.getTextureManager().bindTexture(PEACEFUL_HEARTS);
        GL11.glColor4f(1F, 1F, 1F, 1F);
    }

    @SuppressWarnings("unchecked")
    private List<Object> getButtonList(GuiOptions gui) {
        try {
            Field f = net.minecraft.client.gui.GuiScreen.class.getDeclaredField("buttonList");
            f.setAccessible(true);
            return (List<Object>) f.get(gui);
        } catch (Exception ignored) {
            try {
                // MCP/SRG ім'я у скомпільованому клієнті 1.7.10
                Field f = net.minecraft.client.gui.GuiScreen.class.getDeclaredField("field_146292_n");
                f.setAccessible(true);
                return (List<Object>) f.get(gui);
            } catch (Exception e) {
                return Collections.emptyList();
            }
        }
    }
}
