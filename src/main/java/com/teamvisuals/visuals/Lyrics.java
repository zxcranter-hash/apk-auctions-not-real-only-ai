package com.teamvisuals.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Слова песни в игре. Файл со словами кладётся в папку teamvisuals_music рядом с песней и называется так же:
 * song.ogg -> song.lrc (со временем [мм:сс.хх]) или song.txt (просто строки, растягиваются на всю песню).
 */
public class Lyrics {

    public static final String[] ANIMS = {"Fade", "Slide Up", "Typewriter", "Bounce", "Zoom", "Wave", "Karaoke", "Pulse"};

    private static final Pattern TIME = Pattern.compile("\\[(\\d+):(\\d+(?:[.:]\\d+)?)]");

    private static String loadedFor = "";
    private static final List<Double> times = new ArrayList<>();
    private static final List<String> lines = new ArrayList<>();
    private static int lastIndex = -1;
    private static long changedAt;

    private static void load(String base) {
        loadedFor = base == null ? "" : base;
        times.clear();
        lines.clear();
        lastIndex = -1;
        if (base == null) return;
        File dir = Music.folder();
        File lrc = new File(dir, base + ".lrc"), txt = new File(dir, base + ".txt");
        try {
            if (lrc.exists()) readLrc(lrc);
            else if (txt.exists()) readPlain(txt);
        } catch (Exception ignored) {
        }
    }

    private static void readLrc(File file) throws Exception {
        List<double[]> pairs = new ArrayList<>();
        List<String> texts = new ArrayList<>();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"))) {
            String line;
            while ((line = r.readLine()) != null) {
                Matcher m = TIME.matcher(line);
                List<Double> stamps = new ArrayList<>();
                int end = 0;
                while (m.find()) {
                    stamps.add(Integer.parseInt(m.group(1)) * 60.0 + Double.parseDouble(m.group(2).replace(':', '.')));
                    end = m.end();
                }
                String text = line.substring(end).trim();
                if (stamps.isEmpty() || text.isEmpty()) continue;
                for (double t : stamps) {
                    pairs.add(new double[]{t, texts.size()});
                    texts.add(text);
                }
            }
        }
        pairs.sort((a, b) -> Double.compare(a[0], b[0]));
        for (double[] p : pairs) {
            times.add(p[0]);
            lines.add(texts.get((int) p[1]));
        }
    }

    private static void readPlain(File file) throws Exception {
        List<String> all = new ArrayList<>();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"))) {
            String line;
            while ((line = r.readLine()) != null) if (!line.trim().isEmpty()) all.add(line.trim());
        }
        double length = Math.max(1.0, Music.duration());
        for (int i = 0; i < all.size(); i++) {
            times.add(length * i / all.size());
            lines.add(all.get(i));
        }
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL || !Settings.on("lyrics")) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.world == null || mc.player == null) return;
        boolean editing = mc.currentScreen instanceof GuiChat || mc.currentScreen instanceof VisualsMenu;
        if (!Music.playing() && !editing) return;

        String base = Music.currentBase();
        if (!(base == null ? "" : base).equals(loadedFor)) load(base);

        int index = -1;
        double now = Music.seconds();
        for (int i = 0; i < times.size(); i++) {
            if (times.get(i) <= now) index = i; else break;
        }
        if (index != lastIndex) {
            lastIndex = index;
            changedAt = System.currentTimeMillis();
        }

        ScaledResolution sr = event.getResolution();
        int sw = sr.getScaledWidth(), sh = sr.getScaledHeight();
        String current = index >= 0 ? lines.get(index) : (editing ? "Слова песни появятся здесь" : "");
        if (current.isEmpty() && !editing) return;

        float size = Settings.get("lyricSize") / 10f;
        int visible = Settings.get("lyricLines");
        int boxW = Math.max(160, (int) (mc.fontRenderer.getStringWidth(current) * size) + 24);
        int lineH = (int) (10 * size) + 4;
        int boxH = lineH * (1 + (visible > 1 ? 1 : 0)) + 8;
        int[] pos = Hud.place("lyrics", sw / 2 - boxW / 2, sh - 90 - boxH, boxW, boxH, sw, sh);
        int x = pos[0], y = pos[1];
        Draw.hudPanel(x, y, boxW, boxH, 8);

        float age = (System.currentTimeMillis() - changedAt) / 1000f;
        int color = Settings.color("lyricColor");
        drawLine(mc, current, x + boxW / 2f, y + 5, size, color, age, index, now, true);
        if (visible > 1 && index + 1 < lines.size()) {
            drawLine(mc, lines.get(index + 1), x + boxW / 2f, y + 5 + lineH, size * 0.8f, 0x888888, 99f, index, now, false);
        }
        Hud.end();
    }

    private void drawLine(Minecraft mc, String text, float cx, float y, float size, int color, float age, int index, double now, boolean animate) {
        int anim = animate ? Settings.get("lyricAnim") : -1;
        float in = Math.min(1f, age / 0.35f);
        int accent = Settings.color("accentColor");
        float width = mc.fontRenderer.getStringWidth(text);
        GlStateManager.pushMatrix();
        GlStateManager.translate(cx, y, 0);

        if (anim == 1) GlStateManager.translate(0, (1f - in) * 10f, 0);
        if (anim == 3) GlStateManager.translate(0, -(float) Math.abs(Math.sin(in * Math.PI * 2.5)) * 6f * (1f - in), 0);
        float scale = size;
        if (anim == 4) scale = size * (0.4f + 0.6f * in);
        if (anim == 7) scale = size * (1f + 0.06f * (float) Math.sin(age * 6.0));
        GlStateManager.scale(scale, scale, 1f);

        int alpha = anim == 0 || anim == 1 || anim == 4 ? Math.max(8, (int) (255 * in)) : 255;
        int base = (alpha << 24) | color;
        if (anim == 2) {
            int chars = Math.min(text.length(), (int) (age * 28f));
            mc.fontRenderer.drawStringWithShadow(text.substring(0, chars), -width / 2f, 0, 0xFF000000 | color);
        } else if (anim == 5) {
            float x = -width / 2f;
            for (int i = 0; i < text.length(); i++) {
                String letter = String.valueOf(text.charAt(i));
                float dy = (float) Math.sin(System.currentTimeMillis() / 220.0 + i * 0.5) * 2f;
                mc.fontRenderer.drawStringWithShadow(letter, x, dy, 0xFF000000 | color);
                x += mc.fontRenderer.getStringWidth(letter);
            }
        } else if (anim == 6) {
            double start = index >= 0 && index < times.size() ? times.get(index) : now;
            double end = index + 1 < times.size() ? times.get(index + 1) : start + 4.0;
            float part = (float) Math.max(0, Math.min(1, (now - start) / Math.max(0.5, end - start)));
            int done = (int) (text.length() * part);
            float x = -width / 2f;
            for (int i = 0; i < text.length(); i++) {
                String letter = String.valueOf(text.charAt(i));
                mc.fontRenderer.drawStringWithShadow(letter, x, 0, 0xFF000000 | (i < done ? accent : 0x909090));
                x += mc.fontRenderer.getStringWidth(letter);
            }
        } else {
            if (alpha > 3) mc.fontRenderer.drawStringWithShadow(text, -width / 2f, 0, base);
        }
        GlStateManager.popMatrix();
    }
}
