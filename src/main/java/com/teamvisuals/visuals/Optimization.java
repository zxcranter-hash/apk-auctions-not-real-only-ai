package com.teamvisuals.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.opengl.Display;

/**
 * Optimization: меняет только обычные настройки графики Minecraft ради FPS.
 * Свои значения игрока запоминаются и возвращаются при выключении (даже после перезапуска игры).
 * Другие функции клиента не затрагиваются.
 */
public class Optimization {

    public static final String[] MODES = {"Light", "Medium", "Max"};

    private int lastSig = -1;
    private int timer;

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (++timer < 10) return;
        timer = 0;
        Minecraft mc = Minecraft.getMinecraft();
        GameSettings gs = mc.gameSettings;
        if (gs == null) return;

        boolean want = Settings.on("optimize");
        boolean saved = Settings.get("origSaved") == 1;
        if (want) {
            if (!saved) {
                saveOriginals(gs);
                saved = true;
            }
            int sig = signature();
            if (sig != lastSig) {
                restoreValues(gs);
                apply(gs);
                lastSig = sig;
                refresh(mc, gs);
            }
        } else if (saved) {
            restoreValues(gs);
            Settings.set("origSaved", 0);
            Settings.save();
            lastSig = -1;
            refresh(mc, gs);
        } else {
            lastSig = -1;
        }
    }

    private int signature() {
        return Settings.get("optMode") * 1000000 + Settings.get("optDist") * 10000
                + Settings.get("optFps") * 100 + Settings.get("optVsync");
    }

    private void saveOriginals(GameSettings gs) {
        Settings.set("origGfx", gs.fancyGraphics ? 1 : 0);
        Settings.set("origAo", gs.ambientOcclusion);
        Settings.set("origClouds", gs.clouds);
        Settings.set("origShadows", gs.entityShadows ? 1 : 0);
        Settings.set("origParticles", gs.particleSetting);
        Settings.set("origDist", gs.renderDistanceChunks);
        Settings.set("origFps", gs.limitFramerate);
        Settings.set("origVsync", gs.enableVsync ? 1 : 0);
        Settings.set("origVbo", gs.useVbo ? 1 : 0);
        Settings.set("origSaved", 1);
        Settings.save();
    }

    private void restoreValues(GameSettings gs) {
        gs.fancyGraphics = Settings.get("origGfx") == 1;
        gs.ambientOcclusion = Settings.get("origAo");
        gs.clouds = Settings.get("origClouds");
        gs.entityShadows = Settings.get("origShadows") == 1;
        gs.particleSetting = Settings.get("origParticles");
        gs.renderDistanceChunks = Settings.get("origDist");
        gs.limitFramerate = Settings.get("origFps");
        gs.enableVsync = Settings.get("origVsync") == 1;
        gs.useVbo = Settings.get("origVbo") == 1;
    }

    private void apply(GameSettings gs) {
        int mode = Settings.get("optMode");
        // Light: только частота кадров, VBO и тени
        if (Settings.on("optFps")) gs.limitFramerate = 260;
        if (Settings.on("optVsync")) gs.enableVsync = false;
        gs.useVbo = true;
        gs.entityShadows = false;
        if (mode >= 1) { // Medium: простая графика, без сглаженного света, меньше частиц и облаков
            gs.fancyGraphics = false;
            gs.ambientOcclusion = 0;
            gs.clouds = 1;
            gs.particleSetting = 1;
            gs.renderDistanceChunks = Math.min(gs.renderDistanceChunks, Settings.get("optDist"));
        }
        if (mode >= 2) { // Max: совсем без облаков, минимум частиц
            gs.clouds = 0;
            gs.particleSetting = 2;
            gs.renderDistanceChunks = Math.min(gs.renderDistanceChunks, Math.max(4, Settings.get("optDist") - 2));
        }
    }

    private void refresh(Minecraft mc, GameSettings gs) {
        try {
            Display.setVSyncEnabled(gs.enableVsync);
        } catch (Throwable ignored) {
        }
        if (mc.renderGlobal != null && mc.world != null) mc.renderGlobal.loadRenderers();
        gs.saveOptions();
    }
}
