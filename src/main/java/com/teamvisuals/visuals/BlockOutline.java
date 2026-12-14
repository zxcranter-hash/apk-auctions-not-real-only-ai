package com.teamvisuals.visuals;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

/** Подсветка блока, на который смотрит прицел (сквозь стены не видно). */
public class BlockOutline {

    @SubscribeEvent
    public void onDrawHighlight(DrawBlockHighlightEvent event) {
        if (!Settings.on("outline")) return;
        RayTraceResult target = event.getTarget();
        if (target == null || target.typeOfHit != RayTraceResult.Type.BLOCK) return;

        EntityPlayer player = event.getPlayer();
        World world = player.world;
        BlockPos pos = target.getBlockPos();
        IBlockState state = world.getBlockState(pos);
        if (state.getMaterial() == Material.AIR || !world.getWorldBorder().contains(pos)) return;

        float pt = event.getPartialTicks();
        double x = player.lastTickPosX + (player.posX - player.lastTickPosX) * pt;
        double y = player.lastTickPosY + (player.posY - player.lastTickPosY) * pt;
        double z = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * pt;
        AxisAlignedBB box = state.getSelectedBoundingBox(world, pos).grow(0.002).offset(-x, -y, -z);

        int c = Settings.color("outlineColor");
        float r = Settings.red(c), g = Settings.green(c), b = Settings.blue(c);

        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        GlStateManager.disableTexture2D();
        GlStateManager.depthMask(false);
        GlStateManager.glLineWidth(Settings.get("outlineWidth"));

        if (Settings.on("outlineFill")) {
            RenderGlobal.renderFilledBox(box, r, g, b, Settings.get("fillAlpha") / 100f);
        }
        RenderGlobal.drawSelectionBoundingBox(box, r, g, b, Settings.get("outlineAlpha") / 100f);

        GlStateManager.glLineWidth(1.0f);
        GlStateManager.depthMask(true);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();

        event.setCanceled(true); // убираем стандартную чёрную рамку
    }
}
