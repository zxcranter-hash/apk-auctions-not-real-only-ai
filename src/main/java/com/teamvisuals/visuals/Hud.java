package com.teamvisuals.visuals;

import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Mouse;

import java.util.LinkedHashMap;
import java.util.Map;

/** Перетаскивание элементов HUD: зажми ЛКМ при открытом чате или меню мода. */
public class Hud {

    private static class Box {
        int x, y, width, height;
        long seen; // когда элемент последний раз рисовали
    }

    private static final Map<String, Box> BOXES = new LinkedHashMap<>();
    private static String dragged = null;
    private static int offsetX, offsetY;
    private static boolean wasDown = false;
    private static int pressX, pressY;

    /** Возвращает {x, y} элемента: сохранённые или по умолчанию, не выходя за экран. */
    public static int[] place(String id, int defaultX, int defaultY, int width, int height, int screenW, int screenH) {
        int x = Settings.get(id + "PosX");
        int y = Settings.get(id + "PosY");
        if (x < 0 || y < 0) {
            x = defaultX;
            y = defaultY;
        }
        float scale = Settings.get("hudScale") / 100f;
        x = Math.max(0, Math.min(x, screenW - (int) (width * scale)));
        y = Math.max(0, Math.min(y, screenH - (int) (height * scale)));

        Box box = BOXES.get(id);
        if (box == null) {
            box = new Box();
            BOXES.put(id, box);
        }
        box.x = x; box.y = y; box.width = (int) (width * scale); box.height = (int) (height * scale);
        box.seen = System.currentTimeMillis();
        // Масштаб вокруг левого верхнего угла; после рисования нужен end()
        GlStateManager.pushMatrix();
        GlStateManager.translate(x * (1 - scale), y * (1 - scale), 0);
        GlStateManager.scale(scale, scale, 1.0f);
        return new int[]{x, y};
    }

    public static void end() {
        GlStateManager.popMatrix();
    }

    /** Вызывается каждый кадр. blocked - мышь над окном меню, начинать перетаскивание нельзя. */
    public static void drag(int mouseX, int mouseY, boolean blocked) {
        boolean down = Mouse.isButtonDown(0);
        if (down && !wasDown && !blocked) {
            long now = System.currentTimeMillis();
            for (Map.Entry<String, Box> entry : BOXES.entrySet()) {
                Box box = entry.getValue();
                if (now - box.seen < 500 && mouseX >= box.x && mouseX < box.x + box.width
                        && mouseY >= box.y && mouseY < box.y + box.height) {
                    dragged = entry.getKey();
                    offsetX = mouseX - box.x;
                    offsetY = mouseY - box.y;
                    pressX = mouseX;
                    pressY = mouseY;
                }
            }
        }
        if (down && dragged != null) {
            Settings.set(dragged + "PosX", Math.max(0, mouseX - offsetX));
            Settings.set(dragged + "PosY", Math.max(0, mouseY - offsetY));
        }
        if (!down && dragged != null) {
            Box box = BOXES.get(dragged);
            if (dragged.equals("music") && Math.abs(mouseX - pressX) < 3 && Math.abs(mouseY - pressY) < 3) {
                int part = (pressX - box.x) * 3 / Math.max(1, box.width); // слева, середина, справа
                if (part <= 0) Music.skip(-1);
                else if (part >= 2) Music.skip(1);
                else if (Music.playing()) Music.stop();
                else Music.play();
            }
            dragged = null;
            Settings.save();
        }
        wasDown = down;
    }

    @SubscribeEvent
    public void onChatDraw(GuiScreenEvent.DrawScreenEvent.Post event) {
        if (!(event.getGui() instanceof GuiChat)) return;
        // Не тащим элементы, когда нажимают на окошко Hand Editor
        boolean overEditor = Settings.on("handCustom") && event.getMouseX() > event.getGui().width - 106
                && Math.abs(event.getMouseY() - event.getGui().height / 2) < 94;
        drag(event.getMouseX(), event.getMouseY(), overEditor);
    }
}
