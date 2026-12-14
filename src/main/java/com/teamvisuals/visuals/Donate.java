package com.teamvisuals.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.event.ClickEvent;

/** Ссылка на автора мода: только по нажатию кнопки. */
public class Donate {

    public static final String[] MODES = {"Me", "LAN", "Multi"};
    private static final String LINK = "https://vk.com/kriferteam";
    private static final long COOLDOWN = 60000L; // не чаще раза в минуту, чтобы не спамить

    private static long lastSent = 0;

    public static void send() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null) return;

        int mode = Settings.get("donateMode");
        if (mode == 0) {
            // Видишь только ты, по ссылке можно нажать
            TextComponentString text = new TextComponentString("[TeamVisuals] Поддержать автора: " + LINK);
            text.getStyle().setClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, LINK));
            mc.player.sendMessage(text);
            return;
        }

        ServerData server = mc.getCurrentServerData();
        boolean lan = mc.isSingleplayer() || (server != null && server.isOnLAN());
        if (mode == 1 && !lan) {
            info("Режим LAN: ты сейчас на обычном сервере");
        } else if (mode == 2 && lan) {
            info("Режим Multi: ты не на сервере");
        } else if (System.currentTimeMillis() - lastSent < COOLDOWN) {
            info("Подожди минуту перед повторной отправкой");
        } else {
            lastSent = System.currentTimeMillis();
            mc.player.sendChatMessage("TeamVisuals, автор мода: vk.com/kriferteam");
        }
    }

    private static void info(String message) {
        Minecraft.getMinecraft().player.sendMessage(new TextComponentString("[TeamVisuals] " + message));
    }
}
