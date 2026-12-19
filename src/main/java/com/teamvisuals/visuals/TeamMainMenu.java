package com.teamvisuals.visuals;

import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiWorldSelection;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.GuiModList;

import java.io.IOException;

public class TeamMainMenu extends GuiScreen {

    // Свои фото: замени эти файлы на картинки с теми же именами
    private static final ResourceLocation[] BACKGROUNDS = {
            new ResourceLocation("visuals", "textures/gui/bg1.png"),
            new ResourceLocation("visuals", "textures/gui/bg2.png"),
            new ResourceLocation("visuals", "textures/gui/bg3.png"),
            new ResourceLocation("visuals", "textures/gui/bg4.png"),
            new ResourceLocation("visuals", "textures/gui/bg5.png")
    };
    // Размеры картинок (ширина, высота): нужны, чтобы не растягивать фото, а обрезать по краям
    private static final int[][] SIZES = {{1024, 576}, {1024, 576}, {735, 736}, {736, 736}, {736, 414}};

    @Override
    public void initGui() {
        int x = this.width / 2 - 100;
        int y = this.height / 2 - 40;
        this.buttonList.clear();
        this.buttonList.add(new MenuButton(0, x, y, 200, 20, "Singleplayer"));
        this.buttonList.add(new MenuButton(1, x, y + 24, 200, 20, "Multiplayer"));
        this.buttonList.add(new MenuButton(2, x, y + 48, 200, 20, "Mods"));
        this.buttonList.add(new MenuButton(3, x, y + 72, 98, 20, "Options..."));
        this.buttonList.add(new MenuButton(4, x + 102, y + 72, 98, 20, "Quit Game"));
        this.buttonList.add(new MenuButton(5, this.width - 84, 4, 80, 18, "Alt Manager"));
        this.buttonList.add(new MenuButton(6, x + 204, y + 72, 20, 20, ">"));
        this.buttonList.add(new MenuButton(7, x - 24, y + 72, 20, 20, "<"));
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 0) mc.displayGuiScreen(new GuiWorldSelection(this));
        else if (button.id == 1) mc.displayGuiScreen(new GuiMultiplayer(this));
        else if (button.id == 2) mc.displayGuiScreen(new GuiModList(this));
        else if (button.id == 3) mc.displayGuiScreen(new GuiOptions(this, mc.gameSettings));
        else if (button.id == 4) mc.shutdown();
        else if (button.id == 5) mc.displayGuiScreen(new AltManager(this));
        else {
            int step = button.id == 6 ? 1 : BACKGROUNDS.length - 1;
            Settings.set("background", Math.floorMod(Settings.get("background") + step, BACKGROUNDS.length));
            Settings.save();
        }
    }

    public static void drawBackgroundImage(GuiScreen gui) {
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        int index = Math.floorMod(Settings.get("background"), BACKGROUNDS.length);
        gui.mc.getTextureManager().bindTexture(BACKGROUNDS[index]);
        float tw = SIZES[index][0], th = SIZES[index][1];
        float screen = gui.width / (float) gui.height;
        float cw = tw, ch = th;
        if (tw / th > screen) cw = th * screen; else ch = tw / screen;
        drawScaledCustomSizeModalRect(0, 0, (tw - cw) / 2f, (th - ch) / 2f, (int) cw, (int) ch, gui.width, gui.height, tw, th);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawBackgroundImage(this);

        String title = "TEAMVISUALS";
        float scale = Math.min(4.0f, (this.width - 40f) / fontRenderer.getStringWidth("\u00a7l" + title));
        int titleY = Math.max(24, this.height / 2 - 90);
        Draw.roundRect(this.width / 2f - fontRenderer.getStringWidth(title) * scale / 2 - 8, titleY - 6,
                fontRenderer.getStringWidth(title) * scale + 16, 8 * scale + 12, 8, 0x70101018);
        GlStateManager.pushMatrix();
        GlStateManager.translate(this.width / 2f, titleY, 0);
        GlStateManager.scale(scale, scale, 1.0f);
        // Жирные буквы с переливом
        int x = -fontRenderer.getStringWidth("\u00a7l" + title) / 2;
        for (int i = 0; i < title.length(); i++) {
            String letter = "\u00a7l" + title.charAt(i);
            float hue = 0.5f + 0.3f * (float) Math.abs(Math.sin(System.currentTimeMillis() / 1500.0 + i * 0.25));
            fontRenderer.drawStringWithShadow(letter, x, 0, net.minecraft.util.math.MathHelper.hsvToRGB(hue, 0.7f, 1.0f));
            x += fontRenderer.getStringWidth(letter);
        }
        GlStateManager.popMatrix();

        // Новая надпись обновления 5.0
        String upd = "NEW UPD BY KRIFER";
        int ux = this.width / 2 - fontRenderer.getStringWidth("\u00a7l" + upd) / 2;
        for (int i = 0; i < upd.length(); i++) {
            String letter = "\u00a7l" + upd.charAt(i);
            fontRenderer.drawStringWithShadow(letter, ux, titleY + 8 * scale + 12, Settings.wave("accentColor", i * 0.3f));
            ux += fontRenderer.getStringWidth(letter);
        }

        drawString(fontRenderer, "Team Visuals 5.0", 4, this.height - 12, 0xFFFFFF);
        String welcome = "Welcome " + mc.getSession().getUsername();
        drawString(fontRenderer, welcome, this.width - fontRenderer.getStringWidth(welcome) - 4, this.height - 12, 0xFFFFFF);

        super.drawScreen(mouseX, mouseY, partialTicks);
    }
}
