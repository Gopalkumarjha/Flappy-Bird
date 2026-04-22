package flappybird;

import javax.sound.sampled.*;

/**
 * SoundManager – generates simple synthesized sound effects using
 * javax.sound.sampled so no external audio files are required.
 *
 * Each effect is played on a daemon thread to avoid blocking the game loop.
 */
public class SoundManager {

    private boolean enabled = true;

    // ── Public sound triggers ─────────────────────────────────────────────────

    public void playJump()      { if (enabled) playTone(880, 80,  0.3f); }
    public void playScore()     { if (enabled) playTone(1200, 120, 0.4f); }
    public void playCollision() { if (enabled) playNoise(250, 0.5f); }
    public void playWing()      { /* optional – very quiet tick */ }

    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public boolean isEnabled()              { return enabled; }

    // ── Synthesis helpers ─────────────────────────────────────────────────────

    /**
     * Play a pure sine-wave tone.
     *
     * @param frequencyHz  pitch in Hz
     * @param durationMs   duration in milliseconds
     * @param volume       amplitude 0..1
     */
    private void playTone(int frequencyHz, int durationMs, float volume) {
        Thread t = new Thread(() -> {
            try {
                AudioFormat format = new AudioFormat(44100, 16, 1, true, false);
                int numSamples = (44100 * durationMs) / 1000;
                byte[] buf = new byte[numSamples * 2];

                for (int i = 0; i < numSamples; i++) {
                    // Sine wave with simple linear decay envelope
                    double envelope = 1.0 - ((double) i / numSamples);
                    double angle    = 2.0 * Math.PI * frequencyHz * i / 44100.0;
                    short  sample   = (short)(Short.MAX_VALUE * volume * envelope * Math.sin(angle));
                    buf[i * 2]     = (byte)(sample & 0xFF);
                    buf[i * 2 + 1] = (byte)((sample >> 8) & 0xFF);
                }

                try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
                    line.open(format);
                    line.start();
                    line.write(buf, 0, buf.length);
                    line.drain();
                }
            } catch (Exception ignored) {
                // Audio not available on all headless environments – silently skip
            }
        });
        t.setDaemon(true);
        t.start();
    }

    /**
     * Play a short burst of white noise (used for collision).
     */
    private void playNoise(int durationMs, float volume) {
        Thread t = new Thread(() -> {
            try {
                AudioFormat format = new AudioFormat(44100, 16, 1, true, false);
                int numSamples = (44100 * durationMs) / 1000;
                byte[] buf = new byte[numSamples * 2];

                java.util.Random rng = new java.util.Random();
                for (int i = 0; i < numSamples; i++) {
                    double envelope = 1.0 - ((double) i / numSamples);
                    short  sample   = (short)(Short.MAX_VALUE * volume * envelope
                                             * (rng.nextDouble() * 2 - 1));
                    buf[i * 2]     = (byte)(sample & 0xFF);
                    buf[i * 2 + 1] = (byte)((sample >> 8) & 0xFF);
                }

                try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
                    line.open(format);
                    line.start();
                    line.write(buf, 0, buf.length);
                    line.drain();
                }
            } catch (Exception ignored) {}
        });
        t.setDaemon(true);
        t.start();
    }
}
