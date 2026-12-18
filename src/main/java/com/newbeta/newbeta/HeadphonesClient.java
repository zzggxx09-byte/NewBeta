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
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.audio.SoundCategory;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.audio.SoundPoolEntry;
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
    private static final float OTHER_VOLUME = 0.1F;  // усі інші звуки

    // Події музики з sounds.json (виживання двічі частіше, ніж креатив)
    private static final String[] EVENTS = {
            "music.game", "music.game", "music.game.creative"
    };

    private static final String[] CATEGORY_NAMES = {
            "music", "record", "weather", "block", "hostile", "neutral", "player", "ambient"
    };

    private static final Map<String, String> TRACK_DICTIONARY = new LinkedHashMap<String, String>();
    static {
        // Умовні ключі / файли
        TRACK_DICTIONARY.put("music1", "Minecraft");
        TRACK_DICTIONARY.put("music2", "Sweden");
        TRACK_DICTIONARY.put("music3", "Clark");
        TRACK_DICTIONARY.put("music4", "Mice on Venus");
        TRACK_DICTIONARY.put("music5", "Subwoofer Lullaby");
        TRACK_DICTIONARY.put("music6", "Living Mice");

        // Ванільні треки виживання та креативу (C418)
        TRACK_DICTIONARY.put("calm1", "Minecraft");
        TRACK_DICTIONARY.put("calm2", "Clark");
        TRACK_DICTIONARY.put("calm3", "Sweden");
        TRACK_DICTIONARY.put("hal1", "Subwoofer Lullaby");
        TRACK_DICTIONARY.put("hal2", "Living Mice");
        TRACK_DICTIONARY.put("hal3", "Haggstrom");
        TRACK_DICTIONARY.put("hal4", "Danny");
        TRACK_DICTIONARY.put("nuance1", "Key");
        TRACK_DICTIONARY.put("nuance2", "Door");
        TRACK_DICTIONARY.put("piano1", "Dry Hands");
        TRACK_DICTIONARY.put("piano2", "Wet Hands");
        TRACK_DICTIONARY.put("piano3", "Mice on Venus");
        TRACK_DICTIONARY.put("sweden", "Sweden");
        TRACK_DICTIONARY.put("clark", "Clark");
        TRACK_DICTIONARY.put("mice_on_venus", "Mice on Venus");
        TRACK_DICTIONARY.put("subwoofer_lullaby", "Subwoofer Lullaby");
        TRACK_DICTIONARY.put("living_mice", "Living Mice");
        TRACK_DICTIONARY.put("haggstrom", "Haggstrom");
        TRACK_DICTIONARY.put("danny", "Danny");
        TRACK_DICTIONARY.put("dry_hands", "Dry Hands");
        TRACK_DICTIONARY.put("wet_hands", "Wet Hands");
        TRACK_DICTIONARY.put("minecraft", "Minecraft");
        TRACK_DICTIONARY.put("mincraft", "Minecraft");
        TRACK_DICTIONARY.put("key", "Key");
        TRACK_DICTIONARY.put("door", "Door");
        TRACK_DICTIONARY.put("creative1", "Biome Fest");
        TRACK_DICTIONARY.put("creative2", "Blind Spots");
        TRACK_DICTIONARY.put("creative3", "Haunt Muskie");
        TRACK_DICTIONARY.put("creative4", "Aria Math");
        TRACK_DICTIONARY.put("creative5", "Dreiton");
        TRACK_DICTIONARY.put("creative6", "Taswell");
        TRACK_DICTIONARY.put("biome_fest", "Biome Fest");
        TRACK_DICTIONARY.put("blind_spots", "Blind Spots");
        TRACK_DICTIONARY.put("haunt_muskie", "Haunt Muskie");
        TRACK_DICTIONARY.put("aria_math", "Aria Math");
        TRACK_DICTIONARY.put("dreiton", "Dreiton");
        TRACK_DICTIONARY.put("taswell", "Taswell");
        TRACK_DICTIONARY.put("oxygene", "Oxygene");
        TRACK_DICTIONARY.put("equinoxe", "Equinoxe");
        TRACK_DICTIONARY.put("moog_city", "Moog City");
        TRACK_DICTIONARY.put("mutation", "Mutation");
        TRACK_DICTIONARY.put("warmth", "Warmth");
        TRACK_DICTIONARY.put("floating_trees", "Floating Trees");
        TRACK_DICTIONARY.put("chris", "Chris");
    }

    private final KeyBinding nextKey =
            new KeyBinding("key.headphones_next", Keyboard.KEY_EQUALS, "key.categories.newbeta");

    private final Random random = new Random();
    private final Map<String, Float> saved = new LinkedHashMap<String, Float>();

    private boolean active;
    private boolean ourPlay;
    private boolean checkedBackup;
    private ISound current;
    private String currentEvent;
    private String currentTrackTitle;
    private boolean titleResolved;
    private int titleRetries;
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

        // Ретрай визначення назви треку кілька тіків після старту
        if (!titleResolved && titleRetries > 0 && current != null) {
            titleRetries--;
            String resolved = tryResolveKnownTitle(mc, current);
            if (resolved != null) {
                currentTrackTitle = resolved;
                titleResolved = true;
            }
        }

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

    // Статичний напис знизу зліва, поки навушники надіті
    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Text event) {
        if (!active) return;
        if (event.type != RenderGameOverlayEvent.ElementType.TEXT) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings.showDebugInfo) return;

        String label = currentTrackTitle != null
                ? currentTrackTitle
                : (gaveUp ? "Unavailable" : "Loading...");

        ScaledResolution sr = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
        String text = "Playing Now: \"" + label + "\"";

        int x = 6;
        int y = sr.getScaledHeight() - mc.fontRenderer.FONT_HEIGHT - 6;

        mc.fontRenderer.drawStringWithShadow(text, x, y, 0xFFFFFF);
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
        current = null;
        currentEvent = null;
        currentTrackTitle = null;
        titleResolved = false;
        titleRetries = 0;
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
        currentEvent = event;
        titleResolved = false;
        titleRetries = 30;
        wait = 10;

        String rawPath = tryExtractSoundPath(mc.getSoundHandler(), sound);
        NewBeta.LOGGER.info("NewBeta audio raw=" + rawPath + " event=" + event);

        boolean playing = mc.getSoundHandler().isSoundPlaying(sound);
        if (!playing) {
            failures++;
            currentTrackTitle = "music.game.creative".equals(event) ? "Creative Track" : "Minecraft Track";
            if (failures >= 6) {
                gaveUp = true;
                NewBeta.LOGGER.warn("NewBeta: навушники не змогли запустити музику (" + event + ")");
            }
        } else {
            failures = 0;
            String known = tryResolveKnownTitle(mc, sound);
            if (known != null) {
                currentTrackTitle = known;
                titleResolved = true;
            } else {
                currentTrackTitle = "music.game.creative".equals(event) ? "Creative Track" : "Minecraft Track";
            }
        }
    }

    private static String lookupTrackDictionary(String rawKeyOrPath, String fallback) {
        if (rawKeyOrPath != null && !rawKeyOrPath.isEmpty()) {
            String normalized = rawKeyOrPath.toLowerCase().replace('\\', '/');
            int slash = normalized.lastIndexOf('/');
            String file = slash >= 0 ? normalized.substring(slash + 1) : normalized;
            int dot = file.lastIndexOf('.');
            if (dot > 0) file = file.substring(0, dot);

            // 1. Точний збіг по імені файлу/ключа
            String exact = TRACK_DICTIONARY.get(file);
            if (exact != null) return exact;

            // 2. Збіг по входженню (наприклад, "music/game/sweden_1")
            for (Map.Entry<String, String> entry : TRACK_DICTIONARY.entrySet()) {
                if (file.contains(entry.getKey()) || normalized.contains(entry.getKey())) {
                    return entry.getValue();
                }
            }
        }
        return fallback;
    }

    private String tryResolveKnownTitle(Minecraft mc, ISound sound) {
        String rawPath = tryExtractSoundPath(mc.getSoundHandler(), sound);
        String dictTitle = lookupTrackDictionary(rawPath, null);
        if (dictTitle != null) {
            return dictTitle;
        }

        if (rawPath != null && !rawPath.isEmpty()) {
            int slash = rawPath.lastIndexOf('/');
            String file = slash >= 0 ? rawPath.substring(slash + 1) : rawPath;
            int dot = file.lastIndexOf('.');
            if (dot > 0) file = file.substring(0, dot);
            if (!file.isEmpty() && !"game".equals(file) && !"creative".equals(file)) {
                return prettifyTitle(file);
            }
        }
        return null;
    }

    private String tryExtractSoundPath(SoundHandler handler, ISound sound) {
        try {
            Object manager = ObfuscationReflectionHelper.getPrivateValue(
                    SoundHandler.class, handler, "sndManager", "field_147694_f");
            if (manager == null) return null;

            Field playingSoundsField = null;
            for (Field f : manager.getClass().getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    Object val = f.get(manager);
                    if (val instanceof Map && ((Map<?, ?>) val).containsKey(sound)) {
                        playingSoundsField = f;
                        break;
                    }
                }
            }
            if (playingSoundsField == null) return null;

            Map<?, ?> playingSounds = (Map<?, ?>) playingSoundsField.get(manager);
            Object soundSystemSound = playingSounds.get(sound);
            if (soundSystemSound == null) return null;

            for (Field f : manager.getClass().getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType()) && f != playingSoundsField) {
                    f.setAccessible(true);
                    Object val = f.get(manager);
                    if (val instanceof Map && ((Map<?, ?>) val).containsValue(soundSystemSound)) {
                        for (Map.Entry<?, ?> e : ((Map<?, ?>) val).entrySet()) {
                            if (e.getValue() == soundSystemSound && e.getKey() instanceof SoundPoolEntry) {
                                ResourceLocation loc = ((SoundPoolEntry) e.getKey()).getSoundPoolEntryLocation();
                                if (loc != null) return loc.getResourcePath();
                            }
                        }
                    }
                }
            }
        } catch (Exception ignored) {
            // фолбек
        }
        return null;
    }

    private static String prettifyTitle(String raw) {
        String clean = raw.replace('_', ' ').replace('-', ' ').trim();
        if (clean.isEmpty()) return "Track";
        String[] parts = clean.split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (p.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(p.charAt(0)));
            if (p.length() > 1) sb.append(p.substring(1));
        }
        return sb.toString();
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
