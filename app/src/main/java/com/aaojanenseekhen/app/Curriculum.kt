package com.aaojanenseekhen.app

/**
 * Structural curriculum model for the Nursery–Class 5 bilingual course.
 * Lesson content is added separately and must be reviewed before being marked complete.
 */
enum class CurriculumStage {
    FOUNDATIONAL,
    PREPARATORY
}

data class GradeLevel(
    val id: String,
    val titleHindi: String,
    val titleEnglish: String,
    val ageLabel: String,
    val stage: CurriculumStage,
    val descriptionHindi: String,
    val descriptionEnglish: String
)

data class SubjectDefinition(
    val id: String,
    val titleHindi: String,
    val titleEnglish: String,
    val icon: String,
    val approachHindi: String,
    val approachEnglish: String
)

object CurriculumCatalog {
    val grades = listOf(
        GradeLevel("nursery", "नर्सरी", "Nursery", "3–4 वर्ष", CurriculumStage.FOUNDATIONAL,
            "खेल, चित्र, बातचीत और गतिविधियों से सीखना", "Learning through play, pictures, conversation and activities"),
        GradeLevel("lkg", "एलकेजी", "LKG", "4–5 वर्ष", CurriculumStage.FOUNDATIONAL,
            "भाषा, शुरुआती अंक और आसपास की पहचान", "Early language, numbers and awareness of surroundings"),
        GradeLevel("ukg", "यूकेजी", "UKG", "5–6 वर्ष", CurriculumStage.FOUNDATIONAL,
            "पढ़ने-लिखने और गणित की तैयारी", "Readiness for literacy and mathematics"),
        GradeLevel("class1", "कक्षा 1", "Class 1", "6–7 वर्ष", CurriculumStage.FOUNDATIONAL,
            "बुनियादी पढ़ना, लिखना और गणित", "Foundational reading, writing and mathematics"),
        GradeLevel("class2", "कक्षा 2", "Class 2", "7–8 वर्ष", CurriculumStage.FOUNDATIONAL,
            "भाषा और संख्यात्मक समझ को मजबूत करना", "Strengthening language and numeracy"),
        GradeLevel("class3", "कक्षा 3", "Class 3", "8–9 वर्ष", CurriculumStage.PREPARATORY,
            "विषयों की खोज और गतिविधि-आधारित अध्ययन", "Subject exploration and activity-based learning"),
        GradeLevel("class4", "कक्षा 4", "Class 4", "9–10 वर्ष", CurriculumStage.PREPARATORY,
            "अवधारणाओं, उदाहरणों और अभ्यास का विस्तार", "Extending concepts, examples and practice"),
        GradeLevel("class5", "कक्षा 5", "Class 5", "10–11 वर्ष", CurriculumStage.PREPARATORY,
            "स्वतंत्र अध्ययन और आगे की कक्षाओं की तैयारी", "Independent learning and preparation for the next stage")
    )

    private val foundationalSubjects = listOf(
        SubjectDefinition("hindi", "हिंदी भाषा", "Hindi Language", "अ",
            "बातचीत, ध्वनि, शब्द, कहानी और शुरुआती पढ़ना-लिखना", "Conversation, sounds, words, stories and early literacy"),
        SubjectDefinition("english", "अंग्रेजी भाषा", "English Language", "A",
            "सुनना, बोलना, ध्वनियाँ, शब्द और सरल वाक्य", "Listening, speaking, phonics, words and simple sentences"),
        SubjectDefinition("maths", "शुरुआती गणित", "Early Mathematics", "🔢",
            "गिनती, संख्या-बोध, आकार, पैटर्न और तुलना", "Counting, number sense, shapes, patterns and comparison"),
        SubjectDefinition("environment", "आसपास की दुनिया", "My World", "🌱",
            "परिवार, विद्यालय, प्रकृति, जानवर और दैनिक जीवन", "Family, school, nature, animals and everyday life"),
        SubjectDefinition("stories", "कहानियाँ और कविताएँ", "Stories and Rhymes", "📖",
            "चित्र-कथा, कविता, सुनना और बोलना", "Picture stories, rhymes, listening and speaking"),
        SubjectDefinition("art", "कला और गतिविधियाँ", "Art and Activities", "🎨",
            "रंग, रेखाएँ, संगीत, रचनात्मकता और हाथों का अभ्यास", "Colours, lines, music, creativity and fine-motor practice"),
        SubjectDefinition("movement", "खेल और शारीरिक विकास", "Play and Movement", "⚽",
            "सुरक्षित खेल, संतुलन, ताल और स्वास्थ्य की आदतें", "Safe play, balance, rhythm and healthy habits")
    )

    private val primarySubjects = listOf(
        SubjectDefinition("hindi", "हिंदी", "Hindi", "अ",
            "पठन, लेखन, व्याकरण, शब्द-भंडार और साहित्य", "Reading, writing, grammar, vocabulary and literature"),
        SubjectDefinition("english", "अंग्रेजी", "English", "A",
            "Listening, speaking, reading, writing and grammar", "Listening, speaking, reading, writing and grammar"),
        SubjectDefinition("maths", "गणित", "Mathematics", "➗",
            "संख्या, संक्रियाएँ, मापन, आकृतियाँ और तर्क", "Numbers, operations, measurement, shapes and reasoning"),
        SubjectDefinition("evs", "पर्यावरण अध्ययन", "Environmental Studies", "🌍",
            "प्रकृति, समाज, स्वास्थ्य और हमारे आसपास की दुनिया", "Nature, society, health and the world around us"),
        SubjectDefinition("art", "कला शिक्षा", "Art Education", "🎨",
            "चित्रकला, शिल्प, संगीत और अभिव्यक्ति", "Drawing, craft, music and expression"),
        SubjectDefinition("pe", "शारीरिक शिक्षा और स्वास्थ्य", "Physical Education and Well-being", "🏃",
            "खेल, गति, सहयोग और स्वास्थ्यकर आदतें", "Games, movement, cooperation and healthy habits")
    )

    private val preparatorySubjects = listOf(
        SubjectDefinition("hindi", "हिंदी", "Hindi", "अ",
            "पठन, लेखन, व्याकरण, शब्द-भंडार और साहित्य", "Reading, writing, grammar, vocabulary and literature"),
        SubjectDefinition("english", "अंग्रेजी", "English", "A",
            "Listening, speaking, reading, writing and grammar", "Listening, speaking, reading, writing and grammar"),
        SubjectDefinition("maths", "गणित", "Mathematics", "➗",
            "संख्या, संक्रियाएँ, भिन्न, मापन, ज्यामिति और आँकड़े", "Numbers, operations, fractions, measurement, geometry and data"),
        SubjectDefinition("world", "हमारी दुनिया", "The World Around Us", "🌏",
            "प्राकृतिक और सामाजिक दुनिया का अवलोकन व खोज", "Observation and exploration of the natural and social world"),
        SubjectDefinition("art", "कला शिक्षा", "Art Education", "🎨",
            "दृश्य कला, संगीत, नाटक और रचनात्मक अभिव्यक्ति", "Visual arts, music, drama and creative expression"),
        SubjectDefinition("pe", "शारीरिक शिक्षा और स्वास्थ्य", "Physical Education and Well-being", "🏃",
            "खेल, फिटनेस, सहयोग और स्वास्थ्यकर आदतें", "Games, fitness, cooperation and healthy habits"),
        SubjectDefinition("digital", "डिजिटल साक्षरता", "Digital Literacy", "💻",
            "उपकरणों की समझ, सुरक्षित उपयोग और शुरुआती डिजिटल कौशल", "Understanding devices, safe use and introductory digital skills")
    )

    fun subjectsFor(grade: GradeLevel): List<SubjectDefinition> = when (grade.id) {
        "nursery", "lkg", "ukg" -> foundationalSubjects
        "class1", "class2" -> primarySubjects
        else -> preparatorySubjects
    }

    fun gradeById(id: String): GradeLevel? = grades.firstOrNull { it.id == id }
}
