package com.teamvisuals.visuals;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;

/** Простые цветные кубики для косметики и питомцев (без текстур). */
public class Boxes {
    public static void begin() {
        GlStateManager.disableTexture2D();
        GlStateManager.disableCull();
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        GlStateManager.enableDepth();
        GlStateManager.depthMask(true);
    }

    public static void end() {
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.disableBlend();
        GlStateManager.enableCull();
        GlStateManager.enableTexture2D();
    }

    /** Параллелепипед с центром в (x, y, z) и размерами sx, sy, sz */
    public static void box(double x, double y, double z, double sx, double sy, double sz, int rgb, float a) {
        double hx = sx / 2, hy = sy / 2, hz = sz / 2;
        float r = Settings.red(rgb), g = Settings.green(rgb), b = Settings.blue(rgb);
        Tessellator t = Tessellator.getInstance();
        BufferBuilder buf = t.getBuffer();
        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        quad(buf, r, g, b, a, 1.00f, x - hx, y + hy, z - hz, x - hx, y + hy, z + hz, x + hx, y + hy, z + hz, x + hx, y + hy, z - hz);
        quad(buf, r, g, b, a, 0.50f, x - hx, y - hy, z - hz, x + hx, y - hy, z - hz, x + hx, y - hy, z + hz, x - hx, y - hy, z + hz);
        quad(buf, r, g, b, a, 0.85f, x - hx, y - hy, z + hz, x + hx, y - hy, z + hz, x + hx, y + hy, z + hz, x - hx, y + hy, z + hz);
        quad(buf, r, g, b, a, 0.70f, x - hx, y - hy, z - hz, x - hx, y + hy, z - hz, x + hx, y + hy, z - hz, x + hx, y - hy, z - hz);
        quad(buf, r, g, b, a, 0.78f, x + hx, y - hy, z - hz, x + hx, y + hy, z - hz, x + hx, y + hy, z + hz, x + hx, y - hy, z + hz);
        quad(buf, r, g, b, a, 0.62f, x - hx, y - hy, z - hz, x - hx, y - hy, z + hz, x - hx, y + hy, z + hz, x - hx, y + hy, z - hz);
        t.draw();
    }

    /** Пирамида с квадратным основанием (для ушей) */
    public static void pyramid(double x, double y, double z, double base, double height, int rgb, float a) {
        double h = base / 2;
        float r = Settings.red(rgb), g = Settings.green(rgb), b = Settings.blue(rgb);
        Tessellator t = Tessellator.getInstance();
        BufferBuilder buf = t.getBuffer();
        buf.begin(GL11.GL_TRIANGLES, DefaultVertexFormats.POSITION_COLOR);
        double[][] c = {{x - h, y, z - h}, {x + h, y, z - h}, {x + h, y, z + h}, {x - h, y, z + h}};
        float[] shade = {0.7f, 0.78f, 0.85f, 0.62f};
        for (int i = 0; i < 4; i++) {
            double[] p = c[i], q = c[(i + 1) % 4];
            buf.pos(p[0], p[1], p[2]).color(r * shade[i], g * shade[i], b * shade[i], a).endVertex();
            buf.pos(q[0], q[1], q[2]).color(r * shade[i], g * shade[i], b * shade[i], a).endVertex();
            buf.pos(x, y + height, z).color(r * shade[i], g * shade[i], b * shade[i], a).endVertex();
        }
        t.draw();
    }

    private static void quad(BufferBuilder buf, float r, float g, float b, float a, float s, double... p) {
        for (int i = 0; i < 12; i += 3) buf.pos(p[i], p[i + 1], p[i + 2]).color(r * s, g * s, b * s, a).endVertex();
    }
}
