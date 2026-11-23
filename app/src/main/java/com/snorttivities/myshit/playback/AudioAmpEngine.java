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
        release();
        if (audioSessionId <= 0) {
            return;
        }
        try {
            loudnessEnhancer = new LoudnessEnhancer(audioSessionId);
            loudnessEnhancer.setEnabled(ampEnabled && currentBoostPercent > 100);
        } catch (Throwable t) {
            Log.w(TAG, "LoudnessEnhancer unavailable", t);
        }

        try {
            equalizer = new Equalizer(0, audioSessionId);
            equalizer.setEnabled(true);
        } catch (Throwable t) {
            Log.w(TAG, "Equalizer unavailable", t);
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                DynamicsProcessing.Config.Builder builder =
                        new DynamicsProcessing.Config.Builder(
                                DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION,
                                2,
                                false, 0,
                                false, 0,
                                false, 0,
                                true
                        );
                dynamicsProcessing = new DynamicsProcessing(0, audioSessionId, builder.build());
                DynamicsProcessing.Limiter limiter = new DynamicsProcessing.Limiter(
                        true,
                        true,
                        0,
                        2.0f,
                        50.0f,
                        10.0f,
                        -1.0f,
                        0.0f
                );
                dynamicsProcessing.setLimiterAllChannelsTo(limiter);
                dynamicsProcessing.setEnabled(clipGuardEnabled);
            } catch (Throwable t) {
                Log.w(TAG, "DynamicsProcessing limiter unavailable", t);
            }
        }

        applyBoostInternal();
    }

    public synchronized void setAmpEnabled(boolean enabled) {
        this.ampEnabled = enabled;
        applyBoostInternal();
    }

    public synchronized void setMaxCapPercent(int capPercent) {
        this.maxCapPercent = Math.max(100, Math.min(200, capPercent));
        if (currentBoostPercent > maxCapPercent) {
            currentBoostPercent = maxCapPercent;
        }
        applyBoostInternal();
    }

    public synchronized void setClipGuardEnabled(boolean enabled) {
        this.clipGuardEnabled = enabled;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && dynamicsProcessing != null) {
            try {
                dynamicsProcessing.setEnabled(enabled);
            } catch (Throwable t) {
                Log.w(TAG, "Failed to toggle Clip Guard", t);
            }
        }
    }

    public synchronized void setBoostPercent(int percent) {
        int clamped = Math.max(0, Math.min(maxCapPercent, percent));
        this.currentBoostPercent = clamped;
        applyBoostInternal();
    }

    public synchronized void applyEqPreset(String presetName) {
        if (equalizer == null) return;
        try {
            short bands = equalizer.getNumberOfBands();
            short[] range = equalizer.getBandLevelRange();
            short min = range[0];
            short max = range[1];

            int[] targetMb;
            switch (presetName) {
                case "NOLA Bounce":
                    targetMb = new int[]{600, 350, -100, 250, 450};
                    break;
                case "Velvet Lounge":
                    targetMb = new int[]{250, 150, 100, 200, -100};
                    break;
                case "Bass Boost":
                    targetMb = new int[]{800, 500, 0, 0, 100};
                    break;
                default:
                    targetMb = new int[]{0, 0, 0, 0, 0};
                    break;
            }

            for (short i = 0; i < bands; i++) {
                int raw = i < targetMb.length ? targetMb[i] : 0;
                short clamped = (short) Math.max(min, Math.min(max, raw));
                equalizer.setBandLevel(i, clamped);
            }
        } catch (Throwable t) {
            Log.w(TAG, "Failed to apply EQ preset", t);
        }
    }

    private void applyBoostInternal() {
        if (loudnessEnhancer == null) return;
        try {
            if (!ampEnabled || currentBoostPercent <= 100) {
                loudnessEnhancer.setTargetGain(0);
                loudnessEnhancer.setEnabled(false);
            } else {
                int gainMb = (currentBoostPercent - 100) * 10;
                loudnessEnhancer.setTargetGain(gainMb);
                loudnessEnhancer.setEnabled(true);
            }
        } catch (Throwable t) {
            Log.w(TAG, "Failed to set target gain", t);
        }
    }

    public synchronized void release() {
        if (loudnessEnhancer != null) {
            try { loudnessEnhancer.release(); } catch (Throwable ignored) {}
            loudnessEnhancer = null;
        }
        if (equalizer != null) {
            try { equalizer.release(); } catch (Throwable ignored) {}
            equalizer = null;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && dynamicsProcessing != null) {
            try { dynamicsProcessing.release(); } catch (Throwable ignored) {}
            dynamicsProcessing = null;
        }
    }
}
