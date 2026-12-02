package com.newbeta.newbeta;

import java.io.File;
import net.minecraftforge.common.config.Configuration;

public class ModConfig {

    // true = їжа є, false = їжі немає
    public static boolean foodEnabled = true;

    public static void init(File file) {
        Configuration config = new Configuration(file);
        try {
            config.load();
            int food = config.get("general", "food", 1,
                    "1 = food exists; 0 = no food (no meat drops, no seeds from grass, no Digging Stick, no food recipes, no fishing)").getInt();
            foodEnabled = food != 0;
        } finally {
            if (config.hasChanged()) {
                config.save();
            }
        }
    }
}
