package com.teamvisuals.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.ContainerShulkerBox;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.GuiContainerEvent;
import net.minecraftforge.client.event.RenderBlockOverlayEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.opengl.GL11;

/** NoRender, формат экрана, цвет инвентаря, сбор сундука в одиночной игре. */
public class Extras {

    public static final String[] ASPECTS = {"Auto", "4:3", "5:4", "16:10", "1:1"};
    private static final float[] RATIOS = {0, 4f / 3f, 5f / 4f, 16f / 10f, 1f};

    private int hurtTime;
    private float portal, prevPortal;
    private int delay = 0;

    // Убираем тряску при уроне и искажение портала только на время отрисовки
    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || !Settings.on("noRender")) return;
        if (event.phase == TickEvent.Phase.START) {
            hurtTime = mc.player.hurtTime;
            portal = mc.player.timeInPortal;
            prevPortal = mc.player.prevTimeInPortal;
            mc.player.hurtTime = 0;
            mc.player.timeInPortal = 0;
            mc.player.prevTimeInPortal = 0;
        } else {
            mc.player.hurtTime = hurtTime;
            mc.player.timeInPortal = portal;
            mc.player.prevTimeInPortal = prevPortal;
        }
    }

    @SubscribeEvent
    public void onFireOverlay(RenderBlockOverlayEvent event) {
        if (Settings.on("noRender") && event.getOverlayType() == RenderBlockOverlayEvent.OverlayType.FIRE) {
            event.setCanceled(true);
        }
    }

    // Низкий огонь внизу экрана вместо большого
    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL || !Settings.on("noRender")) return;
        if (mc.player == null || !mc.player.isBurning() || mc.gameSettings.thirdPersonView != 0) return;
        int w = event.getResolution().getScaledWidth(), h = event.getResolution().getScaledHeight();
        TextureAtlasSprite sprite = mc.getTextureMapBlocks().getAtlasSprite("minecraft:blocks/fire_layer_1");
        mc.getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        GlStateManager.enableBlend();
        GlStateManager.color(1.0f, 1.0f, 1.0f, 0.6f);
        Gui gui = new Gui();
        for (int x = 0; x < w; x += 64) gui.drawTexturedModalRect(x, h - 32, sprite, 64, 32);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.disableBlend();
    }

    // Растянутый формат: меняем ширину проекции мира
    @SubscribeEvent
    public void onCamera(EntityViewRenderEvent.CameraSetup event) {
        int mode = Settings.get("aspect");
        Minecraft mc = Minecraft.getMinecraft();
        if (mode <= 0 || mode >= RATIOS.length || mc.displayHeight == 0) return;
        float factor = (mc.displayWidth / (float) mc.displayHeight) / RATIOS[mode];
        GlStateManager.matrixMode(GL11.GL_PROJECTION);
        GlStateManager.scale(factor, 1.0f, 1.0f);
        GlStateManager.matrixMode(GL11.GL_MODELVIEW);
    }

    // Только своя закрытая одиночная игра: на серверах и в открытой LAN не работает
    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.phase != TickEvent.Phase.END || !Settings.on("takeAll") || mc.player == null) return;
        if (!mc.isSingleplayer() || mc.getIntegratedServer() == null || mc.getIntegratedServer().getPublic()) return;
        Container box = mc.player.openContainer;
        if (!(box instanceof ContainerChest) && !(box instanceof ContainerShulkerBox)) return;
        if (++delay < 3) return;
        delay = 0;
        for (int i = 0; i < box.inventorySlots.size() - 36; i++) {
            if (box.inventorySlots.get(i).getHasStack()) {
                mc.playerController.windowClick(box.windowId, i, 0, ClickType.QUICK_MOVE, mc.player);
                return;
            }
        }
    }
}
