package com.teamvisuals.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

/** Шляпа-конус на своём персонаже (видно от третьего лица, F5). */
public class ConeHat {

    public static final String[] STYLES = {"Matrix", "Solid", "Both"};
    private static final int SEGMENTS = 36; // линий по кругу
    private static final int RINGS = 6;     // колец сетки

    @SubscribeEvent
    public void onRenderPlayer(RenderPlayerEvent.Post event) {
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer player = event.getEntityPlayer();
        if (!Settings.on("hat") || player != mc.player || player.isInvisible() || player.isElytraFlying()) return;

        int style = Settings.get("hatStyle");
        int c = Settings.color("hatColor");
        float r = Settings.red(c), g = Settings.green(c), b = Settings.blue(c);
        double radius = Settings.get("hatSize") / 100.0;
        double height = radius * 0.55;

        GlStateManager.pushMatrix();
        GlStateManager.translate(event.getX(), event.getY() + player.height + 0.02, event.getZ());
        mc.entityRenderer.disableLightmap();
        GlStateManager.disableLighting();
        GlStateManager.disableTexture2D();
        GlStateManager.disableCull();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buf = tessellator.getBuffer();

        if (style != 0) { // закрашенный конус
            GlStateManager.color(r, g, b, 0.55f);
            buf.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION);
            buf.pos(0, height, 0).endVertex();
            for (int i = 0; i <= SEGMENTS; i++) {
                double a = Math.PI * 2 * i / SEGMENTS;
                buf.pos(Math.cos(a) * radius, 0, Math.sin(a) * radius).endVertex();
            }
            tessellator.draw();
        }

        if (style != 1) { // сетка "матрица"
            GlStateManager.color(r, g, b, 1.0f);
            GlStateManager.glLineWidth(1.5f);
            buf.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION);
            for (int i = 0; i < SEGMENTS; i++) {
                double a = Math.PI * 2 * i / SEGMENTS;
                double next = Math.PI * 2 * (i + 1) / SEGMENTS;
                // линия от вершины к краю
                buf.pos(0, height, 0).endVertex();
                buf.pos(Math.cos(a) * radius, 0, Math.sin(a) * radius).endVertex();
                // кольца
                for (int k = 1; k <= RINGS; k++) {
                    double part = k / (double) RINGS;
                    double y = height * (1 - part);
                    buf.pos(Math.cos(a) * radius * part, y, Math.sin(a) * radius * part).endVertex();
                    buf.pos(Math.cos(next) * radius * part, y, Math.sin(next) * radius * part).endVertex();
                }
            }
            tessellator.draw();

            // Эффект "матрицы": яркие капли кода стекают по линиям от вершины
            GlStateManager.glLineWidth(3.0f);
            buf.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION_COLOR);
            double time = (System.currentTimeMillis() % 1500L) / 1500.0;
            for (int i = 0; i < SEGMENTS; i += 2) {
                double a = Math.PI * 2 * i / SEGMENTS;
                double head = (time + i * 0.37) % 1.0;     // у каждой линии свой сдвиг
                double tail = Math.max(0.0, head - 0.3);
                buf.pos(Math.cos(a) * radius * tail, height * (1 - tail), Math.sin(a) * radius * tail)
                        .color(r, g, b, 0.0f).endVertex();
                buf.pos(Math.cos(a) * radius * head, height * (1 - head), Math.sin(a) * radius * head)
                        .color(0.5f + r / 2, 0.5f + g / 2, 0.5f + b / 2, 1.0f).endVertex();
            }
            GlStateManager.shadeModel(GL11.GL_SMOOTH);
            tessellator.draw();
            GlStateManager.shadeModel(GL11.GL_FLAT);
            GlStateManager.glLineWidth(1.0f);
        }

        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.disableBlend();
        GlStateManager.enableCull();
        GlStateManager.enableTexture2D();
        GlStateManager.enableLighting();
        mc.entityRenderer.enableLightmap();
        GlStateManager.popMatrix();
    }
}
