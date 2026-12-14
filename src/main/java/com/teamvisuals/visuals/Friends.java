package com.teamvisuals.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.client.event.ClientChatEvent;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Команды .binde и защита друзей от твоих ударов. */
public class Friends {

    @SubscribeEvent
    public void onChat(ClientChatEvent event) {
        String message = event.getMessage().trim();
        String[] args = message.split("\\s+");
        if (!args[0].equalsIgnoreCase(".binde")) return;

        // Команда не уходит в чат сервера
        event.setCanceled(true);
        Minecraft.getMinecraft().ingameGUI.getChatGUI().addToSentMessages(message);

        String action = args.length > 1 ? args[1].toLowerCase() : "";
        if (action.equals("list")) {
            say(Settings.friends.isEmpty() ? "Список друзей пуст" : "Друзья: " + String.join(", ", Settings.friends));
        } else if (args.length > 2 && action.equals("friend")) {
            if (!isFriend(args[2])) Settings.friends.add(args[2]);
            Settings.save();
            say(args[2] + " добавлен в друзья, ты не сможешь его ударить");
        } else if (args.length > 2 && action.equals("unfriend")) {
            boolean removed = Settings.friends.removeIf(name -> name.equalsIgnoreCase(args[2]));
            Settings.save();
            say(removed ? args[2] + " удалён из друзей" : args[2] + " нет в списке");
        } else {
            say(".binde friend <ник> | .binde unfriend <ник> | .binde list");
        }
    }

    // Нажатие кнопки атаки по другу отменяется до отправки на сервер
    @SubscribeEvent
    public void onMouse(MouseEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (!event.isButtonstate() || mc.currentScreen != null) return;
        if (event.getButton() - 100 != mc.gameSettings.keyBindAttack.getKeyCode()) return;

        RayTraceResult result = mc.objectMouseOver;
        if (result != null && result.typeOfHit == RayTraceResult.Type.ENTITY && isFriend(result.entityHit)) {
            event.setCanceled(true);
        }
    }

    // Запасная защита (например, если атака назначена на клавишу в одиночной игре или LAN у хоста)
    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player != null && event.getEntityPlayer().getUniqueID().equals(mc.player.getUniqueID())
                && isFriend(event.getTarget())) {
            event.setCanceled(true);
        }
    }

    private static boolean isFriend(Entity entity) {
        return entity instanceof EntityPlayer && isFriend(entity.getName());
    }

    private static boolean isFriend(String name) {
        for (String friend : Settings.friends) {
            if (friend.equalsIgnoreCase(name)) return true;
        }
        return false;
    }

    private static void say(String text) {
        Minecraft.getMinecraft().player.sendMessage(new TextComponentString("[TeamVisuals] " + text));
    }
}
