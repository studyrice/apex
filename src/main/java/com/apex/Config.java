package com.apex;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import net.fabricmc.loader.api.FabricLoader;

/** config/apex.properties. */
public final class Config {
    private static final Map<String, String> DEFAULTS = new LinkedHashMap<>();
    private static final Properties values = new Properties();
    static {
        for (String entry : ("lagWarning=false lagThresholdMs=2000 particleCulling=false particleDistance=32 "
                + "particlesPerTick=500 keepNearby=4 behindWallCulling=false keepStarred=true keepHighlighted=true "
                + "performanceHud=false hudX=4 hudY=4 horizontal=true showFps=true show1Low=true show01Low=true "
                + "showTps=false colorTps=false showPing=false colorPing=false nameColor=3498DB valueColor=FFFFFF "
                + "clockHud=false clockX=4 clockY=20 showSeconds=false clock12Hour=false clockColor=FF8800 "
                + "cpsHud=false cpsX=4 cpsY=32 cpsLabelRight=true cpsNumberColor=FFFFFF cpsSeparatorColor=AAAAAA "
                + "cpsLabelColor=55FFFF recordPerformance=false behindWallParticles=false hideWallNametags=false").split(" ")) {
            String[] pair = entry.split("=");
            DEFAULTS.put(pair[0], pair[1]);
        }
    }

    public static boolean on(String key) {
        return Boolean.parseBoolean(values.getProperty(key, DEFAULTS.get(key)).trim());
    }

    public static int num(String key) {
        try {
            return Math.max(0, Integer.parseInt(values.getProperty(key, DEFAULTS.get(key)).trim()));
        } catch (NumberFormatException e) {
            return Integer.parseInt(DEFAULTS.get(key));
        }
    }

    public static int color(String key) {
        try {
            return 0xFF000000 | Integer.parseInt(values.getProperty(key, DEFAULTS.get(key)).trim(), 16);
        } catch (NumberFormatException e) {
            return 0xFFFFFFFF;
        }
    }

    static void load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("apex.properties");
        try {
            if (Files.exists(file)) {
                try (Reader r = Files.newBufferedReader(file)) { values.load(r); }
            }
            DEFAULTS.forEach(values::putIfAbsent);
            try (Writer w = Files.newBufferedWriter(file)) { values.store(w, "APEX"); }
        } catch (IOException e) {
            System.err.println("[APEX] Could not read or write config: " + e);
        }
    }
}
