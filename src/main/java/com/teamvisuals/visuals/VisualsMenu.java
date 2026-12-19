package com.teamvisuals.visuals;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentString;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Меню TeamClient 5.0: слева разделы и поиск, справа карточки функций с настройками. Стиль liquid glass. */
public class VisualsMenu extends GuiScreen {

    private static final ResourceLocation LOGO = new ResourceLocation("visuals", "textures/gui/logo.png");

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
        String desc = "";
        int swatchTheme = -1;

        Module(String name, String key, Option... options) {
            this.name = name; this.key = key; this.options = options;
        }

        Module d(String text) { this.desc = text; return this; }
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
                        new Module("Hand Glow", "handGlow", color("glowColor", "Color"), number("glowWidth", "Width", 1, 8, 1),
                                number("glowFill", "Fill", 0, 10, 1)),
                        new Module("Crystals", "crystals", color("crystalColor", "Color"), number("crystalCount", "Amount", 2, 40, 2),
                                number("crystalSize", "Size", 5, 20, 1), number("crystalRadius", "Radius", 6, 24, 2)),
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
                        new Module("Music HUD", "musicHud"),
                        new Module("Lyrics", "lyrics", mode("lyricAnim", "Animation", 0, Lyrics.ANIMS), color("lyricColor", "Color"),
                                number("lyricSize", "Size", 8, 20, 1), number("lyricLines", "Lines", 1, 2, 1)),
                        new Module("Lyrics Help", "act:lyricshelp")
                },
                { // Other
                        new Module("NoRender", "noRender"),
                        new Module("Screen Format", null, mode("aspect", "Ratio", 0, Extras.ASPECTS)),
                        new Module("Take All (SP)", "takeAll"),
                        new Module("Menu Style", null, mode("theme", "Theme", 0, themes), color("accentColor", "Accent"),
                                number("menuScale", "Size", 60, 130, 10)),
                        new Module("Liquid Glass", "glass", number("menuAlpha", "Strength", 20, 100, 10), toggle("blur", "Blur"),
                                toggle("lgSheen", "Sheen"), toggle("lgBorder", "Edge")),
                        new Module("Color Mix", "mix", color("mixColor", "2nd Color"), number("rainbowSpeed", "Speed", 1, 6, 1)),
                        new Module("Donate", "donate", mode("donateMode", "Send to", 0, Donate.MODES)),
                        new Module("Reset HUD", "resetHud")
                }
        };
        return columns;
    }

    // ------------------------------------------------------------------ разделы

    private static final int KIND_NORMAL = 0, KIND_CONFIGS = 1, KIND_FRIENDS = 2, KIND_THEMES = 3;

    private static class Tab {
        final String group, name;
        final int kind;
        final String[] modules;
        Tab(String group, String name, int kind, String... modules) {
            this.group = group; this.name = name; this.kind = kind; this.modules = modules;
        }
    }

    private static final Tab[] TABS = {
            new Tab("2D Render", "Interface", KIND_NORMAL, "HUD Style", "Function List", "Armor HUD", "Inventory", "YOU INFO", "Hotbar",
                    "Scoreboard", "Watermark", "Panel", "FPS", "Coords", "Target HUD", "Potion HUD", "Crosshair", "Screen Format"),
            new Tab("2D Render", "Click GUI", KIND_NORMAL, "Liquid Glass", "Menu Style", "Color Mix"),
            new Tab("3D Render", "Player", KIND_NORMAL, "Cone Hat", "Halo", "Orbiting Orbs", "Aura Ring", "Head Item", "Tail", "Back Item",
                    "Wings", "Katana", "Pets", "Two Hands", "Hand Glow", "Item Position", "Swing Anim", "Enchant Color", "Trails"),
            new Tab("3D Render", "World", KIND_NORMAL, "Custom Sky", "Sky Mix", "Sky Particles", "Crystals", "Custom Fog", "Walk Particles",
                    "Jump Circle", "Block Outline", "Hit Particles", "Target Meteors", "Target Marker"),
            new Tab("Other", "Utils", KIND_NORMAL, "Optimization", "FullBright", "NoRender", "Take All (SP)", "Donate", "Reset HUD"),
            new Tab("Other", "Music", KIND_NORMAL, "Play / Stop", "Previous", "Next", "Music HUD", "Lyrics", "Lyrics Help"),
            new Tab("Other", "Configs", KIND_CONFIGS),
            new Tab("Other", "Friends", KIND_FRIENDS),
            new Tab("Other", "Themes", KIND_THEMES)
    };

    private static final Map<String, String> DESC = new HashMap<>();
    private static Map<String, Module> all;

    static {
        String[][] d = {
                {"HUD Style", "Вид всех плашек интерфейса: стекло, цвет, размер."},
                {"Function List", "Список включённых функций справа."},
                {"Armor HUD", "Броня и прочность на экране."},
                {"Inventory", "Стеклянный инвентарь, в том числе в творчестве."},
                {"YOU INFO", "Плашка с твоим ником, здоровьем и пингом."},
                {"Hotbar", "Новая панель предметов."},
                {"Scoreboard", "Стеклянная таблица сервера."},
                {"Watermark", "Логотип и надпись клиента."},
                {"Panel", "Боковая панель с логотипом и статистикой."},
                {"FPS", "Счётчик FPS."},
                {"Coords", "Твои координаты."},
                {"Target HUD", "Плашка цели: ник и здоровье."},
                {"Potion HUD", "Активные эффекты с таймером."},
                {"Crosshair", "Свой прицел: цвет и размер."},
                {"Screen Format", "Растягивает экран под другой формат."},
                {"Liquid Glass", "Прозрачное стекло с бликом, кромкой и размытием."},
                {"Menu Style", "Тема меню, цвет акцента и размер."},
                {"Color Mix", "Второй цвет для переливов и градиентов."},
                {"Cone Hat", "Шляпа над головой игрока."},
                {"Halo", "Светящийся нимб над головой."},
                {"Orbiting Orbs", "Кристаллы, которые летают вокруг тебя."},
                {"Aura Ring", "Кольцо света у ног."},
                {"Head Item", "Корона, рожки, ушки или антенна на голове."},
                {"Tail", "Хвост кошки, лисы или дьявола."},
                {"Back Item", "Рюкзак, реактивный ранец или щит на спине."},
                {"Wings", "Крылья за спиной."},
                {"Katana", "Катана вместо обычного меча."},
                {"Pets", "Питомец, который ходит за тобой."},
                {"Two Hands", "С предметом в руке видна и вторая рука."},
                {"Hand Glow", "Пустая рука светится контуром."},
                {"Item Position", "Положение и размер предмета в руке."},
                {"Swing Anim", "Анимация взмаха рукой."},
                {"Enchant Color", "Свой цвет свечения зачарований."},
                {"Trails", "Шлейф за игроком."},
                {"Custom Sky", "Свой цвет неба."},
                {"Sky Mix", "Небо, переливающееся двумя цветами."},
                {"Sky Particles", "Звёзды, снег, метеоры и другие частицы в небе."},
                {"Crystals", "Светящиеся ледяные кристаллы вокруг тебя."},
                {"Custom Fog", "Свой цвет тумана."},
                {"Walk Particles", "Частицы под ногами при ходьбе."},
                {"Jump Circle", "Круг на земле при прыжке."},
                {"Block Outline", "Цветная рамка выбранного блока."},
                {"Hit Particles", "Частицы при ударе."},
                {"Target Meteors", "Метеоры над целью."},
                {"Target Marker", "Анимированная метка на цели."},
                {"Optimization", "Поднимает FPS настройками графики."},
                {"FullBright", "Максимальная яркость."},
                {"NoRender", "Скрывает выбранные оверлеи на экране."},
                {"Take All (SP)", "Забрать всё из сундука в одиночной игре."},
                {"Donate", "Ссылка на автора по нажатию."},
                {"Reset HUD", "Вернуть плашки и меню на места."},
                {"Play / Stop", "Включить или остановить музыку."},
                {"Previous", "Предыдущая песня."},
                {"Next", "Следующая песня."},
                {"Music HUD", "Плеер на экране с полосой прогресса."},
                {"Lyrics", "Слова песни на экране с анимацией."},
                {"Lyrics Help", "Как добавить слова к своей песне."}
        };
        for (String[] row : d) DESC.put(row[0], row[1]);
    }

    private static Map<String, Module> all() {
        if (all != null) return all;
        all = new LinkedHashMap<>();
        for (Module[] group : columns()) for (Module m : group) {
            m.desc = DESC.getOrDefault(m.name, "");
            all.put(m.name, m);
        }
        return all;
    }

    // ------------------------------------------------------------------ размеры

    private static final int W = 430, H = 262, SIDE = 104, PAD = 8, HEAD = 34, CARD_HEAD = 28, OPT = 15, GAP = 6, SCROLL = 10;

    private static final Set<String> expanded = new HashSet<>();
    private static int tab = 0;
    private static final int[] scroll = new int[TABS.length + 1];
    private static String search = "";
    private static String input = "";

    private boolean searchFocused, inputFocused;
    private boolean scrollDrag;
    private int scrollGrab;

    private static class Card {
        final Module module;
        final int column, y, h;
        Card(Module module, int column, int y, int h) { this.module = module; this.column = column; this.y = y; this.h = h; }
    }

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

    private int contentW() { return W - SIDE - PAD * 2 - SCROLL; }
    private int cardWidth() { return (contentW() - GAP) / 2; }
    private int contentX() { return left() + SIDE + PAD; }
    private int contentY() { return top() + HEAD; }
    private boolean hasInput() { return !searching() && (TABS[tab].kind == KIND_CONFIGS || TABS[tab].kind == KIND_FRIENDS); }
    private int viewH() { return H - HEAD - PAD - (hasInput() ? 22 : 0); }
    private boolean searching() { return !search.isEmpty(); }
    private int scrollIndex() { return searching() ? TABS.length : tab; }

    /** Список карточек раздела (для Configs, Friends и Themes он собирается на лету). */
    private List<Module> modules() {
        List<Module> list = new ArrayList<>();
        if (searching()) {
            String q = search.toLowerCase();
            for (Module m : all().values()) {
                if (m.name.toLowerCase().contains(q) || m.desc.toLowerCase().contains(q)) list.add(m);
            }
            return list;
        }
        Tab t = TABS[tab];
        if (t.kind == KIND_NORMAL) {
            for (String name : t.modules) {
                Module m = all().get(name);
                if (m != null) list.add(m);
            }
        } else if (t.kind == KIND_CONFIGS) {
            list.add(new Module("Save config", "act:cfgsave").d("Сохранить настройки как: " + (input.isEmpty() ? "новый" : Configs.cleanName(input))));
            for (String name : Configs.names()) list.add(new Module(name, "act:cfgload:" + name).d("ЛКМ - загрузить, ПКМ - удалить"));
            if (list.size() == 1) list.add(new Module("Папка конфигов", "act:none").d("Здесь появятся твои конфиги. Команды: .cfg save|load <имя>"));
        } else if (t.kind == KIND_FRIENDS) {
            list.add(new Module("Add friend", "act:friendadd").d("Добавить ник: " + (input.isEmpty() ? "введи внизу" : input)));
            for (String name : Settings.friends) list.add(new Module(name, "act:friendrm:" + name).d("Друг. ЛКМ - убрать из друзей"));
        } else {
            for (int i = 0; i < Theme.ALL.length; i++) {
                Module m = new Module(Theme.ALL[i].name, "act:theme:" + i).d(i == Math.floorMod(Settings.get("theme"), Theme.ALL.length) ? "Сейчас включена" : "Нажми, чтобы выбрать");
                m.swatchTheme = i;
                list.add(m);
            }
        }
        return list;
    }

    private List<Card> cards(int[] heightsOut) {
        List<Card> cards = new ArrayList<>();
        int[] heights = new int[2];
        for (Module module : modules()) {
            int column = heights[0] <= heights[1] ? 0 : 1;
            int h = CARD_HEAD + (expanded.contains(module.name) ? module.options.length * OPT + 4 : 0);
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

    // ------------------------------------------------------------------ рисование

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawRect(0, 0, this.width, this.height, 0x40000000);
        float scale = scale();
        int mx = (int) (mouseX / scale), my = (int) (mouseY / scale);

        boolean overMenu = mx >= left() && mx < left() + W && my >= top() && my < top() + H;
        Hud.drag(mouseX, mouseY, overMenu || dragged != null || movingMenu || scrollDrag);

        int accent = Settings.color("accentColor");
        Theme theme = Theme.current();
        boolean glass = Settings.on("glass");
        int left = left(), top = top();
        int alpha = Settings.get("menuAlpha") * 255 / 100;
        ScaledResolution resolution = new ScaledResolution(this.mc);
        float factor = resolution.getScaleFactor() * scale;

        GlStateManager.pushMatrix();
        GlStateManager.scale(scale, scale, 1.0f);

        // Надпись сверху, за неё меню двигается
        GlStateManager.pushMatrix();
        GlStateManager.scale(1.5f, 1.5f, 1.0f);
        String title = "\u00a7lTeamClient";
        this.fontRenderer.drawStringWithShadow(title, (left + W / 2f) / 1.5f - this.fontRenderer.getStringWidth(title) / 2f,
                (top - 17) / 1.5f, accent);
        GlStateManager.popMatrix();

        // Стеклянная панель
        if (glass) {
            Draw.glass(left, top, W, H, 10, theme.panel, (int) (alpha * 0.62f), Settings.on("lgBorder"));
            if (Settings.on("lgSheen")) Draw.sheen(left, top, W, H, factor, this.mc.displayHeight);
        } else {
            Draw.roundRect(left, top, W, H, 10, (alpha << 24) | theme.panel);
        }
        Draw.roundRectGradient(left + 1, top + 1, SIDE - 1, H - 2, 9, 0x26000000, 0x40000000);
        Draw.roundRect(left + SIDE, top + 10, 1, H - 20, 0.5f, 0x22FFFFFF);

        // Шапка слева: логотип и название
        this.mc.getTextureManager().bindTexture(LOGO);
        GlStateManager.color(1f, 1f, 1f, 1f);
        GlStateManager.enableBlend();
        drawScaledCustomSizeModalRect(left + 9, top + 8, 0, 0, 30, 30, 16, 16, 30, 30);
        GlStateManager.disableBlend();
        text("\u00a7lTeamClient", left + 29, top + 9, 0xFFFFFF);
        text("5.0", left + 29, top + 19, 0x808890);

        // Разделы
        String group = "";
        int y = top + 34;
        for (int i = 0; i < TABS.length; i++) {
            if (!TABS[i].group.equals(group)) {
                group = TABS[i].group;
                y += 4;
                text(group, left + 12, y, 0x6A7280);
                y += 12;
            }
            boolean active = i == tab && !searching();
            boolean hover = mx >= left + 6 && mx < left + SIDE - 6 && my >= y && my < y + 16;
            if (active) Draw.roundRect(left + 6, y, SIDE - 12, 16, 5, 0x48000000 | accent);
            else if (hover) Draw.roundRect(left + 6, y, SIDE - 12, 16, 5, 0x22FFFFFF);
            int icon = active ? (0xFF000000 | accent) : 0x60FFFFFF;
            Draw.roundRect(left + 11, y + 4, 8, 8, 2.5f, icon);
            Draw.roundRect(left + 13.5f, y + 6.5f, 3, 3, 1.5f, active ? 0xFF101018 : 0x90101018);
            text(TABS[i].name, left + 25, y + 4, active ? 0xFFFFFF : theme.text);
            y += 17;
        }

        // Профиль снизу
        String user = this.mc.getSession().getUsername();
        Draw.roundRect(left + 6, top + H - 26, SIDE - 12, 20, 6, 0x38000000);
        Draw.roundRect(left + 11, top + H - 22, 12, 12, 4, 0xFF000000 | accent);
        text(user.length() > 10 ? user.substring(0, 10) : user, left + 28, top + H - 22, 0xFFFFFF);
        small("NEW UPD BY KRIFER", left + 28, top + H - 12, 0x808890);

        // Поиск
        int cx = contentX(), cw = cardWidth();
        int sbw = contentW();
        Draw.roundRect(cx, top + 9, sbw, 17, 6, searchFocused ? 0x58000000 | accent : 0x40000000);
        Draw.roundRect(cx + 7, top + 13, 7, 7, 3.5f, 0xFF808890);
        Draw.roundRect(cx + 8.5f, top + 14.5f, 4, 4, 2, 0xFF1A1E28);
        Draw.roundRect(cx + 12, top + 18, 4, 1.5f, 0.7f, 0xFF808890);
        String shown = search.isEmpty() ? "Search ..." : search + ((System.currentTimeMillis() / 500) % 2 == 0 && searchFocused ? "_" : "");
        text(shown, cx + 21, top + 14, search.isEmpty() ? 0x6A7280 : 0xFFFFFF);

        // Карточки с обрезкой по области просмотра
        int si = scrollIndex();
        scroll[si] = Math.max(0, Math.min(maxScroll(), scroll[si]));
        hits.clear();
        int viewTop = contentY(), viewH = viewH();
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor((int) (cx * factor), (int) (this.mc.displayHeight - (viewTop + viewH) * factor),
                (int) (contentW() * factor), (int) (viewH * factor));
        for (Card card : cards(null)) {
            int x = cx + card.column * (cw + GAP), cy = viewTop + card.y - scroll[si];
            if (cy + card.h < viewTop || cy > viewTop + viewH) continue;
            drawCard(card, x, cy, cw, mx, my, accent, theme, glass);
        }
        GL11.glDisable(GL11.GL_SCISSOR_TEST);

        // Ползунок прокрутки: зажми ЛКМ и тяни
        int max = maxScroll();
        if (max > 0) {
            int track = viewH, thumb = Math.max(18, track * viewH / (viewH + max));
            int thumbY = viewTop + (track - thumb) * scroll[si] / max;
            int sx = left + W - PAD - 5;
            Draw.roundRect(sx, viewTop, 4, track, 2, 0x38000000);
            boolean hot = scrollDrag || (mx >= sx - 4 && mx < sx + 8 && my >= thumbY && my < thumbY + thumb);
            if (hot) Draw.roundRect(sx - 2, thumbY - 1, 8, thumb + 2, 4, 0x30000000 | accent);
            Draw.roundRect(sx, thumbY, 4, thumb, 2, 0xFF000000 | (hot ? accent : (accent & 0xFEFEFE) >> 1 | 0x404040));
        }

        // Поле ввода для конфигов и друзей
        if (hasInput()) {
            int iy = top + H - PAD - 18;
            Draw.roundRect(cx, iy, contentW(), 17, 6, inputFocused ? 0x58000000 | accent : 0x40000000);
            String label = TABS[tab].kind == KIND_CONFIGS ? "Name: " : "Nick: ";
            text(label, cx + 7, iy + 5, 0x808890);
            String value = input + ((System.currentTimeMillis() / 500) % 2 == 0 && inputFocused ? "_" : "");
            text(value.isEmpty() ? "..." : value, cx + 7 + this.fontRenderer.getStringWidth(label), iy + 5, input.isEmpty() ? 0x6A7280 : 0xFFFFFF);
            small("Enter - сохранить", cx + contentW() - 74, iy + 6, 0x6A7280);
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

        Draw.roundRect(x - 0.6f, y - 0.6f, w + 1.2f, card.h + 1.2f, 7, on ? (0x40000000 | accent) : 0x16FFFFFF);
        Draw.roundRectGradient(x, y, w, card.h, 6, (glass ? 0x58 : 0xD8) << 24 | (hovered ? theme.hover : theme.row),
                (glass ? 0x40 : 0xD8) << 24 | theme.row);

        // Название и описание
        int titleColor = on ? (0xFF000000 | accent) : 0xFFE8EAF2;
        text("\u00a7l" + module.name, x + 8, y + 6, titleColor);
        small(module.desc, x + 8, y + 17, 0x8A92A0);

        int rightEdge = x + w - 10;
        if (module.swatchTheme >= 0) {
            Theme t = Theme.ALL[module.swatchTheme];
            Draw.roundRect(rightEdge - 18, y + 8, 18, 12, 4, 0xFF000000 | t.panel);
            Draw.roundRect(rightEdge - 8, y + 10, 8, 8, 3, 0xFF000000 | Settings.COLORS[t.accent]);
            hits.add(new Hit(x, y, w, CARD_HEAD, HIT_MODULE, module, null));
        } else if (module.key == null) {
            text(open ? "v" : ">", rightEdge - 4, y + 10, theme.text);
            hits.add(new Hit(x, y, w, CARD_HEAD, HIT_ARROW, module, null));
        } else {
            if (action) {
                text(">", rightEdge - 4, y + 10, 0xFF000000 | accent);
            } else if (on) {
                Draw.roundRect(rightEdge - 9, y + 8, 12, 12, 6, 0x34000000 | accent);
                Draw.roundRect(rightEdge - 6, y + 11, 6, 6, 3, 0xFF000000 | accent);
            } else {
                Draw.roundRect(rightEdge - 6, y + 11, 6, 6, 3, 0x50FFFFFF);
            }
            if (module.options.length > 0) {
                text(open ? "v" : ">", rightEdge - 22, y + 10, 0x808890);
                hits.add(new Hit(x + w - 34, y, 16, CARD_HEAD, HIT_ARROW, module, null));
                hits.add(new Hit(x, y, w - 34, CARD_HEAD, HIT_MODULE, module, null));
                hits.add(new Hit(x + w - 18, y, 18, CARD_HEAD, HIT_MODULE, module, null));
            } else {
                hits.add(new Hit(x, y, w, CARD_HEAD, HIT_MODULE, module, null));
            }
        }
        if (!open) return;

        Draw.roundRect(x + 7, y + CARD_HEAD - 2, w - 14, 1, 0.5f, 0x20FFFFFF);
        for (int i = 0; i < module.options.length; i++) {
            Option option = module.options[i];
            int oy = y + CARD_HEAD + 2 + i * OPT;
            text(option.label, x + 10, oy + 3, theme.text);
            if (option.color) {
                Draw.roundRect(x + w - 22, oy + 2, 13, 10, 4, 0xFF000000 | Settings.color(option.key));
                hits.add(new Hit(x + w - 46, oy, 46, OPT, HIT_OPTION, module, option));
            } else if (option.toggle) {
                drawSwitch(x + w - 27, oy + 3, Settings.on(option.key), accent);
                hits.add(new Hit(x + w - 46, oy, 46, OPT, HIT_OPTION, module, option));
            } else if (option.names != null) {
                int v = Settings.get(option.key);
                String value = option.names[Math.floorMod(v, option.names.length)];
                int vw = this.fontRenderer.getStringWidth(value) + 8;
                Draw.roundRect(x + w - 8 - vw, oy + 1, vw, 12, 4, 0x45000000);
                text(value, x + w - 4 - vw, oy + 3, 0xFFFFFF);
                hits.add(new Hit(x + w - 8 - Math.max(vw, 30), oy, Math.max(vw, 30) + 8, OPT, HIT_OPTION, module, option));
            } else {
                int sx = x + 62, sw = w - 62 - 32;
                float part = (Settings.get(option.key) - option.min) / (float) Math.max(1, option.max - option.min);
                part = Math.max(0, Math.min(1, part));
                Draw.roundRect(sx, oy + 6, sw, 3, 1.5f, 0x44AAAAAA);
                Draw.roundRect(sx, oy + 6, Math.max(3, sw * part), 3, 1.5f, 0xFF000000 | accent);
                Draw.roundRect(sx + sw * part - 3.5f, oy + 4, 7, 7, 3.5f, 0xFFFFFFFF);
                String value = String.valueOf(Settings.get(option.key));
                text(value, x + w - 8 - this.fontRenderer.getStringWidth(value), oy + 3, theme.text);
                hits.add(new Hit(sx - 3, oy, sw + 6, OPT, HIT_SLIDER, module, option));
            }
        }
    }

    private static final String[] INFO = {"NEW UPD BY KRIFER", "version - 5.0", "created - krifer", "name - teamvisuals", "data - 19.12.26"};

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
        return module.key != null && (module.key.startsWith("act:") || module.key.equals("donate") || module.key.equals("resetHud")
                || module.key.equals("musicPlay") || module.key.equals("musicPrev") || module.key.equals("musicNext"));
    }

    private void text(String s, int x, int y, int color) {
        this.fontRenderer.drawString(s, x, y, color | 0xFF000000, false);
    }

    /** Мелкий текст для описаний. */
    private void small(String s, float x, float y, int color) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, 0);
        GlStateManager.scale(0.75f, 0.75f, 1.0f);
        this.fontRenderer.drawString(s, 0, 0, color | 0xFF000000, false);
        GlStateManager.popMatrix();
    }

    // ------------------------------------------------------------------ управление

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

    private void setScrollFromMouse(int my) {
        int max = maxScroll();
        int track = viewH(), thumb = Math.max(18, track * viewH() / (viewH() + max));
        int free = Math.max(1, track - thumb);
        scroll[scrollIndex()] = Math.max(0, Math.min(max, (my - scrollGrab - contentY()) * max / free));
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
        if (button != 0 && button != 1) return;
        float scale = scale();
        int mx = (int) (mouseX / scale), my = (int) (mouseY / scale);
        int left = left(), top = top();
        searchFocused = false;
        inputFocused = false;

        // Меню двигается за надпись TeamClient сверху
        if (button == 0 && my >= top - 20 && my < top && Math.abs(mx - (left + W / 2)) < 70) {
            movingMenu = true;
            grabX = mx - Settings.get("menuPosX");
            grabY = my - Settings.get("menuPosY");
            return;
        }
        // Разделы
        String group = "";
        int y = top + 34;
        for (int i = 0; i < TABS.length; i++) {
            if (!TABS[i].group.equals(group)) {
                group = TABS[i].group;
                y += 16;
            }
            if (mx >= left + 6 && mx < left + SIDE - 6 && my >= y && my < y + 16) {
                tab = i;
                search = "";
                input = "";
                return;
            }
            y += 17;
        }
        // Поиск и поле ввода
        if (mx >= contentX() && mx < contentX() + contentW() && my >= top + 9 && my < top + 26) {
            searchFocused = true;
            return;
        }
        if (hasInput() && mx >= contentX() && mx < contentX() + contentW() && my >= top + H - PAD - 18 && my < top + H - PAD - 1) {
            inputFocused = true;
            return;
        }
        // Ползунок прокрутки
        int max = maxScroll();
        int sx = left + W - PAD - 5;
        if (max > 0 && button == 0 && mx >= sx - 5 && mx < sx + 9 && my >= contentY() && my < contentY() + viewH()) {
            int track = viewH(), thumb = Math.max(18, track * viewH() / (viewH() + max));
            int thumbY = contentY() + (track - thumb) * scroll[scrollIndex()] / max;
            scrollGrab = (my >= thumbY && my < thumbY + thumb) ? my - thumbY : thumb / 2;
            scrollDrag = true;
            setScrollFromMouse(my);
            return;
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
                activate(module, button);
            }
            return;
        }
    }

    private void chat(String text) {
        if (this.mc.ingameGUI != null) this.mc.ingameGUI.getChatGUI().printChatMessage(new TextComponentString("\u00a7b[TeamClient] \u00a7f" + text));
    }

    private void saveConfig() {
        String name = Configs.cleanName(input);
        if (name.isEmpty()) {
            int n = 1;
            while (Configs.names().contains("cfg" + n)) n++;
            name = "cfg" + n;
        }
        chat(Configs.save(name) ? "Конфиг сохранён: " + name : "Не удалось сохранить " + name);
        input = "";
    }

    private void addFriend() {
        String name = input.trim();
        if (name.isEmpty()) return;
        boolean exists = false;
        for (String f : Settings.friends) if (f.equalsIgnoreCase(name)) exists = true;
        if (!exists) Settings.friends.add(name);
        Settings.save();
        input = "";
    }

    private void activate(Module module, int button) {
        String key = module.key;
        if (key.startsWith("act:cfgsave")) {
            saveConfig();
        } else if (key.startsWith("act:cfgload:")) {
            String name = key.substring("act:cfgload:".length());
            if (button == 1) {
                Configs.delete(name);
            } else {
                chat(Configs.load(name) ? "Конфиг загружен: " + name : "Конфиг не найден: " + name);
                updateBlur();
            }
        } else if (key.equals("act:friendadd")) {
            addFriend();
        } else if (key.startsWith("act:friendrm:")) {
            String name = key.substring("act:friendrm:".length());
            Settings.friends.removeIf(f -> f.equalsIgnoreCase(name));
            Settings.save();
        } else if (key.startsWith("act:theme:")) {
            Settings.set("theme", Integer.parseInt(key.substring("act:theme:".length())));
            Settings.set("accentColor", Theme.current().accent);
        } else if (key.equals("act:lyricshelp")) {
            chat("Слова: положи файл со словами в папку teamvisuals_music рядом с песней, имя такое же.");
            chat("Песня song.ogg - слова song.lrc (со временем [мм:сс.хх]) или song.txt (просто строки).");
        } else if (key.startsWith("act:")) {
            return;
        } else if (key.equals("donate")) {
            this.mc.displayGuiScreen(null);
            Donate.send();
        } else if (key.equals("musicPlay")) {
            if (Music.playing()) Music.stop(); else Music.play();
        } else if (key.equals("musicPrev")) {
            Music.skip(-1);
        } else if (key.equals("musicNext")) {
            Music.skip(1);
        } else if (key.equals("resetHud")) {
            Settings.resetPositions();
            Settings.set("menuPosX", 0);
            Settings.set("menuPosY", 0);
        } else {
            Settings.set(key, Settings.get(key) == 0 ? 1 : 0);
            if (key.equals("glass")) updateBlur();
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (searchFocused || inputFocused) {
            if (keyCode == Keyboard.KEY_ESCAPE) {
                searchFocused = false;
                inputFocused = false;
                return;
            }
            if (keyCode == Keyboard.KEY_BACK) {
                if (searchFocused && !search.isEmpty()) search = search.substring(0, search.length() - 1);
                if (inputFocused && !input.isEmpty()) input = input.substring(0, input.length() - 1);
                return;
            }
            if (keyCode == Keyboard.KEY_RETURN && inputFocused) {
                if (TABS[tab].kind == KIND_CONFIGS) saveConfig(); else addFriend();
                return;
            }
            if (typedChar >= 32 && typedChar != 127) {
                if (searchFocused && search.length() < 22) {
                    search += typedChar;
                } else if (inputFocused && input.length() < 24 && (Character.isLetterOrDigit(typedChar) || typedChar == '_' || typedChar == '-')) {
                    input += typedChar;
                }
            }
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int button, long time) {
        if (movingMenu) {
            Settings.set("menuPosX", (int) (mouseX / scale()) - grabX);
            Settings.set("menuPosY", (int) (mouseY / scale()) - grabY);
        }
        if (scrollDrag) setScrollFromMouse((int) (mouseY / scale()));
        if (dragged != null) setSlider(dragged, (int) (mouseX / scale()));
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        dragged = null;
        movingMenu = false;
        scrollDrag = false;
    }

    // Колесо мыши прокручивает карточки
    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel == 0) return;
        int si = scrollIndex();
        scroll[si] = Math.max(0, Math.min(maxScroll(), scroll[si] + (wheel < 0 ? 16 : -16)));
    }

    // Размытие мира за меню (стандартный шейдер Minecraft)
    private void updateBlur() {
        if (!OpenGlHelper.shadersSupported || this.mc.world == null) return;
        if (Settings.on("blur") && Settings.on("glass")) {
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
        if (this.mc.entityRenderer.isShaderActive()) this.mc.entityRenderer.stopUseShader();
        Settings.save();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
