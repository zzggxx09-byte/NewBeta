package com.newbeta.newbeta;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ScreenShotHelper;
import org.lwjgl.input.Keyboard;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public class PanoramaCaptureTool {

    public static final KeyBinding CAPTURE_KEY = new KeyBinding(
            "key.newbeta.capture_panorama",
            Keyboard.KEY_P,
            "key.categories.misc"
    );

    private boolean active = false;
    private int step = 0;
    private int waitTicks = 0;
    private long captureStartMs = 0L;

    private float savedFov;
    private boolean savedHideGui;
    private float savedYaw;
    private float savedPitch;
    private int savedThirdPersonView;

    public PanoramaCaptureTool() {
        ClientRegistry.registerKeyBinding(CAPTURE_KEY);
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        if (active) return;
        if (!CAPTURE_KEY.isPressed()) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) {
            return;
        }

        EntityClientPlayerMP player = mc.thePlayer;

        savedFov = mc.gameSettings.fovSetting;
        savedHideGui = mc.gameSettings.hideGUI;
        savedYaw = player.rotationYaw;
        savedPitch = player.rotationPitch;
        savedThirdPersonView = mc.gameSettings.thirdPersonView;

        mc.gameSettings.fovSetting = 90.0F;
        mc.gameSettings.hideGUI = true;
        mc.gameSettings.thirdPersonView = 0;

        active = true;
        step = 0;
        waitTicks = 2;
        captureStartMs = System.currentTimeMillis() - 1000L;

        player.addChatMessage(new ChatComponentText("§e[NewBeta] §fПочинаю зйомку панорами (FOV 90)... Не рухай мишкою."));
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (!active || event.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getMinecraft();
        EntityClientPlayerMP player = mc.thePlayer;

        if (player == null || mc.theWorld == null) {
            finishCapture(mc, null);
            return;
        }

        applyAngleForStep(player, step);
        mc.gameSettings.fovSetting = 90.0F;
        mc.gameSettings.hideGUI = true;

        if (waitTicks > 0) {
            waitTicks--;
            return;
        }

        ScreenShotHelper.saveScreenshot(mc.mcDataDir, mc.displayWidth, mc.displayHeight, mc.getFramebuffer());

        File screenshotDir = new File(mc.mcDataDir, "screenshots");
        File target = new File(screenshotDir, "panorama_" + step + ".png");
        File captured = findLatestScreenshot(screenshotDir, target, captureStartMs);

        if (captured != null && captured.exists()) {
            copyAndClean(captured, target);
        }

        step++;
        if (step >= 6) {
            finishCapture(mc, player);
        } else {
            applyAngleForStep(player, step);
            waitTicks = 2;
        }
    }

    private File findLatestScreenshot(File dir, File targetFile, long minLastModified) {
        File[] files = dir.listFiles();
        if (files == null) return null;

        File best = null;
        long bestTime = minLastModified;

        for (File f : files) {
            if (!f.isFile()) continue;
            String name = f.getName().toLowerCase();
            if (!name.endsWith(".png")) continue;
            if (f.equals(targetFile)) continue;

            long lm = f.lastModified();
            if (lm >= bestTime) {
                bestTime = lm;
                best = f;
            }
        }
        return best;
    }

    private void applyAngleForStep(EntityClientPlayerMP player, int idx) {
        float yaw = savedYaw;
        float pitch = 0.0F;

        switch (idx) {
            case 0: // Перед
                yaw = 0.0F;
                pitch = 0.0F;
                break;
            case 1: // Право
                yaw = 90.0F;
                pitch = 0.0F;
                break;
            case 2: // Зад
                yaw = 180.0F;
                pitch = 0.0F;
                break;
            case 3: // Ліво
                yaw = -90.0F;
                pitch = 0.0F;
                break;
            case 4: // Верх
                yaw = 0.0F;
                pitch = -90.0F;
                break;
            case 5: // Низ
                yaw = 0.0F;
                pitch = 90.0F;
                break;
        }

        player.rotationYaw = yaw;
        player.prevRotationYaw = yaw;
        player.rotationPitch = pitch;
        player.prevRotationPitch = pitch;
    }

    private void copyAndClean(File source, File destination) {
        try {
            if (!destination.getParentFile().exists()) {
                destination.getParentFile().mkdirs();
            }
            Files.copy(source.toPath(), destination.toPath(), StandardCopyOption.REPLACE_EXISTING);
            source.delete();
        } catch (IOException e) {
            NewBeta.LOGGER.error("Не вдалося зберегти кадр панорами: " + destination.getName(), e);
        }
    }

    private void finishCapture(Minecraft mc, EntityClientPlayerMP player) {
        active = false;
        step = 0;
        waitTicks = 0;

        mc.gameSettings.fovSetting = savedFov;
        mc.gameSettings.hideGUI = savedHideGui;
        mc.gameSettings.thirdPersonView = savedThirdPersonView;

        if (player != null) {
            player.rotationYaw = savedYaw;
            player.prevRotationYaw = savedYaw;
            player.rotationPitch = savedPitch;
            player.prevRotationPitch = savedPitch;
            player.addChatMessage(new ChatComponentText("§a[NewBeta] §fГотово! Файли panorama_0.png ... panorama_5.png збережено в /screenshots/."));
        }
    }
}
