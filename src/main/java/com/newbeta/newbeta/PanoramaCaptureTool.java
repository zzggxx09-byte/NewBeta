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

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

public class PanoramaCaptureTool {

    private static final int TARGET_SIZE = 512;
    private static final int TICKS_PER_SHOT = 8;

    public static final KeyBinding CAPTURE_KEY = new KeyBinding(
            "key.newbeta.capture_panorama",
            Keyboard.KEY_P,
            "key.categories.misc"
    );

    private boolean active = false;
    private int step = 0;
    private int waitTicks = 0;
    private long captureStartMs = 0L;
    private final Set<String> processedTempFiles = new HashSet<String>();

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
        waitTicks = TICKS_PER_SHOT;
        captureStartMs = System.currentTimeMillis() - 2000L;
        processedTempFiles.clear();

        applyAngleForStep(player, step);
        player.addChatMessage(new ChatComponentText("§e[NewBeta] §fЗнімаю панораму (6 кадрів, не рухайся)..."));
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
        File captured = findNewScreenshot(screenshotDir, target, captureStartMs);

        if (captured != null && captured.exists()) {
            processedTempFiles.add(captured.getName());
            cropCenterSquareAndSave(captured, target, TARGET_SIZE);
        } else {
            NewBeta.LOGGER.warn("NewBeta: не знайдено новий скріншот для кроку " + step);
        }

        step++;
        if (step >= 6) {
            finishCapture(mc, player);
        } else {
            applyAngleForStep(player, step);
            waitTicks = TICKS_PER_SHOT;
        }
    }

    private File findNewScreenshot(File dir, File targetFile, long minLastModified) {
        File[] files = dir.listFiles();
        if (files == null) return null;

        File best = null;
        long bestTime = minLastModified;

        for (File f : files) {
            if (!f.isFile()) continue;
            String name = f.getName();
            String lower = name.toLowerCase();
            if (!lower.endsWith(".png")) continue;
            if (f.equals(targetFile)) continue;
            if (lower.startsWith("panorama_")) continue;
            if (processedTempFiles.contains(name)) continue;

            long lm = f.lastModified();
            if (lm >= bestTime) {
                bestTime = lm;
                best = f;
            }
        }
        return best;
    }

    private void cropCenterSquareAndSave(File source, File destination, int targetSize) {
        try {
            BufferedImage src = ImageIO.read(source);
            if (src == null) return;

            int w = src.getWidth();
            int h = src.getHeight();
            int side = Math.min(w, h);
            int x = (w - side) / 2;
            int y = (h - side) / 2;

            BufferedImage square = src.getSubimage(x, y, side, side);

            BufferedImage resized = new BufferedImage(targetSize, targetSize, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = resized.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.drawImage(square, 0, 0, targetSize, targetSize, null);
            g2.dispose();

            if (!destination.getParentFile().exists()) {
                destination.getParentFile().mkdirs();
            }
            ImageIO.write(resized, "png", destination);

            source.delete();
        } catch (IOException e) {
            NewBeta.LOGGER.error("Помилка обробки кадру панорами: " + destination.getName(), e);
        }
    }

    private void applyAngleForStep(EntityClientPlayerMP player, int idx) {
        float yaw = 0.0F;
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
            player.addChatMessage(new ChatComponentText("§a[NewBeta] §fГотово! Усі 6 сторін знято окремо."));
        }
    }
}
