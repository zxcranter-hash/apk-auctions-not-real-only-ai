package com.teamvisuals.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

/** Перьевые крылья на своём персонаже (F5). */
public class Wings {

    public static final String[] STYLES = {"Matrix", "Solid", "Both"};

    @SubscribeEvent
    public void onRender(RenderPlayerEvent.Post event) {
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer p = event.getEntityPlayer();
        if (!Settings.on("wings") || p != mc.player || p.isInvisible() || p.isElytraFlying()) return;

        float yaw = p.prevRenderYawOffset + (p.renderYawOffset - p.prevRenderYawOffset) * event.getPartialRenderTick();
        double size = Settings.get("wingsSize") / 60.0;
        int style = Settings.get("wingsStyle");
        float flap = (float) Math.sin((System.currentTimeMillis() % 100000L) / 300.0) * 18.0f;

        GlStateManager.pushMatrix();
        GlStateManager.translate(event.getX(), event.getY() + p.height * 0.68, event.getZ());
        GlStateManager.rotate(-yaw, 0.0f, 1.0f, 0.0f);
        GlStateManager.translate(0.0, 0.0, -0.18);
        mc.entityRenderer.disableLightmap();
        Fx.begin();

        for (int side = -1; side <= 1; side += 2) {
            GlStateManager.pushMatrix();
            GlStateManager.rotate(side * (25.0f + flap), 0.0f, 1.0f, 0.0f);
            for (int i = 0; i < 8; i++) { // перья веером
                double angle = Math.toRadians(55 - i * 14);
                double length = size * (1.15 - i * 0.07);
                double bx = side * 0.05, by = -i * 0.03;
                double tx = side * Math.cos(angle) * length, ty = Math.sin(angle) * length;
                double mx = (bx + tx) / 2, my = (by + ty) / 2, w = 0.07 * size;
                if (style != 0) {
                    Fx.color(Settings.color("wingsColor"), 0.55f);
                    Fx.shape(GL11.GL_QUADS, bx, by, mx, my + w, tx, ty, mx, my - w);
                }
                if (style != 1) {
                    Fx.color(Settings.color("wingsColor"), 1.0f);
                    Fx.shape(GL11.GL_LINE_LOOP, bx, by, mx, my + w, tx, ty, mx, my - w);
                    Fx.shape(GL11.GL_LINES, bx, by, tx, ty);
                }
            }
            GlStateManager.popMatrix();
        }

        Fx.end();
        GlStateManager.enableLighting();
        mc.entityRenderer.enableLightmap();
        GlStateManager.popMatrix();
    }
}
