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

import javax.sound.sampled.*;
import java.io.File;

public class SoundEffects {

    private static Clip currentClip;

    public static void play(String filename) {
        try {
            // Hentikan sound sebelumnya jika masih berjalan
            stop();

            File file = new File("src/sounds/" + filename);

            AudioInputStream audio =
                    AudioSystem.getAudioInputStream(file);

            Clip clip = AudioSystem.getClip();
            clip.open(audio);

            currentClip = clip;

            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    clip.close();

                    if (currentClip == clip) {
                        currentClip = null;
                    }
                }
            });

            clip.start();

        } catch (Exception e) {
            System.out.println("Sound error: " + e.getMessage());
        }
    }

    public static void stop() {
        if (currentClip != null && currentClip.isRunning()) {
            currentClip.stop();
        }

        if (currentClip != null) {
            currentClip.close();
            currentClip = null;
        }
    }
}

