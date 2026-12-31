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

    private val lkgHindi = listOf(CourseLesson("lkg-hi-swar", "स्वर पहचानें", "Recognising Vowels", "अ", "स्वरों को शब्दों के साथ पहचानें।", listOf(CourseCard("अ से अनार", "A — Anar", "अ से, अनार", "A, Anar"), CourseCard("आ से आम", "आ — Aam", "आ से, आम", "आ, Aam"), CourseCard("इ से इमली", "इ — Imli", "इ से, इमली", "इ, Imli"))), CourseLesson("lkg-hi-words", "दो अक्षर के शब्द", "Two-letter Words", "📖", "सरल शब्द पढ़ें।", listOf(CourseCard("जल", "Water", "जल", "Water"), CourseCard("फल", "Fruit", "फल", "Fruit"), CourseCard("घर", "Home", "घर", "Home"), CourseCard("वन", "Forest", "वन", "Forest"))))

    private val lkgEnglish = listOf(CourseLesson("lkg-en-letters", "A से F तक", "Letters A to F", "🔤", "अक्षरों के नाम सुनें।", listOf(CourseCard("अक्षर A", "Letter A", "अक्षर ए", "Letter A"), CourseCard("अक्षर B", "Letter B", "अक्षर बी", "Letter B"), CourseCard("अक्षर C", "Letter C", "अक्षर सी", "Letter C"), CourseCard("अक्षर D", "Letter D", "अक्षर डी", "Letter D"), CourseCard("अक्षर E", "Letter E", "अक्षर ई", "Letter E"), CourseCard("अक्षर F", "Letter F", "अक्षर एफ", "Letter F"))), CourseLesson("lkg-en-phonics", "पहली ध्वनि", "Beginning Sounds", "🔊", "शब्दों की शुरुआती ध्वनि पहचानें।", listOf(CourseCard("A — Apple", "A — Apple", "ए, ऐ — Apple", "A says /a/ in apple."), CourseCard("B — Ball", "B — Ball", "बी, ब — Ball", "B says /b/ in ball."), CourseCard("C — Cat", "C — Cat", "सी, क — Cat", "C says /k/ in cat."))))

    private val lkgMaths = listOf(CourseLesson("lkg-math-count", "१ से १० तक गिनती", "Counting 1 to 10", "🔢", "संख्या और गिनती का अभ्यास करें।", listOf(CourseCard("१ — एक", "1 — One", "एक", "One"), CourseCard("२ — दो", "2 — Two", "दो", "Two"), CourseCard("३ — तीन", "3 — Three", "तीन", "Three"), CourseCard("४ — चार", "4 — Four", "चार", "Four"), CourseCard("५ — पाँच", "5 — Five", "पाँच", "Five"), CourseCard("६ — छह", "6 — Six", "छह", "Six"), CourseCard("७ — सात", "7 — Seven", "सात", "Seven"), CourseCard("८ — आठ", "8 — Eight", "आठ", "Eight"), CourseCard("९ — नौ", "9 — Nine", "नौ", "Nine"), CourseCard("१० — दस", "10 — Ten", "दस", "Ten"))), CourseLesson("lkg-math-shapes", "आकार और तुलना", "Shapes and Comparing", "🔺", "आकार और माप की तुलना करें।", listOf(CourseCard("वृत्त", "Circle", "वृत्त", "Circle"), CourseCard("वर्ग", "Square", "वर्ग", "Square"), CourseCard("अधिक", "More", "अधिक", "More"), CourseCard("कम", "Fewer", "कम", "Fewer"))))

    private val lkgEnvironment = listOf(CourseLesson("lkg-env-home", "घर और परिवार", "Home and Family", "🏠", "घर और परिवार की पहचान करें।", listOf(CourseCard("परिवार", "Family", "परिवार", "Family"), CourseCard("रसोई", "Kitchen", "रसोई", "Kitchen"), CourseCard("कमरा", "Room", "कमरा", "Room"))), CourseLesson("lkg-env-living", "पौधे और जानवर", "Plants and Animals", "🌱", "जीव-जगत को पहचानें।", listOf(CourseCard("पौधे को पानी चाहिए।", "A plant needs water.", "पौधे को पानी चाहिए।", "A plant needs water."), CourseCard("गाय पालतू जानवर है।", "A cow is a domestic animal.", "गाय पालतू जानवर है।", "A cow is a domestic animal."), CourseCard("शेर जंगली जानवर है।", "A lion is a wild animal.", "शेर जंगली जानवर है।", "A lion is a wild animal."))))

    private val lkgStories = listOf(CourseLesson("lkg-story-seed", "छोटा बीज", "The Little Seed", "🌱", "प्रकृति पर मौलिक कहानी।", listOf(CourseCard("एक बीज मिट्टी में था।", "A seed was in the soil.", "एक बीज मिट्टी में था।", "A seed was in the soil."), CourseCard("बारिश आई और धूप निकली।", "Rain came and the sun shone.", "बारिश आई और धूप निकली।", "Rain came and the sun shone."), CourseCard("एक छोटा पौधा उगा।", "A little plant grew.", "एक छोटा पौधा उगा।", "A little plant grew."))))

    private val lkgArt = listOf(CourseLesson("lkg-art-lines", "रेखाओं से आकार", "Shapes with Lines", "✏️", "रेखाओं से सरल आकार बनाएँ।", listOf(CourseCard("तीन रेखाओं से त्रिभुज बनाएँ।", "Make a triangle with three lines.", "तीन रेखाओं से त्रिभुज बनाएँ।", "Make a triangle with three lines."), CourseCard("चार भुजाओं से वर्ग बनाएँ।", "Make a square with four sides.", "चार भुजाओं से वर्ग बनाएँ।", "Make a square with four sides."))), CourseLesson("lkg-art-colours", "रंग पहचानें", "Recognising Colours", "🎨", "चित्रों में रंग भरें।", listOf(CourseCard("लाल", "Red", "लाल", "Red"), CourseCard("पीला", "Yellow", "पीला", "Yellow"), CourseCard("नीला", "Blue", "नीला", "Blue"), CourseCard("हरा", "Green", "हरा", "Green"))))

    private val lkgMovement = listOf(CourseLesson("lkg-move-rhythm", "संतुलन और ताल", "Balance and Rhythm", "🤸", "सुरक्षित जगह में सरल गतिविधियाँ करें।", listOf(CourseCard("एक जगह खड़े होकर हाथ फैलाएँ।", "Stand in place and stretch your arms.", "एक जगह खड़े होकर हाथ फैलाएँ।", "Stand in place and stretch your arms."), CourseCard("धीमी और तेज़ ताल पर ताली बजाएँ।", "Clap to a slow and fast beat.", "धीमी और तेज़ ताल पर ताली बजाएँ।", "Clap to a slow and fast beat."))), CourseLesson("lkg-move-health", "अच्छी आदतें", "Healthy Habits", "🧼", "स्वच्छता की आदतें सीखें।", listOf(CourseCard("दाँत रोज़ साफ करें।", "Brush your teeth every day.", "दाँत रोज़ साफ करें।", "Brush your teeth every day."), CourseCard("खेलने के बाद हाथ धोएँ।", "Wash hands after playing.", "खेलने के बाद हाथ धोएँ।", "Wash hands after playing."))))


    private val ukgHindi = listOf(
        CourseLesson("ukg-hi-letters","अक्षर और शब्द","Letters and Words","अ","अक्षरों से शब्द पहचानें।",listOf(CourseCard("अ से अनार","Anar","अ से, अनार","Anar"),CourseCard("क से कमल","Kamal","क से, कमल","Kamal"),CourseCard("म से मछली","Fish","म से, मछली","Fish"))),
        CourseLesson("ukg-hi-matra","सरल मात्राएँ","Simple Matras","ा","मात्रा लगाकर शब्द पढ़ें।",listOf(CourseCard("क + ा = का","क + ा = का","क में आ की मात्रा से का बनता है।","Adding the aa sign to क makes का."),CourseCard("माला","Garland","मा-ला, माला","Maala, garland"),CourseCard("किताब","Book","कि-ताब, किताब","Kitaab, book"))),
        CourseLesson("ukg-hi-sentences","छोटे वाक्य","Simple Sentences","📝","सरल वाक्य पढ़ें।",listOf(CourseCard("यह मेरा घर है।","This is my home.","यह मेरा घर है।","This is my home."),CourseCard("मुझे आम पसंद है।","I like mangoes.","मुझे आम पसंद है।","I like mangoes.")))
    )
    private val ukgEnglish = listOf(
        CourseLesson("ukg-en-alphabet","A से Z तक","Letters A to Z","🔤","अंग्रेजी वर्णमाला पहचानें।",listOf(CourseCard("A B C D","A B C D","ए, बी, सी, डी","A, B, C, D"),CourseCard("E F G H","E F G H","ई, एफ, जी, एच","E, F, G, H"),CourseCard("I J K L","I J K L","आइ, जे, के, एल","I, J, K, L"),CourseCard("M N O P","M N O P","एम, एन, ओ, पी","M, N, O, P"),CourseCard("Q R S T","Q R S T","क्यू, आर, एस, टी","Q, R, S, T"),CourseCard("U V W X Y Z","U V W X Y Z","यू, वी, डब्ल्यू, एक्स, वाई, ज़ेड","U, V, W, X, Y, Z"))),
        CourseLesson("ukg-en-sentences","सरल अंग्रेजी वाक्य","Simple English Sentences","📖","आसान वाक्य पढ़ें और सुनें।",listOf(CourseCard("This is a book.","This is a book.","यह एक किताब है।","This is a book."),CourseCard("I see a bird.","I see a bird.","मुझे एक चिड़िया दिखती है।","I see a bird."),CourseCard("The sun is hot.","The sun is hot.","सूरज गर्म है।","The sun is hot.")))
    )
    private val ukgMaths = listOf(
        CourseLesson("ukg-math-count","१ से २० तक गिनती","Counting 1 to 20","🔢","संख्याएँ पहचानें।",listOf(CourseCard("१ — एक","1 — One","एक","One"),CourseCard("२ — दो","2 — Two","दो","Two"),CourseCard("३ — तीन","3 — Three","तीन","Three"),CourseCard("४ — चार","4 — Four","चार","Four"),CourseCard("५ — पाँच","5 — Five","पाँच","Five"),CourseCard("६ — छह","6 — Six","छह","Six"),CourseCard("७ — सात","7 — Seven","सात","Seven"),CourseCard("८ — आठ","8 — Eight","आठ","Eight"),CourseCard("९ — नौ","9 — Nine","नौ","Nine"),CourseCard("१० — दस","10 — Ten","दस","Ten"),CourseCard("११ — ग्यारह","11 — Eleven","ग्यारह","Eleven"),CourseCard("१२ — बारह","12 — Twelve","बारह","Twelve"),CourseCard("१३ — तेरह","13 — Thirteen","तेरह","Thirteen"),CourseCard("१४ — चौदह","14 — Fourteen","चौदह","Fourteen"),CourseCard("१५ — पंद्रह","15 — Fifteen","पंद्रह","Fifteen"),CourseCard("१६ — सोलह","16 — Sixteen","सोलह","Sixteen"),CourseCard("१७ — सत्रह","17 — Seventeen","सत्रह","Seventeen"),CourseCard("१८ — अठारह","18 — Eighteen","अठारह","Eighteen"),CourseCard("१९ — उन्नीस","19 — Nineteen","उन्नीस","Nineteen"),CourseCard("२० — बीस","20 — Twenty","बीस","Twenty"))),
        CourseLesson("ukg-math-add","जोड़ और घटाव","Addition and Subtraction","➕","वस्तुओं से सरल गणना करें।",listOf(CourseCard("२ + १ = ३","2 + 1 = 3","दो में एक जोड़ने पर तीन होते हैं।","Two plus one equals three."),CourseCard("३ − १ = २","3 - 1 = 2","तीन में से एक घटाने पर दो बचते हैं।","Three minus one equals two.")))
    )
    private val ukgEnvironment = listOf(
        CourseLesson("ukg-env-community","हमारा समुदाय","Our Community","🌍","आसपास की जगहें जानें।",listOf(CourseCard("अस्पताल में इलाज होता है।","People receive care at a hospital.","अस्पताल में इलाज होता है।","People receive care at a hospital."),CourseCard("डाकघर में चिट्ठियाँ भेजते हैं।","Letters are sent at a post office.","डाकघर में चिट्ठियाँ भेजते हैं।","Letters are sent at a post office."),CourseCard("बाज़ार में सामान मिलता है।","We find goods at a market.","बाज़ार में सामान मिलता है।","We find goods at a market."))),
        CourseLesson("ukg-env-weather","मौसम और प्रकृति","Weather and Nature","☀️","मौसम और पानी बचाना सीखें।",listOf(CourseCard("आज धूप निकली है।","It is a sunny day.","आज धूप निकली है।","It is a sunny day."),CourseCard("आज बारिश हो रही है।","It is a rainy day.","आज बारिश हो रही है।","It is a rainy day."),CourseCard("पानी बचाएँ।","Save water.","पानी बचाएँ।","Save water.")))
    )
    private val ukgStories = listOf(
        CourseLesson("ukg-story-team","मिलकर काम","Working Together","🤝","सहयोग पर मौलिक कहानी।",listOf(CourseCard("तीन मित्रों ने बगीचा साफ किया।","Three friends cleaned the garden.","तीन मित्रों ने बगीचा साफ किया।","Three friends cleaned the garden."),CourseCard("उन्होंने पौधों में पानी डाला।","They watered the plants.","उन्होंने पौधों में पानी डाला।","They watered the plants."),CourseCard("सबने मिलकर अच्छा काम किया।","They did a good job together.","सबने मिलकर अच्छा काम किया।","They did a good job together.")))
    )
    private val ukgArt = listOf(
        CourseLesson("ukg-art-shapes","आकारों से चित्र","Pictures with Shapes","🖍️","आकारों से चित्र बनाएँ।",listOf(CourseCard("वृत्त से सूरज बनाएँ।","Make a sun using a circle.","वृत्त से सूरज बनाएँ।","Make a sun using a circle."),CourseCard("त्रिभुज से पहाड़ बनाएँ।","Make a hill using a triangle.","त्रिभुज से पहाड़ बनाएँ।","Make a hill using a triangle.")))
    )
    private val ukgMovement = listOf(
        CourseLesson("ukg-move-rhythm","ताल और समन्वय","Rhythm and Coordination","🤸","सुरक्षित जगह में गतिविधियाँ करें।",listOf(CourseCard("चार कदम चलें और रुकें।","Walk four steps and stop.","चार कदम चलें और रुकें।","Walk four steps and stop."),CourseCard("ताल सुनकर ताली बजाएँ।","Listen and clap to the beat.","ताल सुनकर ताली बजाएँ।","Listen and clap to the beat."))),
        CourseLesson("ukg-move-health","स्वास्थ्य और सुरक्षा","Health and Safety","🧼","स्वच्छता की आदतें सीखें।",listOf(CourseCard("खाँसते समय मुँह ढकें।","Cover your mouth when coughing.","खाँसते समय मुँह ढकें।","Cover your mouth when coughing."),CourseCard("साफ पानी पिएँ।","Drink clean water.","साफ पानी पिएँ।","Drink clean water.")))
    )


    private val class1Hindi = listOf(
        CourseLesson("c1-hi-letters", "स्वर और व्यंजन", "Vowels and Consonants", "अ", "अक्षरों को शब्दों के साथ पहचानें।", listOf(
            CourseCard("अ से अनार", "A for Anar", "अ से, अनार", "A for Anar"),
            CourseCard("आ से आम", "Aa for Aam", "आ से, आम", "Aa for Aam"),
            CourseCard("क से कमल", "Ka for Kamal", "क से, कमल", "Ka for Kamal"),
            CourseCard("म से मछली", "Ma for Machhli", "म से, मछली", "Ma for Machhli")
        )),
        CourseLesson("c1-hi-matra", "मात्राओं से शब्द", "Words with Matras", "ा", "मात्रा लगाकर शब्द पढ़ें।", listOf(
            CourseCard("क + ा = का", "क + ा = का", "क में आ की मात्रा लगाने से का बनता है।", "Adding the aa sign to क makes का."),
            CourseCard("मा-ला — माला", "माला — Garland", "मा, ला — माला", "Maala, a garland."),
            CourseCard("कि-ता-ब — किताब", "किताब — Book", "कि, ता, ब — किताब", "Kitaab, a book.")
        )),
        CourseLesson("c1-hi-sentences", "सरल वाक्य", "Simple Sentences", "📖", "छोटे वाक्य पढ़ें और सुनें।", listOf(
            CourseCard("यह मेरा घर है।", "This is my home.", "यह मेरा घर है।", "This is my home."),
            CourseCard("रीना पौधे को पानी देती है।", "Reena waters the plant.", "रीना पौधे को पानी देती है।", "Reena waters the plant.")
        ))
    )
    private val class1English = listOf(
        CourseLesson("c1-en-phonics", "अक्षर और ध्वनियाँ", "Letters and Sounds", "🔤", "अक्षर और शुरुआती शब्द पहचानें।", listOf(
            CourseCard("A — Apple", "A — Apple", "A, Apple", "A, Apple"),
            CourseCard("B — Ball", "B — Ball", "B, Ball", "B, Ball"),
            CourseCard("C — Cat", "C — Cat", "C, Cat", "C, Cat"),
            CourseCard("D — Dog", "D — Dog", "D, Dog", "D, Dog")
        )),
        CourseLesson("c1-en-sentences", "छोटे अंग्रेजी वाक्य", "Short English Sentences", "💬", "सरल अंग्रेजी वाक्य सुनें और बोलें।", listOf(
            CourseCard("I am a child.", "I am a child.", "मैं एक बच्चा हूँ।", "I am a child."),
            CourseCard("This is my bag.", "This is my bag.", "यह मेरा बैग है।", "This is my bag."),
            CourseCard("The sun is bright.", "The sun is bright.", "सूरज चमकदार है।", "The sun is bright.")
        ))
    )
    private val class1Maths = listOf(
        CourseLesson("c1-math-numbers", "संख्या और दहाई-इकाई", "Numbers, Tens and Ones", "🔢", "संख्या क्रम और स्थानीय मान समझें।", listOf(
            CourseCard("१, २, ३, ४, ५", "1, 2, 3, 4, 5", "एक, दो, तीन, चार, पाँच", "One, two, three, four, five"),
            CourseCard("१० = १ दहाई", "10 = 1 ten", "दस में एक दहाई होती है।", "Ten is one group of ten."),
            CourseCard("२३ = २ दहाई और ३ इकाई", "23 = 2 tens and 3 ones", "तेईस में दो दहाई और तीन इकाई हैं।", "Twenty-three has two tens and three ones.")
        )),
        CourseLesson("c1-math-operations", "जोड़ और घटाव", "Addition and Subtraction", "➕", "सरल गणना करें।", listOf(
            CourseCard("३ + २ = ५", "3 + 2 = 5", "तीन में दो जोड़ने पर पाँच होते हैं।", "Three plus two equals five."),
            CourseCard("७ − ३ = ४", "7 - 3 = 4", "सात में से तीन घटाने पर चार बचते हैं।", "Seven minus three equals four.")
        )),
        CourseLesson("c1-math-shapes", "आकार और पैटर्न", "Shapes and Patterns", "🔺", "आकारों और क्रम को पहचानें।", listOf(
            CourseCard("वृत्त", "Circle", "वृत्त", "Circle"),
            CourseCard("वर्ग", "Square", "वर्ग", "Square"),
            CourseCard("लाल, नीला, लाल, नीला", "Red, blue, red, blue", "यह दोहराता रंग पैटर्न है।", "This is a repeating colour pattern.")
        ))
    )
    private val class1Evs = listOf(
        CourseLesson("c1-evs-family", "परिवार और विद्यालय", "Family and School", "🏫", "परिवार और विद्यालय में सहयोग समझें।", listOf(
            CourseCard("परिवार के लोग एक-दूसरे की मदद करते हैं।", "Family members help one another.", "परिवार के लोग एक-दूसरे की मदद करते हैं।", "Family members help one another."),
            CourseCard("विद्यालय में हम मिलकर सीखते हैं।", "We learn together at school.", "विद्यालय में हम मिलकर सीखते हैं।", "We learn together at school.")
        )),
        CourseLesson("c1-evs-nature", "पौधे और जानवर", "Plants and Animals", "🌱", "जीवों की ज़रूरतें पहचानें।", listOf(
            CourseCard("पौधों को पानी, हवा और धूप चाहिए।", "Plants need water, air and sunlight.", "पौधों को पानी, हवा और धूप चाहिए।", "Plants need water, air and sunlight."),
            CourseCard("जानवरों को भोजन और पानी चाहिए।", "Animals need food and water.", "जानवरों को भोजन और पानी चाहिए।", "Animals need food and water.")
        )),
        CourseLesson("c1-evs-health", "भोजन, पानी और स्वच्छता", "Food, Water and Cleanliness", "💧", "स्वस्थ रहने की आदतें सीखें।", listOf(
            CourseCard("पौष्टिक भोजन खाएँ।", "Eat nutritious food.", "पौष्टिक भोजन खाएँ।", "Eat nutritious food."),
            CourseCard("खाने से पहले हाथ धोएँ।", "Wash hands before eating.", "खाने से पहले हाथ धोएँ।", "Wash hands before eating.")
        ))
    )
    private val class1Art = listOf(
        CourseLesson("c1-art-drawing", "रेखा, आकार और चित्र", "Lines, Shapes and Pictures", "🎨", "रेखाओं और आकारों से चित्र बनाएँ।", listOf(
            CourseCard("सीधी और टेढ़ी रेखाएँ बनाएँ।", "Draw straight and curved lines.", "सीधी और टेढ़ी रेखाएँ बनाएँ।", "Draw straight and curved lines."),
            CourseCard("त्रिभुज और वर्ग से चित्र बनाएँ।", "Make a picture with a triangle and square.", "त्रिभुज और वर्ग से चित्र बनाएँ।", "Make a picture with a triangle and square.")
        ))
    )
    private val class1Pe = listOf(
        CourseLesson("c1-pe-movement", "गति और संतुलन", "Movement and Balance", "🏃", "सुरक्षित जगह में गतिविधियाँ करें।", listOf(
            CourseCard("धीरे चलें और संकेत पर रुकें।", "Walk slowly and stop at a signal.", "धीरे चलें और संकेत पर रुकें।", "Walk slowly and stop at a signal."),
            CourseCard("साथियों के साथ बारी-बारी खेलें।", "Take turns while playing with others.", "साथियों के साथ बारी-बारी खेलें।", "Take turns while playing with others.")
        )),
        CourseLesson("c1-pe-health", "स्वास्थ्य और खेल भावना", "Well-being and Fair Play", "🤝", "सहयोग और सुरक्षित खेल सीखें।", listOf(
            CourseCard("खेल में नियमों का पालन करें।", "Follow the rules of a game.", "खेल में नियमों का पालन करें।", "Follow the rules of a game."),
            CourseCard("खेल के बाद पानी पिएँ और आराम करें।", "Drink water and rest after playing.", "खेल के बाद पानी पिएँ और आराम करें।", "Drink water and rest after playing.")
        ))
    )


    private val class2Hindi = listOf(
        CourseLesson("c2-hi-reading", "पठन और समझ", "Reading and Understanding", "📖", "छोटे अनुच्छेद पढ़कर अर्थ समझें।", listOf(
            CourseCard("मोहन रोज़ सुबह पौधों को पानी देता है।", "Mohan waters the plants every morning.", "मोहन रोज़ सुबह पौधों को पानी देता है।", "Mohan waters the plants every morning."),
            CourseCard("पौधों को बढ़ने के लिए धूप और पानी चाहिए।", "Plants need sunlight and water to grow.", "पौधों को बढ़ने के लिए धूप और पानी चाहिए।", "Plants need sunlight and water to grow."),
            CourseCard("हमें पेड़ों की देखभाल करनी चाहिए।", "We should take care of trees.", "हमें पेड़ों की देखभाल करनी चाहिए।", "We should take care of trees.")
        )),
        CourseLesson("c2-hi-matra", "मात्राएँ और शब्द-रचना", "Matras and Word Building", "ा", "मात्राओं से नए शब्द बनाना सीखें।", listOf(
            CourseCard("कि — किताब", "Ki — Kitaab (book)", "कि से किताब का पहला अक्षर बनता है।", "Ki is the first sound in kitaab."),
            CourseCard("कु — कुर्सी", "Ku — Kursi (chair)", "कु से कुर्सी शब्द शुरू होता है।", "Ku begins the word kursi."),
            CourseCard("गु — गुलाब", "Gu — Gulaab (rose)", "गु से गुलाब शब्द शुरू होता है।", "Gu begins the word gulaab.")
        )),
        CourseLesson("c2-hi-sentence", "वाक्य और विराम-चिह्न", "Sentences and Punctuation", "✍️", "वाक्य के अंत में सही विराम-चिह्न लगाएँ।", listOf(
            CourseCard("राम खेल रहा है।", "Ram is playing.", "राम खेल रहा है।", "Ram is playing."),
            CourseCard("तुम कहाँ जा रहे हो?", "Where are you going?", "तुम कहाँ जा रहे हो?", "Where are you going?"),
            CourseCard("वाह! कितना सुंदर फूल है!", "Wow! What a beautiful flower!", "वाह! कितना सुंदर फूल है!", "Wow! What a beautiful flower!")
        ))
    )
    private val class2English = listOf(
        CourseLesson("c2-en-phonics", "शब्द और ध्वनि", "Words and Sounds", "🔤", "शब्दों की शुरुआती और अंतिम ध्वनियाँ सुनें।", listOf(
            CourseCard("Ship — शिप", "Ship", "Ship", "Ship"),
            CourseCard("Fish — फिश", "Fish", "Fish", "Fish"),
            CourseCard("Chair — चेयर", "Chair", "Chair", "Chair")
        )),
        CourseLesson("c2-en-vocabulary", "विपरीत अर्थ वाले शब्द", "Opposite Words", "↔️", "विपरीत अर्थ वाले सामान्य शब्द सीखें।", listOf(
            CourseCard("Big — Small", "Big — Small", "Big means बड़ा; small means छोटा.", "Big means large; small means little."),
            CourseCard("Hot — Cold", "Hot — Cold", "Hot का अर्थ गर्म और cold का अर्थ ठंडा है।", "Hot means warm; cold means not warm."),
            CourseCard("Day — Night", "Day — Night", "Day दिन है और night रात है।", "Day is daytime and night is nighttime.")
        )),
        CourseLesson("c2-en-sentences", "वाक्य पढ़ें और लिखें", "Read and Write Sentences", "📝", "छोटे वाक्यों का अभ्यास करें।", listOf(
            CourseCard("I go to school.", "I go to school.", "मैं विद्यालय जाता हूँ।", "I go to school."),
            CourseCard("She has a red ball.", "She has a red ball.", "उसके पास लाल गेंद है।", "She has a red ball."),
            CourseCard("We help our friends.", "We help our friends.", "हम अपने मित्रों की मदद करते हैं।", "We help our friends.")
        ))
    )
    private val class2Maths = listOf(
        CourseLesson("c2-math-numbers", "संख्या और स्थानीय मान", "Numbers and Place Value", "🔢", "सैकड़ा, दहाई और इकाई समझें।", listOf(
            CourseCard("१०० = १ सैकड़ा", "100 = 1 hundred", "एक सौ में एक सैकड़ा होता है।", "One hundred is one group of a hundred."),
            CourseCard("१४२ = १ सैकड़ा, ४ दहाई, २ इकाई", "142 = 1 hundred, 4 tens, 2 ones", "एक सौ बयालीस में एक सैकड़ा, चार दहाई और दो इकाई हैं।", "One hundred forty-two has one hundred, four tens and two ones."),
            CourseCard("१००, ११०, १२०, १३०", "100, 110, 120, 130", "हर बार दस बढ़ रहा है।", "The number increases by ten each time.")
        )),
        CourseLesson("c2-math-operations", "जोड़ और घटाव का अभ्यास", "Practising Addition and Subtraction", "➕", "दो अंकों की संख्याओं पर अभ्यास करें।", listOf(
            CourseCard("२३ + १४ = ३७", "23 + 14 = 37", "तेईस और चौदह का योग सैंतीस है।", "Twenty-three plus fourteen equals thirty-seven."),
            CourseCard("४८ − १६ = ३२", "48 - 16 = 32", "अड़तालीस में से सोलह घटाने पर बत्तीस बचते हैं।", "Forty-eight minus sixteen equals thirty-two."),
            CourseCard("५ का पहाड़ा: ५, १०, १५, २०", "5 times table: 5, 10, 15, 20", "पाँच एकम पाँच, पाँच दूनी दस, पाँच तिया पंद्रह, पाँच चौके बीस।", "Five times one is five, five times two is ten, five times three is fifteen, five times four is twenty.")
        )),
        CourseLesson("c2-math-measure", "मापन और समय", "Measurement and Time", "📏", "लंबाई, समय और दैनिक मापन पहचानें।", listOf(
            CourseCard("लंबाई सेंटीमीटर और मीटर में मापते हैं।", "Length is measured in centimetres and metres.", "लंबाई सेंटीमीटर और मीटर में मापते हैं।", "Length is measured in centimetres and metres."),
            CourseCard("एक घंटे में ६० मिनट होते हैं।", "One hour has 60 minutes.", "एक घंटे में साठ मिनट होते हैं।", "One hour has sixty minutes."),
            CourseCard("सप्ताह में सात दिन होते हैं।", "There are seven days in a week.", "सप्ताह में सात दिन होते हैं।", "There are seven days in a week.")
        ))
    )
    private val class2Evs = listOf(
        CourseLesson("c2-evs-neighbourhood", "हमारा पड़ोस", "Our Neighbourhood", "🏘️", "पड़ोस की जगहों और सेवाओं को जानें।", listOf(
            CourseCard("डाकघर में पत्र और पार्सल भेजे जाते हैं।", "Letters and parcels are sent at a post office.", "डाकघर में पत्र और पार्सल भेजे जाते हैं।", "Letters and parcels are sent at a post office."),
            CourseCard("अस्पताल में स्वास्थ्य सेवाएँ मिलती हैं।", "Health services are available at a hospital.", "अस्पताल में स्वास्थ्य सेवाएँ मिलती हैं।", "Health services are available at a hospital."),
            CourseCard("सार्वजनिक स्थान साफ रखना सबकी ज़िम्मेदारी है।", "Keeping public places clean is everyone's responsibility.", "सार्वजनिक स्थान साफ रखना सबकी ज़िम्मेदारी है।", "Keeping public places clean is everyone's responsibility.")
        )),
        CourseLesson("c2-evs-water-air", "हवा और पानी", "Air and Water", "💧", "हवा और पानी का महत्व समझें।", listOf(
            CourseCard("हवा हमारे आसपास होती है।", "Air is all around us.", "हवा हमारे आसपास होती है।", "Air is all around us."),
            CourseCard("सभी जीवों को पानी की आवश्यकता होती है।", "All living things need water.", "सभी जीवों को पानी की आवश्यकता होती है।", "All living things need water."),
            CourseCard("नल खुला न छोड़ें।", "Do not leave the tap running.", "नल खुला न छोड़ें।", "Do not leave the tap running.")
        )),
        CourseLesson("c2-evs-food-safety", "भोजन और सुरक्षा", "Food and Safety", "🥗", "भोजन, स्वच्छता और सुरक्षित आदतें सीखें।", listOf(
            CourseCard("भोजन खाने से पहले हाथ धोएँ।", "Wash your hands before eating.", "भोजन खाने से पहले हाथ धोएँ।", "Wash your hands before eating."),
            CourseCard("फल और सब्ज़ियाँ धोकर खाएँ।", "Wash fruits and vegetables before eating.", "फल और सब्ज़ियाँ धोकर खाएँ।", "Wash fruits and vegetables before eating."),
            CourseCard("सड़क पार करते समय बड़े व्यक्ति की सहायता लें।", "Ask an adult for help when crossing the road.", "सड़क पार करते समय बड़े व्यक्ति की सहायता लें।", "Ask an adult for help when crossing the road.")
        ))
    )
    private val class2Art = listOf(
        CourseLesson("c2-art-observe", "देखकर चित्र बनाना", "Drawing from Observation", "🎨", "आसपास की वस्तुओं को देखकर चित्र बनाएँ।", listOf(
            CourseCard("एक फल को ध्यान से देखकर उसका चित्र बनाएँ।", "Look carefully at a fruit and draw it.", "एक फल को ध्यान से देखकर उसका चित्र बनाएँ।", "Look carefully at a fruit and draw it."),
            CourseCard("चित्र में पास और दूर की वस्तुएँ दिखाएँ।", "Show near and far objects in a picture.", "चित्र में पास और दूर की वस्तुएँ दिखाएँ।", "Show near and far objects in a picture.")
        )),
        CourseLesson("c2-art-craft", "कागज़ और पैटर्न", "Paper and Patterns", "✂️", "कागज़ से सुरक्षित सरल कला गतिविधियाँ करें।", listOf(
            CourseCard("कागज़ पर रंगों का क्रम बनाएँ।", "Create a colour sequence on paper.", "कागज़ पर रंगों का क्रम बनाएँ।", "Create a colour sequence on paper."),
            CourseCard("कागज़ मोड़कर सरल आकृति बनाएँ।", "Fold paper to make a simple shape.", "कागज़ मोड़कर सरल आकृति बनाएँ।", "Fold paper to make a simple shape.")
        ))
    )
    private val class2Pe = listOf(
        CourseLesson("c2-pe-coordination", "समन्वय और टीम खेल", "Coordination and Team Games", "⚽", "सहयोग से खेलना सीखें।", listOf(
            CourseCard("खेल में अपनी बारी का इंतज़ार करें।", "Wait for your turn in a game.", "खेल में अपनी बारी का इंतज़ार करें।", "Wait for your turn in a game."),
            CourseCard("टीम के साथियों का उत्साह बढ़ाएँ।", "Encourage your teammates.", "टीम के साथियों का उत्साह बढ़ाएँ।", "Encourage your teammates."),
            CourseCard("जीत और हार दोनों में अच्छा व्यवहार रखें।", "Show good sportsmanship in winning and losing.", "जीत और हार दोनों में अच्छा व्यवहार रखें।", "Show good sportsmanship in winning and losing.")
        )),
        CourseLesson("c2-pe-health", "स्वास्थ्य और शरीर की देखभाल", "Health and Body Care", "🧼", "स्वच्छता, आराम और सुरक्षित गतिविधियों को समझें।", listOf(
            CourseCard("रोज़ स्वच्छता का ध्यान रखें।", "Take care of personal hygiene every day.", "रोज़ स्वच्छता का ध्यान रखें।", "Take care of personal hygiene every day."),
            CourseCard("पर्याप्त नींद और आराम ज़रूरी है।", "Enough sleep and rest are important.", "पर्याप्त नींद और आराम ज़रूरी है।", "Enough sleep and rest are important."),
            CourseCard("खेलते समय सुरक्षित नियम मानें।", "Follow safety rules while playing.", "खेलते समय सुरक्षित नियम मानें।", "Follow safety rules while playing.")
        ))
    )

    fun lessonsFor(gradeId: String, subjectId: String): List<CourseLesson> {
        return when (gradeId) {
            "nursery" -> when (subjectId) { "hindi" -> nurseryHindi; "english" -> nurseryEnglish; "maths" -> nurseryMaths; "environment" -> nurseryEnvironment; "stories" -> nurseryStories; "art" -> nurseryArt; "movement" -> nurseryMovement; else -> emptyList() }
            "lkg" -> when (subjectId) { "hindi" -> lkgHindi; "english" -> lkgEnglish; "maths" -> lkgMaths; "environment" -> lkgEnvironment; "stories" -> lkgStories; "art" -> lkgArt; "movement" -> lkgMovement; else -> emptyList() }
            "ukg" -> when (subjectId) { "hindi" -> ukgHindi; "english" -> ukgEnglish; "maths" -> ukgMaths; "environment" -> ukgEnvironment; "stories" -> ukgStories; "art" -> ukgArt; "movement" -> ukgMovement; else -> emptyList() }
            "class1" -> when (subjectId) { "hindi" -> class1Hindi; "english" -> class1English; "maths" -> class1Maths; "evs" -> class1Evs; "art" -> class1Art; "pe" -> class1Pe; else -> emptyList() }
            "class2" -> when (subjectId) { "hindi" -> class2Hindi; "english" -> class2English; "maths" -> class2Maths; "evs" -> class2Evs; "art" -> class2Art; "pe" -> class2Pe; else -> emptyList() }
            else -> emptyList()
        }
    }
}
