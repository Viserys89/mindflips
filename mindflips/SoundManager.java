package mindflips;

import java.io.InputStream;
import javax.sound.sampled.*;

public class SoundManager {
    public static void play(String soundName) {
        try {
            // Membaca file audio dari folder 'resources' di dalam src
            InputStream audioSrc = SoundManager.class.getResourceAsStream("/resources/" + soundName);
            if (audioSrc == null) {
                return;
            }
            // Mengubah stream menjadi format yang bisa dimainkan Java
            InputStream bufferedIn = new java.io.BufferedInputStream(audioSrc);
            AudioInputStream audioIn = AudioSystem.getAudioInputStream(bufferedIn);
            Clip clip = AudioSystem.getClip();
            clip.open(audioIn);
            clip.start();
        } catch (Exception e) {
            System.err.println("Gagal memutar audio: " + e.getMessage());
        }
    }
}