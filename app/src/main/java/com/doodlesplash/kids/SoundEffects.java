package com.doodlesplash.kids;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Generates gentle, playful sound effects purely via PCM synthesis so the APK
 * needs zero external audio assets.
 */
public final class SoundEffects {
    private static final String PREFS_NAME = "doodle_splash_prefs";
    private static final String KEY_MUTED = "sound_muted";
    private static final int SAMPLE_RATE = 22050;

    private final SharedPreferences prefs;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean muted;

    public SoundEffects(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        this.muted = prefs.getBoolean(KEY_MUTED, false);
    }

    public boolean isMuted() {
        return muted;
    }

    public boolean toggleMute() {
        muted = !muted;
        prefs.edit().putBoolean(KEY_MUTED, muted).apply();
        if (!muted) {
            playPop();
        }
        return muted;
    }

    public void playPop() {
        playToneAsync(520.0, 920.0, 75, 0.22f, false);
    }

    public void playStamp() {
        playToneAsync(390.0, 680.0, 110, 0.25f, false);
    }

    public void playFill() {
        playToneAsync(320.0, 760.0, 140, 0.22f, true);
    }

    public void playUndo() {
        playToneAsync(520.0, 260.0, 110, 0.18f, false);
    }

    public void playClear() {
        playToneAsync(620.0, 190.0, 200, 0.20f, false);
    }

    public void playSparkle() {
        if (muted) return;
        executor.execute(() -> {
            double[] notes = {1046.5, 1318.5, 1568.0};
            playSequence(notes, 55, 0.14f);
        });
    }

    public void playCelebration() {
        if (muted) return;
        executor.execute(() -> {
            double[] notes = {523.25, 659.25, 783.99, 1046.5};
            playSequence(notes, 110, 0.22f);
        });
    }

    private void playToneAsync(double startFreq, double endFreq, int durationMs,
                               float volume, boolean bubbleWobble) {
        if (muted) return;
        executor.execute(() -> {
            int numSamples = (SAMPLE_RATE * durationMs) / 1000;
            short[] pcm = new short[numSamples];
            double phase = 0.0;
            for (int i = 0; i < numSamples; i++) {
                double t = (double) i / numSamples;
                double freq = startFreq + (endFreq - startFreq) * t;
                if (bubbleWobble) {
                    freq += Math.sin(t * Math.PI * 6.0) * 35.0;
                }
                phase += (2.0 * Math.PI * freq) / SAMPLE_RATE;
                double env = Math.sin(t * Math.PI) * (1.0 - 0.35 * t);
                double sample = Math.sin(phase) * env * volume;
                pcm[i] = (short) (sample * Short.MAX_VALUE);
            }
            writePcm(pcm);
        });
    }

    private void playSequence(double[] freqs, int noteMs, float volume) {
        int noteSamples = (SAMPLE_RATE * noteMs) / 1000;
        short[] pcm = new short[noteSamples * freqs.length];
        for (int n = 0; n < freqs.length; n++) {
            double freq = freqs[n];
            double phase = 0.0;
            int offset = n * noteSamples;
            for (int i = 0; i < noteSamples; i++) {
                double t = (double) i / noteSamples;
                phase += (2.0 * Math.PI * freq) / SAMPLE_RATE;
                double env = Math.min(1.0, t * 8.0) * (1.0 - t);
                double wave = Math.sin(phase) + 0.25 * Math.sin(phase * 2.0);
                pcm[offset + i] = (short) (wave * 0.8 * env * volume * Short.MAX_VALUE);
            }
        }
        writePcm(pcm);
    }

    private void writePcm(short[] pcm) {
        if (muted || pcm.length == 0) return;
        AudioTrack track = null;
        try {
            int bufferBytes = pcm.length * 2;
            track = new AudioTrack.Builder()
                    .setAudioAttributes(new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build())
                    .setAudioFormat(new AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build())
                    .setBufferSizeInBytes(bufferBytes)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build();
            track.write(pcm, 0, pcm.length);
            track.play();
            long waitMs = Math.max(40L, (pcm.length * 1000L) / SAMPLE_RATE + 30L);
            Thread.sleep(waitMs);
        } catch (Throwable ignored) {
            // Audio output may be unavailable on headless devices; silently skip.
        } finally {
            if (track != null) {
                try {
                    track.release();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    public void release() {
        executor.shutdownNow();
    }
}
