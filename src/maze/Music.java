/**
 * ES234317-Algorithm and Data Structures
 * Semester Ganjil, 2026/2027
 * Group Capstone Project
 * Group #10
 * 1 - 5026251034 - Damayanti Erry Putri (damayantierry)
 * 2 - 5026251198 - Adianto Baskoro (Adiantoo)
 * 3 - 5026251214 - Aditya Chandra (kanggendong419-coder)
 */

package maze;

import java.util.EnumMap;
import java.util.Map;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

/**
 * Musik latar chiptune yang dibuat dari kode (melodi gelombang kotak + bass segitiga + hi-hat).
 * Setiap tema diputar berulang di thread sendiri. Ikut dimatikan dengan tombol M.
 */
final class Music {
    enum Theme { TITLE, CHAPTER1, CHAPTER2, CHAPTER3, STORM }

    private static final float RATE = 22050f;
    private static final AudioFormat FORMAT = new AudioFormat(RATE, 16, 1, true, false);
    private static final Map<Theme, byte[]> CACHE = new EnumMap<>(Theme.class);
    private static volatile Theme current;
    private static Thread player;

    private Music() {}

    /** Ganti musik latar. null = diam. */
    static synchronized void play(Theme theme) {
        current = theme;
        if (player == null && theme != null) {
            player = new Thread(Music::loop, "maze-music");
            player.setDaemon(true);
            player.start();
        }
    }

    static void stop() { play(null); }

    private static void loop() {
        try (SourceDataLine line = AudioSystem.getSourceDataLine(FORMAT)) {
            line.open(FORMAT, 8192);
            line.start();
            byte[] silence = new byte[2048];
            Theme playing = null;
            byte[] pcm = null;
            int pos = 0;
            while (true) {
                Theme want = current;
                if (want == null || !Sound.enabled()) {
                    line.write(silence, 0, silence.length);
                    playing = null;
                    continue;
                }
                if (want != playing) {
                    playing = want;
                    pcm = track(want);
                    pos = 0;
                }
                int n = Math.min(2048, pcm.length - pos);
                line.write(pcm, pos, n);
                pos += n;
                if (pos >= pcm.length) pos = 0;
            }
        } catch (Exception noAudio) {
            // Tidak ada perangkat audio: game tetap jalan tanpa musik.
        }
    }

    private static byte[] track(Theme theme) {
        synchronized (CACHE) {
            return CACHE.computeIfAbsent(theme, Music::compose);
        }
    }

    /** Pola tiap tema: tempo, melodi per not 1/8 (0 = istirahat), bass per ketukan. */
    private static byte[] compose(Theme theme) {
        return switch (theme) {
            case TITLE -> render(132,
                new int[] {72, 0, 76, 79, 84, 0, 79, 76, 74, 0, 77, 81, 86, 0, 81, 77,
                           76, 0, 79, 83, 88, 0, 83, 79, 77, 0, 81, 84, 89, 84, 81, 77},
                new int[] {48, 48, 55, 55, 50, 50, 57, 57, 52, 52, 59, 59, 53, 53, 60, 60});
            case CHAPTER1 -> render(140,
                new int[] {67, 71, 74, 71, 79, 0, 74, 0, 69, 72, 76, 72, 81, 0, 76, 0,
                           71, 74, 79, 74, 83, 0, 79, 0, 72, 76, 79, 76, 84, 83, 81, 79},
                new int[] {43, 50, 43, 50, 45, 52, 45, 52, 47, 54, 47, 54, 48, 55, 50, 57});
            case CHAPTER2 -> render(150,
                new int[] {69, 0, 72, 0, 76, 75, 76, 0, 69, 0, 72, 0, 77, 76, 74, 0,
                           67, 0, 71, 0, 74, 72, 71, 0, 68, 71, 74, 77, 76, 0, 0, 0},
                new int[] {45, 45, 45, 45, 41, 41, 41, 41, 43, 43, 43, 43, 40, 40, 44, 44});
            case CHAPTER3 -> render(172,
                new int[] {64, 67, 71, 76, 74, 71, 67, 71, 64, 67, 72, 76, 74, 72, 67, 72,
                           62, 66, 69, 74, 72, 69, 66, 69, 63, 66, 71, 75, 78, 75, 71, 66},
                new int[] {40, 52, 40, 52, 36, 48, 36, 48, 38, 50, 38, 50, 35, 47, 35, 47});
            case STORM -> render(184,
                new int[] {76, 0, 79, 0, 82, 0, 85, 0, 75, 0, 78, 0, 81, 0, 84, 0,
                           74, 77, 80, 83, 86, 83, 80, 77, 73, 76, 79, 82, 85, 82, 79, 76},
                new int[] {40, 40, 40, 40, 41, 41, 41, 41, 40, 40, 40, 40, 39, 39, 39, 39});
        };
    }

    private static double freq(int midi) {
        return 440.0 * Math.pow(2, (midi - 69) / 12.0);
    }

    /** Campur melodi, bass, dan hi-hat jadi satu loop PCM 16-bit. */
    private static byte[] render(int bpm, int[] lead, int[] bass) {
        double eighth = 60.0 / bpm / 2;
        int stepSamples = (int) Math.round(eighth * RATE);
        int total = stepSamples * lead.length;
        double[] mix = new double[total];
        java.util.Random noise = new java.util.Random(7);

        for (int i = 0; i < lead.length; i++) {
            int start = i * stepSamples;
            if (lead[i] > 0) {
                double f = freq(lead[i]);
                int len = (int) (stepSamples * 0.9);
                for (int k = 0; k < len; k++) {
                    double phase = (k * f / RATE) % 1.0;
                    double env = Math.min(1, k / 60.0) * (1 - 0.6 * k / (double) len);
                    mix[start + k] += (phase < 0.25 ? 1 : -1) * 0.085 * env;
                }
            }
            // Hi-hat pendek di setiap not 1/8, lebih keras di ketukan.
            int hat = Math.min(stepSamples, 350);
            double hatVol = i % 2 == 0 ? 0.035 : 0.02;
            for (int k = 0; k < hat; k++) {
                mix[start + k] += (noise.nextDouble() * 2 - 1) * hatVol * (1 - k / (double) hat);
            }
        }
        for (int b = 0; b < bass.length; b++) {
            int start = b * stepSamples * 2;
            double f = freq(bass[b]);
            int len = (int) (stepSamples * 2 * 0.92);
            for (int k = 0; k < len && start + k < total; k++) {
                double phase = (k * f / RATE) % 1.0;
                double tri = 4 * Math.abs(phase - 0.5) - 1;
                double env = Math.min(1, k / 80.0) * (1 - 0.35 * k / (double) len);
                mix[start + k] += tri * 0.13 * env;
            }
        }

        byte[] out = new byte[total * 2];
        for (int i = 0; i < total; i++) {
            double v = Math.max(-1, Math.min(1, mix[i]));
            short s = (short) (v * Short.MAX_VALUE);
            out[2 * i] = (byte) (s & 0xFF);
            out[2 * i + 1] = (byte) ((s >> 8) & 0xFF);
        }
        return out;
    }
}
