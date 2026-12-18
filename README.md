# आओ जानें सीखें — Native Android 3.0

यह शाखा ऐप को पुराने HTML/WebView संस्करण से अलग, Kotlin और Jetpack Compose में नए सिरे से बनाती है।

## मुख्य तकनीक
- Kotlin + Jetpack Compose UI
- Android Native TextToSpeech (TTS)
- ऑफलाइन lesson data Kotlin में bundled
- कोई WebView, HTML UI या JavaScript speech bridge नहीं

## उपलब्ध अध्ययन अनुभाग
- हिंदी स्वर, व्यंजन और मात्राएँ
- हिंदी बाल-कविताओं के शीर्षक
- English alphabet और phonics
- हिंदी/English गिनती 1–100
- 2–20 पहाड़े
- जानवर, फल, रंग और emojis
- English rhymes के शीर्षक
- शुरुआती अभ्यास प्रश्नोत्तरी

## Build
GitHub Actions में **Build Android APK** workflow इस branch पर push होने पर Debug APK बनाएगा।
APK path: `app/build/outputs/apk/debug/app-debug.apk`

यह पहला native foundation build है। प्रत्येक lesson, pronunciation और quiz की सामग्री का अलग-अलग परीक्षण तथा विस्तार आवश्यक है।
