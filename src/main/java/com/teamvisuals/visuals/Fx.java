package com.teamvisuals.visuals;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;

/** Общие помощники для рисования в мире. */
public class Fx {
    public static void begin() {
        GlStateManager.disableTexture2D();
        GlStateManager.disableCull();
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        GlStateManager.depthMask(false);
        GlStateManager.glLineWidth(2.0f);
    }

    public static void end() {
        GlStateManager.glLineWidth(1.0f);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.depthMask(true);
        GlStateManager.disableBlend();
        GlStateManager.enableCull();
        GlStateManager.enableTexture2D();
    }

    public static void color(int c, float alpha) {
        GlStateManager.color(Settings.red(c), Settings.green(c), Settings.blue(c), Math.max(0.0f, alpha));
    }

    /** points: пары x,y в плоскости XY */
    public static void shape(int mode, double... points) {
        Tessellator t = Tessellator.getInstance();
        BufferBuilder buf = t.getBuffer();
        buf.begin(mode, DefaultVertexFormats.POSITION);
        for (int i = 0; i < points.length; i += 2) buf.pos(points[i], points[i + 1], 0).endVertex();
        t.draw();
    }
}
