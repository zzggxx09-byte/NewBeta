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
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.audio.SoundCategory;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.sound.PlaySoundEvent17;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.input.Keyboard;

// Музика в навушниках: грає без пауз, інші звуки тихіші, клавіша = змінює трек
@SideOnly(Side.CLIENT)
public class HeadphonesClient {

    private static final float MUSIC_VOLUME = 1.0F;  // музика
    private static final float OTHER_VOLUME = 0.1F;  // усі інші звуки

    // Події музики з sounds.json (виживання двічі частіше, ніж креатив)
    private static final String[] EVENTS = {
            "music.game", "music.game", "music.game.creative"
    };

    private static final String[] CATEGORY_NAMES = {
            "music", "record", "weather", "block", "hostile", "neutral", "player", "ambient"
    };

    private final KeyBinding nextKey =
            new KeyBinding("key.headphones_next", Keyboard.KEY_EQUALS, "key.categories.newbeta");

    private final Random random = new Random();
    private final Map<String, Float> saved = new LinkedHashMap<String, Float>();

    private boolean active;
    private boolean ourPlay;
    private boolean checkedBackup;
    private ISound current;
    private int wait;
    private int failures;
    private boolean gaveUp;

    public void init() {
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
            failures = 0;
            gaveUp = false;
            playNext(mc);
            return;
        }

        // Під час паузи не перемикаємо
        if (mc.currentScreen != null && mc.currentScreen.doesGuiPauseGame()) return;
        if (gaveUp) return;
        if (wait > 0) {
            wait--;
            return;
        }

        // Трек закінчився: одразу наступний
        if (current == null || !mc.getSoundHandler().isSoundPlaying(current)) {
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

    private void start(Minecraft mc) {
        active = true;
        failures = 0;
        gaveUp = false;
        wait = 0;

        applyVolumes(mc);
        stopVanillaMusic(mc);
        playNext(mc);
    }

    private void stop(Minecraft mc) {
        active = false;
        if (current != null) {
            mc.getSoundHandler().stopSound(current);
            current = null;
        }
        restoreVolumes(mc);
    }

    private void playNext(Minecraft mc) {
        if (current != null) {
            mc.getSoundHandler().stopSound(current);
        }

        String event = EVENTS[random.nextInt(EVENTS.length)];
        ISound sound = PositionedSoundRecord.func_147673_a(new ResourceLocation(event));

        ourPlay = true;
        mc.getSoundHandler().playSound(sound);
        ourPlay = false;

        current = sound;
        wait = 10;

        // Якщо звук взагалі не стартує, не мучимо гру нескінченними спробами
        if (!mc.getSoundHandler().isSoundPlaying(sound)) {
            failures++;
            if (failures >= 6) {
                gaveUp = true;
                NewBeta.LOGGER.warn("NewBeta: навушники не змогли запустити музику (" + event + ")");
            }
        } else {
            failures = 0;
        }
    }

    // ----- Гучність -----

    private static SoundCategory resolveCategory(String name) {
        String[] methods = { "getCategory", "func_147681_a", "valueOf" };
        for (String methodName : methods) {
            try {
                Method m = SoundCategory.class.getMethod(methodName, String.class);
                Object res = m.invoke(null, name);
                if (res instanceof SoundCategory) {
                    return (SoundCategory) res;
                }
            } catch (Exception ignored) {
                // пробуємо наступне ім'я
            }
        }
        return null;
    }

    private void applyVolumes(Minecraft mc) {
        GameSettings settings = mc.gameSettings;
        saved.clear();

        for (String name : CATEGORY_NAMES) {
            SoundCategory category = resolveCategory(name);
            if (category == null || category == SoundCategory.MASTER) continue;
            saved.put(name, settings.getSoundLevel(category));
        }
        writeBackup(mc);

        for (Map.Entry<String, Float> e : saved.entrySet()) {
            SoundCategory category = resolveCategory(e.getKey());
            if (category == null) continue;
            float level = "music".equals(e.getKey()) ? MUSIC_VOLUME : OTHER_VOLUME;
            settings.setSoundLevel(category, level);
        }
    }

    private void restoreVolumes(Minecraft mc) {
        for (Map.Entry<String, Float> e : saved.entrySet()) {
            SoundCategory category = resolveCategory(e.getKey());
            if (category != null) {
                mc.gameSettings.setSoundLevel(category, e.getValue());
            }
        }
        saved.clear();
        File backup = backupFile(mc);
        if (backup.exists()) {
            backup.delete();
        }
    }

    // ----- Резервна копія налаштувань (якщо гра закрилась у навушниках) -----

    private File backupFile(Minecraft mc) {
        return new File(mc.mcDataDir, "newbeta_sound_backup.properties");
    }

    private void writeBackup(Minecraft mc) {
        try {
            Properties props = new Properties();
            for (Map.Entry<String, Float> e : saved.entrySet()) {
                props.setProperty(e.getKey(), String.valueOf(e.getValue()));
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
            for (String key : props.stringPropertyNames()) {
                SoundCategory category = resolveCategory(key);
                if (category != null) {
                    mc.gameSettings.setSoundLevel(category, Float.parseFloat(props.getProperty(key)));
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
                    net.minecraft.client.audio.MusicTicker.class,
                    (net.minecraft.client.audio.MusicTicker) ticker,
                    "currentMusic", "field_147678_c");
            if (playing instanceof ISound) {
                mc.getSoundHandler().stopSound((ISound) playing);
            }
        } catch (Exception e) {
            // не критично: звичайна музика просто замовкне сама
        }
    }
}
