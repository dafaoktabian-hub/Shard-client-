package com.hitmusic;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.math.BlockPos;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Config {
    public static int songIndex = 0;
    public static int songVol = 100;

    public static int mineSpeed = 1;      // 0..2
    public static int mineSmooth = 0;     // 0..2
    public static boolean mineJitter = true;
    public static boolean autoWalk = true;
    public static boolean pick3 = false;
    public static boolean panic = false;
    public static int panicRadius = 1;    // 0..3
    public static BlockPos pos1 = null;
    public static BlockPos pos2 = null;

    private static final int[] VOLS = {10, 25, 50, 75, 100};
    private static final Properties P = new Properties();

    private Config() {}

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("motionclt.properties");
    }

    public static int nextVol(int cur) {
        for (int v : VOLS) {
            if (v > cur) return v;
        }
        return VOLS[0];
    }

    public static int getInt(String key, int def) {
        try {
            return Integer.parseInt(P.getProperty(key, String.valueOf(def)));
        } catch (Exception e) {
            return def;
        }
    }

    public static void setInt(String key, int v) {
        P.setProperty(key, String.valueOf(v));
    }

    public static boolean getBool(String key, boolean def) {
        return Boolean.parseBoolean(P.getProperty(key, String.valueOf(def)));
    }

    public static void setBool(String key, boolean v) {
        P.setProperty(key, String.valueOf(v));
    }

    private static String enc(BlockPos p) {
        return p == null ? "" : p.getX() + "," + p.getY() + "," + p.getZ();
    }

    private static BlockPos dec(String s) {
        try {
            if (s == null || s.isEmpty()) return null;
            String[] a = s.split(",");
            return new BlockPos(Integer.parseInt(a[0].trim()), Integer.parseInt(a[1].trim()), Integer.parseInt(a[2].trim()));
        } catch (Exception e) {
            return null;
        }
    }

    public static void load() {
        try {
            Path f = file();
            if (Files.exists(f)) {
                try (InputStream in = Files.newInputStream(f)) {
                    P.load(in);
                }
            }
        } catch (Exception ignored) {
        }
        songIndex = getInt("song.index", 0);
        songVol = getInt("song.vol", 100);
        mineSpeed = Math.floorMod(getInt("mine.speed", 1), 3);
        mineSmooth = Math.floorMod(getInt("mine.smooth", 0), 3);
        mineJitter = getBool("mine.jitter", true);
        autoWalk = getBool("mine.walk", true);
        pick3 = getBool("mine.pick3", false);
        panic = getBool("mine.panic", false);
        panicRadius = Math.floorMod(getInt("mine.panicRadius", 1), 4);
        pos1 = dec(P.getProperty("area.pos1", ""));
        pos2 = dec(P.getProperty("area.pos2", ""));
    }

    public static void save() {
        setInt("song.index", songIndex);
        setInt("song.vol", songVol);
        setInt("mine.speed", mineSpeed);
        setInt("mine.smooth", mineSmooth);
        setBool("mine.jitter", mineJitter);
        setBool("mine.walk", autoWalk);
        setBool("mine.pick3", pick3);
        setBool("mine.panic", panic);
        setInt("mine.panicRadius", panicRadius);
        P.setProperty("area.pos1", enc(pos1));
        P.setProperty("area.pos2", enc(pos2));
        try {
            Path f = file();
            Files.createDirectories(f.getParent());
            try (OutputStream out = Files.newOutputStream(f)) {
                P.store(out, "MOTION CLT");
            }
        } catch (Exception ignored) {
        }
    }
}
