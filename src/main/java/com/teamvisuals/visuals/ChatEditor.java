package com.teamvisuals.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Mouse;

/** Пока открыт чат, справа есть окошко для настройки предмета в руке. */
public class ChatEditor {

    private static final String[] LABELS = {"X", "Y", "Z", "Size", "Tilt"};
    private static final String[] KEYS = {"handX", "handY", "handZ", "handScale", "tiltZ"};
    private static final int[] MIN = {-20, -20, -20, 50, -90};
    private static final int[] MAX = {20, 20, 20, 150, 90};
    private static final int[] STEP = {1, 1, 1, 10, 5};
    private static final int WIDTH = 100, HEIGHT = 144;

    private int left(GuiScreen gui) { return gui.width - WIDTH - 4; }

    private int top(GuiScreen gui) { return gui.height / 2 - HEIGHT / 2; }

    @SubscribeEvent
    public void onDraw(GuiScreenEvent.DrawScreenEvent.Post event) {
        if (!(event.getGui() instanceof GuiChat) || !Settings.on("handCustom")) return;
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        int x = left(event.getGui()), y = top(event.getGui());
        int accent = Settings.color("accentColor");

        Draw.roundRect(x, y, WIDTH, HEIGHT, 8, 0xE0101018);
        font.drawStringWithShadow("Hand Editor", x + 8, y + 6, accent);

        for (int i = 0; i < KEYS.length; i++) {
            int row = y + 20 + i * 20;
            Draw.roundRect(x + 4, row, 18, 16, 5, 0xFF2A2A38);
            Draw.roundRect(x + WIDTH - 22, row, 18, 16, 5, 0xFF2A2A38);
            font.drawStringWithShadow("-", x + 11, row + 4, 0xFFFFFF);
            font.drawStringWithShadow("+", x + WIDTH - 16, row + 4, 0xFFFFFF);
            String text = LABELS[i] + ": " + Settings.get(KEYS[i]);
            font.drawStringWithShadow(text, x + (WIDTH - font.getStringWidth(text)) / 2, row + 4, 0xFFFFFF);
        }
        Draw.roundRect(x + 4, y + 122, WIDTH - 8, 16, 5, 0xFF2A2A38);
        font.drawStringWithShadow("Reset", x + (WIDTH - font.getStringWidth("Reset")) / 2, y + 126, 0xFFFFFF);
    }

    @SubscribeEvent
    public void onMouse(GuiScreenEvent.MouseInputEvent.Pre event) {
        GuiScreen gui = event.getGui();
        if (!(gui instanceof GuiChat) || !Settings.on("handCustom")) return;
        if (Mouse.getEventButton() != 0 || !Mouse.getEventButtonState()) return;

        Minecraft mc = Minecraft.getMinecraft();
        int mx = Mouse.getEventX() * gui.width / mc.displayWidth;
        int my = gui.height - Mouse.getEventY() * gui.height / mc.displayHeight - 1;
        int x = left(gui), y = top(gui);
        if (mx < x || mx >= x + WIDTH || my < y || my >= y + HEIGHT) return;

        for (int i = 0; i < KEYS.length; i++) {
            int row = y + 20 + i * 20;
            if (my < row || my >= row + 16) continue;
            int direction = mx < x + 22 ? -1 : (mx >= x + WIDTH - 22 ? 1 : 0);
            int value = Settings.get(KEYS[i]) + direction * STEP[i];
            Settings.set(KEYS[i], Math.max(MIN[i], Math.min(MAX[i], value)));
        }
        if (my >= y + 122 && my < y + 138) {
            Settings.set("handX", 0);
            Settings.set("handY", 0);
            Settings.set("handZ", 0);
            Settings.set("handScale", 100);
            Settings.set("tiltX", 0);
            Settings.set("tiltY", 0);
            Settings.set("tiltZ", 0);
        }
        Settings.save();
        event.setCanceled(true);
    }
}
