package com.teamvisuals.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSound;
import net.minecraft.client.audio.SoundManager;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import paulscode.sound.SoundSystem;
import paulscode.sound.SoundSystemConfig;

import java.io.File;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Плеер: свои .ogg из папки teamvisuals_music, а если она пустая - пластинки Minecraft. */
public class Music {

    private static final String[] RECORDS = {"13", "Cat", "Blocks", "Chirp", "Far", "Mall", "Mellohi", "Stal", "Strad", "Ward", "Wait"};
    private static final int[] SECONDS = {178, 185, 345, 185, 174, 197, 96, 150, 188, 251, 238};

    private static final List<File> files = new ArrayList<>();
    private static long scanned;

    private static Track record;          // играет пластинка
    private static String source;         // играет свой файл
    private static SoundSystem system;
    private static int counter;
    private static double position, length; // секунды
    private static long lastTime, started;

    private static class Track extends PositionedSound {
        Track(SoundEvent sound, float vol, float speed) {
            super(sound, SoundCategory.RECORDS);
            this.volume = vol;
            this.pitch = speed;
            this.attenuationType = ISound.AttenuationType.NONE;
        }
    }

    public static File folder() {
        File dir = new File(Loader.instance().getConfigDir().getParentFile(), "teamvisuals_music");
        if (!dir.exists()) dir.mkdirs();
        return dir;
    }

    private static void scan() {
        if (System.currentTimeMillis() - scanned < 3000) return;
        scanned = System.currentTimeMillis();
        files.clear();
        File[] found = folder().listFiles((dir, name) -> name.toLowerCase().endsWith(".ogg"));
        if (found == null) return;
        Arrays.sort(found);
        files.addAll(Arrays.asList(found));
    }

    private static int count() {
        scan();
        return files.isEmpty() ? RECORDS.length : files.size();
    }

    private static int index() { return Math.floorMod(Settings.get("track"), count()); }

    /** Название песни: 0 - текущая, -1 - предыдущая, 1 - следующая */
    public static String name(int offset) {
        int i = Math.floorMod(index() + offset, count());
        if (files.isEmpty()) return RECORDS[i];
        String name = files.get(i).getName();
        name = name.substring(0, name.length() - 4);
        return name.length() > 14 ? name.substring(0, 13) + "." : name;
    }

    /** Секунды от начала играющей песни (с учётом скорости). */
    public static double seconds() { return position; }

    public static double duration() { return length; }

    /** Имя играющего файла без .ogg (для файла слов рядом) или null, если играет пластинка. */
    public static String currentBase() {
        if (source == null || files.isEmpty()) return null;
        String name = files.get(index()).getName();
        return name.substring(0, name.length() - 4);
    }

    public static boolean playing() { return record != null || source != null; }

    public static void stop() {
        if (record != null) Minecraft.getMinecraft().getSoundHandler().stopSound(record);
        if (source != null && system != null) {
            system.stop(source);
            system.removeSource(source);
        }
        record = null;
        source = null;
        position = 0;
    }

    public static void play() {
        stop();
        scanned = 0;
        int i = index();
        float volume = Settings.get("musicVolume") / 100f, speed = Settings.get("musicSpeed") / 100f;
        started = lastTime = System.currentTimeMillis();

        if (files.isEmpty()) {
            SoundEvent[] all = {SoundEvents.RECORD_13, SoundEvents.RECORD_CAT, SoundEvents.RECORD_BLOCKS, SoundEvents.RECORD_CHIRP,
                    SoundEvents.RECORD_FAR, SoundEvents.RECORD_MALL, SoundEvents.RECORD_MELLOHI, SoundEvents.RECORD_STAL,
                    SoundEvents.RECORD_STRAD, SoundEvents.RECORD_WARD, SoundEvents.RECORD_WAIT};
            length = SECONDS[i];
            record = new Track(all[i], volume, speed);
            Minecraft.getMinecraft().getSoundHandler().playSound(record);
            return;
        }

        File file = files.get(i);
        length = OggInfo.seconds(file);
        if (length <= 0) {
            message(file.getName() + ": это не OGG Vorbis, переконвертируй файл");
            return;
        }
        try {
            system = soundSystem();
            if (system == null) {
                message("Звук игры ещё не запущен");
                return;
            }
            source = "teamvisuals_" + (counter++);
            system.newStreamingSource(true, source, file.toURI().toURL(), "music.ogg", false,
                    0, 0, 0, SoundSystemConfig.ATTENUATION_NONE, 0);
            system.setVolume(source, volume);
            system.setPitch(source, speed);
            system.play(source);
        } catch (Exception e) {
            source = null;
            message("Не удалось включить " + file.getName());
        }
    }

    public static void skip(int direction) {
        Settings.set("track", Math.floorMod(index() + direction, count()));
        play();
    }

    /** Применить новую громкость и скорость */
    public static void apply() {
        if (source != null) {
            system.setVolume(source, Settings.get("musicVolume") / 100f);
            system.setPitch(source, Settings.get("musicSpeed") / 100f);
        } else if (record != null) {
            play(); // пластинку приходится начинать заново
        }
    }

    /** Доля проигранного 0..1 */
    public static float progress() {
        return playing() && length > 0 ? (float) Math.min(1.0, position / length) : 0;
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !playing()) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.world == null || mc.player == null) {
            stop();
            return;
        }
        long now = System.currentTimeMillis();
        position += (now - lastTime) / 1000.0 * Settings.get("musicSpeed") / 100.0;
        lastTime = now;

        boolean ended = position >= length + 1;
        if (source != null) {
            // звук держим рядом с игроком, чтобы он не уезжал в одно ухо
            system.setPosition(source, (float) mc.player.posX, (float) mc.player.posY, (float) mc.player.posZ);
            if (now - started > 2000 && !system.playing(source)) ended = true;
        }
        if (!ended) return;
        if (now - started > 4000) skip(1); // следующая песня
        else stop();
    }

    // Звуковая система игры скрыта, ищем поля по типу
    private static SoundSystem soundSystem() throws IllegalAccessException {
        Object manager = find(Minecraft.getMinecraft().getSoundHandler(), SoundManager.class);
        return manager == null ? null : (SoundSystem) find(manager, SoundSystem.class);
    }

    private static Object find(Object owner, Class<?> type) throws IllegalAccessException {
        for (Field field : owner.getClass().getDeclaredFields()) {
            if (type.isAssignableFrom(field.getType())) {
                field.setAccessible(true);
                return field.get(owner);
            }
        }
        return null;
    }

    private static void message(String text) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player != null) mc.player.sendMessage(new TextComponentString("[Music] " + text));
    }
}
