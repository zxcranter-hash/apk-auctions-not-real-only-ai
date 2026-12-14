package com.teamvisuals.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Питомцы-компаньоны: ходят или летают рядом с игроком. Только внешний вид, на геймплей не влияют. */
public class Pets {

    public static final String[] TYPES = {"Slime", "Ghost", "Robot", "Bunny", "Dragon", "Penguin"};

    private double x, y, z, px, py, pz;
    private double yaw, pyaw, walk, moving;
    private boolean placed;

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP p = mc.player;
        if (p == null || mc.world == null || !Settings.on("pets")) {
            placed = false;
            return;
        }
        double rad = Math.toRadians(p.renderYawOffset);
        double fx = -Math.sin(rad), fz = Math.cos(rad);
        double rx = -Math.cos(rad), rz = -Math.sin(rad);
        double tx = p.posX - fx * 1.0 + rx * 0.9;
        double tz = p.posZ - fz * 1.0 + rz * 0.9;
        boolean flying = isFlyer();
        double ty = p.posY + (flying ? 1.25 + Math.sin(mc.world.getTotalWorldTime() * 0.12) * 0.12 : 0.0);
        if (!placed || p.getDistanceSq(x, y, z) > 400.0) {
            x = px = tx; y = py = ty; z = pz = tz;
            yaw = pyaw = p.renderYawOffset;
            placed = true;
            return;
        }
        px = x; py = y; pz = z; pyaw = yaw;
        double k = 0.08 + Settings.get("petSpeed") * 0.03;
        double dx = tx - x, dz = tz - z;
        x += dx * k;
        z += dz * k;
        y += (ty - y) * (flying ? 0.12 : 0.3);
        double speed = Math.sqrt(dx * dx + dz * dz) * k;
        moving += (Math.min(1.0, speed * 6.0) - moving) * 0.3;
        walk += speed * 6.0 + 0.04;
        double want = p.renderYawOffset;
        if (speed > 0.02) want = Math.toDegrees(Math.atan2(-dx, dz));
        double diff = ((want - yaw) % 360.0 + 540.0) % 360.0 - 180.0;
        yaw += diff * 0.2;
    }

    private boolean isFlyer() {
        int t = Settings.get("petType");
        return t == 1 || t == 4;
    }

    @SubscribeEvent
    public void onRender(RenderWorldLastEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null || !Settings.on("pets") || !placed) return;
        RenderManager rm = mc.getRenderManager();
        float pt = event.getPartialTicks();
        double ix = px + (x - px) * pt - rm.viewerPosX;
        double iy = py + (y - py) * pt - rm.viewerPosY;
        double iz = pz + (z - pz) * pt - rm.viewerPosZ;
        double iyaw = pyaw + (yaw - pyaw) * pt;
        double time = (System.currentTimeMillis() % 1000000L) / 1000.0;

        GlStateManager.pushMatrix();
        GlStateManager.translate(ix, iy, iz);
        GlStateManager.rotate((float) -iyaw, 0.0f, 1.0f, 0.0f);
        float s = Settings.get("petSize") / 100.0f;
        GlStateManager.scale(s, s, s);
        mc.entityRenderer.disableLightmap();
        Boxes.begin();
        int c = Settings.color("petColor");
        double hop = Math.abs(Math.sin(walk * 1.6)) * 0.12 * moving;
        switch (Settings.get("petType")) {
            case 0: slime(c, time, hop); break;
            case 1: ghost(c, time); break;
            case 2: robot(c, time, hop); break;
            case 3: bunny(c, hop); break;
            case 4: dragon(c, time); break;
            default: penguin(c, time, hop); break;
        }
        Boxes.end();
        GlStateManager.enableLighting();
        mc.entityRenderer.enableLightmap();
        GlStateManager.popMatrix();
    }

    private void slime(int c, double time, double hop) {
        double squish = 1.0 + Math.sin(time * 4.0) * 0.06;
        double h = 0.4 / squish;
        GlStateManager.translate(0.0, hop, 0.0);
        Boxes.box(0, h / 2, 0, 0.42 * squish, h, 0.42 * squish, c & 0xBFBFBF, 0.9f);
        Boxes.box(0, h / 2, 0, 0.26, h * 0.6, 0.26, c, 1f);
        Boxes.box(-0.09, h * 0.62, 0.215, 0.07, 0.07, 0.02, 0x101010, 1f);
        Boxes.box(0.09, h * 0.62, 0.215, 0.07, 0.07, 0.02, 0x101010, 1f);
        Boxes.box(0, h * 0.4, 0.215, 0.06, 0.03, 0.02, 0x101010, 1f);
    }

    private void ghost(int c, double time) {
        double wave = Math.sin(time * 3.0) * 0.03;
        GlStateManager.translate(0.0, wave, 0.0);
        Boxes.box(0, 0.32, 0, 0.34, 0.4, 0.28, c, 0.75f);
        for (int i = -1; i <= 1; i++) {
            double l = 0.1 + 0.05 * Math.sin(time * 5.0 + i * 2.0);
            Boxes.box(i * 0.11, 0.1 - l / 2, 0, 0.1, l, 0.26, c, 0.75f);
        }
        Boxes.box(-0.08, 0.38, 0.145, 0.07, 0.09, 0.02, 0x000000, 1f);
        Boxes.box(0.08, 0.38, 0.145, 0.07, 0.09, 0.02, 0x000000, 1f);
        Boxes.box(0, 0.27, 0.145, 0.06, 0.05, 0.02, 0x000000, 1f);
        double arm = Math.sin(time * 4.0) * 0.04;
        Boxes.box(-0.2, 0.28 + arm, 0, 0.07, 0.16, 0.08, c, 0.75f);
        Boxes.box(0.2, 0.28 - arm, 0, 0.07, 0.16, 0.08, c, 0.75f);
    }

    private void robot(int c, double time, double hop) {
        GlStateManager.translate(0.0, hop * 0.5, 0.0);
        double step = Math.sin(walk * 1.6) * 0.05 * moving;
        Boxes.box(-0.07, 0.07, step, 0.08, 0.14, 0.1, 0x6B6F76, 1f);
        Boxes.box(0.07, 0.07, -step, 0.08, 0.14, 0.1, 0x6B6F76, 1f);
        Boxes.box(0, 0.26, 0, 0.26, 0.24, 0.18, 0xA9AEB6, 1f);
        Boxes.box(0, 0.27, 0.095, 0.1, 0.1, 0.02, c, 1f);
        Boxes.box(-0.17, 0.26, 0, 0.06, 0.2, 0.08, 0x6B6F76, 1f);
        Boxes.box(0.17, 0.26, 0, 0.06, 0.2, 0.08, 0x6B6F76, 1f);
        Boxes.box(0, 0.5, 0, 0.26, 0.2, 0.22, 0xC8CCD2, 1f);
        double blink = 0.5 + 0.5 * Math.sin(time * 4.0);
        Boxes.box(-0.06, 0.52, 0.115, 0.07, 0.05, 0.02, c, 1f);
        Boxes.box(0.06, 0.52, 0.115, 0.07, 0.05, 0.02, c, 1f);
        Boxes.box(0, 0.64, 0, 0.02, 0.1, 0.02, 0x888888, 1f);
        Boxes.box(0, 0.7, 0, 0.06, 0.06, 0.06, c, (float) (0.5 + 0.5 * blink));
    }

    private void bunny(int c, double hop) {
        GlStateManager.translate(0.0, hop * 1.5, 0.0);
        Boxes.box(0, 0.15, 0, 0.22, 0.2, 0.3, c, 1f);
        Boxes.box(0, 0.3, 0.14, 0.2, 0.18, 0.18, c, 1f);
        Boxes.box(-0.045, 0.52, 0.13, 0.06, 0.26, 0.04, c, 1f);
        Boxes.box(0.045, 0.52, 0.13, 0.06, 0.26, 0.04, c, 1f);
        Boxes.box(-0.045, 0.52, 0.15, 0.03, 0.2, 0.01, 0xFFA0C0, 1f);
        Boxes.box(0.045, 0.52, 0.15, 0.03, 0.2, 0.01, 0xFFA0C0, 1f);
        Boxes.box(-0.05, 0.33, 0.235, 0.04, 0.04, 0.02, 0x101010, 1f);
        Boxes.box(0.05, 0.33, 0.235, 0.04, 0.04, 0.02, 0x101010, 1f);
        Boxes.box(0, 0.29, 0.235, 0.04, 0.03, 0.02, 0xFFA0C0, 1f);
        Boxes.box(0, 0.17, -0.18, 0.1, 0.1, 0.08, 0xFFFFFF, 1f);
    }

    private void dragon(int c, double time) {
        double flap = Math.sin(time * 9.0) * 30.0;
        Boxes.box(0, 0.3, 0, 0.2, 0.2, 0.36, c, 1f);
        Boxes.box(0, 0.38, 0.24, 0.17, 0.16, 0.17, c, 1f);
        Boxes.box(0, 0.35, 0.34, 0.1, 0.07, 0.07, c & 0xDFDFDF, 1f);
        Boxes.box(-0.05, 0.42, 0.32, 0.035, 0.035, 0.02, 0xFFE040, 1f);
        Boxes.box(0.05, 0.42, 0.32, 0.035, 0.035, 0.02, 0xFFE040, 1f);
        Boxes.pyramid(-0.05, 0.46, 0.2, 0.05, 0.1, 0xEEEEEE, 1f);
        Boxes.pyramid(0.05, 0.46, 0.2, 0.05, 0.1, 0xEEEEEE, 1f);
        for (int i = 0; i < 4; i++) {
            double w = 0.12 - i * 0.025;
            Boxes.box(0, 0.28 - i * 0.03, -0.26 - i * 0.12, w, w, 0.13, c, 1f);
        }
        Boxes.pyramid(0, 0.18, -0.74, 0.1, 0.12, 0xFF4040, 1f);
        for (int side = -1; side <= 1; side += 2) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(side * 0.1, 0.38, -0.02);
            GlStateManager.rotate((float) (side * (20.0 + flap)), 0.0f, 0.0f, 1.0f);
            Boxes.box(side * 0.17, 0.0, 0, 0.34, 0.02, 0.22, c & 0xCFCFCF, 0.9f);
            Boxes.box(side * 0.32, 0.0, -0.03, 0.12, 0.02, 0.14, 0xFF6060, 0.9f);
            GlStateManager.popMatrix();
        }
        Boxes.box(-0.07, 0.1, 0.08, 0.06, 0.12, 0.07, c & 0xBFBFBF, 1f);
        Boxes.box(0.07, 0.1, 0.08, 0.06, 0.12, 0.07, c & 0xBFBFBF, 1f);
    }

    private void penguin(int c, double time, double hop) {
        double waddle = Math.sin(walk * 1.6) * 8.0 * moving;
        GlStateManager.translate(0.0, hop * 0.6, 0.0);
        GlStateManager.rotate((float) waddle, 0.0f, 0.0f, 1.0f);
        Boxes.box(0, 0.25, 0, 0.26, 0.36, 0.2, 0x1B1B22, 1f);
        Boxes.box(0, 0.23, 0.052, 0.18, 0.28, 0.1, 0xFFFFFF, 1f);
        Boxes.box(0, 0.5, 0, 0.22, 0.2, 0.2, 0x1B1B22, 1f);
        Boxes.box(-0.05, 0.53, 0.105, 0.05, 0.05, 0.02, 0xFFFFFF, 1f);
        Boxes.box(0.05, 0.53, 0.105, 0.05, 0.05, 0.02, 0xFFFFFF, 1f);
        Boxes.box(-0.05, 0.53, 0.115, 0.025, 0.025, 0.02, 0x000000, 1f);
        Boxes.box(0.05, 0.53, 0.115, 0.025, 0.025, 0.02, 0x000000, 1f);
        Boxes.box(0, 0.47, 0.14, 0.08, 0.04, 0.08, c, 1f);
        double fl = Math.sin(time * 6.0) * 8.0;
        Boxes.box(-0.16, 0.26, 0, 0.05, 0.22, 0.12, 0x1B1B22, 1f);
        Boxes.box(0.16, 0.26, 0, 0.05, 0.22, 0.12, 0x1B1B22, 1f);
        Boxes.box(-0.06, 0.03, 0.04, 0.1, 0.04, 0.14, c, 1f);
        Boxes.box(0.06, 0.03, 0.04, 0.1, 0.04, 0.14, c, 1f);
    }
}
