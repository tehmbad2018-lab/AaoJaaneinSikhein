package com.aaojanenseekhen.app

import android.os.Bundle
import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.roundToInt
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


private fun photoIndexFor(lessonTitle: String, itemIndex: Int): Int? = when (lessonTitle) {
    "मात्राएँ" -> when (itemIndex) { in 0..9 -> itemIndex; 11 -> 11; else -> null }
    "English Phonics" -> mapOf(0 to 12, 4 to 14, 6 to 11, 11 to 15, 12 to 1)[itemIndex]
    "जानवर" -> mapOf(0 to 15, 1 to 14)[itemIndex]
    "फल" -> mapOf(0 to 1, 1 to 12, 2 to 13, 3 to 11, 6 to 0)[itemIndex]
    else -> null
}

@Composable
private fun LearningPhoto(photoIndex: Int, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val bitmap = remember(context) {
        BitmapFactory.decodeResource(context.resources, R.drawable.learning_photos).asImageBitmap()
    }
    Canvas(modifier) {
        val cellWidth = bitmap.width / 4
        val cellHeight = bitmap.height / 4
        val column = photoIndex % 4
        val row = photoIndex / 4
        drawImage(
            image = bitmap,
            srcOffset = IntOffset(column * cellWidth, row * cellHeight),
            srcSize = IntSize(cellWidth, cellHeight),
            dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
            filterQuality = FilterQuality.High
        )
    }
}

private val Navy = Color(0xFF18324B)
private val Teal = Color(0xFF087F8C)
private val Page = Color(0xFFF3F7FA)
private val Pale = Color(0xFFE6F2F5)

class MainActivity : ComponentActivity() {
    private lateinit var speech: HindiSpeech
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        speech = HindiSpeech(this)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Teal, secondary = Color(0xFFFFB547), background = Page, surface = Color.White, onSurface = Navy)) {
                LearningApp({ text, lang -> val parts = text.split("|||", limit = 2); if (parts.size == 2) speech.speakWithPause(parts[0], parts[1], lang) else speech.speak(text, lang) }, { speech.stop() })
            }
        }
    }
    override fun onDestroy() { if (::speech.isInitialized) speech.shutdown(); super.onDestroy() }
}

@Composable
private fun LearningApp(speak: (String, String) -> Unit, stop: () -> Unit) {
    val context = LocalContext.current
    val progressPrefs = remember(context) {
        context.getSharedPreferences("learning_progress", android.content.Context.MODE_PRIVATE)
    }
    val completedLessons = remember(progressPrefs) {
        mutableStateListOf<String>().apply {
            addAll(progressPrefs.getStringSet("completed_lessons", emptySet<String>()) ?: emptySet())
        }
    }
    var page by remember { mutableStateOf("home") }
    var lesson by remember { mutableStateOf<Lesson?>(null) }
    var selectedGrade by remember { mutableStateOf<GradeLevel?>(null) }
    var selectedSubject by remember { mutableStateOf<SubjectDefinition?>(null) }

    fun openClasses() {
        stop()
        lesson = null
        selectedGrade = null
        selectedSubject = null
        page = "classes"
    }

    Scaffold(containerColor = Page, bottomBar = {
        NavigationBar(containerColor = Color.White) {
            listOf(
                Triple("home", "होम", Icons.Default.Home),
                Triple("classes", "कक्षाएँ", Icons.Default.MenuBook),
                Triple("quiz", "अभ्यास", Icons.Default.Quiz),
                Triple("settings", "सेटिंग", Icons.Default.Settings)
            ).forEach { (id, label, icon) ->
                NavigationBarItem(
                    selected = (page == id || (id == "classes" && page in listOf("subjects", "course"))) && lesson == null,
                    onClick = {
                        stop()
                        lesson = null
                        if (id == "classes") {
                            selectedGrade = null
                            selectedSubject = null
                        }
                        page = id
                    },
                    icon = { Icon(icon, null) },
                    label = { Text(label) }
                )
            }
        }
    }) { pad ->
        when {
            lesson?.title == "पहाड़े" -> MultiplicationTablesPage(
                back = { stop(); lesson = null },
                speak = speak,
                stop = stop,
                modifier = Modifier.padding(pad)
            )
            lesson != null -> LessonPage(
                lesson = lesson!!,
                back = { stop(); lesson = null },
                speak = speak,
                stop = stop,
                isCompleted = completedLessons.contains(lesson!!.title),
                progressPrefs = progressPrefs,
                onComplete = {
                    val title = lesson!!.title
                    if (!completedLessons.contains(title)) {
                        completedLessons.add(title)
                        progressPrefs.edit().putStringSet("completed_lessons", completedLessons.toSet()).apply()
                    }
                },
                modifier = Modifier.padding(pad)
            )
            page == "classes" -> ClassSelectionPage(
                onBack = { page = "home" },
                onSelect = { selectedGrade = it; selectedSubject = null; page = "subjects" },
                modifier = Modifier.padding(pad)
            )
            page == "subjects" && selectedGrade != null -> SubjectSelectionPage(
                grade = selectedGrade!!,
                onBack = { page = "classes"; selectedGrade = null },
                onSelect = { selectedSubject = it; page = "course" },
                modifier = Modifier.padding(pad)
            )
            page == "course" && selectedGrade != null && selectedSubject != null -> SubjectCoursePage(
                grade = selectedGrade!!,
                subject = selectedSubject!!,
                onBack = { page = "subjects"; selectedSubject = null },
                speak = speak,
                stop = stop,
                modifier = Modifier.padding(pad)
            )
            page == "quiz" -> QuizPage(speak, Modifier.padding(pad))
            page == "settings" -> SettingsPage(speak, stop, Modifier.padding(pad))
            else -> HomePage(true, { lesson = it }, completedLessons.toSet(), Modifier.padding(pad))
        }
    }
}

@Composable
private fun ClassSelectionPage(
    onBack: () -> Unit,
    onSelect: (GradeLevel) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "वापस") }
                Column {
                    Text("अपनी कक्षा चुनें", color = Navy, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Choose your class", color = Color.Gray, fontSize = 13.sp)
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F4FF))) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("नर्सरी से कक्षा 5 तक", color = Navy, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("हर कक्षा के विषय और पाठ क्रम से व्यवस्थित किए जाएँगे।", color = Color(0xFF365A76), fontSize = 13.sp)
                }
            }
        }
        items(CurriculumCatalog.grades) { grade ->
            val index = CurriculumCatalog.grades.indexOf(grade)
            val tint = listOf(
                Color(0xFFE5F3FF), Color(0xFFFFF0D9), Color(0xFFE8F6EC),
                Color(0xFFF4EAFE), Color(0xFFFFE9EE), Color(0xFFE8F4F5),
                Color(0xFFFFF3DF), Color(0xFFECEFFF)
            )[index]
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onSelect(grade) },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(52.dp).background(tint, RoundedCornerShape(15.dp)), contentAlignment = Alignment.Center) {
                        Text(if (index < 3) "🎒" else "📚", fontSize = 25.sp)
                    }
                    Column(Modifier.weight(1f).padding(start = 13.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(grade.titleHindi, color = Navy, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(grade.titleEnglish + " • " + grade.ageLabel, color = Color.Gray, fontSize = 12.sp)
                        Text(if (grade.stage == CurriculumStage.FOUNDATIONAL) "आधारभूत चरण" else "तैयारी चरण", color = Teal, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Icon(Icons.Default.ChevronRight, null, tint = Teal)
                }
            }
        }
    }
}

@Composable
private fun SubjectSelectionPage(
    grade: GradeLevel,
    onBack: () -> Unit,
    onSelect: (SubjectDefinition) -> Unit,
    modifier: Modifier = Modifier
) {
    val subjects = CurriculumCatalog.subjectsFor(grade)
    LazyColumn(
        modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "कक्षा चुनें") }
                Column {
                    Text(grade.titleHindi, color = Navy, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                    Text(grade.titleEnglish + " • विषय चुनें", color = Color.Gray, fontSize = 13.sp)
                }
            }
        }
        items(subjects) { subject ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onSelect(subject) },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(50.dp).background(Color(0xFFE8F4F5), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                        Text(subject.icon, fontSize = 24.sp)
                    }
                    Column(Modifier.weight(1f).padding(start = 13.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(subject.titleHindi, color = Navy, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text(subject.titleEnglish, color = Teal, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text(subject.approachHindi, color = Color.Gray, fontSize = 11.sp)
                    }
                    Icon(Icons.Default.ChevronRight, null, tint = Teal)
                }
            }
        }
    }
}

@Composable
private fun SubjectCoursePage(
    grade: GradeLevel,
    subject: SubjectDefinition,
    onBack: () -> Unit,
    speak: (String, String) -> Unit,
    stop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lessons = CourseCatalog.lessonsFor(grade.id, subject.id)
    var selectedLesson by remember(grade.id, subject.id) { mutableStateOf<CourseLesson?>(null) }
    val lessonTints = listOf(Color(0xFFE8F4FF), Color(0xFFFFF0D9), Color(0xFFE8F6EC), Color(0xFFF4EAFE), Color(0xFFFFE9EE), Color(0xFFE8F4F5), Color(0xFFFFF3DF), Color(0xFFECEFFF))
    val lessonAccents = listOf(Color(0xFF2878B8), Color(0xFFB87516), Color(0xFF348451), Color(0xFF8051A8), Color(0xFFC34F70), Color(0xFF16818A), Color(0xFFB46A20), Color(0xFF5968B4))

    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { stop(); if (selectedLesson != null) selectedLesson = null else onBack() }) {
                    Icon(Icons.Default.ArrowBack, "वापस")
                }
                Column {
                    Text(grade.titleHindi + " • " + subject.titleHindi, color = Navy, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                    Text(subject.titleEnglish + " • " + grade.titleEnglish, color = Color.Gray, fontSize = 12.sp)
                }
            }
        }
        if (selectedLesson == null) {
            item {
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF4FF))) {
                    Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("📚  पाठ्यपुस्तक", color = Navy, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                        Text("हर अध्याय एक रंगीन कार्ड में व्यवस्थित है। पाठ खोलकर पूरा अध्ययन करें।", color = Color(0xFF45647D), fontSize = 13.sp, lineHeight = 19.sp)
                    }
                }
            }
            if (lessons.isEmpty()) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) {
                        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("इस कक्षा के पाठ तैयार किए जा रहे हैं", color = Navy, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text("पाठों को क्रमशः मौलिक सामग्री, उदाहरण, गतिविधियों और सुनने के अभ्यास के साथ जोड़ा जाएगा।", color = Color(0xFF536779), fontSize = 14.sp, lineHeight = 21.sp)
                            Text(subject.approachHindi, color = Teal, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            } else {
                items(lessons) { courseLesson ->
                    val index = lessons.indexOf(courseLesson).coerceAtLeast(0) % lessonTints.size
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { selectedLesson = courseLesson },
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = lessonTints[index]),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 17.dp, vertical = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(54.dp).background(Color.White.copy(alpha = 0.82f), RoundedCornerShape(17.dp)), contentAlignment = Alignment.Center) {
                                Text(courseLesson.icon, fontSize = 27.sp)
                            }
                            Column(Modifier.weight(1f).padding(start = 14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("अध्याय " + (lessons.indexOf(courseLesson) + 1), color = lessonAccents[index], fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text(courseLesson.titleHindi, color = Navy, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                                Text(courseLesson.titleEnglish, color = lessonAccents[index], fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text(courseLesson.summaryHindi, color = Color(0xFF526477), fontSize = 12.sp, lineHeight = 17.sp)
                            }
                            Icon(Icons.Default.ChevronRight, null, tint = lessonAccents[index])
                        }
                    }
                }
            }
        } else {
            item {
            val current = selectedLesson!!
            val currentIndex = lessons.indexOfFirst { it.id == current.id }.coerceAtLeast(0) % lessonTints.size
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(26.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(3.dp)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                    Box(Modifier.fillMaxWidth().background(lessonTints[currentIndex], RoundedCornerShape(20.dp)).padding(17.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text("अध्याय " + (currentIndex + 1) + "  •  " + current.icon, color = lessonAccents[currentIndex], fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(current.titleHindi, color = Navy, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                            Text(current.titleEnglish, color = lessonAccents[currentIndex], fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(current.summaryHindi, color = Color(0xFF526477), fontSize = 13.sp, lineHeight = 19.sp)
                        }
                    }
                    Text("आइए, सीखना शुरू करें", color = Navy, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    current.cards.forEachIndexed { cardIndex, card ->
                        Column(
                            Modifier.fillMaxWidth()
                                .background(if (cardIndex % 2 == 0) Color(0xFFF5F9FC) else Color(0xFFFFFAF1), RoundedCornerShape(16.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(card.hindiText, color = Navy, fontSize = 19.sp, fontWeight = FontWeight.Bold, lineHeight = 27.sp)
                            Text(card.englishText, color = Teal, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, lineHeight = 22.sp)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { speak(card.hindiSpeech, "hi-IN") }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 8.dp, vertical = 7.dp)) {
                                    Icon(Icons.Default.VolumeUp, null, modifier = Modifier.size(17.dp))
                                    Text(" हिंदी सुनें", modifier = Modifier.padding(start = 3.dp), fontSize = 12.sp)
                                }
                                OutlinedButton(onClick = { speak(card.englishSpeech, "en-IN") }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 8.dp, vertical = 7.dp)) {
                                    Icon(Icons.Default.VolumeUp, null, modifier = Modifier.size(17.dp))
                                    Text(" Listen", modifier = Modifier.padding(start = 3.dp), fontSize = 12.sp)
                                }
                            }
                        }
                    }
                    OutlinedButton(onClick = { stop() }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Stop, null)
                        Text("आवाज़ रोकें", modifier = Modifier.padding(start = 6.dp))
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun HomePage(home: Boolean, open: (Lesson) -> Unit, completedLessons: Set<String>, modifier: Modifier = Modifier) {
    val completedCount = completedLessons.size
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (home) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text("नमस्ते! 👋", color = Teal, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("आओ जानें सीखें", color = Navy, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                            Text("हर दिन कुछ नया सीखें", color = Color(0xFF657789), fontSize = 13.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AutoAwesome, null, tint = Color(0xFFE5A12B), modifier = Modifier.size(15.dp))
                                Text("पढ़ें • सुनें • समझें • अभ्यास करें", color = Teal, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Box(
                            Modifier.size(68.dp).background(Brush.linearGradient(listOf(Color(0xFFDDF4F0), Color(0xFFE8EFFB))), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.School, null, tint = Teal, modifier = Modifier.size(40.dp))
                        }
                    }
                }
            }
            item {
                Row(
                    Modifier.fillMaxWidth().background(
                        Brush.linearGradient(listOf(Color(0xFF087F8C), Color(0xFF183E65), Color(0xFF263B67))),
                        RoundedCornerShape(22.dp)
                    ).padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("चलो, सीखना शुरू करें!", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                        Text("छोटे कदम • नई खोज • रोज़ अभ्यास", color = Color(0xFFE4F4F5), fontSize = 13.sp)
                        Surface(color = Color.White.copy(alpha = 0.16f), shape = RoundedCornerShape(50)) {
                            Text("आपकी सीखने की दुनिया", Modifier.padding(horizontal = 11.dp, vertical = 6.dp), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Icon(Icons.Default.AutoAwesome, null, tint = Color(0xFFFFD27A), modifier = Modifier.size(42.dp))
                }
            }
            item {
                val total = Lessons.all.size
                val progress = if (total == 0) 0f else completedCount.toFloat() / total
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoGraph, null, tint = Teal)
                            Text("आपकी सीखने की प्रगति", Modifier.weight(1f).padding(start = 8.dp), color = Navy, fontWeight = FontWeight.Bold)
                            Text("${(progress * 100).toInt()}%", color = Teal, fontWeight = FontWeight.Bold)
                        }
                        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                        Text("$completedCount / $total पाठ पूरे हुए", color = Color.Gray, fontSize = 13.sp)
                    }
                }
            }
        } else item { Text("सभी सीखने के विषय", color = Navy, fontSize = 24.sp, fontWeight = FontWeight.Bold) }
        item { LessonGroup("हिंदी भाषा", Lessons.all.filter { it.group == "हिंदी भाषा" }, completedLessons, open) }
        item { LessonGroup("English सीखें", Lessons.all.filter { it.group == "English सीखें" }, completedLessons, open) }
        item { LessonGroup("गिनती और गणित", Lessons.all.filter { it.group == "गिनती और गणित" }, completedLessons, open) }
        item { LessonGroup("रोचक ज्ञान", Lessons.all.filter { it.group == "रोचक ज्ञान" }, completedLessons, open) }
    }
}

@Composable
private fun LessonGroup(title: String, lessons: List<Lesson>, completedLessons: Set<String>, open: (Lesson) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) { Box(Modifier.width(4.dp).height(20.dp).background(Teal, RoundedCornerShape(4.dp))); Text(title, Modifier.padding(start = 9.dp), color = Navy, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp) }
        lessons.forEach { lesson ->
            Card(Modifier.fillMaxWidth().clickable { open(lesson) }, shape = RoundedCornerShape(19.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(2.dp)) {
                Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(48.dp).background(lesson.tint, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) { Text(lesson.icon, fontSize = 25.sp) }
                    Column(Modifier.weight(1f).padding(start = 13.dp)) {
                        Text(lesson.title, color = Navy, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(lesson.subtitle, color = Color.Gray, fontSize = 12.sp)
                        if (completedLessons.contains(lesson.title)) {
                            Text("✓ पाठ पूरा", color = Teal, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        } else {
                            Text("अभी सीखना बाकी", color = Color.Gray, fontSize = 11.sp)
                        }
                    }
                    Icon(
                        if (completedLessons.contains(lesson.title)) Icons.Default.CheckCircle else Icons.Default.ChevronRight,
                        null,
                        tint = if (completedLessons.contains(lesson.title)) Teal else Color.Gray
                    )
                }
            }
        }
    }
}

@Composable
private fun LessonPage(
    lesson: Lesson,
    back: () -> Unit,
    speak: (String, String) -> Unit,
    stop: () -> Unit,
    isCompleted: Boolean,
    progressPrefs: android.content.SharedPreferences,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var index by remember(lesson) {
        mutableIntStateOf(
            progressPrefs.getInt("last_index_${lesson.title}", 0)
                .coerceIn(0, (lesson.items.size - 1).coerceAtLeast(0))
        )
    }
    LaunchedEffect(index, lesson.title) {
        if (!isCompleted) {
            progressPrefs.edit().putInt("last_index_${lesson.title}", index).apply()
        }
    }
    Column(modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().background(Color.White).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = back) { Icon(Icons.Default.ArrowBack, "वापस") }
            Column(Modifier.weight(1f)) { Text(lesson.title, color = Navy, fontWeight = FontWeight.Bold, fontSize = 18.sp); Text(lesson.subtitle, color = Color.Gray, fontSize = 12.sp) }
            IconButton(onClick = { speak(lesson.speechItems[index], lesson.language) }) { Icon(Icons.Default.VolumeUp, "सुनें", tint = Teal) }
        }
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        photoIndexFor(lesson.title, index)?.let { photo ->
                            LearningPhoto(photo, Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(16.dp)))
                            Spacer(Modifier.height(12.dp))
                        }
                        Text(lesson.items[index], color = Navy, fontSize = if (lesson.items[index].length > 24) 27.sp else 42.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(12.dp))
                        Text("${index + 1} / ${lesson.items.size}", color = Color.Gray)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilledTonalButton(onClick = { speak(lesson.speechItems[index], lesson.language) }) { Icon(Icons.Default.VolumeUp, null); Text("सुनें") }
                            OutlinedButton(onClick = stop) { Icon(Icons.Default.Stop, null); Text("रोकें") }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(enabled = index > 0, onClick = { index-- }) { Text("पिछला") }
                            Button(enabled = index < lesson.items.lastIndex, onClick = { index++ }) { Text("अगला") }
                        }
                        FilledTonalButton(
                            onClick = onComplete,
                            enabled = !isCompleted,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(if (isCompleted) Icons.Default.CheckCircle else Icons.Default.Check, null)
                            Spacer(Modifier.width(7.dp))
                            Text(if (isCompleted) "यह पाठ पूरा हो चुका है" else "पाठ पूरा हुआ — प्रगति सहेजें")
                        }
                    }
                }
            }
            item { Text("सभी पाठ", color = Teal, fontWeight = FontWeight.Bold) }
            items(lesson.items.size) { i ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { index = i },
                    shape = RoundedCornerShape(17.dp),
                    colors = CardDefaults.cardColors(containerColor = if (i == index) Pale else Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (i == index) 2.dp else 1.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.size(38.dp).background(if (i == index) Teal else Color(0xFFEAF0F4), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "${i + 1}",
                                color = if (i == index) Color.White else Navy,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        photoIndexFor(lesson.title, i)?.let { photo ->
                            LearningPhoto(photo, Modifier.size(76.dp).clip(RoundedCornerShape(12.dp)))
                        }
                        Text(
                            lesson.items[i],
                            Modifier.weight(1f).padding(horizontal = 12.dp),
                            color = Navy,
                            fontSize = if (lesson.items[i].length > 45) 15.sp else 18.sp,
                            fontWeight = if (i == index) FontWeight.Bold else FontWeight.Medium,
                            lineHeight = 25.sp
                        )
                        IconButton(onClick = { speak(lesson.speechItems[i], lesson.language) }) {
                            Icon(Icons.Default.VolumeUp, "सुनें", tint = Teal)
                        }
                    }
                }
            }
        }
    }
}

private fun tableHindiWord(number: Int): String =
    Lessons.all.first { it.title == "हिंदी गिनती" }.items[number - 1].substringAfter("—").trim()

private val tableEnglishWords = listOf(
    "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten",
    "eleven", "twelve", "thirteen", "fourteen", "fifteen", "sixteen", "seventeen",
    "eighteen", "nineteen", "twenty", "twenty-one", "twenty-two", "twenty-three",
    "twenty-four", "twenty-five", "twenty-six", "twenty-seven", "twenty-eight", "twenty-nine",
    "thirty", "thirty-one", "thirty-two", "thirty-three", "thirty-four", "thirty-five",
    "thirty-six", "thirty-seven", "thirty-eight", "thirty-nine", "forty", "forty-one",
    "forty-two", "forty-three", "forty-four", "forty-five", "forty-six", "forty-seven",
    "forty-eight", "forty-nine", "fifty", "fifty-one", "fifty-two", "fifty-three",
    "fifty-four", "fifty-five", "fifty-six", "fifty-seven", "fifty-eight", "fifty-nine",
    "sixty", "sixty-one", "sixty-two", "sixty-three", "sixty-four", "sixty-five",
    "sixty-six", "sixty-seven", "sixty-eight", "sixty-nine", "seventy", "seventy-one",
    "seventy-two", "seventy-three", "seventy-four", "seventy-five", "seventy-six",
    "seventy-seven", "seventy-eight", "seventy-nine", "eighty", "eighty-one", "eighty-two",
    "eighty-three", "eighty-four", "eighty-five", "eighty-six", "eighty-seven", "eighty-eight",
    "eighty-nine", "ninety", "ninety-one", "ninety-two", "ninety-three", "ninety-four",
    "ninety-five", "ninety-six", "ninety-seven", "ninety-eight", "ninety-nine", "one hundred"
)

@Composable
private fun MultiplicationTablesPage(
    back: () -> Unit,
    speak: (String, String) -> Unit,
    stop: () -> Unit,
    modifier: Modifier = Modifier
) {
    var language by remember { mutableStateOf("hi") }
    var selectedTable by remember { mutableIntStateOf(2) }
    val langCode = if (language == "hi") "hi-IN" else "en-IN"
    val tableTitle = if (language == "hi") "${selectedTable} का पहाड़ा" else "Table of ${selectedTable}"
    fun spokenLine(multiplier: Int): String {
        val product = selectedTable * multiplier
        return if (language == "hi") {
            "${tableHindiWord(selectedTable)} गुणा ${tableHindiWord(multiplier)} बराबर ${tableHindiWord(product)}"
        } else {
            "${tableEnglishWords[selectedTable - 1]} times ${tableEnglishWords[multiplier - 1]} equals ${tableEnglishWords[product - 1]}"
        }
    }
    Column(modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { stop(); back() }) { Icon(Icons.Default.ArrowBack, "वापस") }
            Column(Modifier.weight(1f)) {
                Text("पहाड़े", color = Navy, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                Text("चुनें • पढ़ें • सुनें • याद करें", color = Color.Gray, fontSize = 12.sp)
            }
            IconButton(onClick = stop) { Icon(Icons.Default.Stop, "आवाज़ रोकें", tint = Teal) }
        }
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("भाषा चुनें / Choose language", color = Navy, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { stop(); language = "hi" }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = if (language == "hi") Teal else Color(0xFFE8EEF2), contentColor = if (language == "hi") Color.White else Navy)) { Text("हिंदी पहाड़ा") }
                            Button(onClick = { stop(); language = "en" }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = if (language == "en") Teal else Color(0xFFE8EEF2), contentColor = if (language == "en") Color.White else Navy)) { Text("English Table") }
                        }
                    }
                }
            }
            item {
                Text(if (language == "hi") "पहाड़ा संख्या चुनें" else "Choose table number", color = Navy, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    (1..10).chunked(5).forEach { rowNumbers ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            rowNumbers.forEach { number ->
                                Button(onClick = { stop(); selectedTable = number }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = if (selectedTable == number) Navy else Color.White, contentColor = if (selectedTable == number) Color.White else Navy), elevation = ButtonDefaults.buttonElevation(defaultElevation = 1.dp)) {
                                    Text(number.toString(), fontSize = 19.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
            item {
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(tableTitle, modifier = Modifier.fillMaxWidth(), color = Navy, fontWeight = FontWeight.ExtraBold, fontSize = 23.sp, textAlign = TextAlign.Center)
                        Text(if (language == "hi") "किसी भी पंक्ति को छूकर सुनें" else "Tap any line to hear it", modifier = Modifier.fillMaxWidth(), color = Color.Gray, fontSize = 12.sp, textAlign = TextAlign.Center)
                        (1..10).forEach { multiplier ->
                            Card(modifier = Modifier.fillMaxWidth().clickable { speak(spokenLine(multiplier), langCode) }, shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E9))) {
                                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("$selectedTable × $multiplier = ${selectedTable * multiplier}", modifier = Modifier.weight(1f), color = Navy, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                    TextButton(onClick = { speak(spokenLine(multiplier), langCode) }) { Icon(Icons.Default.VolumeUp, "सुनें", tint = Teal) }
                                }
                            }
                        }
                        Button(onClick = { speak((1..10).joinToString(". ") { spokenLine(it) }, langCode) }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE87591))) {
                            Icon(Icons.Default.MusicNote, null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (language == "hi") "पहाड़ा गाओ 🎵" else "Sing the Table 🎵", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(onClick = stop, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Stop, null); Spacer(Modifier.width(6.dp)); Text(if (language == "hi") "आवाज़ रोकें" else "Stop voice") }
                    }
                }
            }
        }
    }
}
@Composable
private fun QuizPage(speak: (String, String) -> Unit, modifier: Modifier = Modifier) {
    val questionSets = mapOf(
        "आसान" to listOf(
            Quiz("A के बाद कौन-सा अक्षर आता है?", "B", listOf("C", "B", "D")),
            Quiz("2 + 3 = ?", "5", listOf("4", "5", "6")),
            Quiz("गाय हमें क्या देती है?", "दूध", listOf("दूध", "ऊन", "शहद")),
            Quiz("🍌 यह कौन-सा फल है?", "केला", listOf("सेब", "केला", "अंगूर")),
            Quiz("🌱 पत्तियों और घास का सामान्य रंग क्या है?", "हरा", listOf("लाल", "हरा", "नीला")),
            Quiz("B for क्या होता है?", "Ball", listOf("Apple", "Ball", "Cat"))
        ),
        "मध्यम" to listOf(
            Quiz("हिंदी वर्णमाला में स्वर किसे कहते हैं?", "जिनका उच्चारण बिना रुकावट होता है", listOf("जिनका उच्चारण बिना रुकावट होता है", "जिनमें मात्रा नहीं होती", "केवल अंग्रेज़ी अक्षर")),
            Quiz("क + ा मिलकर क्या बनता है?", "का", listOf("कि", "कु", "का")),
            Quiz("5 × 2 = ?", "10", listOf("7", "10", "12")),
            Quiz("🦒 लंबी गर्दन वाला जानवर कौन है?", "जिराफ", listOf("घोड़ा", "जिराफ", "बिल्ली")),
            Quiz("आम किस मौसम का प्रमुख फल है?", "गर्मी", listOf("सर्दी", "गर्मी", "बरसात")),
            Quiz("एक सप्ताह में कितने दिन होते हैं?", "7", listOf("5", "7", "8"))
        ),
        "चुनौती" to listOf(
            Quiz("सूरज किस दिशा से निकलता है?", "पूर्व", listOf("पश्चिम", "उत्तर", "पूर्व")),
            Quiz("10 - 1 = ?", "9", listOf("8", "9", "11")),
            Quiz("100 का अंग्रेज़ी नाम क्या है?", "One hundred", listOf("One thousand", "One hundred", "Ten")),
            Quiz("🍉 यह कौन-सा फल है?", "तरबूज", listOf("तरबूज", "नींबू", "अंगूर")),
            Quiz("🦁 शेर को अंग्रेज़ी में क्या कहते हैं?", "Lion", listOf("Tiger", "Lion", "Bear")),
            Quiz("8 × 7 = ?", "56", listOf("54", "56", "64"))
        )
    )
    val context = LocalContext.current
    val progressPrefs = remember(context) {
        context.getSharedPreferences("learning_progress", android.content.Context.MODE_PRIVATE)
    }
    var level by remember { mutableStateOf("आसान") }
    val questions = questionSets.getValue(level)
    var number by remember(level) { mutableIntStateOf(0) }
    var score by remember(level) { mutableIntStateOf(0) }
    var answer by remember(level, number) { mutableStateOf<String?>(null) }
    var finished by remember(level) { mutableStateOf(false) }
    var bestScore by remember(level) {
        mutableIntStateOf(progressPrefs.getInt("best_$level", 0))
    }

    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("अभ्यास और प्रश्नोत्तरी", color = Navy, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
        Text("अपना स्तर चुनें और सीखने का अभ्यास करें।", color = Color.Gray)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("आसान", "मध्यम", "चुनौती").forEach { item ->
                FilterChip(
                    selected = level == item,
                    onClick = { level = item },
                    label = { Text(item) }
                )
            }
        }
        if (finished) {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Default.EmojiEvents, null, tint = Teal, modifier = Modifier.size(48.dp))
                    Text("अभ्यास पूरा हुआ!", color = Navy, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("$score / ${questions.size}", color = Teal, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
                    Text("आपने ${questions.size} में से $score सही उत्तर दिए।", color = Color.Gray)
                    Text("इस स्तर का सर्वश्रेष्ठ स्कोर: $bestScore / ${questions.size}", color = Teal, fontWeight = FontWeight.Bold)
                    Button(onClick = { number = 0; score = 0; finished = false }, modifier = Modifier.fillMaxWidth()) { Text("फिर से अभ्यास करें") }
                }
            }
        } else {
            Text("स्तर: $level  •  प्रश्न ${number + 1} / ${questions.size}", color = Teal, fontWeight = FontWeight.Bold)
            LinearProgressIndicator(progress = { (number + 1).toFloat() / questions.size }, modifier = Modifier.fillMaxWidth())
            val q = questions[number]
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(q.question, color = Navy, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    q.options.forEach { option ->
                        OutlinedButton(
                            onClick = { if (answer == null) { answer = option; if (option == q.correct) score++ } },
                            enabled = answer == null,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (answer == option) Pale else Color.White,
                                disabledContentColor = Navy
                            )
                        ) { Text(option) }
                    }
                    if (answer != null) {
                        Text(if (answer == q.correct) "सही उत्तर! बहुत अच्छा।" else "सही उत्तर: ${q.correct}", color = Teal, fontWeight = FontWeight.Bold)
                        Button(onClick = {
                            if (number == questions.lastIndex) {
                                val previousBest = progressPrefs.getInt("best_$level", 0)
                                if (score > previousBest) {
                                    progressPrefs.edit().putInt("best_$level", score).apply()
                                    bestScore = score
                                }
                                finished = true
                            } else number++
                        }, modifier = Modifier.fillMaxWidth()) {
                            Text(if (number == questions.lastIndex) "परिणाम देखें" else "अगला प्रश्न")
                        }
                    }
                }
            }
            OutlinedButton(onClick = { speak(q.question, "hi-IN") }) { Icon(Icons.Default.VolumeUp, null); Text(" प्रश्न सुनें") }
        }
    }
}

@Composable
private fun SettingsPage(speak: (String, String) -> Unit, stop: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("सेटिंग", color = Navy, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("आवाज़ की जाँच", color = Navy, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("यह परीक्षण Android की मूल Text-to-Speech सेवा से सीधे आवाज़ चलाता है।", color = Color.Gray)
                Button(onClick = { speak("नमस्ते। आओ जानें सीखें में आपका स्वागत है।", "hi-IN") }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.RecordVoiceOver, null); Text("हिंदी आवाज़ जाँचें") }
                OutlinedButton(onClick = { speak("Welcome to Aao Jaanein Sikhein.", "en-IN") }, modifier = Modifier.fillMaxWidth()) { Text("Test English voice") }
                TextButton(onClick = stop) { Icon(Icons.Default.Stop, null); Text("आवाज़ रोकें") }
            }
        }
        Text("संस्करण 3.0 • Native Android", color = Color.Gray, fontSize = 12.sp)
    }
}

private data class Quiz(val question: String, val correct: String, val options: List<String>)
