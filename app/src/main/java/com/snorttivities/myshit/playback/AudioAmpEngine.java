package com.snorttivities.myshit.playback;

import android.media.audiofx.DynamicsProcessing;
import android.media.audiofx.Equalizer;
import android.media.audiofx.LoudnessEnhancer;
import android.os.Build;
import android.util.Log;

public class AudioAmpEngine {
    private static final String TAG = "AudioAmpEngine";

    private LoudnessEnhancer loudnessEnhancer;
    private Equalizer equalizer;
    private DynamicsProcessing dynamicsProcessing;

    private int maxCapPercent = 200;
    private int currentBoostPercent = 100;
    private boolean ampEnabled = true;
    private boolean clipGuardEnabled = true;

    public synchronized void attach(int audioSessionId) {
        if (audioSessionId <= 0) {
            return;
        }
        release();

        try {
            loudnessEnhancer = new LoudnessEnhancer(audioSessionId);
            loudnessEnhancer.setEnabled(false);
        } catch (RuntimeException error) {
            Log.w(TAG, "LoudnessEnhancer unavailable", error);
            loudnessEnhancer = null;
        }

        try {
            equalizer = new Equalizer(0, audioSessionId);
            equalizer.setEnabled(true);
        } catch (RuntimeException error) {
            Log.w(TAG, "Equalizer unavailable", error);
            equalizer = null;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                DynamicsProcessing.Config.Builder builder =
                        new DynamicsProcessing.Config.Builder(
                                DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION,
                                2, false, 0, false, 0, false, 0, true);
                dynamicsProcessing = new DynamicsProcessing(0, audioSessionId, builder.build());
                DynamicsProcessing.Limiter limiter = new DynamicsProcessing.Limiter(
                        clipGuardEnabled, true, 0,
                        2.0f, 50.0f, 10.0f, -1.0f, 0.0f);
                dynamicsProcessing.setLimiterAllChannelsTo(limiter);
                dynamicsProcessing.setEnabled(clipGuardEnabled);
            } catch (RuntimeException error) {
                Log.w(TAG, "DynamicsProcessing limiter unavailable", error);
                if (dynamicsProcessing != null) {
                    try {
                        dynamicsProcessing.release();
                    } catch (RuntimeException ignored) {
                        // Best-effort cleanup for an optional platform effect.
                    }
                    dynamicsProcessing = null;
                }
            }
        }

        applyBoostInternal();
    }

    public synchronized void setAmpEnabled(boolean enabled) {
        ampEnabled = enabled;
        applyBoostInternal();
    }

    public synchronized void setMaxCapPercent(int capPercent) {
        maxCapPercent = Math.max(100, Math.min(200, capPercent));
        if (currentBoostPercent > maxCapPercent) {
            currentBoostPercent = maxCapPercent;
        }
        applyBoostInternal();
    }

    public synchronized void setClipGuardEnabled(boolean enabled) {
        clipGuardEnabled = enabled;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && dynamicsProcessing != null) {
            try {
                dynamicsProcessing.setEnabled(enabled);
            } catch (RuntimeException error) {
                Log.w(TAG, "Failed to toggle Clip Guard", error);
            }
        }
    }

    public synchronized void setBoostPercent(int percent) {
        currentBoostPercent = Math.max(0, Math.min(maxCapPercent, percent));
        applyBoostInternal();
    }

    public synchronized void applyEqPreset(String presetName) {
        if (equalizer == null) {
            return;
        }
        try {
            short bands = equalizer.getNumberOfBands();
            short[] range = equalizer.getBandLevelRange();
            short min = range[0];
            short max = range[1];

            int[] targetMb;
            if ("NOLA Bounce".equals(presetName)) {
                targetMb = new int[]{600, 350, -100, 250, 450};
            } else if ("Velvet Lounge".equals(presetName)) {
                targetMb = new int[]{250, 150, 100, 200, -100};
            } else if ("Bass Boost".equals(presetName)) {
                targetMb = new int[]{800, 500, 0, 0, 100};
            } else {
                targetMb = new int[]{0, 0, 0, 0, 0};
            }

            for (short i = 0; i < bands; i++) {
                int raw = i < targetMb.length ? targetMb[i] : 0;
                short clamped = (short) Math.max(min, Math.min(max, raw));
                equalizer.setBandLevel(i, clamped);
            }
        } catch (RuntimeException error) {
            Log.w(TAG, "Failed to apply EQ preset", error);
        }
    }

    private void applyBoostInternal() {
        if (loudnessEnhancer == null) {
            return;
        }
        try {
            if (!ampEnabled || currentBoostPercent <= 100) {
                loudnessEnhancer.setTargetGain(0);
                loudnessEnhancer.setEnabled(false);
            } else {
                int gainMb = Math.min(1000, (currentBoostPercent - 100) * 10);
                loudnessEnhancer.setTargetGain(gainMb);
                loudnessEnhancer.setEnabled(true);
            }
        } catch (RuntimeException error) {
            Log.w(TAG, "Failed to set target gain", error);
        }
    }

    public synchronized void release() {
        if (loudnessEnhancer != null) {
            try {
                loudnessEnhancer.release();
            } catch (RuntimeException ignored) {
                // Best-effort cleanup for an optional platform effect.
            }
            loudnessEnhancer = null;
        }
        if (equalizer != null) {
            try {
                equalizer.release();
            } catch (RuntimeException ignored) {
                // Best-effort cleanup for an optional platform effect.
            }
            equalizer = null;
        }
        if (dynamicsProcessing != null) {
            try {
                dynamicsProcessing.release();
            } catch (RuntimeException ignored) {
                // Best-effort cleanup for an optional platform effect.
            }
            dynamicsProcessing = null;
        }
    }
}
