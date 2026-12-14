package com.newbeta.newbeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.GuiScreenEvent;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class MenuQuotes {

    private static final ResourceLocation FILE =
            new ResourceLocation(NewBeta.MODID, "texts/quotes.txt");

    private static final int MAX_WIDTH = 220; // ширина тексту
    private static final int LINE = 11;       // висота рядка

    private static final Random RANDOM = new Random();

    // Одна цитата на кожне відкрите меню, спільна для всіх викликів
    private static final Map<GuiScreen, String> CHOSEN =
            new WeakHashMap<GuiScreen, String>();

    @SubscribeEvent
    public void onDraw(GuiScreenEvent.DrawScreenEvent.Post event) {
        GuiScreen gui = event.gui;
        if (!(gui instanceof MenuCleaner.CleanMainMenu)) return;

        // Цитата вибирається тільки раз для цього меню
        if (!CHOSEN.containsKey(gui)) {
            CHOSEN.put(gui, randomQuote());
        }
        String quote = CHOSEN.get(gui);
        if (quote == null) return;

        FontRenderer font = Minecraft.getMinecraft().fontRenderer;

        // Одразу під кнопкою Options
        int top = gui.height / 4 + 48 + 24 * 2 + 20 + 8;
        int free = gui.height - 12 - top; // знизу лишаємо місце для версії

        List<?> lines = font.listFormattedStringToWidth(quote, MAX_WIDTH);

        // Довгу цитату зменшуємо, щоб вона влізла
        float scale = 1.0F;
        while (lines.size() * LINE * scale > free && scale > 0.5F) {
            scale -= 0.1F;
            lines = font.listFormattedStringToWidth(quote, (int) (MAX_WIDTH / scale));
        }

        GL11.glPushMatrix();
        GL11.glTranslatef(gui.width / 2.0F, top, 0.0F);
        GL11.glScalef(scale, scale, 1.0F);
        for (int i = 0; i < lines.size(); i++) {
            String line = (String) lines.get(i);
            font.drawStringWithShadow(line, -font.getStringWidth(line) / 2,
                    i * LINE, 0xFFFFFF);
        }
        GL11.glPopMatrix();
    }

    // Читаємо quotes.txt: один рядок = одна цитата
    private String randomQuote() {
        List<String> quotes = new ArrayList<String>();
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(
                    Minecraft.getMinecraft().getResourceManager()
                            .getResource(FILE).getInputStream(), "UTF-8"));
            try {
                String line;
                while ((line = reader.readLine()) != null) {
                    line = line.replace("\uFEFF", "").trim();
                    if (line.length() > 0 && !line.startsWith("#")) {
                        quotes.add(line);
                    }
                }
            } finally {
                reader.close();
            }
        } catch (Exception e) {
            NewBeta.LOGGER.error("NewBeta: не вдалося прочитати quotes.txt", e);
        }
        if (quotes.isEmpty()) return null;
        return "\"" + quotes.get(RANDOM.nextInt(quotes.size())) + "\"";
    }
                }
