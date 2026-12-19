package com.aaojanenseekhen.app

import androidx.compose.ui.graphics.Color

data class Lesson(
    val title: String,
    val subtitle: String,
    val icon: String,
    val group: String,
    val items: List<String>,
    val language: String = "hi-IN",
    val tint: Color = Color(0xFFE6F2F5),
    val speechItems: List<String> = items
)

object Lessons {

private val hindiNumberWords = listOf(
    "एक", "दो", "तीन", "चार", "पाँच", "छह", "सात", "आठ", "नौ", "दस", "ग्यारह", "बारह", "तेरह", "चौदह", "पंद्रह", "सोलह", "सत्रह", "अठारह", "उन्नीस", "बीस", "इक्कीस", "बाईस", "तेईस", "चौबीस", "पच्चीस", "छब्बीस", "सत्ताईस", "अट्ठाईस", "उनतीस", "तीस", "इकतीस", "बत्तीस", "तैंतीस", "चौंतीस", "पैंतीस", "छत्तीस", "सैंतीस", "अड़तीस", "उनतालीस", "चालीस", "इकतालीस", "बयालीस", "तैंतालीस", "चवालीस", "पैंतालीस", "छियालीस", "सैंतालीस", "अड़तालीस", "उनचास", "पचास", "इक्यावन", "बावन", "तिरपन", "चौवन", "पचपन", "छप्पन", "सत्तावन", "अट्ठावन", "उनसठ", "साठ", "इकसठ", "बासठ", "तिरसठ", "चौंसठ", "पैंसठ", "छियासठ", "सड़सठ", "अड़सठ", "उनहत्तर", "सत्तर", "इकहत्तर", "बहत्तर", "तिहत्तर", "चौहत्तर", "पचहत्तर", "छिहत्तर", "सतहत्तर", "अठहत्तर", "उनासी", "अस्सी", "इक्यासी", "बयासी", "तिरासी", "चौरासी", "पचासी", "छियासी", "सत्तासी", "अट्ठासी", "नवासी", "नब्बे", "इक्यानवे", "बानवे", "तिरानवे", "चौरानवे", "पचानवे", "छियानवे", "सत्तानवे", "अट्ठानवे", "निन्यानवे", "सौ"
)

private fun hindiDigits(number: Int): String =
    number.toString().map { digit -> "०१२३४५६७८९"[digit.digitToInt()] }.joinToString("")

private fun hindiCountingItems(): List<String> =
    hindiNumberWords.mapIndexed { index, word -> "${hindiDigits(index + 1)} — $word" }

private val englishSmallNumbers = listOf(
    "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten",
    "eleven", "twelve", "thirteen", "fourteen", "fifteen", "sixteen", "seventeen",
    "eighteen", "nineteen"
)
private val englishTens = listOf("", "", "twenty", "thirty", "forty", "fifty", "sixty", "seventy", "eighty", "ninety")

private fun englishNumberWords(number: Int): String = when {
    number < 20 -> englishSmallNumbers[number - 1]
    number < 100 -> {
        val tens = englishTens[number / 10]
        val ones = number % 10
        if (ones == 0) tens else tens + "-" + englishSmallNumbers[ones - 1]
    }
    number == 100 -> "one hundred"
    else -> number.toString()
}

private fun englishCountingItems(): List<String> =
    (1..100).map { it.toString() + " — " + englishNumberWords(it) }

    val all = listOf(
        Lesson("स्वर", "हिंदी के स्वर पहचानें और बोलें", "अ", "हिंदी भाषा", listOf("अ", "आ", "इ", "ई", "उ", "ऊ", "ऋ", "ए", "ऐ", "ओ", "औ", "अं", "अः")),
        Lesson("व्यंजन", "क से ज्ञ तक हिंदी व्यंजन", "क", "हिंदी भाषा", listOf("क","ख","ग","घ","ङ","च","छ","ज","झ","ञ","ट","ठ","ड","ढ","ण","त","थ","द","ध","न","प","फ","ब","भ","म","य","र","ल","व","श","ष","स","ह","क्ष","त्र","ज्ञ")),
        Lesson("मात्राएँ", "स्वर, शब्द और मात्राएँ पहचानें तथा बोलें", "कि", "हिंदी भाषा", listOf("अ से अनार","आ से आम","इ से इमली","ई से ईख","उ से उल्लू","ऊ से ऊन","ऋ से ऋषि","ए से एड़ी","ऐ से ऐनक","ओ से ओखली","औ से औरत","अं से अंगूर","अः से प्रातः","क + आ की मात्रा = का","क + इ की मात्रा = कि","क + ई की मात्रा = की","क + उ की मात्रा = कु","क + ऊ की मात्रा = कू","क + ए की मात्रा = के","क + ऐ की मात्रा = कै","क + ओ की मात्रा = को","क + औ की मात्रा = कौ"), speechItems = listOf("अ से|||अनार","आ से|||आम","इ से|||इमली","ई से|||ईख","उ से|||उल्लू","ऊ से|||ऊन","ऋ से|||ऋषि","ए से|||एड़ी","ऐ से|||ऐनक","ओ से|||ओखली","औ से|||औरत","अं से|||अंगूर","अः से|||प्रातः","क में आ की मात्रा|||लगाने से का बनता है।","क में इ की मात्रा|||लगाने से कि बनता है।","क में ई की मात्रा|||लगाने से की बनता है।","क में उ की मात्रा|||लगाने से कु बनता है।","क में ऊ की मात्रा|||लगाने से कू बनता है।","क में ए की मात्रा|||लगाने से के बनता है।","क में ऐ की मात्रा|||लगाने से कै बनता है।","क में ओ की मात्रा|||लगाने से को बनता है।","क में औ की मात्रा|||लगाने से कौ बनता है।")),
        Lesson("हिंदी कविताएँ", "बाल कविताएँ पढ़ें और सुनें", "🎵", "हिंदी भाषा", listOf("सुबह हुई, सूरज मुस्काया।\nचिड़ियों ने मीठा गीत सुनाया।\nआओ मिलकर पढ़ने जाएँ।\nनई-नई बातें सीखते जाएँ।","नन्हा पौधा धीरे बढ़ता।\nधूप मिले तो हँसता-खिलता।\nपानी देकर इसे बचाएँ।\nहरा-भरा अपना घर बनाएँ।","बादल आए, पानी लाए।\nसूखी धरती खुश हो जाए।\nबूँद-बूँद से खेत सँवरते।\nमेहनत से सपने निखरते।","गिनती सीखें एक से दस।\nरोज़ करें अभ्यास हर बस।\nगलती से हम घबराएँ नहीं।\nसीखने का मौका गँवाएँ नहीं।")),
        Lesson("ABC अक्षर", "English alphabet A to Z", "A", "English सीखें", ('A'..'Z').map { it.toString() }, "en-IN", Color(0xFFFFF0D9)),
        Lesson("English Phonics", "Letter sounds and simple words", "🔤", "English सीखें", listOf("A for Apple","B for Ball","C for Cat","D for Dog","E for Elephant","F for Fish","G for Grapes","H for Hen","I for Ice cream","J for Jug","K for Kite","L for Lion","M for Mango","N for Nest","O for Orange","P for Parrot","Q for Queen","R for Rabbit","S for Sun","T for Tiger","U for Umbrella","V for Van","W for Watch","X for Xylophone","Y for Yak","Z for Zebra"), "en-IN", Color(0xFFFFF0D9)),
        Lesson("हिंदी गिनती", "१ से १०० तक अंक और शब्दों में गिनती", "१", "गिनती और गणित", hindiCountingItems()),
        Lesson("English Numbers", "Numbers and number names from 1 to 100", "1", "गिनती और गणित", englishCountingItems(), "en-IN", Color(0xFFFFF0D9)),
        Lesson("पहाड़े", "२ से २० तक गुणा पहाड़े", "×", "गिनती और गणित", (2..20).map { n -> (1..10).joinToString("   ") { "$n × $it = ${n * it}" } }),
        Lesson("जानवर", "जानवरों के नाम पहचानें", "🐘", "रोचक ज्ञान", listOf("शेर — Lion","हाथी — Elephant","घोड़ा — Horse","गाय — Cow","कुत्ता — Dog","बिल्ली — Cat","बंदर — Monkey","भालू — Bear","हिरण — Deer","ऊँट — Camel","जिराफ — Giraffe","खरगोश — Rabbit")),
        Lesson("फल", "फल और उनके नाम", "🍎", "रोचक ज्ञान", listOf("आम — Mango","सेब — Apple","केला — Banana","अंगूर — Grapes","संतरा — Orange","अमरूद — Guava","अनार — Pomegranate","पपीता — Papaya","तरबूज — Watermelon","नाशपाती — Pear","लीची — Lychee","जामुन — Java plum")),
        Lesson("रंग", "रंगों को पहचानें", "🎨", "रोचक ज्ञान", listOf("लाल — Red","नीला — Blue","हरा — Green","पीला — Yellow","नारंगी — Orange","गुलाबी — Pink","बैंगनी — Purple","काला — Black","सफेद — White","भूरा — Brown")),
        Lesson("Emojis", "भाव और संकेत पहचानें", "😀", "रोचक ज्ञान", listOf("😀 खुश","😢 उदास","😍 प्रसन्न","😮 आश्चर्य","😴 नींद","👏 ताली","🙏 नमस्ते","⭐ तारा")),
        Lesson("English Rhymes", "Short English rhymes", "🎶", "English सीखें", listOf("Little seed, wake and grow.\nDrink the rain and feel the glow.\nReach up gently to the sun.\nGrowing tall is lots of fun.","One small bird sits in a tree.\nSinging songs for you and me.\nFlap your wings and touch the sky.\nWatch the fluffy clouds drift by.","Count the raindrops, one by one.\nAfter rain comes out the sun.\nLearn and laugh throughout the day.\nKnowledge lights a happy way.","Red and yellow, blue and green.\nName the colors that you have seen.\nLook around and you will know.\nMany colors make life glow."), "en-IN", Color(0xFFFFF0D9))
    )
}
