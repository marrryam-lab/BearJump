import javax.sound.sampled.*;

/**
 * SoundUtil generates simple beep tones in code.
 *
 * we're generating a sine wave for a short
 * duration and playing it directly through the speakers.
 *
 * jumpSound() -> short high beep
 * hitSound() -> short low buzz (game over)
 */
public class SoundUtil {

    // Plays a tone of a given frequency (Hz) for a given duration (ms)
    public static void playTone(int frequencyHz, int durationMs) {
        try {
            float sampleRate = 44100;
            byte[] buffer = new byte[(int) (sampleRate * durationMs / 1000)];

            for (int i = 0; i < buffer.length; i++) {
                double angle = 2.0 * Math.PI * i * frequencyHz / sampleRate;
                buffer[i] = (byte) (Math.sin(angle) * 80); // 80 = volume
            }

            AudioFormat format = new AudioFormat(sampleRate, 8, 1, true, true);
            SourceDataLine line = AudioSystem.getSourceDataLine(format);
            line.open(format);
            line.start();
            line.write(buffer, 0, buffer.length);
            line.drain();
            line.close();
        } catch (Exception e) {
            // If sound fails (e.g. no audio device), just ignore it.
            // The game should still work fine without sound.
            System.out.println("Sound could not be played: " + e.getMessage());
        }
    }

    public static void jumpSound() {
        // Run on a separate thread so it doesn't pause the game loop
        new Thread(() -> playTone(880, 80)).start();
    }

    public static void hitSound() {
        new Thread(() -> playTone(150, 300)).start();
    }
}
