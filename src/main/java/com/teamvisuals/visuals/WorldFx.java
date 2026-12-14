package com.teamvisuals.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/** Метеоры и рамка на цели под прицелом, частицы и след при ходьбе, круг прыжка. */
public class WorldFx {

    public static final String[] WALK = {"Snow", "Stars", "Money"};
    public static final String[] COLOR_MODES = {"One", "Gradient", "Rainbow"};
    public static final String[] TRAILS = {"Ribbon", "Lines"};
    public static final String[] MARKER_ANIMS = {"Spin", "Swing", "Pulse", "Still"};

    private static class Point {
        double x, y, z;
        int age;
    }

    private final List<Point> walk = new ArrayList<>();
    private final List<Point> circles = new ArrayList<>();
    private final List<Point> trail = new ArrayList<>(); // новые точки в конце
    private final Random random = new Random();

    @SubscribeEvent
    public void onJump(LivingEvent.LivingJumpEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (!Settings.on("jump") || event.getEntity() != mc.player) return;
        Point p = new Point();
        p.x = mc.player.posX; p.y = mc.player.posY + 0.05; p.z = mc.player.posZ;
        circles.add(p);
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.phase != TickEvent.Phase.END || mc.isGamePaused()) return;
        if (mc.world == null || mc.player == null) {
            walk.clear();
            circles.clear();
            trail.clear();
            return;
        }
        double dx = mc.player.posX - mc.player.prevPosX, dz = mc.player.posZ - mc.player.prevPosZ;
        if (Settings.on("walk") && dx * dx + dz * dz > 0.002 && walk.size() < 200) {
            for (int i = 0; i < Settings.get("walkCount"); i++) {
                Point p = new Point();
                p.x = mc.player.posX + (random.nextDouble() - 0.5) * 0.8;
                p.y = mc.player.posY + random.nextDouble() * 0.5;
                p.z = mc.player.posZ + (random.nextDouble() - 0.5) * 0.8;
                walk.add(p);
            }
        }
        int life = Settings.get("trailLength");
        for (Iterator<Point> it = trail.iterator(); it.hasNext(); ) {
            if (++it.next().age > life) it.remove();
        }
        if (!Settings.on("trail")) {
            trail.clear();
        } else if (dx * dx + dz * dz > 0.0005 || Math.abs(mc.player.posY - mc.player.prevPosY) > 0.05) {
            Point p = new Point();
            p.x = mc.player.prevPosX; p.y = mc.player.prevPosY; p.z = mc.player.prevPosZ;
            // после телепорта не тянем полосу через всю карту
            if (!trail.isEmpty()) {
                Point last = trail.get(trail.size() - 1);
                if (Math.abs(last.x - p.x) + Math.abs(last.y - p.y) + Math.abs(last.z - p.z) > 8) trail.clear();
            }
            trail.add(p);
        }
        for (Iterator<Point> it = walk.iterator(); it.hasNext(); ) {
            Point p = it.next();
            p.y += 0.01;
            if (++p.age > 30) it.remove();
        }
        for (Iterator<Point> it = circles.iterator(); it.hasNext(); ) {
            if (++it.next().age > Settings.get("jumpTime")) it.remove();
        }
    }

    @SubscribeEvent
    public void onRender(RenderWorldLastEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null) return;
        float pt = event.getPartialTicks();
        double vx = mc.getRenderManager().viewerPosX;
        double vy = mc.getRenderManager().viewerPosY;
        double vz = mc.getRenderManager().viewerPosZ;
        Fx.begin();

        drawTrail(mc, pt, vx, vy, vz);
        drawCircles(pt, vx, vy, vz);

        int type = Settings.get("walkType");
        double s = Settings.get("walkSize") * 0.02;
        for (Point p : walk) {
            float alpha = 1.0f - p.age / 31f;
            billboard(p.x - vx, p.y - vy, p.z - vz);
            int c = Settings.color("walkColor");
            if (type == 2) {
                GlStateManager.enableTexture2D();
                GlStateManager.scale(-s / 6, -s / 6, s / 6);
                mc.fontRenderer.drawString("$", -3, -4, ((int) (Math.max(0.05f, alpha) * 255) << 24) | c);
                GlStateManager.disableTexture2D();
            } else {
                Fx.color(c, alpha);
                double d = s * 0.6;
                Fx.shape(GL11.GL_LINES, -s, 0, s, 0, -d, -s * 0.8, d, s * 0.8, -d, s * 0.8, d, -s * 0.8);
                if (type == 1) Fx.shape(GL11.GL_LINES, 0, -s, 0, s);
            }
            GlStateManager.popMatrix();
        }

        // Только цель под прицелом, поэтому сквозь стены ничего не видно
        RayTraceResult ray = mc.objectMouseOver;
        if (ray != null && ray.typeOfHit == RayTraceResult.Type.ENTITY && ray.entityHit instanceof EntityLivingBase) {
            Entity e = ray.entityHit;
            double x = e.lastTickPosX + (e.posX - e.lastTickPosX) * pt - vx;
            double y = e.lastTickPosY + (e.posY - e.lastTickPosY) * pt - vy;
            double z = e.lastTickPosZ + (e.posZ - e.lastTickPosZ) * pt - vz;
            double time = (System.currentTimeMillis() % 100000L) / 1000.0;

            if (Settings.on("meteor")) {
                for (int m = 0; m < Settings.get("meteorCount"); m++) {
                    double start = time * Settings.get("meteorSpeed") + m * Math.PI * 2 / Settings.get("meteorCount");
                    for (int tail = 0; tail < 10; tail++) {
                        double a = start - tail * 0.12;
                        double r = e.width * 0.9 + 0.2;
                        billboard(x + Math.cos(a) * r, y + e.height * (0.5 + 0.35 * Math.sin(a * 0.7 + m)), z + Math.sin(a) * r);
                        double q = 0.08 * (1 - tail / 11.0);
                        Fx.color(Settings.color("meteorColor"), 1.0f - tail / 10f);
                        Fx.shape(GL11.GL_QUADS, -q, 0, 0, -q, q, 0, 0, q);
                        GlStateManager.popMatrix();
                    }
                }
            }
            if (Settings.on("marker")) {
                GlStateManager.disableDepth();
                billboard(x, y + e.height * 0.6, z);
                int anim = Settings.get("markerAnim");
                double speed = Settings.get("markerSpeed");
                double h = Settings.get("markerSize") / 100.0;
                if (anim == 0) { // крутится по кругу
                    GlStateManager.rotate((float) ((time * speed * 45) % 360), 0.0f, 0.0f, 1.0f);
                } else if (anim == 1) { // качается туда-сюда
                    GlStateManager.rotate((float) (Math.sin(time * speed) * 45), 0.0f, 0.0f, 1.0f);
                } else if (anim == 2) { // сжимается и разжимается
                    h *= 1 + Math.sin(time * speed * 2) * 0.2;
                }
                double l = h * 0.45;
                Fx.color(Settings.color("markerColor"), Settings.get("markerAlpha") / 100f);
                GlStateManager.glLineWidth(5.0f);
                for (int i = -1; i <= 1; i += 2) {
                    for (int k = -1; k <= 1; k += 2) {
                        Fx.shape(GL11.GL_LINE_STRIP, i * h, k * (h - l), i * h, k * h, i * (h - l), k * h);
                    }
                }
                GlStateManager.popMatrix();
                GlStateManager.enableDepth();
            }
        }
        Fx.end();
    }

    // Цвет в точке phase (0..1): один, переход между двумя или радуга
    private static int shade(int mode, String first, String second, float phase) {
        double time = (System.currentTimeMillis() % 100000L) / 1000.0 * Settings.get("rainbowSpeed");
        if (mode == 2) {
            double hue = phase + time * 0.15;
            return MathHelper.hsvToRGB((float) (hue - Math.floor(hue)), 1.0f, 1.0f);
        }
        int a = Settings.color(first);
        if (mode == 0) return a;
        int b = Settings.color(second);
        float k = (float) (Math.sin(phase * Math.PI * 2 + time) + 1) / 2;
        int result = 0;
        for (int s = 0; s <= 16; s += 8) {
            int x = (a >> s) & 0xFF, y = (b >> s) & 0xFF;
            result |= (int) (x + (y - x) * k) << s;
        }
        return result;
    }

    private static void vertex(BufferBuilder buf, double x, double y, double z, int c, float alpha) {
        buf.pos(x, y, z).color(Settings.red(c), Settings.green(c), Settings.blue(c), Math.max(0.0f, Math.min(1.0f, alpha))).endVertex();
    }

    // Плавные цвета внутри фигуры и без отсечения прозрачных пикселей
    private static void smooth(boolean on) {
        if (on) {
            GlStateManager.shadeModel(GL11.GL_SMOOTH);
            GlStateManager.disableAlpha();
        } else {
            GlStateManager.shadeModel(GL11.GL_FLAT);
            GlStateManager.enableAlpha();
        }
    }

    private void drawTrail(Minecraft mc, float pt, double vx, double vy, double vz) {
        if (!Settings.on("trail") || trail.isEmpty()) return;
        int size = trail.size(), mode = Settings.get("trailMode");
        boolean ribbon = Settings.get("trailStyle") == 0;
        double height = mc.player.height * Settings.get("trailHeight") / 100.0;
        float alpha = Settings.get("trailAlpha") / 100f;
        float life = Settings.get("trailLength") + 1;

        // точки от старых к новым, последняя - там, где игрок сейчас
        double[][] points = new double[size + 1][];
        for (int i = 0; i < size; i++) {
            Point p = trail.get(i);
            points[i] = new double[]{p.x - vx, p.y - vy + 0.05, p.z - vz, Math.max(0, 1 - (p.age + pt) / life)};
        }
        EntityPlayer me = mc.player;
        points[size] = new double[]{me.lastTickPosX + (me.posX - me.lastTickPosX) * pt - vx,
                me.lastTickPosY + (me.posY - me.lastTickPosY) * pt - vy + 0.05,
                me.lastTickPosZ + (me.posZ - me.lastTickPosZ) * pt - vz, 1};

        smooth(true);
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buf = tessellator.getBuffer();
        if (ribbon) {
            buf.begin(GL11.GL_QUAD_STRIP, DefaultVertexFormats.POSITION_COLOR);
            for (int i = 0; i <= size; i++) {
                double[] p = points[i];
                int c = shade(mode, "trailColor", "trailColor2", i / 30f);
                vertex(buf, p[0], p[1], p[2], c, alpha * (float) p[3]);
                vertex(buf, p[0], p[1] + height, p[2], c, alpha * (float) p[3]);
            }
            tessellator.draw();
        }
        // яркие края
        GlStateManager.glLineWidth(3.0f);
        for (int edge = 0; edge < 2; edge++) {
            buf.begin(GL11.GL_LINE_STRIP, DefaultVertexFormats.POSITION_COLOR);
            for (int i = 0; i <= size; i++) {
                double[] p = points[i];
                vertex(buf, p[0], p[1] + edge * height, p[2], shade(mode, "trailColor", "trailColor2", i / 30f), (float) p[3]);
            }
            tessellator.draw();
        }
        smooth(false);
        GlStateManager.glLineWidth(2.0f);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
    }

    private void drawCircles(float pt, double vx, double vy, double vz) {
        if (circles.isEmpty()) return;
        int mode = Settings.get("jumpMode");
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buf = tessellator.getBuffer();
        smooth(true);
        for (Point p : circles) {
            float part = Math.min(1.0f, (p.age + pt) / (Settings.get("jumpTime") + 1));
            double radius = Math.sqrt(part) * Settings.get("jumpSize") / 10.0; // быстро растёт, потом замедляется
            double x = p.x - vx, y = p.y - vy, z = p.z - vz;

            if (Settings.on("jumpFill")) {
                buf.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION_COLOR);
                vertex(buf, x, y, z, shade(mode, "jumpColor", "jumpColor2", 0), 0.0f);
                for (int i = 0; i <= 64; i++) {
                    double a = i / 64.0 * Math.PI * 2;
                    vertex(buf, x + Math.cos(a) * radius, y, z + Math.sin(a) * radius,
                            shade(mode, "jumpColor", "jumpColor2", i / 64f), (1.0f - part) * 0.5f);
                }
                tessellator.draw();
            }
            GlStateManager.glLineWidth(Settings.get("jumpWidth"));
            buf.begin(GL11.GL_LINE_LOOP, DefaultVertexFormats.POSITION_COLOR);
            for (int i = 0; i < 64; i++) {
                double a = i / 64.0 * Math.PI * 2;
                vertex(buf, x + Math.cos(a) * radius, y, z + Math.sin(a) * radius,
                        shade(mode, "jumpColor", "jumpColor2", i / 64f), 1.0f - part);
            }
            tessellator.draw();
        }
        smooth(false);
        GlStateManager.glLineWidth(2.0f);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
    }

    private static void billboard(double x, double y, double z) {
        Minecraft mc = Minecraft.getMinecraft();
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);
        GlStateManager.rotate(-mc.getRenderManager().playerViewY, 0.0f, 1.0f, 0.0f);
        GlStateManager.rotate(mc.getRenderManager().playerViewX, 1.0f, 0.0f, 0.0f);
    }
}
