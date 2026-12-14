package com.teamvisuals.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.input.Keyboard;

@SideOnly(Side.CLIENT)
public class KeybindEvents {
    public static KeyBinding openMenuKey;

    public KeybindEvents() {
        openMenuKey = new KeyBinding("Open Visuals Menu", Keyboard.KEY_P, "Team Visuals");
        ClientRegistry.registerKeyBinding(openMenuKey);
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        if (openMenuKey.isPressed()) {
            Minecraft.getMinecraft().displayGuiScreen(new VisualsMenu());
        }
    }
}