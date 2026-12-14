package com.teamvisuals.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraftforge.client.IRenderHandler;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.opengl.GL11;

/** Цвет неба и тумана в обычном мире. */
public class SkyColor {

    public static final String[] MIX_MODES = {"Fade", "Gradient", "Waves"};

    private final IRenderHandler sky = new IRenderHandler() {
        @Override
        public void render(float partialTicks, WorldClient world, Minecraft mc) {
            drawSky();
        }
    };

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        WorldClient world = Minecraft.getMinecraft().world;
        if (event.phase != TickEvent.Phase.END || world == null) return;
        if (world.provider.getDimension() != 0) return;

        if (Settings.on("sky") || Settings.on("skyMix")) {
            if (world.provider.getSkyRenderer() == null) world.provider.setSkyRenderer(sky);
        } else if (world.provider.getSkyRenderer() == sky) {
            world.provider.setSkyRenderer(null);
        }
    }

    @SubscribeEvent
    public void onFogColor(EntityViewRenderEvent.FogColors event) {
        if (!Settings.on("fog") || event.getState().getMaterial().isLiquid()) return;
        int c = Settings.color("fogColor");
        event.setRed(Settings.red(c));
        event.setGreen(Settings.green(c));
        event.setBlue(Settings.blue(c));
    }

    // Небо - шар вокруг камеры, у каждой точки свой цвет
    private static void drawSky() {
        int first = Settings.color("skyColor");
        int second = Settings.color("skyColor2");
        boolean mix = Settings.on("skyMix");
        int mode = Settings.get("skyMixMode");
        double time = (System.currentTimeMillis() % 1000000L) / 1000.0 * Settings.get("skyMixSpeed") * 0.5;

        GlStateManager.disableTexture2D();
        GlStateManager.disableFog();
        GlStateManager.disableCull();
        GlStateManager.disableAlpha();
        GlStateManager.depthMask(false);
        GlStateManager.shadeModel(GL11.GL_SMOOTH);

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buf = tessellator.getBuffer();
        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        int rings = 16, parts = 32;
        for (int i = 0; i < rings; i++) {
            for (int j = 0; j < parts; j++) {
                int[][] corners = {{i, j}, {i + 1, j}, {i + 1, j + 1}, {i, j + 1}};
                for (int[] corner : corners) {
                    double lat = Math.PI * corner[0] / rings - Math.PI / 2; // -90..90 градусов
                    double lon = Math.PI * 2 * corner[1] / parts;
                    double k = 0; // доля второго цвета
                    if (mix && mode == 0) { // всё небо плавно меняет цвет
                        k = (Math.sin(time) + 1) / 2;
                    } else if (mix && mode == 1) { // у горизонта второй цвет, сверху первый
                        k = 1 - Math.max(0, Math.min(1, lat / (Math.PI / 4)));
                    } else if (mix) { // волны, бегущие по небу
                        k = (Math.sin(lon * 3 + lat * 4 + time) + 1) / 2;
                    }
                    double radius = 50.0; // помещается даже при маленькой прорисовке
                    buf.pos(Math.cos(lat) * Math.cos(lon) * radius, Math.sin(lat) * radius, Math.cos(lat) * Math.sin(lon) * radius)
                            .color(blend(Settings.red(first), Settings.red(second), k),
                                    blend(Settings.green(first), Settings.green(second), k),
                                    blend(Settings.blue(first), Settings.blue(second), k), 1.0f)
                            .endVertex();
                }
            }
        }
        tessellator.draw();

        GlStateManager.shadeModel(GL11.GL_FLAT);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.depthMask(true);
        GlStateManager.enableAlpha();
        GlStateManager.enableCull();
        GlStateManager.enableFog();
        GlStateManager.enableTexture2D();
    }

    private static float blend(float a, float b, double k) {
        return (float) (a + (b - a) * k);
    }
}
