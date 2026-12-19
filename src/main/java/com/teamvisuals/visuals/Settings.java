package com.teamvisuals.visuals;

import net.minecraft.util.math.MathHelper;
import net.minecraftforge.common.config.Configuration;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

public class Settings {
    public static final String[] COLOR_NAMES = {"White", "Red", "Orange", "Yellow", "Green", "Turquoise", "Blue", "Purple", "Pink", "Black",
            "Lime", "Mint", "Sky", "Navy", "Indigo", "Violet", "Magenta", "Rose", "Coral", "Gold", "Brown", "Silver", "Gray", "Crimson", "Salmon", "Peach", "Lemon", "Emerald", "Teal", "Cyan", "Azure", "Lavender", "Plum", "Rainbow"};
    public static final int[] COLORS = {0xFFFFFF, 0xFF3333, 0xFF8800, 0xFFFF00, 0x33FF33, 0x00FFCC, 0x0099FF, 0x8800FF, 0xFF3399, 0x000000,
            0xAAFF00, 0x88FFC0, 0x66CCFF, 0x1A2A88, 0x5544DD, 0xBB66FF, 0xFF00FF, 0xFF6688, 0xFF7755, 0xFFC400, 0x8B5A2B, 0xC0C0C8, 0x707078,
            0xDC143C, 0xFA8072, 0xFFCBA4, 0xFFF44F, 0x10B981, 0x008080, 0x00FFFF, 0x3388FF, 0xB9A6FF, 0x8E4585};

    // Все числовые настройки: имя -> значение. Переключатели: 0 = выкл, 1 = вкл
    private static final Map<String, Integer> VALUES = new LinkedHashMap<>();
    private static Configuration config;
    public static final List<String> friends = new ArrayList<>();
    private static final String[] HUD_IDS = {"target", "you", "potions", "mark", "panel", "score", "fps", "coords", "stats", "hotbar", "list", "armor", "music"};

    static {
        VALUES.put("outline", 1);
        VALUES.put("outlineColor", 5);
        VALUES.put("outlineWidth", 3);
        VALUES.put("outlineAlpha", 100);
        VALUES.put("outlineFill", 0);
        VALUES.put("fillAlpha", 30);

        VALUES.put("crosshair", 0);
        VALUES.put("crossColor", 5);
        VALUES.put("crossSize", 5);
        VALUES.put("crossGap", 2);
        VALUES.put("crossThickness", 1);
        VALUES.put("crossDot", 0);

        VALUES.put("sky", 0);
        VALUES.put("skyColor", 7);
        VALUES.put("fog", 0);
        VALUES.put("fogColor", 7);
        VALUES.put("rainbowSpeed", 2);
        VALUES.put("fullBright", 0);

        VALUES.put("targetHud", 0);
        VALUES.put("watermark", 1);
        VALUES.put("fps", 0);
        VALUES.put("coords", 0);
        VALUES.put("youInfo", 0);
        VALUES.put("hpColor", 4);
        VALUES.put("accentColor", 6);
        VALUES.put("panel", 0);
        VALUES.put("panelColor", 1);
        VALUES.put("panelText", 0);
        VALUES.put("logoColor", 0);
        VALUES.put("panelAlpha", 60);
        VALUES.put("panelStats", 1);
        VALUES.put("handCustom", 0);
        VALUES.put("swingAnim", 0);
        VALUES.put("handX", 0);
        VALUES.put("handY", 0);
        VALUES.put("handZ", 0);
        VALUES.put("handScale", 100);
        VALUES.put("background", 0);
        VALUES.put("donateMode", 0);
        VALUES.put("theme", 0);
        VALUES.put("menuAlpha", 90);
        VALUES.put("blur", 1);
        VALUES.put("glass", 1);
        VALUES.put("tiltX", 0);
        VALUES.put("tiltY", 0);
        VALUES.put("tiltZ", 0);
        VALUES.put("hat", 0);
        VALUES.put("hatStyle", 0);
        VALUES.put("hatColor", 4);
        VALUES.put("hatSize", 60);
        VALUES.put("fx", 0);
        VALUES.put("fxColor", 5);
        VALUES.put("fxPlayers", 1);
        VALUES.put("fxMonsters", 1);
        VALUES.put("fxAnimals", 1);
        VALUES.put("fxSelf", 0);
        VALUES.put("fxSpread", 2);
        VALUES.put("fxGravity", 1);
        VALUES.put("fxShape", 0);
        VALUES.put("fxCount", 20);
        VALUES.put("fxSize", 4);
        VALUES.put("fxLife", 16);
        VALUES.put("mix", 0);
        VALUES.put("mixColor", 8);
        VALUES.put("list", 0);
        VALUES.put("listColor", 6);
        VALUES.put("meteor", 0);
        VALUES.put("meteorColor", 7);
        VALUES.put("meteorCount", 3);
        VALUES.put("meteorSpeed", 3);
        VALUES.put("marker", 0);
        VALUES.put("markerColor", 8);
        VALUES.put("markerSize", 40);
        VALUES.put("walk", 0);
        VALUES.put("walkType", 0);
        VALUES.put("walkColor", 0);
        VALUES.put("walkSize", 5);
        VALUES.put("walkCount", 1);
        VALUES.put("jump", 0);
        VALUES.put("jumpColor", 6);
        VALUES.put("jumpSize", 12);
        VALUES.put("jumpMode", 1);
        VALUES.put("jumpColor2", 8);
        VALUES.put("jumpWidth", 4);
        VALUES.put("jumpTime", 15);
        VALUES.put("jumpFill", 0);
        VALUES.put("trail", 0);
        VALUES.put("trailStyle", 0);
        VALUES.put("trailMode", 1);
        VALUES.put("trailColor", 6);
        VALUES.put("trailColor2", 8);
        VALUES.put("trailLength", 20);
        VALUES.put("trailHeight", 40);
        VALUES.put("trailAlpha", 60);
        VALUES.put("skyMix", 0);
        VALUES.put("skyMixMode", 1);
        VALUES.put("skyColor2", 8);
        VALUES.put("skyMixSpeed", 2);
        VALUES.put("markerAnim", 0);
        VALUES.put("markerSpeed", 3);
        VALUES.put("markerAlpha", 100);
        VALUES.put("katana", 0);
        VALUES.put("katanaStyle", 0);
        VALUES.put("wings", 0);
        VALUES.put("wingsStyle", 2);
        VALUES.put("wingsColor", 7);
        VALUES.put("wingsSize", 60);
        VALUES.put("noRender", 0);
        VALUES.put("aspect", 0);
        VALUES.put("invColor", 0);
        VALUES.put("invPanel", 9);
        VALUES.put("invAccent", 6);
        VALUES.put("invAlpha", 70);
        VALUES.put("invSlots", 1);
        VALUES.put("halo", 0);
        VALUES.put("haloStyle", 0);
        VALUES.put("haloColor", 19);
        VALUES.put("haloSize", 30);
        VALUES.put("haloHeight", 15);
        VALUES.put("haloWidth", 3);
        VALUES.put("orbs", 0);
        VALUES.put("orbsMode", 0);
        VALUES.put("orbsColor", 5);
        VALUES.put("orbsCount", 4);
        VALUES.put("orbsSize", 4);
        VALUES.put("orbsSpeed", 3);
        VALUES.put("orbsRadius", 8);
        VALUES.put("auraRing", 0);
        VALUES.put("ringMode", 1);
        VALUES.put("ringColor", 6);
        VALUES.put("ringColor2", 8);
        VALUES.put("ringSize", 10);
        VALUES.put("ringSpeed", 3);
        VALUES.put("ringWidth", 3);
        VALUES.put("headItem", 0);
        VALUES.put("headType", 0);
        VALUES.put("headColor", 3);
        VALUES.put("headSize", 100);
        VALUES.put("tail", 0);
        VALUES.put("tailType", 0);
        VALUES.put("tailColor", 2);
        VALUES.put("tailSize", 100);
        VALUES.put("tailSway", 3);
        VALUES.put("backItem", 0);
        VALUES.put("backType", 0);
        VALUES.put("backColor", 6);
        VALUES.put("backSize", 100);
        VALUES.put("twoHands", 0);
        VALUES.put("pets", 0);
        VALUES.put("petType", 0);
        VALUES.put("petColor", 4);
        VALUES.put("petSize", 100);
        VALUES.put("petSpeed", 3);
        VALUES.put("skyParts", 0);
        VALUES.put("partType", 7);
        VALUES.put("partColor", 0);
        VALUES.put("partCount", 20);
        VALUES.put("partSize", 10);
        VALUES.put("partSpeed", 3);
        VALUES.put("partHeight", 25);
        VALUES.put("optimize", 0);
        VALUES.put("optMode", 1);
        VALUES.put("optDist", 10);
        VALUES.put("optFps", 1);
        VALUES.put("optVsync", 1);
        VALUES.put("origSaved", 0);
        VALUES.put("origGfx", 1);
        VALUES.put("origAo", 2);
        VALUES.put("origClouds", 2);
        VALUES.put("origShadows", 1);
        VALUES.put("origParticles", 0);
        VALUES.put("origDist", 8);
        VALUES.put("origFps", 120);
        VALUES.put("origVsync", 0);
        VALUES.put("origVbo", 1);
        VALUES.put("lgSheen", 1);
        VALUES.put("lgBorder", 1);
        VALUES.put("handGlow", 0);
        VALUES.put("glowColor", 5);
        VALUES.put("glowWidth", 3);
        VALUES.put("glowFill", 3);
        VALUES.put("crystals", 0);
        VALUES.put("crystalColor", 5);
        VALUES.put("crystalCount", 14);
        VALUES.put("crystalSize", 10);
        VALUES.put("crystalRadius", 12);
        VALUES.put("lyrics", 0);
        VALUES.put("lyricAnim", 0);
        VALUES.put("lyricColor", 0);
        VALUES.put("lyricSize", 12);
        VALUES.put("lyricLines", 2);
        VALUES.put("takeAll", 0);
        VALUES.put("armor", 0);
        VALUES.put("hudScale", 100);
        VALUES.put("hudAlpha", 60);
        VALUES.put("menuPosX", 0);
        VALUES.put("menuPosY", 0);
        VALUES.put("menuScale", 100);
        VALUES.put("track", 0);
        VALUES.put("musicVolume", 60);
        VALUES.put("musicSpeed", 100);
        VALUES.put("musicHud", 0);
        VALUES.put("glintStatic", 0);
        VALUES.put("glint", 0);
        VALUES.put("glintColor", 5);
        VALUES.put("glintPower", 80);
        VALUES.put("potions", 0);
        VALUES.put("potionColor", 5);
        VALUES.put("hotbar", 0);
        VALUES.put("hotbarColor", 9);
        VALUES.put("hotbarSelect", 6);
        VALUES.put("scoreboard", 0);
        VALUES.put("hudGlass", 1);
        VALUES.put("hudColor", 9);
        for (String id : HUD_IDS) {
            VALUES.put(id + "PosX", -1); // -1 = место по умолчанию
            VALUES.put(id + "PosY", -1);
        }
    }

    public static void load(File file) {
        config = new Configuration(file);
        config.load();
        friends.clear();
        friends.addAll(Arrays.asList(config.get("friends", "list", new String[0]).getStringList()));
        for (Map.Entry<String, Integer> e : VALUES.entrySet()) {
            e.setValue(config.get("visuals", e.getKey(), e.getValue()).getInt());
        }
        save();
    }

    public static void save() {
        for (Map.Entry<String, Integer> e : VALUES.entrySet()) {
            config.get("visuals", e.getKey(), e.getValue()).set(e.getValue());
        }
        config.get("friends", "list", new String[0]).set(friends.toArray(new String[0]));
        config.save();
    }

    public static void resetPositions() {
        for (String id : HUD_IDS) {
            set(id + "PosX", -1);
            set(id + "PosY", -1);
        }
        save();
    }

    public static Map<String, Integer> all() { return java.util.Collections.unmodifiableMap(VALUES); }

    public static boolean has(String key) { return VALUES.containsKey(key); }

    public static int get(String key) { return VALUES.get(key); }

    public static boolean on(String key) { return get(key) == 1; }

    public static void set(String key, int value) { VALUES.put(key, value); }

    /** Цвет в формате 0xRRGGBB. key - имя настройки с номером цвета. */
    public static int color(String key) {
        int first = pick(key);
        if (!on("mix") || key.equals("mixColor")) return first;
        // Плавный перелив между выбранным цветом и вторым
        int second = pick("mixColor");
        long period = 8000L / Math.max(1, get("rainbowSpeed"));
        float t = (MathHelper.sin((System.currentTimeMillis() % period) / (float) period * 6.2832f) + 1) / 2;
        int result = 0;
        for (int shift = 0; shift <= 16; shift += 8) {
            int a = (first >> shift) & 0xFF, b = (second >> shift) & 0xFF;
            result |= (int) (a + (b - a) * t) << shift;
        }
        return result;
    }

    private static int pick(String key) {
        int index = Math.floorMod(get(key), COLOR_NAMES.length);
        if (index < COLORS.length) return COLORS[index];
        long period = 12000L / Math.max(1, get("rainbowSpeed"));
        float hue = (System.currentTimeMillis() % period) / (float) period;
        return MathHelper.hsvToRGB(hue, 1.0f, 1.0f);
    }

    /** Перелив между цветом и вторым цветом со сдвигом (для списков). */
    public static int wave(String key, float shift) {
        int a = pick(key), b = pick("mixColor");
        float t = (MathHelper.sin((System.currentTimeMillis() % 100000L) / 500f + shift) + 1) / 2;
        int result = 0;
        for (int s = 0; s <= 16; s += 8) {
            int x = (a >> s) & 0xFF, y = (b >> s) & 0xFF;
            result |= (int) (x + (y - x) * t) << s;
        }
        return result;
    }

    public static float red(int c) { return ((c >> 16) & 0xFF) / 255f; }
    public static float green(int c) { return ((c >> 8) & 0xFF) / 255f; }
    public static float blue(int c) { return (c & 0xFF) / 255f; }
}
