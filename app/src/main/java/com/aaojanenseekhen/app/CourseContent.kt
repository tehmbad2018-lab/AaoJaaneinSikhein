package com.aaojanenseekhen.app

data class CourseCard(
    val hindiText: String,
    val englishText: String,
    val hindiSpeech: String,
    val englishSpeech: String
)

data class CourseLesson(
    val id: String,
    val titleHindi: String,
    val titleEnglish: String,
    val icon: String,
    val summaryHindi: String,
    val cards: List<CourseCard>
)

object CourseCatalog {
    private val nurseryHindi = listOf(
        CourseLesson("hi-greetings", "नमस्ते और अभिवादन", "Greetings", "👋", "अभिवादन करना और विनम्र शब्द बोलना सीखें।", listOf(
            CourseCard("नमस्ते", "Hello", "नमस्ते", "Hello"),
            CourseCard("सुप्रभात", "Good morning", "सुप्रभात", "Good morning"),
            CourseCard("धन्यवाद", "Thank you", "धन्यवाद", "Thank you"),
            CourseCard("कृपया", "Please", "कृपया", "Please")
        )),
        CourseLesson("hi-family", "मेरा परिवार", "My Family", "👨‍👩‍👧", "परिवार के सदस्यों के नाम पहचानें।", listOf(
            CourseCard("माँ", "Mother", "माँ", "Mother"),
            CourseCard("पिता", "Father", "पिता", "Father"),
            CourseCard("भाई", "Brother", "भाई", "Brother"),
            CourseCard("बहन", "Sister", "बहन", "Sister")
        )),
        CourseLesson("hi-colours", "रंगों की पहचान", "Recognising Colours", "🎨", "रोज़मर्रा की वस्तुओं के रंग पहचानें।", listOf(
            CourseCard("लाल", "Red", "लाल रंग", "Red"),
            CourseCard("नीला", "Blue", "नीला रंग", "Blue"),
            CourseCard("पीला", "Yellow", "पीला रंग", "Yellow"),
            CourseCard("हरा", "Green", "हरा रंग", "Green")
        ))
    )

    private val nurseryEnglish = listOf(
        CourseLesson("en-greetings", "अभिवादन", "Greetings", "👋", "सरल अभिवादन सुनें और बोलें।", listOf(
            CourseCard("नमस्ते", "Hello", "नमस्ते", "Hello"),
            CourseCard("सुप्रभात", "Good morning", "सुप्रभात", "Good morning"),
            CourseCard("अलविदा", "Goodbye", "अलविदा", "Goodbye")
        )),
        CourseLesson("en-letters", "अक्षरों से परिचय", "Meet the Letters", "🔤", "अंग्रेजी अक्षरों के नाम पहचानें।", listOf(
            CourseCard("अक्षर A", "Letter A", "अक्षर ए", "Letter A"),
            CourseCard("अक्षर B", "Letter B", "अक्षर बी", "Letter B"),
            CourseCard("अक्षर C", "Letter C", "अक्षर सी", "Letter C")
        )),
        CourseLesson("en-words", "पहले शब्द", "First Words", "🧸", "आसपास की परिचित वस्तुओं के नाम सीखें।", listOf(
            CourseCard("गेंद", "Ball", "गेंद", "Ball"),
            CourseCard("किताब", "Book", "किताब", "Book"),
            CourseCard("कप", "Cup", "कप", "Cup")
        ))
    )

    private val nurseryMaths = listOf(
        CourseLesson("math-count", "१ से ५ तक गिनती", "Counting 1 to 5", "🔢", "वस्तुओं को देखकर एक-एक करके गिनें।", listOf(
            CourseCard("१ — एक", "1 — One", "एक", "One"),
            CourseCard("२ — दो", "2 — Two", "दो", "Two"),
            CourseCard("३ — तीन", "3 — Three", "तीन", "Three"),
            CourseCard("४ — चार", "4 — Four", "चार", "Four"),
            CourseCard("५ — पाँच", "5 — Five", "पाँच", "Five")
        )),
        CourseLesson("math-shapes", "आकार पहचानें", "Recognising Shapes", "🔺", "सामान्य आकारों के नाम पहचानें।", listOf(
            CourseCard("वृत्त", "Circle", "वृत्त", "Circle"),
            CourseCard("वर्ग", "Square", "वर्ग", "Square"),
            CourseCard("त्रिभुज", "Triangle", "त्रिभुज", "Triangle")
        )),
        CourseLesson("math-compare", "बड़ा और छोटा", "Big and Small", "↔️", "आकार की तुलना करना सीखें।", listOf(
            CourseCard("बड़ा", "Big", "बड़ा", "Big"),
            CourseCard("छोटा", "Small", "छोटा", "Small"),
            CourseCard("समान", "Same", "समान", "Same")
        ))
    )


    private val nurseryEnvironment = listOf(
        CourseLesson("env-body", "मेरा शरीर", "My Body", "🧒", "शरीर के अंगों के नाम और उनके काम पहचानें।", listOf(
            CourseCard("आँखें — हम देखते हैं।", "Eyes — We see.", "आँखों से हम देखते हैं।", "We see with our eyes."),
            CourseCard("कान — हम सुनते हैं।", "Ears — We hear.", "कानों से हम सुनते हैं।", "We hear with our ears."),
            CourseCard("हाथ — हम पकड़ते हैं।", "Hands — We hold.", "हाथों से हम चीज़ें पकड़ते हैं।", "We hold things with our hands."),
            CourseCard("पैर — हम चलते हैं।", "Legs — We walk.", "पैरों से हम चलते हैं।", "We walk with our legs.")
        )),
        CourseLesson("env-school", "मेरा विद्यालय", "My School", "🏫", "विद्यालय में मिलने वाली वस्तुओं को पहचानें।", listOf(
            CourseCard("कक्षा", "Classroom", "कक्षा", "Classroom"),
            CourseCard("किताब", "Book", "किताब", "Book"),
            CourseCard("बैग", "Bag", "बैग", "Bag"),
            CourseCard("शिक्षक", "Teacher", "शिक्षक", "Teacher")
        )),
        CourseLesson("env-nature", "प्रकृति", "Nature", "🌳", "प्रकृति में दिखाई देने वाली चीज़ों को पहचानें।", listOf(
            CourseCard("पेड़", "Tree", "पेड़", "Tree"),
            CourseCard("फूल", "Flower", "फूल", "Flower"),
            CourseCard("सूरज", "Sun", "सूरज", "Sun"),
            CourseCard("बादल", "Cloud", "बादल", "Cloud")
        ))
    )

    private val nurseryStories = listOf(
        CourseLesson("story-bird", "नन्ही चिड़िया और दाना", "The Little Bird and the Grain", "🐦", "दया और बाँटने का भाव सिखाने वाली मौलिक कहानी।", listOf(
            CourseCard("एक नन्ही चिड़िया को दाना मिला।", "A little bird found a grain.", "एक नन्ही चिड़िया को दाना मिला।", "A little bird found a grain."),
            CourseCard("उसने दाना अपने मित्र के साथ बाँटा।", "It shared the grain with a friend.", "उसने दाना अपने मित्र के साथ बाँटा।", "It shared the grain with a friend."),
            CourseCard("दोनों मित्र खुश हुए।", "Both friends were happy.", "दोनों मित्र खुश हुए।", "Both friends were happy.")
        )),
        CourseLesson("story-rhyme", "लय और तुक", "Rhythm and Rhyme", "🎵", "छोटे शब्दों को सुनें और दोहराएँ।", listOf(
            CourseCard("आम — नाम", "Cat — Hat", "आम, नाम", "Cat, hat"),
            CourseCard("घर — दर", "Sun — Fun", "घर, दर", "Sun, fun"),
            CourseCard("ताल पर ताली बजाएँ।", "Clap to the beat.", "ताल पर ताली बजाएँ।", "Clap to the beat.")
        ))
    )

    private val nurseryArt = listOf(
        CourseLesson("art-lines", "रेखाओं से चित्र", "Drawing with Lines", "✏️", "अलग-अलग रेखाओं को पहचानें।", listOf(
            CourseCard("खड़ी रेखा", "Vertical line", "खड़ी रेखा", "Vertical line"),
            CourseCard("आड़ी रेखा", "Horizontal line", "आड़ी रेखा", "Horizontal line"),
            CourseCard("लहरदार रेखा", "Wavy line", "लहरदार रेखा", "Wavy line")
        )),
        CourseLesson("art-colours", "रंग भरो", "Let's Colour", "🖍️", "चित्रों में अपनी पसंद के रंग भरें।", listOf(
            CourseCard("लाल रंग", "Red colour", "लाल रंग", "Red colour"),
            CourseCard("पीला रंग", "Yellow colour", "पीला रंग", "Yellow colour"),
            CourseCard("नीला रंग", "Blue colour", "नीला रंग", "Blue colour")
        ))
    )

    private val nurseryMovement = listOf(
        CourseLesson("move-actions", "शरीर की हलचल", "Body Movements", "🤸", "खुली और सुरक्षित जगह में सरल गतिविधियाँ करें।", listOf(
            CourseCard("धीरे चलें।", "Walk slowly.", "धीरे चलें।", "Walk slowly."),
            CourseCard("दोनों हाथ ऊपर उठाएँ।", "Raise both hands.", "दोनों हाथ ऊपर उठाएँ।", "Raise both hands."),
            CourseCard("ताल पर ताली बजाएँ।", "Clap to the beat.", "ताल पर ताली बजाएँ।", "Clap to the beat.")
        )),
        CourseLesson("move-habits", "अच्छी आदतें", "Healthy Habits", "🧼", "स्वच्छता की अच्छी आदतें सीखें।", listOf(
            CourseCard("खाने से पहले हाथ धोएँ।", "Wash hands before eating.", "खाने से पहले हाथ धोएँ।", "Wash hands before eating."),
            CourseCard("साफ पानी पिएँ।", "Drink clean water.", "साफ पानी पिएँ।", "Drink clean water."),
            CourseCard("खेल के बाद आराम करें।", "Rest after play.", "खेल के बाद आराम करें।", "Rest after play.")
        ))
    )

    fun lessonsFor(gradeId: String, subjectId: String): List<CourseLesson> {
        if (gradeId != "nursery") return emptyList()
        return when (subjectId) {
            "hindi" -> nurseryHindi
            "english" -> nurseryEnglish
            "maths" -> nurseryMaths
            "environment" -> nurseryEnvironment
            "stories" -> nurseryStories
            "art" -> nurseryArt
            "movement" -> nurseryMovement
            else -> emptyList()
        }
    }
}
