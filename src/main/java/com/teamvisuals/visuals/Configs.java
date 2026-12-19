package com.teamvisuals.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.client.event.ClientChatEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.util.Map;
import java.util.TreeSet;

/**
 * Свои конфиги: файлы лежат в папке .minecraft/teamvisuals_cfg/ (name.cfg).
 * Команды в чате: .cfg save name | .cfg load name | .cfg list | .cfg delete name | .cfg folder
 */
public class Configs {

    private static File dir() {
        File d = new File(Minecraft.getMinecraft().mcDataDir, "teamvisuals_cfg");
        if (!d.exists()) d.mkdirs();
        return d;
    }

    private static String clean(String name) {
        return name.replaceAll("[^A-Za-z0-9_\\-]", "");
    }

    private static void say(String text) {
        Minecraft.getMinecraft().ingameGUI.getChatGUI().printChatMessage(new TextComponentString("§b[TeamClient] §f" + text));
    }

    @SubscribeEvent
    public void onChat(ClientChatEvent event) {
        String message = event.getMessage();
        if (!message.toLowerCase().startsWith(".cfg")) return;
        String[] args = message.trim().split("\\s+");
        if (!args[0].equalsIgnoreCase(".cfg")) return;
        event.setCanceled(true);
        Minecraft.getMinecraft().ingameGUI.getChatGUI().addToSentMessages(message);

        String sub = args.length > 1 ? args[1].toLowerCase() : "";
        String name = args.length > 2 ? clean(args[2]) : "";
        switch (sub) {
            case "save":
                if (name.isEmpty()) { say("Use: .cfg save <name>"); return; }
                say(save(name) ? "Saved config §a" + name : "§cCould not save " + name);
                break;
            case "load":
                if (name.isEmpty()) { say("Use: .cfg load <name>"); return; }
                say(load(name) ? "Loaded config §a" + name : "§cConfig not found: " + name);
                break;
            case "delete":
                if (name.isEmpty()) { say("Use: .cfg delete <name>"); return; }
                File f = new File(dir(), name + ".cfg");
                say(f.exists() && f.delete() ? "Deleted §a" + name : "§cConfig not found: " + name);
                break;
            case "list":
                TreeSet<String> names = new TreeSet<>();
                File[] files = dir().listFiles();
                if (files != null) for (File x : files) if (x.getName().endsWith(".cfg")) names.add(x.getName().substring(0, x.getName().length() - 4));
                say(names.isEmpty() ? "No configs yet. Use .cfg save <name>" : "Configs: §a" + String.join("§f, §a", names));
                break;
            case "folder":
                say("Folder: " + dir().getAbsolutePath());
                break;
            default:
                say(".cfg save|load|delete <name>, .cfg list, .cfg folder");
        }
    }

    public static java.util.List<String> names() {
        TreeSet<String> names = new TreeSet<>();
        File[] files = dir().listFiles();
        if (files != null) for (File x : files) if (x.getName().endsWith(".cfg")) names.add(x.getName().substring(0, x.getName().length() - 4));
        return new java.util.ArrayList<>(names);
    }

    public static boolean delete(String name) {
        File f = new File(dir(), clean(name) + ".cfg");
        return f.exists() && f.delete();
    }

    public static String cleanName(String name) { return clean(name); }

    public static boolean save(String name) {
        try (Writer w = new OutputStreamWriter(new FileOutputStream(new File(dir(), name + ".cfg")), "UTF-8")) {
            w.write("# TeamClient config\n");
            for (Map.Entry<String, Integer> e : Settings.all().entrySet()) if (!e.getKey().startsWith("orig")) w.write(e.getKey() + "=" + e.getValue() + "\n");
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    public static boolean load(String name) {
        File f = new File(dir(), name + ".cfg");
        if (!f.exists()) return false;
        try (BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(f), "UTF-8"))) {
            String line;
            while ((line = r.readLine()) != null) {
                line = line.trim();
                int eq = line.indexOf('=');
                if (line.startsWith("#") || eq < 1) continue;
                String key = line.substring(0, eq).trim();
                if (!Settings.has(key) || key.startsWith("orig")) continue;
                try {
                    Settings.set(key, Integer.parseInt(line.substring(eq + 1).trim()));
                } catch (NumberFormatException ignored) {
                }
            }
            Settings.save();
            return true;
        } catch (Exception ex) {
            return false;
        }
    }
}
