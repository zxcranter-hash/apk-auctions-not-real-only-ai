package com.teamvisuals.visuals;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;

/** Длина OGG Vorbis файла: нужна для полоски прогресса. */
public class OggInfo {

    /** Секунды, или 0 если это не OGG Vorbis. */
    public static double seconds(File file) {
        try (RandomAccessFile in = new RandomAccessFile(file, "r")) {
            byte[] head = new byte[(int) Math.min(4096, in.length())];
            in.readFully(head);
            long rate = 0;
            for (int i = 0; i + 16 <= head.length; i++) {
                if (head[i] == 1 && matches(head, i + 1, "vorbis")) {
                    rate = number(head, i + 12, 4);
                    break;
                }
            }
            if (rate <= 0) return 0;

            byte[] tail = new byte[(int) Math.min(65536, in.length())];
            in.seek(in.length() - tail.length);
            in.readFully(tail);
            for (int i = tail.length - 14; i >= 0; i--) {
                if (matches(tail, i, "OggS")) return number(tail, i + 6, 8) / (double) rate;
            }
        } catch (IOException e) {
            return 0;
        }
        return 0;
    }

    private static boolean matches(byte[] data, int from, String text) {
        for (int i = 0; i < text.length(); i++) {
            if (data[from + i] != text.charAt(i)) return false;
        }
        return true;
    }

    private static long number(byte[] data, int from, int bytes) {
        long value = 0;
        for (int i = bytes - 1; i >= 0; i--) value = (value << 8) | (data[from + i] & 0xFF);
        return value;
    }
}
