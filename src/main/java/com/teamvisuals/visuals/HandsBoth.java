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

/** Две руки: когда в одной руке предмет, вторая (пустая) рука тоже видна. Только вид от первого лица. */
public class HandsBoth {

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onRenderHand(RenderSpecificHandEvent event) {
        if (!Settings.on("twoHands")) return;
        if (event.getHand() != EnumHand.OFF_HAND || !event.getItemStack().isEmpty()) return;

        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP player = mc.player;
        if (player == null || player.isInvisible()) return;
        ItemStack main = player.getHeldItemMainhand();
        if (main.isEmpty() || main.getItem() == Items.FILLED_MAP) return;

        Render<?> render = mc.getRenderManager().getEntityRenderObject(player);
        if (!(render instanceof RenderPlayer)) return;
        RenderPlayer renderPlayer = (RenderPlayer) render;

        EnumHandSide handSide = player.getPrimaryHand().opposite();
        boolean right = handSide == EnumHandSide.RIGHT;
        float f = right ? 1.0f : -1.0f;
        float equip = event.getEquipProgress();
        float swing = 0.0f;

        event.setCanceled(true);
        GlStateManager.pushMatrix();
        GlStateManager.translate(f * 0.64000005f, -0.6f + equip * -0.6f, -0.71999997f);
        GlStateManager.rotate(f * 45.0f, 0.0f, 1.0f, 0.0f);
        float f5 = MathHelper.sin(swing * swing * (float) Math.PI);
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
        GlStateManager.enableCull();
        GlStateManager.popMatrix();
    }
}
