package com.teamvisuals.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/** Частицы вокруг того, кого ты ударил. За стенами не видны. */
public class HitParticles {

    public static final String[] SHAPES = {"Star", "Square", "Cross"};
    private static final int LIMIT = 400;

    private static class Particle {
        double x, y, z, prevX, prevY, prevZ, mx, my, mz;
        int age, life;
    }

    private final List<Particle> particles = new ArrayList<>();
    private final Random random = new Random();
    private int lastHurtTime = 0;

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        Entity target = event.getTarget();
        if (!Settings.on("fx") || event.getEntityPlayer() != mc.player || !(target instanceof EntityLivingBase)) return;

        // На ком показывать частицы
        String key = target instanceof EntityPlayer ? "fxPlayers" : target instanceof IMob ? "fxMonsters" : "fxAnimals";
        if (Settings.on(key)) spawn(target);
    }

    private void spawn(Entity target) {
        double speed = Settings.get("fxSpread") * 0.1;
        for (int i = 0; i < Settings.get("fxCount") && particles.size() < LIMIT; i++) {
            Particle p = new Particle();
            p.x = p.prevX = target.posX + (random.nextDouble() - 0.5) * target.width;
            p.y = p.prevY = target.posY + random.nextDouble() * target.height;
            p.z = p.prevZ = target.posZ + (random.nextDouble() - 0.5) * target.width;
            p.mx = (random.nextDouble() - 0.5) * speed;
            p.my = random.nextDouble() * speed * 0.6;
            p.mz = (random.nextDouble() - 0.5) * speed;
            p.life = Settings.get("fxLife") + random.nextInt(6);
            particles.add(p);
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.phase != TickEvent.Phase.END || mc.isGamePaused()) return;
        if (mc.world == null) {
            particles.clear();
            return;
        }
        // Частицы вокруг себя, когда урон получаешь ты
        if (mc.player != null) {
            if (Settings.on("fx") && Settings.on("fxSelf") && mc.player.hurtTime > lastHurtTime) spawn(mc.player);
            lastHurtTime = mc.player.hurtTime;
        }
        for (Iterator<Particle> it = particles.iterator(); it.hasNext(); ) {
            Particle p = it.next();
            if (++p.age >= p.life) {
                it.remove();
                continue;
            }
            p.prevX = p.x; p.prevY = p.y; p.prevZ = p.z;
            p.x += p.mx; p.y += p.my; p.z += p.mz;
            p.mx *= 0.9; p.mz *= 0.9;
            if (Settings.on("fxGravity")) p.my -= 0.006; // плавное падение
        }
    }

    @SubscribeEvent
    public void onRenderWorld(RenderWorldLastEvent event) {
        if (particles.isEmpty()) return;
        Minecraft mc = Minecraft.getMinecraft();
        float pt = event.getPartialTicks();
        double viewX = mc.getRenderManager().viewerPosX;
        double viewY = mc.getRenderManager().viewerPosY;
        double viewZ = mc.getRenderManager().viewerPosZ;
        int c = Settings.color("fxColor");
        int shape = Settings.get("fxShape");
        double s = Settings.get("fxSize") * 0.02;

        GlStateManager.disableTexture2D();
        GlStateManager.disableCull();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        GlStateManager.depthMask(false);
        GlStateManager.glLineWidth(2.0f);

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buf = tessellator.getBuffer();

        for (Particle p : particles) {
            float alpha = 1.0f - (p.age + pt) / p.life;
            GlStateManager.pushMatrix();
            GlStateManager.translate(p.prevX + (p.x - p.prevX) * pt - viewX,
                    p.prevY + (p.y - p.prevY) * pt - viewY,
                    p.prevZ + (p.z - p.prevZ) * pt - viewZ);
            // поворачиваем фигуру лицом к камере
            GlStateManager.rotate(-mc.getRenderManager().playerViewY, 0.0f, 1.0f, 0.0f);
            GlStateManager.rotate(mc.getRenderManager().playerViewX, 1.0f, 0.0f, 0.0f);
            GlStateManager.color(Settings.red(c), Settings.green(c), Settings.blue(c), Math.max(0.0f, alpha));

            if (shape == 1) {
                buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);
                buf.pos(-s / 2, -s / 2, 0).endVertex(); buf.pos(s / 2, -s / 2, 0).endVertex();
                buf.pos(s / 2, s / 2, 0).endVertex(); buf.pos(-s / 2, s / 2, 0).endVertex();
            } else {
                buf.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION);
                buf.pos(-s, 0, 0).endVertex(); buf.pos(s, 0, 0).endVertex();
                buf.pos(0, -s, 0).endVertex(); buf.pos(0, s, 0).endVertex();
                if (shape == 0) { // у звезды есть ещё диагонали
                    double d = s * 0.6;
                    buf.pos(-d, -d, 0).endVertex(); buf.pos(d, d, 0).endVertex();
                    buf.pos(-d, d, 0).endVertex(); buf.pos(d, -d, 0).endVertex();
                }
            }
            tessellator.draw();
            GlStateManager.popMatrix();
        }

        GlStateManager.glLineWidth(1.0f);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.depthMask(true);
        GlStateManager.disableBlend();
        GlStateManager.enableCull();
        GlStateManager.enableTexture2D();
    }
}
