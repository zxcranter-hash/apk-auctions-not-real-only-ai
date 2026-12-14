package com.teamvisuals.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.inventory.Slot;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Инвентарь в стиле "стекло": обычный и творческий. Подменяем экран при открытии. */
public class GlassScreens {

    @SubscribeEvent
    public void onOpen(GuiOpenEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (!Settings.on("invColor") || mc.player == null) return;
        if (event.getGui() != null && event.getGui().getClass() == GuiInventory.class) {
            event.setGui(new Survival());
        } else if (event.getGui() != null && event.getGui().getClass() == GuiContainerCreative.class) {
            event.setGui(new Creative());
        }
    }

    private static int panel() { return (Settings.get("invAlpha") * 255 / 100 << 24) | Settings.color("invPanel"); }

    private static int edge() { return 0xFF000000 | Settings.color("invAccent"); }

    private static void slots(java.util.List<Slot> list, int left, int top) {
        if (!Settings.on("invSlots")) return;
        for (Slot slot : list) {
            Draw.roundRect(left + slot.xPos - 1, top + slot.yPos - 1, 18, 18, 4, 0x80000000);
        }
    }

    private static void frame(int x, int y, int w, int h) {
        Draw.roundRect(x - 4, y - 4, w + 8, h + 8, 9, (edge() & 0xFFFFFF) | 0x44000000);
    }

    /** Обычный инвентарь: свой фон вместо текстуры игры */
    public static class Survival extends GuiInventory {
        public Survival() { super(Minecraft.getMinecraft().player); }

        @Override
        protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
            int x = guiLeft, y = guiTop;
            frame(x, y, xSize, ySize);
            Draw.roundRect(x - 3, y - 3, xSize + 6, ySize + 6, 8, panel());
            Draw.roundRect(x + 26, y + 8, 49, 70, 6, 0x66000000);
            slots(inventorySlots.inventorySlots, x, y);
            Draw.roundRect(x + 8, y - 4, xSize - 16, 2, 1, edge());
            Draw.roundRect(x + 8, y + ySize + 2, xSize - 16, 2, 1, edge());
            GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
            drawEntityOnScreen(x + 51, y + 75, 30, (float) (x + 51) - mouseX, (float) (y + 75 - 50) - mouseY, mc.player);
        }
    }

    /** Творческий: рамка вокруг окна и скруглённые слоты; сам фон остаётся игровым */
    public static class Creative extends GuiContainerCreative {
        public Creative() { super(Minecraft.getMinecraft().player); }

        @Override
        protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
            frame(guiLeft, guiTop, xSize, ySize);
            super.drawGuiContainerBackgroundLayer(partialTicks, mouseX, mouseY);
            slots(inventorySlots.inventorySlots, guiLeft, guiTop);
            GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        }
    }
}
