package com.newbeta.newbeta;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.ObfuscationReflectionHelper;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.MusicTicker;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.audio.SoundCategory;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.sound.PlaySoundEvent17;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.input.Keyboard;

// Музика в навушниках: грає без пауз, інші звуки тихіші, клавіша = змінює трек
@SideOnly(Side.CLIENT)
public class HeadphonesClient {

    private static final float MUSIC_VOLUME = 1.0F;  // музика
    private static final float OTHER_VOLUME = 0.05F; // усі інші звуки

    // Події з assets/newbeta_music/sounds.json: { назва події, назва треку }
    private static final String DOMAIN = "newbeta_music";
    private static final String[][] TRACKS = {
            { "calm1", "Minecraft" }, { "calm2", "Clark" }, { "calm3", "Sweden" },
            { "hal1", "Subwoofer Lullaby" }, { "hal2", "Living Mice" },
            { "hal3", "Haggstrom" }, { "hal4", "Danny" },
            { "nuance1", "Key" }, { "nuance2", "Oxygene" },
            { "piano1", "Dry Hands" }, { "piano2", "Wet Hands" }, { "piano3", "Mice on Venus" },
            { "creative1", "Biome Fest" }, { "creative2", "Blind Spots" },
            { "creative3", "Haunt Muskie" }, { "creative4", "Aria Math" },
            { "creative5", "Dreiton" }, { "creative6", "Taswell" }
    };

    private final KeyBinding nextKey =
            new KeyBinding("key.headphones_next", Keyboard.KEY_EQUALS, "key.categories.newbeta");

    private final Random random = new Random();
    private final Map<SoundCategory, Float> saved =
            new LinkedHashMap<SoundCategory, Float>();
    private final boolean[] broken = new boolean[TRACKS.length];

    private boolean active;
    private boolean ourPlay;
    private boolean checkedBackup;
    private boolean gaveUp;
    private ISound current;
    private int currentIndex = -1;
    private int lastIndex = -1;
    private String title;
    private int wait;
    private int age;

    private static boolean created;

    public void init() {
        // Захист від подвійної реєстрації: інакше музика накладається
        if (created) return;
        created = true;

        ClientRegistry.registerKeyBinding(nextKey);
        FMLCommonHandler.instance().bus().register(this);
        MinecraftForge.EVENT_BUS.register(this);
    }

    private static boolean isWorn(Minecraft mc) {
        if (mc.thePlayer == null) return false;
        ItemStack worn = mc.thePlayer.inventory.armorInventory[2];
        return worn != null && worn.getItem() instanceof ItemHeadphones;
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();

        if (!checkedBackup) {
            checkedBackup = true;
            restoreBackup(mc);
        }

        boolean worn = isWorn(mc);
        if (worn && !active) {
            start(mc);
        } else if (!worn && active) {
            stop(mc);
        }
        if (!active) return;

        if (nextKey.isPressed()) {
            gaveUp = false;
            playNext(mc);
            return;
        }

        // Під час паузи не перемикаємо
        if (mc.currentScreen != null && mc.currentScreen.doesGuiPauseGame()) return;
        if (gaveUp) return;

        age++;
        if (wait > 0) {
            wait--;
            return;
        }

        // Трек закінчився: одразу наступний
        if (current == null || !mc.getSoundHandler().isSoundPlaying(current)) {
            // Замовк за перші секунди: файлу немає, більше його не беремо
            if (current != null && age < 400 && currentIndex >= 0) {
                broken[currentIndex] = true;
            }
            playNext(mc);
        }
    }

    // Блокуємо звичайну (випадкову з паузами) музику, поки на нас навушники
    @SubscribeEvent
    public void onPlaySound(PlaySoundEvent17 event) {
        if (!active || ourPlay || event.sound == null) return;

        String name = event.sound.getPositionedSoundLocation().getResourcePath();
        if (name.startsWith("music.")) {
            event.result = null;
        }
    }

    // Напис унизу ліворуч: Playing Now: "Назва"
    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL) return;
        if (!active || title == null) return;

        Minecraft mc = Minecraft.getMinecraft();
        FontRenderer font = mc.fontRenderer;
        ScaledResolution res = event.resolution;

        String text = "Playing Now: \"" + title + "\"";
        font.drawStringWithShadow(text, 4, res.getScaledHeight() - 12, 0xFFFFFF);
    }

    private void start(Minecraft mc) {
        active = true;
        gaveUp = false;
        wait = 0;

        applyVolumes(mc);
        stopVanillaMusic(mc);
        mc.getSoundHandler().stopSounds(); // обриваємо все, що вже грало
        playNext(mc);
    }

    private void stop(Minecraft mc) {
        active = false;
        stopCurrent(mc);
        restoreVolumes(mc);
    }

    private void stopCurrent(Minecraft mc) {
        if (current != null) {
            mc.getSoundHandler().stopSound(current);
        }
        current = null;
        currentIndex = -1;
        title = null;
    }

    private int pickTrack() {
        List<Integer> free = new ArrayList<Integer>();
        for (int i = 0; i < TRACKS.length; i++) {
            if (!broken[i] && i != lastIndex) free.add(i);
        }
        if (free.isEmpty()) {
            // лишився тільки останній трек (або нічого)
            if (lastIndex >= 0 && !broken[lastIndex]) return lastIndex;
            return -1;
        }
        return free.get(random.nextInt(free.size()));
    }

    private void playNext(Minecraft mc) {
        stopCurrent(mc);

        int index = pickTrack();
        if (index < 0) {
            gaveUp = true;
            NewBeta.LOGGER.warn("NewBeta: навушники не знайшли жодного треку");
            return;
        }

        ISound sound = PositionedSoundRecord.func_147673_a(
                new ResourceLocation(DOMAIN, "headphones." + TRACKS[index][0]));

        ourPlay = true;
        mc.getSoundHandler().playSound(sound);
        ourPlay = false;

        // Звук стартує не одразу, тому одразу не перевіряємо, а даємо кілька секунд
        current = sound;
        currentIndex = index;
        lastIndex = index;
        title = TRACKS[index][1];
        age = 0;
        wait = 60;
    }

    // ----- Гучність -----

    private void applyVolumes(Minecraft mc) {
        GameSettings settings = mc.gameSettings;
        saved.clear();

        for (SoundCategory category : SoundCategory.values()) {
            if (category == SoundCategory.MASTER) continue;
            saved.put(category, settings.getSoundLevel(category));
        }
        writeBackup(mc);

        for (SoundCategory category : saved.keySet()) {
            settings.setSoundLevel(category,
                    category == SoundCategory.MUSIC ? MUSIC_VOLUME : OTHER_VOLUME);
        }
    }

    private void restoreVolumes(Minecraft mc) {
        for (Map.Entry<SoundCategory, Float> e : saved.entrySet()) {
            mc.gameSettings.setSoundLevel(e.getKey(), e.getValue());
        }
        saved.clear();
        backupFile(mc).delete();
    }

    // ----- Резервна копія налаштувань (якщо гра закрилась у навушниках) -----

    private File backupFile(Minecraft mc) {
        return new File(mc.mcDataDir, "newbeta_sound_backup.properties");
    }

    private void writeBackup(Minecraft mc) {
        try {
            Properties props = new Properties();
            SoundCategory[] all = SoundCategory.values();
            for (int i = 0; i < all.length; i++) {
                Float value = saved.get(all[i]);
                if (value != null) props.setProperty(String.valueOf(i), String.valueOf(value));
            }
            FileOutputStream out = new FileOutputStream(backupFile(mc));
            try {
                props.store(out, "NewBeta: original sound levels");
            } finally {
                out.close();
            }
        } catch (Exception e) {
            NewBeta.LOGGER.warn("NewBeta: не вдалося зберегти копію налаштувань звуку", e);
        }
    }

    private void restoreBackup(Minecraft mc) {
        File file = backupFile(mc);
        if (!file.exists()) return;

        try {
            Properties props = new Properties();
            FileInputStream in = new FileInputStream(file);
            try {
                props.load(in);
            } finally {
                in.close();
            }
            SoundCategory[] all = SoundCategory.values();
            for (String key : props.stringPropertyNames()) {
                int index = Integer.parseInt(key);
                if (index >= 0 && index < all.length) {
                    mc.gameSettings.setSoundLevel(all[index],
                            Float.parseFloat(props.getProperty(key)));
                }
            }
        } catch (Exception e) {
            NewBeta.LOGGER.warn("NewBeta: не вдалося відновити налаштування звуку", e);
        }
        file.delete();
    }

    // Зупиняємо трек звичайної музики, який міг уже грати
    private void stopVanillaMusic(Minecraft mc) {
        try {
            Object ticker = ObfuscationReflectionHelper.getPrivateValue(
                    Minecraft.class, mc, "mcMusicTicker", "field_147126_aw");
            Object playing = ObfuscationReflectionHelper.getPrivateValue(
                    MusicTicker.class, (MusicTicker) ticker,
                    "currentMusic", "field_147678_c");
            if (playing instanceof ISound) {
                mc.getSoundHandler().stopSound((ISound) playing);
            }
        } catch (Exception e) {
            // не критично: звичайна музика просто замовкне сама
        }
    }
}
