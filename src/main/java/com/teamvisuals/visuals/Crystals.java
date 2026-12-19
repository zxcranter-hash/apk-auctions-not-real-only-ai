package com.teamvisuals.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

import java.util.HashMap;
import java.util.Map;

/** Ледяные кристаллы, которые торчат из земли вокруг игрока и тихо светятся. Только вид, мир не меняется. */
public class Crystals {

    private static class Crystal {
        double x, y, z, tilt, spin, height;
        float phase;
    }

    private final Map<Long, Crystal> cache = new HashMap<>();

    private static long hash(long a, long b) {
        long h = a * 341873128712L + b * 132897987541L + 0x9E3779B97F4A7C15L;
        h ^= h >>> 33; h *= 0xFF51AFD7ED558CCDL; h ^= h >>> 33;
        return h;
    }

    /** Один кристалл на клетку 4x4 блока: решает, есть ли он, по хэшу, поэтому расположение не меняется. */
    private Crystal at(Minecraft mc, int cellX, int cellZ, double density) {
        long key = ((long) cellX << 32) ^ (cellZ & 0xFFFFFFFFL);
        if (cache.containsKey(key)) return cache.get(key);
        long h = hash(cellX, cellZ);
        Crystal c = null;
        if ((h & 0xFFFF) / 65535.0 < density) {
            int bx = cellX * 4 + (int) ((h >>> 16) & 3), bz = cellZ * 4 + (int) ((h >>> 20) & 3);
            if (mc.world.isBlockLoaded(new BlockPos(bx, 64, bz))) {
                c = new Crystal();
                c.x = bx + 0.5; c.z = bz + 0.5;
                c.y = mc.world.getHeight(new BlockPos(bx, 0, bz)).getY();
                c.tilt = ((h >>> 24) & 255) / 255.0 * 50.0 - 25.0;
                c.spin = ((h >>> 32) & 255) / 255.0 * 360.0;
                c.height = 0.6 + ((h >>> 40) & 255) / 255.0 * 0.9;
                c.phase = ((h >>> 48) & 255) / 255f * 6.28f;
            } else {
                return null; // чанк ещё не загружен, попробуем позже
            }
        }
        cache.put(key, c);
        return c;
    }

    @SubscribeEvent
    public void onRender(RenderWorldLastEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null || !Settings.on("crystals")) {
            if (!cache.isEmpty()) cache.clear();
            return;
        }
        if (cache.size() > 3000) cache.clear();
        RenderManager rm = mc.getRenderManager();
        int radius = Settings.get("crystalRadius");
        double density = Settings.get("crystalCount") / 40.0;
        float size = Settings.get("crystalSize") / 10f;
        int color = Settings.color("crystalColor");
        float r = Settings.red(color), g = Settings.green(color), b = Settings.blue(color);
        double time = (System.currentTimeMillis() % 1000000L) / 1000.0;

        int cx0 = (int) Math.floor((mc.player.posX - radius) / 4), cx1 = (int) Math.floor((mc.player.posX + radius) / 4);
        int cz0 = (int) Math.floor((mc.player.posZ - radius) / 4), cz1 = (int) Math.floor((mc.player.posZ + radius) / 4);

        GlStateManager.pushMatrix();
        mc.entityRenderer.disableLightmap();
        GlStateManager.disableTexture2D();
        GlStateManager.disableCull();
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        GlStateManager.depthMask(false);
        GL11.glLineWidth(1.6f);
        for (int cx = cx0; cx <= cx1; cx++) {
            for (int cz = cz0; cz <= cz1; cz++) {
                Crystal c = at(mc, cx, cz, density);
                if (c == null) continue;
                double dx = c.x - mc.player.posX, dz = c.z - mc.player.posZ;
                if (dx * dx + dz * dz > radius * radius) continue;
                double bob = Math.sin(time * 1.2 + c.phase) * 0.04;
                GlStateManager.pushMatrix();
                GlStateManager.translate(c.x - rm.viewerPosX, c.y + 0.1 + bob - rm.viewerPosY, c.z - rm.viewerPosZ);
                GlStateManager.rotate((float) (c.spin + time * 8.0), 0.0f, 1.0f, 0.0f);
                GlStateManager.rotate((float) c.tilt, 1.0f, 0.0f, 0.0f);
                float glow = 0.75f + 0.25f * (float) Math.sin(time * 2.0 + c.phase);
                shard(size * 0.18f, (float) (c.height * size * 0.5), r, g, b, glow);
                // два маленьких кристалла рядом
                GlStateManager.translate(0.22 * size, 0, 0.1 * size);
                GlStateManager.rotate(25.0f, 0.0f, 0.0f, 1.0f);
                shard(size * 0.1f, (float) (c.height * size * 0.3), r, g, b, glow);
                GlStateManager.popMatrix();
            }
        }
        GL11.glLineWidth(1.0f);
        GlStateManager.depthMask(true);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.disableBlend();
        GlStateManager.enableCull();
        GlStateManager.enableTexture2D();
        GlStateManager.enableLighting();
        mc.entityRenderer.enableLightmap();
        GlStateManager.popMatrix();
    }

    /** Остриё-кристалл: основание из 4 углов, вершина вверху, небольшая "юбка" снизу. */
    private void shard(float w, float h, float r, float g, float b, float glow) {
        Tessellator t = Tessellator.getInstance();
        BufferBuilder buf = t.getBuffer();
        float[][] ring = {{-w, 0.0f, -w}, {w, 0.0f, -w}, {w, 0.0f, w}, {-w, 0.0f, w}};
        float lift = h * 0.55f;
        float[] shade = {1.0f, 0.75f, 0.9f, 0.6f};

        buf.begin(GL11.GL_TRIANGLES, DefaultVertexFormats.POSITION_COLOR);
        for (int i = 0; i < 4; i++) {
            float[] p = ring[i], q = ring[(i + 1) % 4];
            float s = shade[i];
            float a = 0.38f * glow;
            // боковая грань к вершине
            buf.pos(p[0], lift, p[2]).color(r * s, g * s, b * s, a).endVertex();
            buf.pos(q[0], lift, q[2]).color(r * s, g * s, b * s, a).endVertex();
            buf.pos(0, h, 0).color(1f, 1f, 1f, 0.55f * glow).endVertex();
            // нижняя часть к основанию
            buf.pos(p[0], lift, p[2]).color(r * s, g * s, b * s, a * 0.8f).endVertex();
            buf.pos(q[0], lift, q[2]).color(r * s, g * s, b * s, a * 0.8f).endVertex();
            buf.pos(0, -h * 0.25f, 0).color(r * s, g * s, b * s, a * 0.3f).endVertex();
        }
        t.draw();

        buf.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION_COLOR);
        for (int i = 0; i < 4; i++) {
            float[] p = ring[i], q = ring[(i + 1) % 4];
            buf.pos(p[0], lift, p[2]).color(r, g, b, 0.9f * glow).endVertex();
            buf.pos(q[0], lift, q[2]).color(r, g, b, 0.9f * glow).endVertex();
            buf.pos(p[0], lift, p[2]).color(1f, 1f, 1f, 0.8f * glow).endVertex();
            buf.pos(0, h, 0).color(1f, 1f, 1f, 0.8f * glow).endVertex();
        }
        t.draw();
    }
}
