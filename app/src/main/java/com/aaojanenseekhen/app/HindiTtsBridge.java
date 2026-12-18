package com.aaojanenseekhen.app;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.os.Handler;
import android.os.Looper;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;

import com.k2fsa.sherpa.onnx.GeneratedAudio;
import com.k2fsa.sherpa.onnx.GenerationConfig;
import com.k2fsa.sherpa.onnx.OfflineTts;
import com.k2fsa.sherpa.onnx.OfflineTtsCallback;
import com.k2fsa.sherpa.onnx.OfflineTtsConfig;
import com.k2fsa.sherpa.onnx.OfflineTtsModelConfig;
import com.k2fsa.sherpa.onnx.OfflineTtsSupertonicModelConfig;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Offline Hindi/English speech bridge for the local WebView application.
 * The neural model is packaged in APK assets and copied to app-private storage.
 */
public final class HindiTtsBridge {
    private static final String MODEL_ASSET_DIR = "supertonic";
    private static final String[] MODEL_FILES = {
            "duration_predictor.int8.onnx",
            "text_encoder.int8.onnx",
            "vector_estimator.int8.onnx",
            "vocoder.int8.onnx",
            "tts.json",
            "unicode_indexer.bin",
            "voice.bin"
    };

    private final Context appContext;
    private final WebView webView;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final AtomicLong requestSequence = new AtomicLong(0);

    private volatile OfflineTts tts;
    private volatile AudioTrack activeTrack;
    private volatile int activeCallbackId = -1;
    private volatile boolean closed = false;

    HindiTtsBridge(Context context, WebView webView) {
        this.appContext = context.getApplicationContext();
        this.webView = webView;
    }

    @JavascriptInterface
    public void speakAsync(String text, String language, float speed, int callbackId) {
        if (closed) {
            notifyJs(callbackId, 1);
            return;
        }

        long requestId = requestSequence.incrementAndGet();
        cancelActiveTrack();

        int previousCallback = activeCallbackId;
        activeCallbackId = callbackId;
        if (previousCallback >= 0 && previousCallback != callbackId) {
            notifyJs(previousCallback, 2);
        }

        final String safeText = text == null ? "" : text.trim();
        final String safeLanguage = language == null ? "hi-IN" : language;
        final float safeSpeed = Math.max(0.65f, Math.min(1.4f, speed));

        worker.execute(() -> {
            if (requestId != requestSequence.get()) {
                notifyJs(callbackId, 2);
                return;
            }

            boolean success = false;
            try {
                if (!safeText.isEmpty()) {
                    success = synthesizeAndPlay(safeText, safeLanguage, safeSpeed, requestId);
                }
            } catch (Throwable error) {
                android.util.Log.e("AaoHindiTTS", "Offline speech failed", error);
            }

            if (requestId == requestSequence.get()) {
                notifyJs(callbackId, success ? 0 : 1);
            } else {
                notifyJs(callbackId, 2);
            }

            if (activeCallbackId == callbackId) {
                activeCallbackId = -1;
            }
        });
    }

    @JavascriptInterface
    public void stop() {
        requestSequence.incrementAndGet();
        cancelActiveTrack();
        int callbackId = activeCallbackId;
        activeCallbackId = -1;
        if (callbackId >= 0) {
            notifyJs(callbackId, 2);
        }
    }

    private boolean synthesizeAndPlay(String text, String language, float speed, long requestId)
            throws Exception {
        notifyStage(requestId, "model-loading");
        OfflineTts engine = getOrCreateTts();
        notifyStage(requestId, "generating");
        String lang = language.toLowerCase().startsWith("en") ? "en" : "hi";

        for (String part : splitText(text, 320)) {
            if (requestId != requestSequence.get()) {
                return false;
            }

            GenerationConfig generation = new GenerationConfig();
            generation.setSid(0);
            generation.setSpeed(speed);
            generation.setNumSteps(8);
            Map<String, String> extra = new HashMap<>();
            extra.put("lang", lang);
            generation.setExtra(extra);

            GeneratedAudio audio = engine.generateWithConfigAndCallback(
                    part,
                    generation,
                    new OfflineTtsCallback() {
                        @Override
                        public Integer invoke(float[] samples) {
                            return requestId == requestSequence.get() ? 1 : 0;
                        }
                    });

            if (requestId != requestSequence.get()) {
                return false;
            }
            if (audio == null || audio.getSamples() == null || audio.getSamples().length == 0) {
                return false;
            }
            notifyStage(requestId, "playing");
            if (!playAudio(audio, requestId)) {
                return false;
            }
        }
        return requestId == requestSequence.get();
    }

    private synchronized OfflineTts getOrCreateTts() throws Exception {
        if (tts != null) {
            return tts;
        }

        File modelDir = new File(appContext.getFilesDir(), MODEL_ASSET_DIR);
        if (!modelDir.exists() && !modelDir.mkdirs()) {
            throw new IllegalStateException("Cannot create private model directory");
        }

        for (String name : MODEL_FILES) {
            File destination = new File(modelDir, name);
            if (!destination.isFile() || destination.length() == 0) {
                copyAsset(MODEL_ASSET_DIR + "/" + name, destination);
            }
        }

        OfflineTtsSupertonicModelConfig supertonic = OfflineTtsSupertonicModelConfig.builder()
                .setDurationPredictor(new File(modelDir, MODEL_FILES[0]).getAbsolutePath())
                .setTextEncoder(new File(modelDir, MODEL_FILES[1]).getAbsolutePath())
                .setVectorEstimator(new File(modelDir, MODEL_FILES[2]).getAbsolutePath())
                .setVocoder(new File(modelDir, MODEL_FILES[3]).getAbsolutePath())
                .setTtsJson(new File(modelDir, MODEL_FILES[4]).getAbsolutePath())
                .setUnicodeIndexer(new File(modelDir, MODEL_FILES[5]).getAbsolutePath())
                .setVoiceStyle(new File(modelDir, MODEL_FILES[6]).getAbsolutePath())
                .build();

        OfflineTtsModelConfig model = OfflineTtsModelConfig.builder()
                .setSupertonic(supertonic)
                .setNumThreads(2)
                .setDebug(false)
                .build();

        OfflineTtsConfig config = OfflineTtsConfig.builder()
                .setModel(model)
                .build();

        tts = new OfflineTts(config);
        return tts;
    }

    private void copyAsset(String assetPath, File destination) throws Exception {
        File parent = destination.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IllegalStateException("Cannot create model directory");
        }

        try (InputStream input = appContext.getAssets().open(assetPath);
             FileOutputStream output = new FileOutputStream(destination)) {
            byte[] buffer = new byte[64 * 1024];
            int count;
            while ((count = input.read(buffer)) != -1) {
                output.write(buffer, 0, count);
            }
            output.getFD().sync();
        }
    }

    private boolean playAudio(GeneratedAudio audio, long requestId) {
        int sampleRate = audio.getSampleRate();
        float[] samples = audio.getSamples();
        if (sampleRate <= 0 || samples == null || samples.length == 0) {
            return false;
        }

        int minBuffer = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_FLOAT);
        if (minBuffer <= 0) {
            android.util.Log.e("AaoHindiTTS", "Invalid AudioTrack buffer size: " + minBuffer);
            return false;
        }
        int bufferSize = Math.max(minBuffer, 32 * 1024);

        AudioTrack track = null;
        try {
            AudioFormat format = new AudioFormat.Builder()
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .setEncoding(AudioFormat.ENCODING_PCM_FLOAT)
                    .build();

            AudioAttributes attributes = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build();

            track = new AudioTrack.Builder()
                    .setAudioAttributes(attributes)
                    .setAudioFormat(format)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .setBufferSizeInBytes(bufferSize)
                    .build();

            if (track.getState() != AudioTrack.STATE_INITIALIZED) {
                android.util.Log.e("AaoHindiTTS", "AudioTrack initialization failed");
                return false;
            }

            activeTrack = track;
            track.play();

            int offset = 0;
            while (offset < samples.length && requestId == requestSequence.get()) {
                int written = track.write(
                        samples,
                        offset,
                        samples.length - offset,
                        AudioTrack.WRITE_BLOCKING);
                if (written < 0) {
                    android.util.Log.e("AaoHindiTTS", "AudioTrack write error: " + written);
                    return false;
                }
                if (written == 0) {
                    android.os.SystemClock.sleep(10);
                    continue;
                }
                offset += written;
            }

            if (offset != samples.length || requestId != requestSequence.get()) {
                return false;
            }

            // MODE_STREAM writes are queued. Do not stop/release the track until
            // the hardware playback head has consumed every generated sample.
            long audioDurationMs = (samples.length * 1000L) / sampleRate;
            long deadline = android.os.SystemClock.elapsedRealtime()
                    + audioDurationMs + Math.max(3000L, audioDurationMs);
            while (requestId == requestSequence.get()
                    && track.getPlaybackHeadPosition() < samples.length
                    && android.os.SystemClock.elapsedRealtime() < deadline) {
                android.os.SystemClock.sleep(10);
            }

            boolean playedFully = requestId == requestSequence.get()
                    && track.getPlaybackHeadPosition() >= samples.length;
            if (!playedFully) {
                android.util.Log.e("AaoHindiTTS", "Playback did not drain. frames="
                        + track.getPlaybackHeadPosition() + "/" + samples.length);
            }
            return playedFully;
        } catch (Exception error) {
            android.util.Log.e("AaoHindiTTS", "Audio playback failed", error);
            return false;
        } finally {
            if (track != null) {
                try {
                    if (track.getPlayState() == AudioTrack.PLAYSTATE_PLAYING) {
                        track.stop();
                    }
                } catch (Exception ignored) {
                }
                try {
                    track.release();
                } catch (Exception ignored) {
                }
            }
            if (activeTrack == track) {
                activeTrack = null;
            }
        }
    }

    private List<String> splitText(String text, int maxChars) {
        List<String> parts = new ArrayList<>();
        String[] sentences = text.split("(?<=[।.!?])\\s+");
        StringBuilder current = new StringBuilder();

        for (String sentence : sentences) {
            String value = sentence.trim();
            if (value.isEmpty()) {
                continue;
            }

            if (value.length() > maxChars) {
                if (current.length() > 0) {
                    parts.add(current.toString());
                    current.setLength(0);
                }
                String[] words = value.split("\\s+");
                StringBuilder segment = new StringBuilder();
                for (String word : words) {
                    if (segment.length() > 0 && segment.length() + word.length() + 1 > maxChars) {
                        parts.add(segment.toString());
                        segment.setLength(0);
                    }
                    if (segment.length() > 0) {
                        segment.append(' ');
                    }
                    segment.append(word);
                }
                if (segment.length() > 0) {
                    parts.add(segment.toString());
                }
                continue;
            }

            if (current.length() > 0 && current.length() + value.length() + 1 > maxChars) {
                parts.add(current.toString());
                current.setLength(0);
            }
            if (current.length() > 0) {
                current.append(' ');
            }
            current.append(value);
        }

        if (current.length() > 0) {
            parts.add(current.toString());
        }
        if (parts.isEmpty() && !text.trim().isEmpty()) {
            parts.add(text.trim());
        }
        return parts;
    }

    private void cancelActiveTrack() {
        AudioTrack track = activeTrack;
        if (track != null) {
            try {
                if (track.getPlayState() == AudioTrack.PLAYSTATE_PLAYING) {
                    track.pause();
                    track.flush();
                    track.stop();
                }
            } catch (Exception ignored) {
            }
        }
    }

    private void notifyStage(long requestId, String stage) {
        int callbackId = activeCallbackId;
        if (callbackId < 0) return;
        mainHandler.post(() -> {
            if (webView == null || closed) return;
            String script = "if(window.__aaoTtsStage){window.__aaoTtsStage("
                    + callbackId + ",\"" + stage + "\");}";
            webView.evaluateJavascript(script, null);
        });
    }

    private void notifyJs(int callbackId, int status) {
        mainHandler.post(() -> {
            if (webView == null || closed) {
                return;
            }
            String script = "if(window.__aaoTtsDone){window.__aaoTtsDone("
                    + callbackId + "," + status + ");}";
            webView.evaluateJavascript(script, null);
        });
    }

    void close() {
        if (closed) {
            return;
        }
        stop();
        closed = true;
        worker.execute(() -> {
            OfflineTts engine = tts;
            tts = null;
            if (engine != null) {
                try {
                    engine.release();
                } catch (Exception ignored) {
                }
            }
        });
        worker.shutdown();
    }
}
