package com.teamvisuals.visuals;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Меню TeamClient: слева разделы, справа две колонки карточек с переключателями и ползунками. */
public class VisualsMenu extends GuiScreen {

    private static class Option {
        final String key, label;
        final int min, max, step;
        final String[] names; // подписи значений, если есть
        final boolean color, toggle;

        Option(String key, String label, int min, int max, int step, String[] names, boolean color, boolean toggle) {
            this.key = key; this.label = label; this.min = min; this.max = max; this.step = step;
            this.names = names; this.color = color; this.toggle = toggle;
        }

        void change(int direction) {
            int v = Settings.get(key) + step * direction;
            if (v > max) v = min;
            if (v < min) v = max;
            Settings.set(key, v);
            // Новая тема сразу ставит подходящий цвет акцента
            if (key.equals("theme")) Settings.set("accentColor", Theme.current().accent);
        }
    }

    private static class Module {
        final String name, key; // key == null: только настройки
        final Option[] options;

        Module(String name, String key, Option... options) {
            this.name = name; this.key = key; this.options = options;
        }
    }

    private static Option color(String key, String label) {
        return new Option(key, label, 0, Settings.COLOR_NAMES.length - 1, 1, null, true, false);
    }
    private static Option number(String key, String label, int min, int max, int step) {
        return new Option(key, label, min, max, step, null, false, false);
    }
    private static Option mode(String key, String label, int min, String[] names) {
        return new Option(key, label, min, names.length - 1, 1, names, false, false);
    }
    private static Option toggle(String key, String label) {
        return new Option(key, label, 0, 1, 1, null, false, true);
    }

    private static final String[] TABS = {"Visuals", "Render", "PVP", "HUD", "Music", "Other"};

    private static Module[][] columns;

    private static Module[][] columns() {
        if (columns != null) return columns;
        String[] themes = new String[Theme.ALL.length];
        for (int i = 0; i < themes.length; i++) themes[i] = Theme.ALL[i].name;

        columns = new Module[][]{
                { // Visuals
                        new Module("Cone Hat", "hat", mode("hatStyle", "Style", 0, ConeHat.STYLES),
                                color("hatColor", "Color"), number("hatSize", "Size", 40, 90, 5)),
                        new Module("Enchant Color", "glint", color("glintColor", "Color"), number("glintPower", "Power", 20, 100, 20), toggle("glintStatic", "Solid")),
                        new Module("Wings", "wings", mode("wingsStyle", "Style", 0, Wings.STYLES), color("wingsColor", "Color"),
                                number("wingsSize", "Size", 40, 100, 10)),
                        new Module("Katana", "katana", mode("katanaStyle", "Style", 0, Katana.STYLES)),
                        new Module("Walk Particles", "walk", mode("walkType", "Type", 0, WorldFx.WALK), color("walkColor", "Color"),
                                number("walkSize", "Size", 2, 10, 1), number("walkCount", "Count", 1, 4, 1)),
                        new Module("Trails", "trail", mode("trailStyle", "Style", 0, WorldFx.TRAILS), mode("trailMode", "Colors", 0, WorldFx.COLOR_MODES),
                                color("trailColor", "Color 1"), color("trailColor2", "Color 2"), number("trailLength", "Length", 10, 60, 5),
                                number("trailHeight", "Height", 10, 100, 10), number("trailAlpha", "Alpha", 20, 100, 10)),
                        new Module("Jump Circle", "jump", mode("jumpMode", "Colors", 0, WorldFx.COLOR_MODES), color("jumpColor", "Color 1"),
                                color("jumpColor2", "Color 2"), number("jumpSize", "Size", 6, 30, 2), number("jumpWidth", "Width", 1, 10, 1),
                                number("jumpTime", "Time", 10, 40, 5), toggle("jumpFill", "Fill")),
                        new Module("Block Outline", "outline", color("outlineColor", "Color"), number("outlineWidth", "Width", 1, 8, 1),
                                number("outlineAlpha", "Opacity", 20, 100, 20), toggle("outlineFill", "Fill"), number("fillAlpha", "Fill Alpha", 10, 80, 10)),
                        new Module("Halo", "halo", mode("haloStyle", "Style", 0, Cosmetics.HALO_STYLES), color("haloColor", "Color"),
                                number("haloSize", "Size", 15, 60, 5), number("haloHeight", "Height", 0, 40, 5), number("haloWidth", "Width", 1, 8, 1)),
                        new Module("Orbiting Orbs", "orbs", mode("orbsMode", "Mode", 0, Cosmetics.ORB_MODES), color("orbsColor", "Color"),
                                number("orbsCount", "Count", 1, 8, 1), number("orbsSize", "Size", 1, 10, 1),
                                number("orbsSpeed", "Speed", 1, 8, 1), number("orbsRadius", "Radius", 4, 16, 1)),
                        new Module("Aura Ring", "auraRing", mode("ringMode", "Colors", 0, Cosmetics.RING_MODES), color("ringColor", "Color 1"),
                                color("ringColor2", "Color 2"), number("ringSize", "Size", 5, 25, 1), number("ringSpeed", "Speed", 1, 8, 1),
                                number("ringWidth", "Width", 1, 8, 1)),
                        new Module("Head Item", "headItem", mode("headType", "Item", 0, Cosmetics.HEAD_TYPES), color("headColor", "Color"),
                                number("headSize", "Size", 50, 150, 10)),
                        new Module("Tail", "tail", mode("tailType", "Type", 0, Cosmetics.TAIL_TYPES), color("tailColor", "Color"),
                                number("tailSize", "Size", 50, 150, 10), number("tailSway", "Sway", 1, 8, 1)),
                        new Module("Back Item", "backItem", mode("backType", "Item", 0, Cosmetics.BACK_TYPES), color("backColor", "Color"),
                                number("backSize", "Size", 50, 150, 10)),
                        new Module("Two Hands", "twoHands"),
                        new Module("Pets", "pets", mode("petType", "Pet", 0, Pets.TYPES), color("petColor", "Color"),
                                number("petSize", "Size", 50, 200, 10), number("petSpeed", "Speed", 1, 8, 1)),
                        new Module("Sky Particles", "skyParts", mode("partType", "Type", 0, SkyParticles.TYPES), color("partColor", "Color"),
                                number("partCount", "Amount", 5, 60, 5), number("partSize", "Size", 3, 30, 1),
                                number("partSpeed", "Speed", 1, 8, 1), number("partHeight", "Height", 10, 60, 5)),
                        new Module("Crosshair", "crosshair", color("crossColor", "Color"), number("crossSize", "Size", 2, 12, 1),
                                number("crossGap", "Gap", 0, 8, 1), number("crossThickness", "Thick", 1, 4, 1), toggle("crossDot", "Dot"))
                },
                { // Render
                        new Module("Item Position", "handCustom", number("handX", "Left/Right", -20, 20, 1),
                                number("handY", "Up/Down", -20, 20, 1), number("handZ", "Near/Far", -20, 20, 1),
                                number("handScale", "Size", 50, 150, 10), number("tiltZ", "Tilt L/R", -90, 90, 5)),
                        new Module("Swing Anim", "swingAnim", mode("swingAnim", "Type", 1, HandView.ANIMS)),
                        new Module("Custom Sky", "sky", color("skyColor", "Color"), number("rainbowSpeed", "RGB Speed", 1, 6, 1)),
                        new Module("Sky Mix", "skyMix", mode("skyMixMode", "Type", 0, SkyColor.MIX_MODES), color("skyColor", "Color 1"),
                                color("skyColor2", "Color 2"), number("skyMixSpeed", "Speed", 1, 8, 1)),
                        new Module("Custom Fog", "fog", color("fogColor", "Color")),
                        new Module("Optimization", "optimize", mode("optMode", "Level", 0, Optimization.MODES),
                                number("optDist", "Max Dist", 4, 16, 1), toggle("optFps", "Unlock FPS"), toggle("optVsync", "VSync Off")),
                        new Module("FullBright", "fullBright")
                },
                { // PVP
                        new Module("Hit Particles", "fx", color("fxColor", "Color"),
                                toggle("fxPlayers", "Players"), toggle("fxMonsters", "Monsters"),
                                toggle("fxAnimals", "Animals"), toggle("fxSelf", "On me"), mode("fxShape", "Shape", 0, HitParticles.SHAPES),
                                number("fxCount", "Count", 5, 50, 5), number("fxSize", "Size", 1, 10, 1), number("fxLife", "Time", 8, 40, 4),
                                number("fxSpread", "Spread", 1, 6, 1), toggle("fxGravity", "Gravity")),
                        new Module("Target HUD", "targetHud", color("hpColor", "HP Color")),
                        new Module("Potion HUD", "potions", color("potionColor", "Color")),
                        new Module("Target Meteors", "meteor", color("meteorColor", "Color"), number("meteorCount", "Count", 1, 6, 1),
                                number("meteorSpeed", "Speed", 1, 8, 1)),
                        new Module("Target Marker", "marker", mode("markerAnim", "Anim", 0, WorldFx.MARKER_ANIMS), number("markerSpeed", "Speed", 1, 8, 1),
                                number("markerAlpha", "Alpha", 20, 100, 10), color("markerColor", "Color"), number("markerSize", "Size", 20, 80, 10))
                },
                { // HUD
                        new Module("HUD Style", null, toggle("hudGlass", "Glass"), color("hudColor", "Color"),
                                number("hudAlpha", "Alpha", 20, 100, 10), number("hudScale", "Size", 50, 150, 10)),
                        new Module("Function List", "list", color("listColor", "Color")),
                        new Module("Armor HUD", "armor"),
                        new Module("Inventory", "invColor", color("invPanel", "Panel"), color("invAccent", "Edge"),
                                number("invAlpha", "Alpha", 20, 100, 10), toggle("invSlots", "Slots")),
                        new Module("YOU INFO", "youInfo"),
                        new Module("Hotbar", "hotbar", color("hotbarSelect", "Select")),
                        new Module("Scoreboard", "scoreboard"),
                        new Module("Watermark", "watermark"),
                        new Module("Panel", "panel", color("panelColor", "Color"), color("panelText", "Text"),
                                color("logoColor", "Logo"), number("panelAlpha", "Opacity", 20, 100, 20), toggle("panelStats", "Stats")),
                        new Module("FPS", "fps"),
                        new Module("Coords", "coords")
                },
                { // Music
                        new Module("Play / Stop", "musicPlay", number("musicVolume", "Volume", 10, 100, 10),
                                number("musicSpeed", "Speed %", 50, 200, 10)),
                        new Module("Previous", "musicPrev"),
                        new Module("Next", "musicNext"),
                        new Module("Music HUD", "musicHud")
                },
                { // Other
                        new Module("NoRender", "noRender"),
                        new Module("Screen Format", null, mode("aspect", "Ratio", 0, Extras.ASPECTS)),
                        new Module("Take All (SP)", "takeAll"),
                        new Module("Menu Style", null, mode("theme", "Theme", 0, themes), color("accentColor", "Accent"),
                                number("menuAlpha", "Alpha", 20, 100, 10), number("menuScale", "Size", 60, 130, 10), toggle("blur", "Blur"), toggle("glass", "Glass")),
                        new Module("Color Mix", "mix", color("mixColor", "2nd Color"), number("rainbowSpeed", "Speed", 1, 6, 1)),
                        new Module("Donate", "donate", mode("donateMode", "Send to", 0, Donate.MODES)),
                        new Module("Reset HUD", "resetHud")
                }
        };
        return columns;
    }

    private static final int W = 372, H = 226, SIDE = 78, PAD = 6, HEAD = 22, CARD_HEAD = 17, OPT = 14, GAP = 5;

    // Открытые карточки, раздел и прокрутка запоминаются, пока игра запущена
    private static final Set<String> expanded = new HashSet<>();
    private static int tab = 0;
    private static final int[] scroll = new int[6];

    private static class Card {
        final Module module;
        final int column, y, h;
        Card(Module module, int column, int y, int h) { this.module = module; this.column = column; this.y = y; this.h = h; }
    }

    // Зоны нажатия, собранные при последней отрисовке
    private static final int HIT_MODULE = 0, HIT_ARROW = 1, HIT_OPTION = 2, HIT_SLIDER = 3;

    private static class Hit {
        final int x, y, w, h, kind;
        final Module module;
        final Option option;
        Hit(int x, int y, int w, int h, int kind, Module module, Option option) {
            this.x = x; this.y = y; this.w = w; this.h = h; this.kind = kind; this.module = module; this.option = option;
        }
        boolean contains(int mx, int my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }

    private final List<Hit> hits = new ArrayList<>();
    private Hit dragged;
    private boolean movingMenu = false;
    private int grabX, grabY;

    private int cardWidth() { return (W - SIDE - PAD * 3 - GAP) / 2; }
    private int contentX() { return left() + SIDE + PAD; }
    private int contentY() { return top() + HEAD + PAD; }
    private int viewH() { return H - HEAD - PAD * 2; }

    private List<Card> cards(int[] heightsOut) {
        List<Card> cards = new ArrayList<>();
        int[] heights = new int[2];
        for (Module module : columns()[tab]) {
            int column = heights[0] <= heights[1] ? 0 : 1;
            int h = CARD_HEAD + (expanded.contains(module.name) ? module.options.length * OPT + 3 : 0);
            cards.add(new Card(module, column, heights[column], h));
            heights[column] += h + GAP;
        }
        if (heightsOut != null) { heightsOut[0] = heights[0]; heightsOut[1] = heights[1]; }
        return cards;
    }

    private int maxScroll() {
        int[] heights = new int[2];
        cards(heights);
        return Math.max(0, Math.max(heights[0], heights[1]) - GAP - viewH());
    }

    private float scale() {
        float fit = Math.min((this.width - 8f) / W, (this.height - 60f) / H);
        return (fit >= 1 ? 1f : fit) * Settings.get("menuScale") / 100f;
    }

    private int left() { return (int) ((this.width / scale() - W) / 2) + Settings.get("menuPosX"); }

    private int top() { return (int) ((this.height / scale() - H) / 2) + Settings.get("menuPosY"); }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawRect(0, 0, this.width, this.height, 0x50000000);
        float scale = scale();
        int mx = (int) (mouseX / scale), my = (int) (mouseY / scale);

        boolean overMenu = mx >= left() && mx < left() + W && my >= top() && my < top() + H;
        Hud.drag(mouseX, mouseY, overMenu || dragged != null || movingMenu);

        int accent = Settings.color("accentColor");
        Theme theme = Theme.current();
        boolean glass = Settings.on("glass");
        int alpha = Settings.get("menuAlpha") * 255 / 100;
        int panel = ((glass ? alpha / 2 : alpha) << 24) | theme.panel;
        int left = left(), top = top();

        GlStateManager.pushMatrix();
        GlStateManager.scale(scale, scale, 1.0f);

        // Надпись сверху, за неё меню двигается
        GlStateManager.pushMatrix();
        GlStateManager.scale(1.5f, 1.5f, 1.0f);
        String title = "\u00a7lTeamClient";
        this.fontRenderer.drawStringWithShadow(title, (left + W / 2f) / 1.5f - this.fontRenderer.getStringWidth(title) / 2f,
                (top - 17) / 1.5f, accent);
        GlStateManager.popMatrix();

        Draw.roundRect(left, top, W, H, 8, panel);
        Draw.roundRect(left, top, SIDE, H, 8, 0x38000000);
        if (glass) Draw.roundRect(left + 8, top, W - 16, 1, 0.5f, 0x90FFFFFF);

        // Левая панель: разделы
        text("MODULES", left + 10, top + 8, 0x808890);
        for (int i = 0; i < TABS.length; i++) {
            int y = top + 22 + i * 18;
            boolean active = i == tab;
            boolean hover = mx >= left + 6 && mx < left + SIDE - 6 && my >= y && my < y + 15;
            if (active) Draw.roundRect(left + 6, y, SIDE - 12, 15, 5, 0x55000000 | accent);
            else if (hover) Draw.roundRect(left + 6, y, SIDE - 12, 15, 5, 0x28FFFFFF);
            Draw.roundRect(left + 10, y + 4, 2, 7, 1, active ? 0xFF000000 | accent : 0x40FFFFFF);
            text("\u00a7l" + TABS[i], left + 17, y + 4, active ? 0xFFFFFF : theme.text);
        }
        String user = this.mc.getSession().getUsername();
        Draw.roundRect(left + 6, top + H - 24, SIDE - 12, 18, 5, 0x40000000);
        Draw.roundRect(left + 10, top + H - 21, 12, 12, 3, 0xFF000000 | accent);
        text(user.length() > 9 ? user.substring(0, 9) : user, left + 26, top + H - 20, 0xFFFFFF);
        text("v4.7", left + 26, top + H - 12, 0x808890);

        // Верхняя строка справа
        int cx = contentX(), cw = cardWidth();
        text("Modules / " + TABS[tab], cx, top + 7, 0x909AA0);
        Draw.roundRect(cx, top + HEAD - 2, W - SIDE - PAD * 2, 1, 0.5f, 0x30FFFFFF);

        // Карточки с обрезкой по области просмотра
        scroll[tab] = Math.max(0, Math.min(maxScroll(), scroll[tab]));
        hits.clear();
        ScaledResolution resolution = new ScaledResolution(this.mc);
        float factor = resolution.getScaleFactor() * scale;
        int viewTop = contentY(), viewH = viewH();
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor((int) (cx * factor), (int) (this.mc.displayHeight - (viewTop + viewH) * factor),
                (int) ((W - SIDE - PAD * 2) * factor), (int) (viewH * factor));
        for (Card card : cards(null)) {
            int x = cx + card.column * (cw + GAP), y = viewTop + card.y - scroll[tab];
            if (y + card.h < viewTop || y > viewTop + viewH) continue;
            drawCard(card, x, y, cw, mx, my, accent, theme, glass);
        }
        GL11.glDisable(GL11.GL_SCISSOR_TEST);

        // Полоса прокрутки
        int max = maxScroll();
        if (max > 0) {
            int track = viewH, thumb = Math.max(16, track * viewH / (viewH + max));
            int thumbY = viewTop + (track - thumb) * scroll[tab] / max;
            Draw.roundRect(left + W - 5, viewTop, 2, track, 1, 0x40000000);
            Draw.roundRect(left + W - 5, thumbY, 2, thumb, 1, 0xFF000000 | accent);
        }
        GlStateManager.popMatrix();
        drawInfo();
    }

    private void drawSwitch(int x, int y, boolean on, int accent) {
        Draw.roundRect(x, y, 16, 9, 4.5f, on ? 0xFF000000 | accent : 0x66888888);
        Draw.roundRect(x + (on ? 9 : 1), y + 1, 7, 7, 3.5f, 0xFFFFFFFF);
    }

    private void drawCard(Card card, int x, int y, int w, int mx, int my, int accent, Theme theme, boolean glass) {
        Module module = card.module;
        boolean open = expanded.contains(module.name);
        boolean action = isAction(module);
        boolean on = module.key != null && !action && Settings.get(module.key) != 0;
        boolean hovered = mx >= x && mx < x + w && my >= y && my < y + CARD_HEAD;
        Draw.roundRect(x, y, w, card.h, 5, ((glass ? 0x90 : 0xE0) << 24) | (hovered ? theme.hover : theme.row));

        text("\u00a7l" + module.name, x + 6, y + 5, theme.text);
        if (module.key == null) {
            text(open ? "v" : ">", x + w - 12, y + 5, theme.text);
            hits.add(new Hit(x, y, w, CARD_HEAD, HIT_ARROW, module, null));
        } else {
            if (action) {
                text("Run", x + w - 6 - this.fontRenderer.getStringWidth("Run"), y + 5, 0xFF000000 | accent);
            } else {
                drawSwitch(x + w - 22, y + 4, on, accent);
            }
            if (module.options.length > 0) {
                text(open ? "v" : ">", x + w - 34, y + 5, theme.text);
                hits.add(new Hit(x + w - 38, y, 16, CARD_HEAD, HIT_ARROW, module, null));
                hits.add(new Hit(x, y, w - 38, CARD_HEAD, HIT_MODULE, module, null));
                hits.add(new Hit(x + w - 22, y, 22, CARD_HEAD, HIT_MODULE, module, null));
            } else {
                hits.add(new Hit(x, y, w, CARD_HEAD, HIT_MODULE, module, null));
            }
        }
        if (!open) return;

        Draw.roundRect(x + 5, y + CARD_HEAD - 1, w - 10, 1, 0.5f, 0x28FFFFFF);
        for (int i = 0; i < module.options.length; i++) {
            Option option = module.options[i];
            int oy = y + CARD_HEAD + 1 + i * OPT;
            text(option.label, x + 8, oy + 3, theme.text);
            if (option.color) {
                Draw.roundRect(x + w - 19, oy + 2, 11, 9, 4, 0xFF000000 | Settings.color(option.key));
                hits.add(new Hit(x + w - 40, oy, 40, OPT, HIT_OPTION, module, option));
            } else if (option.toggle) {
                drawSwitch(x + w - 24, oy + 2, Settings.on(option.key), accent);
                hits.add(new Hit(x + w - 40, oy, 40, OPT, HIT_OPTION, module, option));
            } else if (option.names != null) {
                int v = Settings.get(option.key);
                String value = option.names[Math.floorMod(v, option.names.length)];
                int vw = this.fontRenderer.getStringWidth(value) + 8;
                Draw.roundRect(x + w - 6 - vw, oy + 1, vw, 11, 4, 0x45000000);
                text(value, x + w - 2 - vw, oy + 3, 0xFFFFFF);
                hits.add(new Hit(x + w - 6 - Math.max(vw, 30), oy, Math.max(vw, 30) + 6, OPT, HIT_OPTION, module, option));
            } else {
                int sx = x + 72, sw = w - 72 - 28;
                float part = (Settings.get(option.key) - option.min) / (float) Math.max(1, option.max - option.min);
                part = Math.max(0, Math.min(1, part));
                Draw.roundRect(sx, oy + 6, sw, 2, 1, 0x55AAAAAA);
                Draw.roundRect(sx, oy + 6, Math.max(2, sw * part), 2, 1, 0xFF000000 | accent);
                Draw.roundRect(sx + sw * part - 3, oy + 4, 6, 6, 3, 0xFFFFFFFF);
                String value = String.valueOf(Settings.get(option.key));
                text(value, x + w - 6 - this.fontRenderer.getStringWidth(value), oy + 3, theme.text);
                hits.add(new Hit(sx - 3, oy, sw + 6, OPT, HIT_SLIDER, module, option));
            }
        }
    }

    private static final String[] INFO = {"version - 4.7", "created - krifer", "name - teamvisuals", "data - 04.12.26"};

    // Надпись в левом верхнем углу: каждая буква своего оттенка, градиент переливается
    private void drawInfo() {
        for (int line = 0; line < INFO.length; line++) {
            int x = 4;
            for (int i = 0; i < INFO[line].length(); i++) {
                String letter = "\u00a7l" + INFO[line].charAt(i);
                this.fontRenderer.drawStringWithShadow(letter, x, 4 + line * 10, Settings.wave("accentColor", i * 0.3f + line * 0.6f));
                x += this.fontRenderer.getStringWidth(letter);
            }
        }
    }

    private static boolean isAction(Module module) {
        return "donate".equals(module.key) || "resetHud".equals(module.key)
                || (module.key != null && (module.key.equals("musicPlay") || module.key.equals("musicPrev") || module.key.equals("musicNext")));
    }

    private static boolean isLight(int c) {
        return Settings.red(c) * 0.3f + Settings.green(c) * 0.59f + Settings.blue(c) * 0.11f > 0.6f;
    }

    private void text(String s, int x, int y, int color) {
        this.fontRenderer.drawString(s, x, y, color | 0xFF000000, false);
    }

    private void afterChange(Option option) {
        if (option.key.equals("musicVolume") || option.key.equals("musicSpeed")) Music.apply();
        if (option.key.equals("blur")) updateBlur();
    }

    private void setSlider(Hit hit, int mx) {
        Option option = hit.option;
        float part = Math.max(0, Math.min(1, (mx - (hit.x + 3)) / (float) (hit.w - 6)));
        int steps = Math.round(part * (option.max - option.min) / option.step);
        Settings.set(option.key, Math.min(option.max, option.min + steps * option.step));
        afterChange(option);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
        if (button != 0 && button != 1) return;
        float scale = scale();
        int mx = (int) (mouseX / scale), my = (int) (mouseY / scale);
        int left = left(), top = top();

        // Меню двигается за надпись TeamClient сверху
        if (button == 0 && my >= top - 20 && my < top && Math.abs(mx - (left + W / 2)) < 70) {
            movingMenu = true;
            grabX = mx - Settings.get("menuPosX");
            grabY = my - Settings.get("menuPosY");
            return;
        }
        for (int i = 0; i < TABS.length; i++) {
            int y = top + 22 + i * 18;
            if (mx >= left + 6 && mx < left + SIDE - 6 && my >= y && my < y + 15) {
                tab = i;
                return;
            }
        }
        if (my < contentY() || my >= contentY() + viewH()) return;

        for (Hit hit : hits) {
            if (!hit.contains(mx, my)) continue;
            Module module = hit.module;
            if (hit.kind == HIT_SLIDER) {
                dragged = hit;
                setSlider(hit, mx);
            } else if (hit.kind == HIT_OPTION) {
                hit.option.change(button == 0 ? 1 : -1);
                afterChange(hit.option);
            } else if (hit.kind == HIT_ARROW || (button == 1 && module.options.length > 0)) {
                if (module.options.length > 0 && !expanded.remove(module.name)) expanded.add(module.name);
            } else {
                activate(module);
            }
            return;
        }
    }

    private void activate(Module module) {
        if (module.key.equals("donate")) {
            this.mc.displayGuiScreen(null);
            Donate.send();
        } else if (module.key.equals("musicPlay")) {
            if (Music.playing()) Music.stop(); else Music.play();
        } else if (module.key.equals("musicPrev")) {
            Music.skip(-1);
        } else if (module.key.equals("musicNext")) {
            Music.skip(1);
        } else if (module.key.equals("resetHud")) {
            Settings.resetPositions();
            Settings.set("menuPosX", 0);
            Settings.set("menuPosY", 0);
        } else {
            Settings.set(module.key, Settings.get(module.key) == 0 ? 1 : 0);
        }
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int button, long time) {
        if (movingMenu) {
            Settings.set("menuPosX", (int) (mouseX / scale()) - grabX);
            Settings.set("menuPosY", (int) (mouseY / scale()) - grabY);
        }
        if (dragged != null) setSlider(dragged, (int) (mouseX / scale()));
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        dragged = null;
        movingMenu = false;
    }

    // Колесо мыши прокручивает карточки
    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel == 0) return;
        scroll[tab] = Math.max(0, Math.min(maxScroll(), scroll[tab] + (wheel < 0 ? 14 : -14)));
    }

    // Размытие мира за меню (стандартный шейдер Minecraft)
    private void updateBlur() {
        if (!OpenGlHelper.shadersSupported || this.mc.world == null) return;
        if (Settings.on("blur")) {
            this.mc.entityRenderer.loadShader(new ResourceLocation("shaders/post/blur.json"));
        } else {
            this.mc.entityRenderer.stopUseShader();
        }
    }

    @Override
    public void initGui() {
        updateBlur();
    }

    @Override
    public void onGuiClosed() {
        if (Settings.on("blur")) this.mc.entityRenderer.stopUseShader();
        Settings.save();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
