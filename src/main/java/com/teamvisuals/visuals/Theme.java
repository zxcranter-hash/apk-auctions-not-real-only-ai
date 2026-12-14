package com.teamvisuals.visuals;

/** Темы меню. Цвета в формате 0xRRGGBB. */
public class Theme {
    public final String name;
    public final int panel, row, hover, text;
    public final int accent; // номер цвета из Settings.COLOR_NAMES

    private Theme(String name, int panel, int row, int hover, int text, int accent) {
        this.name = name; this.panel = panel; this.row = row;
        this.hover = hover; this.text = text; this.accent = accent;
    }

    public static final Theme[] ALL = {
            new Theme("Dark",     0x101018, 0x1A1A24, 0x2A2A38, 0xBBBBCC, 6),
            new Theme("Black",    0x000000, 0x0E0E0E, 0x222222, 0xCCCCCC, 0),
            new Theme("Light",    0xE8E8EE, 0xD6D6E0, 0xC2C2D0, 0x202028, 6),
            new Theme("Midnight", 0x0A0F2A, 0x141C42, 0x222D60, 0xC0CCFF, 16),
            new Theme("Purple",   0x1A0A2A, 0x2A1442, 0x3E2060, 0xE0CCFF, 7),
            new Theme("Ocean",    0x04202A, 0x0A3442, 0x104C60, 0xCCF4FF, 5),
            new Theme("Forest",   0x0A2010, 0x12321C, 0x1C4A2A, 0xCCFFD8, 4),
            new Theme("Crimson",  0x240808, 0x3A1010, 0x561818, 0xFFD0D0, 1),
            new Theme("Sakura",   0x2A1420, 0x442034, 0x62304C, 0xFFD8EA, 8),
            new Theme("Sunset",   0x2A1408, 0x442210, 0x623218, 0xFFE0C8, 2)
    };

    public static Theme current() {
        return ALL[Math.floorMod(Settings.get("theme"), ALL.length)];
    }
}
