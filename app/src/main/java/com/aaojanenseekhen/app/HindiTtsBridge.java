package com.aaojanenseekhen.app;

import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.speech.tts.Voice;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.util.Log;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Native Android speech engine for the bundled learning app.
 * All TextToSpeech calls are serialized on the Android main thread.
 */
public final class HindiTtsBridge {
    private static final String TAG = "AaoHindiTTS";

    private final Context appContext;
    private final WebView webView;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final AtomicLong sequence = new AtomicLong(0);
    private final Map<String, Integer> callbackIds = new ConcurrentHashMap<>();
    private final List<Request> waitingRequests = new ArrayList<>();
    private final AudioManager audioManager;
    private final AudioAttributes speechAttributes;

    private TextToSpeech textToSpeech;
    private AudioFocusRequest audioFocusRequest;
    private boolean initialized = false;
    private boolean initializationFailed = false;
    private volatile boolean closed = false;
    private volatile String lastDiagnostic = "Android TTS अभी शुरू नहीं हुआ है";
    private volatile String engineName = "अज्ञात";
    private volatile String voiceName = "सिस्टम डिफ़ॉल्ट";
    private volatile int languageStatus = Integer.MIN_VALUE;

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
        this.audioManager = (AudioManager) appContext.getSystemService(Context.AUDIO_SERVICE);
        this.speechAttributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build();

        mainHandler.post(() -> {
            if (closed) return;
            try {
                textToSpeech = new TextToSpeech(appContext, status -> {
                    if (closed) return;
                    if (status != TextToSpeech.SUCCESS) {
                        lastDiagnostic = "Android TTS इंजन शुरू नहीं हुआ (कोड " + status + ")";
                        initializationFailed = true;
                        failWaitingRequests();
                        Log.e(TAG, lastDiagnostic);
                        return;
                    }

                    initialized = true;
                    engineName = textToSpeech.getDefaultEngine();
                    textToSpeech.setAudioAttributes(speechAttributes);
                    textToSpeech.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                        @Override public void onStart(String utteranceId) {
                            Integer callbackId = callbackIds.get(utteranceId);
                            if (callbackId != null) notifyStage(callbackId, "playing");
                        }
                        @Override public void onDone(String utteranceId) {
                            finishUtterance(utteranceId, 0);
                        }
                        @Override public void onError(String utteranceId) {
                            finishUtterance(utteranceId, 1);
                        }
                        @Override public void onError(String utteranceId, int errorCode) {
                            Log.e(TAG, "TTS utterance error " + errorCode);
                            lastDiagnostic = "TTS आवाज़ त्रुटि कोड: " + errorCode;
                            finishUtterance(utteranceId, 1);
                        }
                    });

                    lastDiagnostic = "Android TTS इंजन तैयार है";
                    List<Request> queued = new ArrayList<>(waitingRequests);
                    waitingRequests.clear();
                    for (Request request : queued) dispatch(request);
                });
            } catch (Exception error) {
                lastDiagnostic = "TTS इंजन त्रुटि: " + error.getClass().getSimpleName()
                        + " - " + String.valueOf(error.getMessage());
                initializationFailed = true;
                Log.e(TAG, lastDiagnostic, error);
                failWaitingRequests();
            }
        });
    }

    @JavascriptInterface
    public void speakAsync(String text, String language, float speed, int callbackId) {
        final Request request = new Request(
                text == null ? "" : text.trim(),
                language == null ? "hi-IN" : language,
                Math.max(0.65f, Math.min(1.35f, speed)),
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

        languageStatus = textToSpeech.setLanguage(locale);
        if (languageStatus == TextToSpeech.LANG_MISSING_DATA
                || languageStatus == TextToSpeech.LANG_NOT_SUPPORTED) {
            lastDiagnostic = "इस TTS इंजन में " + locale.toLanguageTag()
                    + " आवाज़ उपलब्ध नहीं है। इंजन: " + engineName
                    + " | भाषा कोड: " + languageStatus;
            Log.e(TAG, lastDiagnostic);
            notifyDone(request.callbackId, 1);
            return;
        }

        selectBestVoice(locale);
        textToSpeech.setSpeechRate(request.speed);
        textToSpeech.setPitch(1.0f);
        requestAudioFocus();

        String utteranceId = "aao-" + request.sequenceId + "-" + request.callbackId;
        callbackIds.put(utteranceId, request.callbackId);
        lastDiagnostic = "TTS बोलने का अनुरोध भेजा गया | इंजन: " + engineName
                + " | आवाज़: " + voiceName;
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
            lastDiagnostic = "Android TTS ने speak() अनुरोध स्वीकार नहीं किया";
            callbackIds.remove(utteranceId);
            abandonAudioFocus();
            notifyDone(request.callbackId, 1);
        }
    }

    private void selectBestVoice(Locale locale) {
        try {
            Set<Voice> voices = textToSpeech.getVoices();
            if (voices == null || voices.isEmpty()) return;
            List<Voice> matches = new ArrayList<>();
            for (Voice voice : voices) {
                Locale voiceLocale = voice.getLocale();
                if (voiceLocale != null
                        && voiceLocale.getLanguage().equalsIgnoreCase(locale.getLanguage())
                        && (locale.getCountry().isEmpty()
                            || voiceLocale.getCountry().isEmpty()
                            || voiceLocale.getCountry().equalsIgnoreCase(locale.getCountry()))) {
                    matches.add(voice);
                }
            }
            if (matches.isEmpty()) return;
            matches.sort(Comparator
                    .comparing(Voice::isNetworkConnectionRequired)
                    .thenComparing(Voice::getQuality, Comparator.reverseOrder()));
            Voice best = matches.get(0);
            if (textToSpeech.setVoice(best) == TextToSpeech.SUCCESS) {
                voiceName = best.getName()
                        + (best.isNetworkConnectionRequired() ? " (ऑनलाइन)" : " (ऑफलाइन)");
            }
        } catch (Exception error) {
            Log.w(TAG, "Voice selection left to TTS engine", error);
        }
    }

    private void requestAudioFocus() {
        if (audioManager == null) return;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                if (audioFocusRequest == null) {
                    audioFocusRequest = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                            .setAudioAttributes(speechAttributes)
                            .setAcceptsDelayedFocusGain(false)
                            .setOnAudioFocusChangeListener(change -> {
                                if (change == AudioManager.AUDIOFOCUS_LOSS) {
                                    mainHandler.post(this::stopOnMainThread);
                                }
                            }, mainHandler)
                            .build();
                }
                int result = audioManager.requestAudioFocus(audioFocusRequest);
                if (result != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
                    lastDiagnostic = "ऑडियो फोकस नहीं मिला; TTS चलाने का प्रयास जारी है";
                }
            }
        } catch (Exception error) {
            Log.w(TAG, "Audio focus request failed", error);
        }
    }

    private void abandonAudioFocus() {
        if (audioManager == null || audioFocusRequest == null) return;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                audioManager.abandonAudioFocusRequest(audioFocusRequest);
            }
        } catch (Exception error) {
            Log.w(TAG, "Audio focus release failed", error);
        }
    }

    @JavascriptInterface
    public String getDiagnostics() {
        if (initializationFailed) return lastDiagnostic;
        if (!initialized) return "Android TTS इंजन शुरू हो रहा है";
        return lastDiagnostic + " | इंजन: " + engineName
                + " | चुनी गई आवाज़: " + voiceName
                + " | भाषा स्थिति: " + languageStatus;
    }

    @JavascriptInterface
    public void openTtsSettings() {
        mainHandler.post(() -> {
            try {
                Intent intent = new Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                appContext.startActivity(intent);
            } catch (Exception error) {
                lastDiagnostic = "TTS भाषा सेटिंग नहीं खुल सकी: " + error.getMessage();
                Log.e(TAG, lastDiagnostic, error);
            }
        });
    }

    @JavascriptInterface
    public void stop() {
        mainHandler.post(this::stopOnMainThread);
    }

    private void stopOnMainThread() {
        if (textToSpeech != null) textToSpeech.stop();
        for (Request request : waitingRequests) notifyDone(request.callbackId, 2);
        waitingRequests.clear();
        List<Integer> activeCallbacks = new ArrayList<>(callbackIds.values());
        callbackIds.clear();
        for (Integer callbackId : activeCallbacks) notifyDone(callbackId, 2);
        abandonAudioFocus();
    }

    private void failWaitingRequests() {
        List<Request> failed = new ArrayList<>(waitingRequests);
        waitingRequests.clear();
        for (Request request : failed) notifyDone(request.callbackId, 1);
    }

    private void finishUtterance(String utteranceId, int status) {
        mainHandler.post(() -> {
            Integer callbackId = callbackIds.remove(utteranceId);
            lastDiagnostic = status == 0
                    ? "TTS इंजन ने बोलने का कार्य पूरा किया; वास्तविक आवाज़ स्पीकर पर जाँचें"
                    : "TTS इंजन आवाज़ तैयार या चलाने में विफल रहा";
            if (callbackIds.isEmpty()) abandonAudioFocus();
            if (callbackId != null) notifyDone(callbackId, status);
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
