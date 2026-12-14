package com.teamvisuals.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Цвет свечения чар: подменяем текстуру блеска своей, нужного цвета. */
public class EnchantColor {

    private static final ResourceLocation GLINT = new ResourceLocation("textures/misc/enchanted_item_glint.png");
    private static final int SIZE = 64;

    private DynamicTexture texture;
    private boolean applied = false;
    private int lastColor = -1;
    private int lastPower = -1;

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();

        if (!Settings.on("glint")) {
            if (applied) { // возвращаем обычную текстуру
                mc.getTextureManager().loadTexture(GLINT, new SimpleTexture(GLINT));
                applied = false;
            }
            return;
        }

        if (texture == null) texture = new DynamicTexture(SIZE, SIZE);
        int color = Settings.color("glintColor");
        int power = Settings.get("glintPower") + Settings.get("glintStatic") * 1000;
        if (!applied || color != lastColor || power != lastPower) {
            paint(color, Settings.get("glintPower") / 100f);
            lastColor = color;
            lastPower = power;
        }
        if (!applied) {
            mc.getTextureManager().loadTexture(GLINT, texture);
            applied = true;
        }
    }

    private void paint(int color, float power) {
        // Игра сама умножает блеск на фиолетовый, поэтому заранее компенсируем это
        // игра возводит блеск в квадрат, поэтому берём корень
        float r = (float) Math.sqrt(Settings.red(color)) / 0.50f;
        float g = (float) Math.sqrt(Settings.green(color)) / 0.25f;
        float b = (float) Math.sqrt(Settings.blue(color)) / 0.80f;
        float max = Math.max(1.0f, Math.max(r, Math.max(g, b)));
        r /= max; g /= max; b /= max;

        int[] pixels = texture.getTextureData();
        float step = (float) (Math.PI * 2) / SIZE;
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                // Косые полосы, которые бесшовно повторяются
                float wave = Math.max(0.0f, MathHelper.sin((2 * x + y) * step));
                float small = Math.max(0.0f, MathHelper.sin((x - 3 * y) * step));
                float light = (Settings.on("glintStatic") ? 1.0f : Math.min(1.0f, 0.45f + wave * 0.55f + small * 0.3f)) * power * 255;
                pixels[y * SIZE + x] = 0xFF000000 | ((int) (r * light) << 16) | ((int) (g * light) << 8) | (int) (b * light);
            }
        }
        texture.updateDynamicTexture();
    }
}
