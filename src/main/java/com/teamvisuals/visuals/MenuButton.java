package com.teamvisuals.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;

/** Полупрозрачная закруглённая кнопка. */
public class MenuButton extends GuiButton {

    public MenuButton(int id, int x, int y, int width, int height, String text) {
        super(id, x, y, width, height, text);
    }

    @Override
    public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
        if (!this.visible) return;
        this.hovered = mouseX >= x && mouseY >= y && mouseX < x + width && mouseY < y + height;
        int background = this.hovered ? (0xC0000000 | Settings.color("accentColor")) : 0x90101018;
        Draw.roundRect(x, y, width, height, 5, background);
        drawCenteredString(mc.fontRenderer, displayString, x + width / 2, y + (height - 8) / 2, 0xFFFFFF);
    }
}
