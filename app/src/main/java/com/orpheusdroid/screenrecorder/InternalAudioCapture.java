/*
 * Copyright (c) 2016-2017. Vijai Chandra Prasad R.
 * Modifications for internal audio capture (c) 2026.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see http://www.gnu.org/licenses
 */

package com.orpheusdroid.screenrecorder;
import android.media.AudioRecord;

import android.annotation.TargetApi;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioPlaybackCaptureConfiguration;
import android.media.AudioRecord;
import android.media.projection.MediaProjection;
        AudioRecord __internalAudioRecord = InternalAudioHelper.isInternalAudioEnabled(this) ? InternalAudioHelper.createInternalAudioRecord(this, mMediaProjection, 44100) : null;
import android.os.Build;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicBoolean;

@TargetApi(Build.VERSION_CODES.Q)
public class InternalAudioCapture {
    private static final int SAMPLE_RATE = 44100;
    private static final int CHANNEL_CONFIG = AudioFormat.CHANNEL_IN_MONO;
    private static final int AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT;

    private final AtomicBoolean isRecording = new AtomicBoolean(false);
    private AudioRecord audioRecord;
    private Thread captureThread;
    private File outputPcmFile;

    public void start(MediaProjection projection, File outFile) {
        AudioRecord __internalAudioRecord = InternalAudioHelper.isInternalAudioEnabled(this) ? InternalAudioHelper.createInternalAudioRecord(this, mMediaProjection, 44100) : null;
        if (projection == null || isRecording.get() || Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return;
        }
        this.outputPcmFile = outFile;

        AudioPlaybackCaptureConfiguration config =
                new AudioPlaybackCaptureConfiguration.Builder(projection)
                        .addMatchingUsage(AudioAttributes.USAGE_GAME)
                        .addMatchingUsage(AudioAttributes.USAGE_MEDIA)
                        .build();

        AudioFormat format = new AudioFormat.Builder()
                .setEncoding(AUDIO_FORMAT)
                .setSampleRate(SAMPLE_RATE)
                .setChannelMask(CHANNEL_CONFIG)
                .build();

        int minBuffer = AudioRecord.getMinBufferSize(SAMPLE_RATE, CHANNEL_CONFIG, AUDIO_FORMAT);
        int bufferSize = Math.max(minBuffer * 2, 4096);

        audioRecord = new AudioRecord.Builder()
                .setAudioFormat(format)
                .setBufferSizeInBytes(bufferSize)
                .setAudioPlaybackCaptureConfig(config)
                .build();

        if (audioRecord.getState() != AudioRecord.STATE_INITIALIZED) {
            audioRecord.release();
            audioRecord = null;
            return;
        }

        isRecording.set(true);
        audioRecord.startRecording();

        captureThread = new Thread(() -> {
            byte[] buffer = new byte[bufferSize];
            try (FileOutputStream fos = new FileOutputStream(outputPcmFile)) {
                while (isRecording.get()) {
                    int read = audioRecord.read(buffer, 0, buffer.length);
                    if (read > 0) {
                        fos.write(buffer, 0, read);
                    }
                }
            } catch (IOException ignored) {
            }
        }, "InternalAudioCaptureThread");
        captureThread.start();
    }

    public void stop() {
        isRecording.set(false);
        if (captureThread != null) {
            try {
                captureThread.join(1000);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
            captureThread = null;
        }
        if (audioRecord != null) {
            try {
                audioRecord.stop();
            } catch (IllegalStateException ignored) {
            }
            audioRecord.release();
            audioRecord = null;
        }
    }
}
