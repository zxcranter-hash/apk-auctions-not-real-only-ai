package com.teamvisuals.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.client.event.RenderSpecificHandEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;

/**
 * Руки от первого лица:
 * Two Hands - когда в одной руке предмет, вторая (пустая) рука тоже видна;
 * Hand Glow - пустая рука светится контуром и лёгкой подсветкой.
 */
public class HandsBoth {

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onRenderHand(RenderSpecificHandEvent event) {
        boolean twoHands = Settings.on("twoHands");
        boolean glow = Settings.on("handGlow");
        if (!twoHands && !glow) return;
        if (!event.getItemStack().isEmpty()) return;

        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP player = mc.player;
        if (player == null || player.isInvisible()) return;
        ItemStack main = player.getHeldItemMainhand();

        boolean offHand = event.getHand() == EnumHand.OFF_HAND;
        if (offHand) {
            // вторая рука рисуется, только если в основной есть предмет
            if (!twoHands || main.isEmpty() || main.getItem() == Items.FILLED_MAP) return;
        } else if (!glow) {
            return;
        }

        Render<?> render = mc.getRenderManager().getEntityRenderObject(player);
        if (!(render instanceof RenderPlayer)) return;

        EnumHandSide side = offHand ? player.getPrimaryHand().opposite() : player.getPrimaryHand();
        event.setCanceled(true);
        drawArm(mc, player, (RenderPlayer) render, side == EnumHandSide.RIGHT, event.getEquipProgress(), offHand ? 0.0f : event.getSwingProgress(), glow);
    }

    private void drawArm(Minecraft mc, EntityPlayerSP player, RenderPlayer renderPlayer, boolean right, float equip, float swing, boolean glow) {
        float f = right ? 1.0f : -1.0f;
        float f1 = MathHelper.sqrt(swing);
        float f2 = -0.3f * MathHelper.sin(f1 * (float) Math.PI);
        float f3 = 0.4f * MathHelper.sin(f1 * ((float) Math.PI * 2f));
        float f4 = -0.4f * MathHelper.sin(swing * (float) Math.PI);

        GlStateManager.pushMatrix();
        GlStateManager.translate(f * (f2 + 0.64000005f), f3 + -0.6f + equip * -0.6f, f4 + -0.71999997f);
        GlStateManager.rotate(f * 45.0f, 0.0f, 1.0f, 0.0f);
        float f5 = MathHelper.sin(swing * swing * (float) Math.PI);
        float f6 = MathHelper.sin(f1 * (float) Math.PI);
        GlStateManager.rotate(f * f6 * 70.0f, 0.0f, 1.0f, 0.0f);
        GlStateManager.rotate(f * f5 * -20.0f, 0.0f, 0.0f, 1.0f);
        mc.getTextureManager().bindTexture(player.getLocationSkin());
        GlStateManager.translate(f * -1.0f, 3.6f, 3.5f);
        GlStateManager.rotate(f * 120.0f, 0.0f, 0.0f, 1.0f);
        GlStateManager.rotate(200.0f, 1.0f, 0.0f, 0.0f);
        GlStateManager.rotate(f * -135.0f, 0.0f, 1.0f, 0.0f);
        GlStateManager.translate(f * 5.6f, 0.0f, 0.0f);
        GlStateManager.disableCull();
        if (right) renderPlayer.renderRightArm(player);
        else renderPlayer.renderLeftArm(player);

        if (glow) {
            int color = Settings.color("glowColor");
            float r = Settings.red(color), g = Settings.green(color), b = Settings.blue(color);
            float pulse = 0.75f + 0.25f * (float) Math.sin(System.currentTimeMillis() / 400.0);
            GlStateManager.disableTexture2D();
            GlStateManager.disableLighting();
            GlStateManager.enableBlend();
            GlStateManager.depthFunc(GL11.GL_LEQUAL);
            // цвет рисунка берётся из константы смешивания, потому что рука сама сбрасывает цвет в белый
            float fill = Settings.get("glowFill") * 0.05f;
            GL14.glBlendColor(r * fill, g * fill, b * fill, 1.0f);
            GlStateManager.blendFunc(GL14.GL_CONSTANT_COLOR, GL11.GL_ONE);
            if (right) renderPlayer.renderRightArm(player); else renderPlayer.renderLeftArm(player);
            GL14.glBlendColor(r * pulse, g * pulse, b * pulse, 1.0f);
            GL11.glPolygonMode(GL11.GL_FRONT_AND_BACK, GL11.GL_LINE);
            GL11.glLineWidth(Settings.get("glowWidth"));
            if (right) renderPlayer.renderRightArm(player); else renderPlayer.renderLeftArm(player);
            GL11.glPolygonMode(GL11.GL_FRONT_AND_BACK, GL11.GL_FILL);
            GL11.glLineWidth(1.0f);
            GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
            GlStateManager.disableBlend();
            GlStateManager.enableTexture2D();
            GlStateManager.enableLighting();
        }
        GlStateManager.enableCull();
        GlStateManager.popMatrix();
    }
}
