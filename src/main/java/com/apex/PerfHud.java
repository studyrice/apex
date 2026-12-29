package com.apex;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Util;

/** FPS, lows, TPS, ping, clock, CPS and CSV recording. */
public final class PerfHud {
    private static final long[] frames = new long[4000];
    private static int count, next;
    private static long lastFrame, lastStats, lastRecord;
    private static double fps, low1, low01;
    private static long lastGameTime = -1, lastTimeAt;
    public static double tps = 20;
    private static final Deque<Long> left = new ArrayDeque<>(), right = new ArrayDeque<>();
    private static boolean leftWas, rightWas;

    public static void serverTime(long gameTime) {
        long now = Util.getMillis();
        if (lastGameTime >= 0 && gameTime == lastGameTime) return;
        if (lastGameTime >= 0 && gameTime > lastGameTime && now - lastTimeAt > 200) {
            tps = Math.min(20, (gameTime - lastGameTime) * 1000.0 / (now - lastTimeAt));
        }
        lastGameTime = gameTime;
        lastTimeAt = now;
    }

    static void reset() {
        lastGameTime = -1;
        tps = 20;
    }

    static void render(GuiGraphicsExtractor g) {
        Minecraft mc = Minecraft.getInstance();
        long nanos = System.nanoTime(), now = Util.getMillis();
        if (lastFrame != 0) {
            frames[next] = nanos - lastFrame;
            next = (next + 1) % frames.length;
            count = Math.min(count + 1, frames.length);
        }
        lastFrame = nanos;
        if (now - lastStats > 500 && count > 0) {
            lastStats = now;
            long[] sorted = Arrays.copyOf(frames, count);
            Arrays.sort(sorted);
            fps = 1e9 / Arrays.stream(sorted).average().orElse(1);
            low1 = low(sorted, 0.01);
            low01 = low(sorted, 0.001);
        }

        boolean l = mc.options.keyAttack.isDown(), r = mc.options.keyUse.isDown();
        if (l && !leftWas) left.add(now);
        if (r && !rightWas) right.add(now);
        leftWas = l;
        rightWas = r;
        while (!left.isEmpty() && now - left.peek() > 1000) left.remove();
        while (!right.isEmpty() && now - right.peek() > 1000) right.remove();

        int ping = 0;
        if (mc.getConnection() != null && mc.player != null) {
            var info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            if (info != null) ping = info.getLatency();
        }

        List<String[]> parts = new ArrayList<>();
        if (Config.on("showFps")) parts.add(new String[] {"FPS ", "" + Math.round(fps)});
        if (Config.on("show1Low")) parts.add(new String[] {"1% ", "" + Math.round(low1)});
        if (Config.on("show01Low")) parts.add(new String[] {"0.1% ", "" + Math.round(low01)});
        if (Config.on("showTps")) parts.add(new String[] {"TPS ", String.format("%.1f", tps)});
        if (Config.on("showPing")) parts.add(new String[] {"Ping ", ping + "ms"});

        if (Config.on("performanceHud")) {
            int x = Config.num("hudX"), y = Config.num("hudY");
            for (String[] p : parts) {
                int value = Config.color("valueColor");
                if (p[0].equals("TPS ") && Config.on("colorTps")) value = grade(tps >= 19, tps >= 15);
                if (p[0].equals("Ping ") && Config.on("colorPing")) value = grade(ping < 100, ping < 200);
                g.text(mc.font, p[0], x, y, Config.color("nameColor"));
                g.text(mc.font, p[1], x + mc.font.width(p[0]), y, value);
                if (Config.on("horizontal")) x += mc.font.width(p[0] + p[1]) + 8;
                else y += 10;
            }
        }
        if (Config.on("clockHud")) {
            String pattern = Config.on("clock12Hour")
                ? (Config.on("showSeconds") ? "h:mm:ss a" : "h:mm a")
                : (Config.on("showSeconds") ? "HH:mm:ss" : "HH:mm");
            g.text(mc.font, LocalTime.now().format(DateTimeFormatter.ofPattern(pattern)),
                Config.num("clockX"), Config.num("clockY"), Config.color("clockColor"));
        }
        if (Config.on("cpsHud")) {
            int x = Config.num("cpsX"), y = Config.num("cpsY");
            boolean labelRight = Config.on("cpsLabelRight");
            String[] text = {labelRight ? "" : "CPS ", "" + left.size(), " | ", "" + right.size(), labelRight ? " CPS" : ""};
            String[] key = {"cpsLabelColor", "cpsNumberColor", "cpsSeparatorColor", "cpsNumberColor", "cpsLabelColor"};
            for (int i = 0; i < text.length; i++) {
                g.text(mc.font, text[i], x, y, Config.color(key[i]));
                x += mc.font.width(text[i]);
            }
        }
        if (Config.on("recordPerformance") && mc.level != null && now - lastRecord >= 1000) {
            lastRecord = now;
            Path file = FabricLoader.getInstance().getGameDir().resolve("apex-performance.csv");
            try {
                if (!Files.exists(file)) Files.writeString(file, "time_ms,fps,low1,low01,tps,ping\n");
                Files.writeString(file, System.currentTimeMillis() + "," + Math.round(fps) + "," + Math.round(low1)
                    + "," + Math.round(low01) + "," + Math.round(tps * 10) / 10.0 + "," + ping + "\n",
                    StandardOpenOption.APPEND);
            } catch (IOException e) {
                System.err.println("[APEX] Could not record performance: " + e);
            }
        }
    }

    /** Average FPS of the slowest fraction of frames. */
    private static double low(long[] sorted, double fraction) {
        int n = Math.max(1, (int) (sorted.length * fraction));
        long total = 0;
        for (int i = sorted.length - n; i < sorted.length; i++) total += sorted[i];
        return 1e9 * n / total;
    }

    private static int grade(boolean good, boolean fair) {
        return good ? 0xFF55FF55 : fair ? 0xFFFFFF55 : 0xFFFF5555;
    }
}
