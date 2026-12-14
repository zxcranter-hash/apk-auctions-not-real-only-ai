package com.teamvisuals.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class Crosshair {

    @SubscribeEvent
    public void onCrosshair(RenderGameOverlayEvent.Pre event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.CROSSHAIRS) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (!Settings.on("crosshair") || mc.gameSettings.thirdPersonView != 0) return;
        event.setCanceled(true);

        int x = event.getResolution().getScaledWidth() / 2;
        int y = event.getResolution().getScaledHeight() / 2;
        int size = Settings.get("crossSize");
        int gap = Settings.get("crossGap");
        int t = Settings.get("crossThickness");
        int s = -t / 2;
        int color = 0xFF000000 | Settings.color("crossColor");

        Gui.drawRect(x - gap - size, y + s, x - gap, y + s + t, color);         // лево
        Gui.drawRect(x + gap + 1, y + s, x + gap + 1 + size, y + s + t, color); // право
        Gui.drawRect(x + s, y - gap - size, x + s + t, y - gap, color);         // верх
        Gui.drawRect(x + s, y + gap + 1, x + s + t, y + gap + 1 + size, color); // низ
        if (Settings.on("crossDot")) Gui.drawRect(x + s, y + s, x + s + t, y + s + t, color);

        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
    }
}
