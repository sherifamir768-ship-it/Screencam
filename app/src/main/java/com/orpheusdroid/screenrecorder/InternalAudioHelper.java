package com.orpheusdroid.screenrecorder;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioPlaybackCaptureConfiguration;
import android.media.AudioRecord;
import android.media.projection.MediaProjection;
import android.os.Build;
import android.preference.PreferenceManager;

public class InternalAudioHelper {
    public static boolean isInternalAudioEnabled(Context ctx) {
        if (ctx == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return false;
        }
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(ctx);
        return prefs.getBoolean("internal_audio", false);
    }

    public static AudioRecord createInternalAudioRecord(Context ctx, MediaProjection projection, int sampleRate) {
        if (ctx == null || projection == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return null;
        }
        try {
            AudioPlaybackCaptureConfiguration config =
                    new AudioPlaybackCaptureConfiguration.Builder(projection)
                            .addMatchingUsage(AudioAttributes.USAGE_MEDIA)
                            .addMatchingUsage(AudioAttributes.USAGE_GAME)
                            .build();

            AudioFormat format = new AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate > 0 ? sampleRate : 44100)
                    .setChannelMask(AudioFormat.CHANNEL_IN_MONO)
                    .build();

            int sr = format.getSampleRate();
            int minBuf = AudioRecord.getMinBufferSize(
                    sr,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
            );
            if (minBuf <= 0) {
                minBuf = sr * 2;
            }

            return new AudioRecord.Builder()
                    .setAudioFormat(format)
                    .setBufferSizeInBytes(minBuf * 2)
                    .setAudioPlaybackCaptureConfig(config)
                    .build();
        } catch (Throwable t) {
            return null;
        }
    }

    public static void tryInitHook(Context ctx, MediaProjection projection) {
        if (isInternalAudioEnabled(ctx) && projection != null) {
            AudioRecord rec = createInternalAudioRecord(ctx, projection, 44100);
            if (rec != null) {
                try {
                    rec.release();
                } catch (Throwable ignored) {
                }
            }
        }
    }
}
