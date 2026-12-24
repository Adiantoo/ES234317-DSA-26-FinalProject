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
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

/**
 * Efek suara 8-bit yang dibuat langsung dari kode (gelombang kotak),
 * jadi tidak butuh file .wav. Suara diputar di thread terpisah supaya
 * game tidak macet saat suara sedang bunyi.
 */
final class Sound {
    enum Effect { START, MOVE, BUMP, HINT, RESTART, WIN, FIREWORK,
        SWORD, SHIELD, LASER, HURT, BLOCK, STORM, MONSTER_DOWN, STAR, UNLOCK, GAME_OVER, SELECT }

    private static final float RATE = 22050f;
    private static final AudioFormat FORMAT = new AudioFormat(RATE, 16, 1, true, false);
    private static final Map<Effect, byte[]> CACHE = new EnumMap<>(Effect.class);
    private static final ExecutorService PLAYER = Executors.newCachedThreadPool(task -> {
        Thread t = new Thread(task, "maze-sound");
        t.setDaemon(true);
        return t;
    });

    private static volatile boolean enabled = true;

    private Sound() {}

    static boolean enabled() { return enabled; }

    /** Nyalakan/matikan suara. Mengembalikan status baru. */
    static boolean toggle() {
        enabled = !enabled;
        return enabled;
    }

    /** Putar efek suara tanpa menunggu sampai selesai. */
    static void play(Effect effect) {
        if (!enabled) return;
        byte[] pcm;
        synchronized (CACHE) {
            pcm = CACHE.computeIfAbsent(effect, Sound::build);
        }
        PLAYER.execute(() -> write(pcm));
    }

    private static void write(byte[] pcm) {
        try (SourceDataLine line = AudioSystem.getSourceDataLine(FORMAT)) {
            line.open(FORMAT);
            line.start();
            line.write(pcm, 0, pcm.length);
            line.drain();
        } catch (Exception noAudio) {
            // Tidak ada perangkat audio: game tetap jalan tanpa suara.
        }
    }

    /**
     * Daftar nada untuk tiap efek. Tiap pasangan angka = {frekuensi Hz, durasi ms}.
     * Frekuensi 0 berarti jeda (diam).
     */
    private static byte[] build(Effect effect) {
        return switch (effect) {
            case MOVE -> tones(0.18f, 660, 35);
            case BUMP -> tones(0.22f, 130, 60, 98, 80);
            case START -> tones(0.20f, 523, 70, 659, 70, 784, 70, 1047, 140);
            case HINT -> tones(0.18f, 1319, 60, 1760, 110);
            case RESTART -> tones(0.20f, 784, 60, 523, 90);
            case SWORD -> tones(0.16f, 1400, 18, 1000, 18, 700, 22, 450, 30);
            case SHIELD -> tones(0.15f, 520, 40, 780, 40, 1040, 70);
            case LASER -> tones(0.07f, 1800, 25, 1500, 25, 1200, 30);
            case HURT -> tones(0.22f, 300, 60, 0, 20, 220, 90, 160, 120);
            case BLOCK -> tones(0.16f, 2093, 40, 2637, 70);
            case STORM -> tones(0.22f, 110, 90, 82, 120, 98, 90, 73, 260);
            case MONSTER_DOWN -> tones(0.18f, 880, 40, 660, 40, 440, 60, 330, 100);
            case STAR -> tones(0.18f, 1568, 60, 2093, 120);
            case UNLOCK -> tones(0.18f, 784, 80, 988, 80, 1175, 80, 1568, 220);
            case GAME_OVER -> tones(0.2f, 392, 160, 0, 40, 330, 160, 0, 40, 262, 420);
            case SELECT -> tones(0.14f, 988, 35, 1319, 55);
            case FIREWORK -> tones(0.14f, 1200, 22, 760, 22, 480, 30, 300, 45, 180, 70);
            case WIN -> tones(0.20f, 523, 90, 659, 90, 784, 90, 1047, 160, 0, 40, 784, 90, 1047, 320);
        };
    }

    /** Ubah daftar nada jadi data suara 16-bit (gelombang kotak + fade out). */
    private static byte[] tones(float volume, int... freqAndMs) {
        int total = 0;
        for (int i = 1; i < freqAndMs.length; i += 2) total += samples(freqAndMs[i]);
        byte[] out = new byte[total * 2];
        int pos = 0;
        for (int i = 0; i < freqAndMs.length; i += 2) {
            int freq = freqAndMs[i];
            int n = samples(freqAndMs[i + 1]);
            int attack = Math.min(n, samples(3));
            for (int k = 0; k < n; k++) {
                double value = 0;
                if (freq > 0) {
                    double phase = (k * freq / RATE) % 1.0;
                    double square = phase < 0.5 ? 1 : -1;
                    double env = k < attack ? (double) k / attack : 1.0 - 0.7 * (k - attack) / (double) (n - attack);
                    value = square * env * volume;
                }
                short sample = (short) (value * Short.MAX_VALUE);
                out[pos++] = (byte) (sample & 0xFF);
                out[pos++] = (byte) ((sample >> 8) & 0xFF);
            }
        }
        return out;
    }

    private static int samples(int ms) {
        return Math.round(RATE * ms / 1000f);
    }
}
