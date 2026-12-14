package com.teamvisuals.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/** Частицы в небе над игроком: звёзды, снег, светлячки, метеоры, конфетти, искры, пузыри. Только визуал. */
public class SkyParticles {

    public static final String[] TYPES = {"Stars", "Snow", "Fireflies", "Meteors", "Confetti", "Embers", "Bubbles", "Mix"};
    private static final int[] CONFETTI = {0xFF4466, 0xFFCC22, 0x44DD77, 0x33AAFF, 0xCC66FF, 0xFF8833};

    private static class P {
        double x, y, z, vx, vy, vz, spin;
        int age, life, type, color;
        float size;
    }

    private final List<P> list = new ArrayList<>();
    private final Random rnd = new Random();

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP p = mc.player;
        if (p == null || mc.world == null || !Settings.on("skyParts")) {
            list.clear();
            return;
        }
        if (mc.isGamePaused()) return;

        Iterator<P> it = list.iterator();
        while (it.hasNext()) {
            P q = it.next();
            q.age++;
            q.x += q.vx;
            q.y += q.vy;
            q.z += q.vz;
            if (q.type == 1 || q.type == 4) { // снег и конфетти покачиваются
                q.x += Math.sin((q.age + q.spin * 50.0) * 0.1) * 0.012;
                q.z += Math.cos((q.age + q.spin * 50.0) * 0.08) * 0.012;
            } else if (q.type == 2) { // светлячки блуждают
                q.vx += (rnd.nextDouble() - 0.5) * 0.01;
                q.vy += (rnd.nextDouble() - 0.5) * 0.01;
                q.vz += (rnd.nextDouble() - 0.5) * 0.01;
                q.vx *= 0.96; q.vy *= 0.96; q.vz *= 0.96;
            }
            if (q.age >= q.life || p.getDistanceSq(q.x, q.y, q.z) > 90.0 * 90.0) it.remove();
        }

        int density = Settings.get("partCount");
        int limit = density * 12;
        double perTick = density / 6.0;
        int spawn = (int) perTick + (rnd.nextDouble() < perTick - (int) perTick ? 1 : 0);
        for (int i = 0; i < spawn && list.size() < limit; i++) list.add(make(p));
    }

    private P make(EntityPlayerSP p) {
        P q = new P();
        int sel = Settings.get("partType");
        q.type = sel >= 7 ? rnd.nextInt(7) : sel;
        double ang = rnd.nextDouble() * Math.PI * 2.0;
        double r = 4.0 + rnd.nextDouble() * 36.0;
        double h = Settings.get("partHeight");
        q.x = p.posX + Math.cos(ang) * r;
        q.z = p.posZ + Math.sin(ang) * r;
        q.y = p.posY + 4.0 + rnd.nextDouble() * h;
        q.spin = rnd.nextDouble();
        double sp = Settings.get("partSpeed") / 3.0;
        float base = Settings.get("partSize") / 10.0f;
        int c = Settings.color("partColor");
        q.color = c;
        switch (q.type) {
            case 0: q.life = 60 + rnd.nextInt(80); q.size = 0.22f * base; break;
            case 1: q.life = 160 + rnd.nextInt(80); q.size = 0.09f * base; q.vy = -0.04 * sp; q.y += h * 0.5; q.color = 0xFFFFFF; break;
            case 2: q.life = 100 + rnd.nextInt(80); q.size = 0.1f * base; break;
            case 3:
                q.life = 22 + rnd.nextInt(10); q.size = 0.3f * base;
                q.vx = (rnd.nextDouble() - 0.5) * 1.2 * sp; q.vz = (rnd.nextDouble() - 0.5) * 1.2 * sp; q.vy = -0.6 * sp;
                q.y += h * 0.8;
                break;
            case 4: q.life = 140 + rnd.nextInt(60); q.size = 0.12f * base; q.vy = -0.03 * sp; q.color = CONFETTI[rnd.nextInt(CONFETTI.length)]; break;
            case 5: q.life = 90 + rnd.nextInt(60); q.size = 0.08f * base; q.vy = 0.03 * sp; q.vx = (rnd.nextDouble() - 0.5) * 0.02; q.y = p.posY + rnd.nextDouble() * 6.0; break;
            default: q.life = 140 + rnd.nextInt(80); q.size = 0.16f * base; q.vy = 0.02 * sp; q.y = p.posY + rnd.nextDouble() * 6.0; break;
        }
        if (Settings.get("partType") >= 7 && q.type != 4) q.color = TYPE_MIX[q.type];
        return q;
    }

    private static final int[] TYPE_MIX = {0xFFF2B0, 0xFFFFFF, 0xC8FF50, 0xB0E0FF, 0xFFFFFF, 0xFF8A2A, 0x9FE8FF};

    @SubscribeEvent
    public void onRender(RenderWorldLastEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null || !Settings.on("skyParts") || list.isEmpty()) return;
        RenderManager rm = mc.getRenderManager();
        float pt = event.getPartialTicks();

        GlStateManager.pushMatrix();
        mc.entityRenderer.disableLightmap();
        GlStateManager.disableTexture2D();
        GlStateManager.disableCull();
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE, GL11.GL_ZERO);
        GlStateManager.depthMask(false);
        GL11.glLineWidth(2.0f);
        Tessellator t = Tessellator.getInstance();
        BufferBuilder buf = t.getBuffer();

        for (P q : list) {
            double ix = q.x + q.vx * pt - rm.viewerPosX;
            double iy = q.y + q.vy * pt - rm.viewerPosY;
            double iz = q.z + q.vz * pt - rm.viewerPosZ;
            float fade = fade(q, pt);
            float r = Settings.red(q.color), g = Settings.green(q.color), b = Settings.blue(q.color);

            if (q.type == 3) { // метеор: линия с хвостом
                buf.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION_COLOR);
                buf.pos(ix, iy, iz).color(r, g, b, fade).endVertex();
                buf.pos(ix - q.vx * 5.0, iy - q.vy * 5.0, iz - q.vz * 5.0).color(r, g, b, 0.0f).endVertex();
                t.draw();
                GlStateManager.pushMatrix();
                GlStateManager.translate(ix, iy, iz);
                billboard(rm);
                shape(buf, t, 0, q.size, 0.0, r, g, b, fade);
                GlStateManager.popMatrix();
                continue;
            }
            float a = fade;
            if (q.type == 0) a *= 0.55f + 0.45f * (float) Math.sin((q.age + pt) * 0.25 + q.spin * 6.0);
            if (q.type == 2) a *= 0.4f + 0.6f * (float) Math.abs(Math.sin((q.age + pt) * 0.12 + q.spin * 6.0));
            GlStateManager.pushMatrix();
            GlStateManager.translate(ix, iy, iz);
            billboard(rm);
            int kind = q.type == 0 ? 1 : (q.type == 6 ? 3 : (q.type == 4 ? 2 : 0));
            shape(buf, t, kind, q.size, (q.age + pt) * (q.type == 4 ? 12.0 : 0.0) + q.spin * 360.0, r, g, b, a);
            GlStateManager.popMatrix();
        }

        GL11.glLineWidth(1.0f);
        GlStateManager.depthMask(true);
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.disableBlend();
        GlStateManager.enableCull();
        GlStateManager.enableTexture2D();
        GlStateManager.enableLighting();
        mc.entityRenderer.enableLightmap();
        GlStateManager.popMatrix();
    }

    private static float fade(P q, float pt) {
        float age = q.age + pt;
        float in = Math.min(1.0f, age / 10.0f);
        float out = Math.min(1.0f, (q.life - age) / 15.0f);
        return Math.max(0.0f, Math.min(in, out));
    }

    private static void billboard(RenderManager rm) {
        GlStateManager.rotate(-rm.playerViewY, 0.0f, 1.0f, 0.0f);
        GlStateManager.rotate(rm.playerViewX, 1.0f, 0.0f, 0.0f);
    }

    /** kind: 0 точка-ромб, 1 звезда, 2 прямоугольник (вращается), 3 кружок-пузырь */
    private static void shape(BufferBuilder buf, Tessellator t, int kind, float s, double rot, float r, float g, float b, float a) {
        if (kind == 2) GlStateManager.rotate((float) rot, 0.0f, 0.0f, 1.0f);
        if (kind == 1) {
            buf.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION_COLOR);
            buf.pos(0, 0, 0).color(r, g, b, a).endVertex();
            for (int i = 0; i <= 8; i++) {
                double ang = i * Math.PI / 4.0;
                double rad = (i % 2 == 0) ? s * 1.6 : s * 0.35;
                buf.pos(Math.cos(ang) * rad, Math.sin(ang) * rad, 0).color(r, g, b, 0.0f).endVertex();
            }
            t.draw();
            return;
        }
        if (kind == 2) {
            buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
            buf.pos(-s, -s * 0.6, 0).color(r, g, b, a).endVertex();
            buf.pos(s, -s * 0.6, 0).color(r, g, b, a).endVertex();
            buf.pos(s, s * 0.6, 0).color(r, g, b, a).endVertex();
            buf.pos(-s, s * 0.6, 0).color(r, g, b, a).endVertex();
            t.draw();
            return;
        }
        int n = kind == 3 ? 14 : 6;
        double rad = kind == 3 ? s * 1.4 : s * 1.3;
        buf.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION_COLOR);
        buf.pos(0, 0, 0).color(r, g, b, kind == 3 ? a * 0.15f : a).endVertex();
        for (int i = 0; i <= n; i++) {
            double ang = i * Math.PI * 2.0 / n;
            buf.pos(Math.cos(ang) * rad, Math.sin(ang) * rad, 0).color(r, g, b, kind == 3 ? a * 0.7f : 0.0f).endVertex();
        }
        t.draw();
    }
}
