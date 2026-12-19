package com.teamvisuals.visuals;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;

public class Draw {

    /** Прямоугольник с закруглёнными углами. color в формате 0xAARRGGBB. */
    public static void roundRect(float x, float y, float width, float height, float radius, int color) {
        if (width <= 0 || height <= 0) return;
        float r = Math.min(radius, Math.min(width, height) / 2f);
        float x2 = x + width, y2 = y + height;

        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        GlStateManager.color(Settings.red(color), Settings.green(color), Settings.blue(color), ((color >>> 24) & 0xFF) / 255f);

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buf = tessellator.getBuffer();
        buf.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION);
        corner(buf, x + r, y2 - r, r, 180);  // нижний левый
        corner(buf, x2 - r, y2 - r, r, 90);  // нижний правый
        corner(buf, x2 - r, y + r, r, 360);  // верхний правый
        corner(buf, x + r, y + r, r, 270);   // верхний левый
        tessellator.draw();

        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }

    /** Фон элементов HUD: "стекло" (liquid glass) или обычный, цвет настраивается. */
    public static void hudPanel(float x, float y, float width, float height, float radius) {
        int color = Settings.color("hudColor");
        int alpha = Settings.get("hudAlpha") * 255 / 100;
        if (Settings.on("hudGlass")) {
            glass(x, y, width, height, radius, color, alpha, Settings.on("lgBorder"));
        } else {
            roundRect(x, y, width, height, radius, (alpha << 24) | color);
        }
    }

    private static int mix(int a, int b, float t) {
        int ar = (a >> 16) & 255, ag = (a >> 8) & 255, ab = a & 255;
        int br = (b >> 16) & 255, bg = (b >> 8) & 255, bb = b & 255;
        return ((int) (ar + (br - ar) * t) << 16) | ((int) (ag + (bg - ag) * t) << 8) | (int) (ab + (bb - ab) * t);
    }

    /** Точки скруглённого прямоугольника по кругу. */
    private static float[][] outline(float x, float y, float width, float height, float radius) {
        float r = Math.min(radius, Math.min(width, height) / 2f);
        float x2 = x + width, y2 = y + height;
        float[][] pts = new float[28][2];
        int n = 0;
        int[] starts = {180, 90, 360, 270};
        float[][] centers = {{x + r, y2 - r}, {x2 - r, y2 - r}, {x2 - r, y + r}, {x + r, y + r}};
        for (int c = 0; c < 4; c++) {
            for (int i = 0; i <= 90; i += 15) {
                double a = Math.toRadians(starts[c] - i);
                pts[n][0] = (float) (centers[c][0] + Math.cos(a) * r);
                pts[n][1] = (float) (centers[c][1] + Math.sin(a) * r);
                n++;
            }
        }
        return pts;
    }

    /** Скруглённый прямоугольник с вертикальным градиентом. Цвета 0xAARRGGBB. */
    public static void roundRectGradient(float x, float y, float width, float height, float radius, int top, int bottom) {
        if (width <= 0 || height <= 0) return;
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buf = tessellator.getBuffer();
        buf.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION_COLOR);
        for (float[] p : outline(x, y, width, height, radius)) {
            float t = Math.max(0f, Math.min(1f, (p[1] - y) / height));
            float a = (((top >>> 24) & 255) + (((bottom >>> 24) & 255) - ((top >>> 24) & 255)) * t) / 255f;
            int c = mix(top & 0xFFFFFF, bottom & 0xFFFFFF, t);
            buf.pos(p[0], p[1], 0).color(Settings.red(c), Settings.green(c), Settings.blue(c), a).endVertex();
        }
        tessellator.draw();
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }

    /** Тонкая светящаяся кромка: ярче в верхнем левом и нижнем правом углу. */
    public static void glassEdge(float x, float y, float width, float height, float radius, int maxAlpha) {
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        GL11.glLineWidth(1.3f);
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buf = tessellator.getBuffer();
        buf.begin(GL11.GL_LINE_LOOP, DefaultVertexFormats.POSITION_COLOR);
        for (float[] p : outline(x, y, width, height, radius)) {
            float t = ((p[0] - x) / width + (p[1] - y) / height) / 2f;
            float k = (float) Math.pow(Math.abs(t - 0.5f) * 2f, 1.6);
            buf.pos(p[0], p[1], 0).color(1f, 1f, 1f, (0.10f + 0.9f * k) * maxAlpha / 255f).endVertex();
        }
        tessellator.draw();
        GL11.glLineWidth(1.0f);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }

    /** Liquid glass: прозрачная подложка с градиентом, кромкой и бликом сверху. */
    public static void glass(float x, float y, float width, float height, float radius, int tint, int alpha, boolean border) {
        int top = (Math.min(255, alpha + 18) << 24) | mix(tint, 0xFFFFFF, 0.14f);
        int bottom = (Math.max(0, alpha - 18) << 24) | tint;
        roundRectGradient(x, y, width, height, radius, top, bottom);
        float band = Math.min(height * 0.45f, 30f);
        roundRectGradient(x + 1.5f, y + 1.2f, width - 3f, band, Math.max(1f, radius - 1.5f), 0x30FFFFFF, 0x00FFFFFF);
        if (border) glassEdge(x, y, width, height, radius, 150);
    }

    /** Движущийся блик по стеклу. pixelScale - во сколько пикселей экрана превращается единица рисунка. */
    public static void sheen(float x, float y, float width, float height, float pixelScale, int displayHeight) {
        double phase = (System.currentTimeMillis() % 7000L) / 7000.0;
        float band = width * 0.30f;
        float px = (float) (x - band + (width + band * 2) * phase);
        float slant = height * 0.5f;
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor((int) (x * pixelScale), (int) (displayHeight - (y + height) * pixelScale), (int) (width * pixelScale), (int) (height * pixelScale));
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE, GL11.GL_ZERO);
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buf = tessellator.getBuffer();
        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        float mid = px + band / 2f;
        buf.pos(px + slant, y, 0).color(1f, 1f, 1f, 0f).endVertex();
        buf.pos(px, y + height, 0).color(1f, 1f, 1f, 0f).endVertex();
        buf.pos(mid, y + height, 0).color(1f, 1f, 1f, 0.07f).endVertex();
        buf.pos(mid + slant, y, 0).color(1f, 1f, 1f, 0.07f).endVertex();
        buf.pos(mid + slant, y, 0).color(1f, 1f, 1f, 0.07f).endVertex();
        buf.pos(mid, y + height, 0).color(1f, 1f, 1f, 0.07f).endVertex();
        buf.pos(px + band, y + height, 0).color(1f, 1f, 1f, 0f).endVertex();
        buf.pos(px + band + slant, y, 0).color(1f, 1f, 1f, 0f).endVertex();
        tessellator.draw();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }

    private static void corner(BufferBuilder buf, float cx, float cy, float r, int startAngle) {
        for (int i = 0; i <= 90; i += 15) {
            double a = Math.toRadians(startAngle - i);
            buf.pos(cx + Math.cos(a) * r, cy + Math.sin(a) * r, 0).endVertex();
        }
    }
}
