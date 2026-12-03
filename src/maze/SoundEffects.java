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

