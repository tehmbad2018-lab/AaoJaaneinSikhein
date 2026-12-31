# आओ जानें सीखें — बिना USB के ऑनलाइन विकास और APK बिल्ड

यह प्रोजेक्ट अब GitHub के ब्राउज़र एडिटर और GitHub Actions के जरिए बिना USB के अपडेट किया जा सकता है।

## 1. ब्राउज़र में कोड खोलें

1. कंप्यूटर या मोबाइल के ब्राउज़र में यह repository खोलें:
   https://github.com/tehmbad2018-lab/AaoJaaneinSikhein
2. Branch selector से \`native-compose-rebuild\` चुनें।
3. Repository पेज पर keyboard से \`.\` (period/full stop) दबाएँ। GitHub.dev ब्राउज़र एडिटर खुलेगा।
   वैकल्पिक पता:
   https://github.dev/tehmbad2018-lab/AaoJaaneinSikhein
4. बाईं ओर Explorer से फाइल खोलें। बदलाव करें।
5. Source Control में बदलाव की समीक्षा करें, commit message लिखें और Commit & Push करें।

> सावधानी: केवल \`native-compose-rebuild\` branch पर काम करें। \`main\` या दूसरी branch में बदलाव न करें, जब तक स्पष्ट निर्देश न हो।

## 2. APK अपने-आप बनवाएँ

इस branch पर push होते ही GitHub Actions workflow शुरू होता है:

https://github.com/tehmbad2018-lab/AaoJaaneinSikhein/actions/workflows/build-apk.yml

1. Actions खोलें।
2. सबसे ऊपर नवीनतम \`Native Compose APK - native-compose-rebuild\` run चुनें।
3. Build के सफल होने तक प्रतीक्षा करें।
4. नीचे Artifacts में \`Aao-Jaanein-Sikhein-Native-Compose-APK\` डाउनलोड करें।
5. ZIP खोलें और \`app-debug.apk\` निकालें।
6. APK फोन में भेजें और इंस्टॉल करें। Android यदि अनुमति माँगे तो केवल इस विश्वसनीय APK के लिए install permission दें।

## 3. क्या तुरंत बदल सकता है और क्या नहीं

- GitHub पर कोड edit और commit ब्राउज़र से हो सकता है।
- हर push के बाद Cloud Build APK बनाता है।
- Kotlin/Jetpack Compose के UI या program logic में बदलाव लागू करने के लिए नया APK फोन में इंस्टॉल करना होगा।
- यह प्रक्रिया चलते हुए native ऐप को अपने-आप बदलती नहीं है।
- पाठ, अध्याय, चित्र और कुछ सेटिंग्स को भविष्य में remote content system से अलग अपडेट किया जा सकता है; इसके लिए ऐप में वह सुविधा बनानी होगी।
- बिना APK दोबारा इंस्टॉल किए native UI का पूर्ण live update GitHub.dev या Cloud Build से संभव नहीं है।

## 4. सुरक्षा और सावधानी

- GitHub password, access token, signing key या निजी जानकारी को source code में न लिखें।
- अनजान व्यक्ति के commit को review किए बिना install न करें।
- Debug APK परीक्षण के लिए है; Play Store वितरण के लिए अलग release signing प्रक्रिया चाहिए।
- Build artifact सीमित समय तक उपलब्ध रहता है; Actions run से समय रहते डाउनलोड करें।

## वर्तमान शाखा और build

- Branch: \`native-compose-rebuild\`
- Package: \`com.aaojanenseekhen.app\`
- Version: \`3.0.0\`
- Workflow: GitHub Actions — Build Android APK
