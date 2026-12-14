package com.teamvisuals.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Session;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import org.lwjgl.input.Keyboard;

import java.io.IOException;
import java.lang.reflect.Field;

/** Смена офлайн-ника из главного меню. Паролей не спрашивает и не хранит. */
public class AltManager extends GuiScreen {

    private static Session original; // ник из лаунчера

    private final GuiScreen parent;
    private GuiTextField nameField;
    private String status = "";

    public AltManager(GuiScreen parent) {
        this.parent = parent;
    }

    @Override
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        int x = this.width / 2 - 100;
        int y = this.height / 2 - 30;
        nameField = new GuiTextField(0, this.fontRenderer, x, y, 200, 20);
        nameField.setMaxStringLength(16);
        nameField.setFocused(true);
        this.buttonList.clear();
        this.buttonList.add(new MenuButton(1, x, y + 28, 200, 20, "Apply"));
        this.buttonList.add(new MenuButton(2, x, y + 52, 200, 20, "Reset"));
        this.buttonList.add(new MenuButton(3, x, y + 76, 200, 20, "Back"));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id == 1) {
            String name = nameField.getText();
            if (!name.matches("[A-Za-z0-9_]{3,16}")) {
                status = "3-16 символов: A-Z, 0-9, _";
                return;
            }
            if (original == null) original = mc.getSession();
            String uuid = EntityPlayer.getOfflineUUID(name).toString().replace("-", "");
            status = setSession(new Session(name, uuid, "0", "legacy")) ? "Ник изменён" : "Не получилось";
        } else if (button.id == 2) {
            if (original != null && setSession(original)) status = "Ник возвращён";
        } else {
            mc.displayGuiScreen(parent);
        }
    }

    private static boolean setSession(Session session) {
        try {
            Field field = ReflectionHelper.findField(Minecraft.class, "session", "field_71449_j");
            field.set(Minecraft.getMinecraft(), session);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == Keyboard.KEY_ESCAPE) mc.displayGuiScreen(parent);
        else nameField.textboxKeyTyped(typedChar, keyCode);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
        super.mouseClicked(mouseX, mouseY, button);
        nameField.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void updateScreen() {
        nameField.updateCursorCounter();
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        TeamMainMenu.drawBackgroundImage(this);
        int y = this.height / 2 - 30;
        Draw.roundRect(this.width / 2f - 110, y - 36, 220, 150, 8, 0xB0101018);
        drawCenteredString(fontRenderer, "Alt Manager", this.width / 2, y - 28, 0xFFFFFF);
        drawCenteredString(fontRenderer, "Сейчас: " + mc.getSession().getUsername(), this.width / 2, y - 14, 0xAAAAAA);
        nameField.drawTextBox();
        drawCenteredString(fontRenderer, status, this.width / 2, y + 102, 0x00FFCC);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }
}
