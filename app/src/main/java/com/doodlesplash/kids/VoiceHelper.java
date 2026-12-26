package com.doodlesplash.kids;

import android.content.Context;
import android.speech.tts.TextToSpeech;
import java.util.Locale;

/**
 * Optional voice prompt helper backed by Android's built-in TextToSpeech
 * engine (zero bundled audio assets). Gracefully no-ops if TTS is absent or muted.
 */
public final class VoiceHelper {
    private TextToSpeech tts;
    private volatile boolean ready = false;
    private String pendingText;
    private final SoundEffects sfx;

    public VoiceHelper(Context context, SoundEffects sfx) {
        this.sfx = sfx;
        try {
            tts = new TextToSpeech(context.getApplicationContext(), status -> {
                if (status == TextToSpeech.SUCCESS && tts != null) {
                    int lang = tts.setLanguage(Locale.US);
                    if (lang != TextToSpeech.LANG_MISSING_DATA
                            && lang != TextToSpeech.LANG_NOT_SUPPORTED) {
                        tts.setPitch(1.12f);
                        tts.setSpeechRate(0.92f);
                        ready = true;
                        if (pendingText != null) {
                            String toSpeak = pendingText;
                            pendingText = null;
                            speak(toSpeak);
                        }
                    }
                }
            });
        } catch (Throwable ignored) {
            tts = null;
        }
    }

    public void speak(String text) {
        if (text == null || text.isEmpty()) return;
        if (sfx != null && sfx.isMuted()) return;
        if (!ready || tts == null) {
            pendingText = text;
            return;
        }
        try {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "doodle_prompt");
        } catch (Throwable ignored) {
        }
    }

    public void stop() {
        pendingText = null;
        if (tts != null) {
            try {
                tts.stop();
            } catch (Throwable ignored) {
            }
        }
    }

    public void release() {
        stop();
        if (tts != null) {
            try {
                tts.shutdown();
            } catch (Throwable ignored) {
            }
            tts = null;
        }
        ready = false;
    }
}
