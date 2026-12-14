package com.teamvisuals.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.init.Items;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.client.event.RenderSpecificHandEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Положение, размер и анимация предмета в руке (только внешний вид). */
public class HandView {

    public static final String[] ANIMS = {"OFF", "Swipe", "Slant"};

    @SubscribeEvent
    public void onRenderHand(RenderSpecificHandEvent event) {
        boolean custom = Settings.on("handCustom");
        int mode = Settings.get("swingAnim");
        boolean anim = mode != 0;
        if (!custom && !anim) return;

        // Пустую руку и карту оставляем как в обычной игре
        if (event.getItemStack().isEmpty() || event.getItemStack().getItem() == Items.FILLED_MAP) return;

        Minecraft mc = Minecraft.getMinecraft();
        boolean main = event.getHand() == EnumHand.MAIN_HAND;
        EnumHandSide handSide = main ? mc.player.getPrimaryHand() : mc.player.getPrimaryHand().opposite();
        int side = handSide == EnumHandSide.RIGHT ? 1 : -1;
        float swing = event.getSwingProgress();

        event.setCanceled(true);
        GlStateManager.pushMatrix();

        if (custom) {
            GlStateManager.translate(side * Settings.get("handX") * 0.05f,
                    Settings.get("handY") * 0.05f, Settings.get("handZ") * 0.05f);
        }

        // Вращаем и масштабируем вокруг места, где находится предмет
        float px = side * 0.56f, py = -0.52f, pz = -0.72f;
        GlStateManager.translate(px, py, pz);
        if (custom) {
            float scale = Settings.get("handScale") / 100f;
            GlStateManager.scale(scale, scale, scale);
            // Свой наклон предмета (в градусах)
            GlStateManager.rotate(side * Settings.get("tiltZ"), 0.0f, 0.0f, 1.0f);
        }
        if (anim && main) {
            float f = MathHelper.sin(MathHelper.sqrt(swing) * (float) Math.PI);
            if (mode == 1) { // "Swipe": плавный рубящий взмах
                GlStateManager.rotate(-35.0f * f * side, 0.0f, 1.0f, 0.0f);
                GlStateManager.rotate(20.0f * f * side, 0.0f, 0.0f, 1.0f);
                GlStateManager.rotate(-80.0f * f, 1.0f, 0.0f, 0.0f);
            } else { // "Slant": удар по диагонали
                GlStateManager.translate(-0.25f * f * side, -0.08f * f, 0.0f);
                GlStateManager.rotate(55.0f * f * side, 0.0f, 0.0f, 1.0f);
                GlStateManager.rotate(25.0f * f * side, 0.0f, 1.0f, 0.0f);
                GlStateManager.rotate(-65.0f * f, 1.0f, 0.0f, 0.0f);
            }
            swing = 0.0f; // отключаем стандартный взмах
        }
        GlStateManager.translate(-px, -py, -pz);

        mc.getItemRenderer().renderItemInFirstPerson(mc.player, event.getPartialTicks(),
                event.getInterpolatedPitch(), event.getHand(), swing, event.getItemStack(), event.getEquipProgress());
        GlStateManager.popMatrix();
    }
}
