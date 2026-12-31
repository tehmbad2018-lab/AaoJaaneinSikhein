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

    fun lessonsFor(gradeId: String, subjectId: String): List<CourseLesson> {
        if (gradeId != "nursery") return emptyList()
        return when (subjectId) {
            "hindi" -> nurseryHindi
            "english" -> nurseryEnglish
            "maths" -> nurseryMaths
            else -> emptyList()
        }
    }
}
