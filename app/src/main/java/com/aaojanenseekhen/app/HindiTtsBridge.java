package com.aaojanenseekhen.app;

import android.content.Context;
import android.media.AudioAttributes;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.util.Log;

import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Native Android TextToSpeech bridge for the bundled WebView app.
 * Keeps the JavaScript API compatible: AndroidTTS.speakAsync(...), stop().
 */
public final class HindiTtsBridge {
    private static final String TAG = "AaoHindiTTS";

    private final Context appContext;
    private final WebView webView;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final AtomicLong sequence = new AtomicLong(0);
    private final Map<String, Integer> callbackIds = new ConcurrentHashMap<>();
    private final List<Request> waitingRequests = new ArrayList<>();

    private TextToSpeech textToSpeech;
    private boolean initialized = false;
    private boolean initializationFailed = false;
    private volatile boolean closed = false;
    private volatile String lastDiagnostic = "TTS अभी शुरू नहीं हुआ है";
    private volatile String engineName = "अज्ञात";

    private static final class Request {
        final String text;
        final String language;
        final float speed;
        final int callbackId;
        final long sequenceId;

        Request(String text, String language, float speed, int callbackId, long sequenceId) {
            this.text = text;
            this.language = language;
            this.speed = speed;
            this.callbackId = callbackId;
            this.sequenceId = sequenceId;
        }
    }

    HindiTtsBridge(Context context, WebView webView) {
        this.appContext = context.getApplicationContext();
        this.webView = webView;

        // TextToSpeech initialization is asynchronous. Requests arriving before
        // onInit() are retained and dispatched once the engine is ready.
        mainHandler.post(() -> {
            if (closed) return;
            try {
                textToSpeech = new TextToSpeech(appContext, status -> {
                    if (closed) return;
                    if (status != TextToSpeech.SUCCESS) {
                        lastDiagnostic = "TTS इंजन शुरू नहीं हुआ (कोड " + status + ")";
                        initializationFailed = true;
                        failWaitingRequests();
                        Log.e(TAG, "Android TextToSpeech initialization failed: " + status);
                        return;
                    }

                    initialized = true;
                    engineName = textToSpeech.getDefaultEngine();
                    lastDiagnostic = "TTS इंजन तैयार: " + engineName;
                    textToSpeech.setAudioAttributes(new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build());
                    textToSpeech.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                        @Override
                        public void onStart(String utteranceId) {
                            Integer callbackId = callbackIds.get(utteranceId);
                            if (callbackId != null) {
                                notifyStage(callbackId, "playing");
                            }
                        }

                        @Override
                        public void onDone(String utteranceId) {
                            finishUtterance(utteranceId, 0);
                        }

                        @Override
                        public void onError(String utteranceId) {
                            finishUtterance(utteranceId, 1);
                        }

                        @Override
                        public void onError(String utteranceId, int errorCode) {
                            Log.e(TAG, "TTS utterance error " + errorCode);
                            finishUtterance(utteranceId, 1);
                        }
                    });

                    List<Request> queued = new ArrayList<>(waitingRequests);
                    waitingRequests.clear();
                    for (Request request : queued) {
                        dispatch(request);
                    }
                });
            } catch (Exception error) {
                lastDiagnostic = "TTS इंजन बनाने में त्रुटि: " + error.getClass().getSimpleName() + ": " + error.getMessage();
                initializationFailed = true;
                Log.e(TAG, "Unable to create Android TTS engine", error);
                failWaitingRequests();
            }
        });
    }

    @JavascriptInterface
    public void speakAsync(String text, String language, float speed, int callbackId) {
        final Request request = new Request(
                text == null ? "" : text.trim(),
                language == null ? "hi-IN" : language,
                Math.max(0.5f, Math.min(2.0f, speed)),
                callbackId,
                sequence.incrementAndGet()
        );

        mainHandler.post(() -> {
            if (closed || initializationFailed) {
                notifyDone(request.callbackId, 1);
                return;
            }
            if (request.text.isEmpty()) {
                notifyDone(request.callbackId, 0);
                return;
            }

            if (!initialized || textToSpeech == null) {
                waitingRequests.add(request);
                notifyStage(request.callbackId, "model-loading");
                return;
            }
            dispatch(request);
        });
    }

    private void dispatch(Request request) {
        if (closed || textToSpeech == null) {
            notifyDone(request.callbackId, 1);
            return;
        }

        Locale locale = request.language.toLowerCase(Locale.ROOT).startsWith("en")
                ? Locale.forLanguageTag("en-IN")
                : Locale.forLanguageTag("hi-IN");

        int languageStatus = textToSpeech.setLanguage(locale);
        if (languageStatus == TextToSpeech.LANG_MISSING_DATA
                || languageStatus == TextToSpeech.LANG_NOT_SUPPORTED) {
            lastDiagnostic = "हिंदी भाषा इस TTS इंजन में उपलब्ध नहीं है (भाषा कोड " + languageStatus + ", इंजन " + engineName + ")";
            Log.e(TAG, lastDiagnostic);
            notifyDone(request.callbackId, 1);
            return;
        }

        textToSpeech.setSpeechRate(request.speed);
        String utteranceId = "aao-" + request.sequenceId + "-" + request.callbackId;
        callbackIds.put(utteranceId, request.callbackId);
        lastDiagnostic = "हिंदी आवाज़ बनाई जा रही है";
        notifyStage(request.callbackId, "generating");

        Bundle params = new Bundle();
        params.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f);
        int result = textToSpeech.speak(
                request.text,
                TextToSpeech.QUEUE_FLUSH,
                params,
                utteranceId
        );

        if (result == TextToSpeech.ERROR) {
            lastDiagnostic = "Android TTS ने speak() स्वीकार नहीं किया";
            callbackIds.remove(utteranceId);
            notifyDone(request.callbackId, 1);
        }
    }

    @JavascriptInterface
    public String getDiagnostics() {
        if (initializationFailed) return lastDiagnostic;
        if (!initialized) return "Android TTS इंजन अभी शुरू हो रहा है";
        return lastDiagnostic + " | इंजन: " + engineName;
    }

    @JavascriptInterface
    public void stop() {
        mainHandler.post(this::stopOnMainThread);
    }

    private void stopOnMainThread() {
        if (textToSpeech != null) {
            textToSpeech.stop();
        }

        for (Request request : waitingRequests) {
            notifyDone(request.callbackId, 2);
        }
        waitingRequests.clear();

        List<Integer> activeCallbacks = new ArrayList<>(callbackIds.values());
        callbackIds.clear();
        for (Integer callbackId : activeCallbacks) {
            notifyDone(callbackId, 2);
        }
    }

    private void failWaitingRequests() {
        List<Request> failed = new ArrayList<>(waitingRequests);
        waitingRequests.clear();
        for (Request request : failed) {
            notifyDone(request.callbackId, 1);
        }
    }

    private void finishUtterance(String utteranceId, int status) {
        mainHandler.post(() -> {
            Integer callbackId = callbackIds.remove(utteranceId);
            lastDiagnostic = status == 0 ? "Android TTS ने आवाज़ पूरी की" : "Android TTS आवाज़ तैयार/चलाने में विफल रहा";
            if (callbackId != null) {
                notifyDone(callbackId, status);
            }
        });
    }

    private void notifyStage(int callbackId, String stage) {
        mainHandler.post(() -> {
            if (closed || webView == null) return;
            String script = "if(window.__aaoTtsStage){window.__aaoTtsStage("
                    + callbackId + ",\"" + stage + "\");}";
            webView.evaluateJavascript(script, null);
        });
    }

    private void notifyDone(int callbackId, int status) {
        mainHandler.post(() -> {
            if (webView == null) return;
            String script = "if(window.__aaoTtsDone){window.__aaoTtsDone("
                    + callbackId + "," + status + ");}";
            webView.evaluateJavascript(script, null);
        });
    }

    void close() {
        mainHandler.post(() -> {
            if (closed) return;
            stopOnMainThread();
            closed = true;
            if (textToSpeech != null) {
                textToSpeech.shutdown();
                textToSpeech = null;
            }
        });
    }
}
