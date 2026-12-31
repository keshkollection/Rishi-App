package com.rishi.neetos

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.delay
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray

data class Question(val subject: String, val chapter: String, val text: String, val options: List<String>, val answer: Int, val why: String, val type: String, val topic: String = "")

internal fun loadQuestions(context: Context): List<Question> {
    val bundled = parse(context.assets.open("questions.json").bufferedReader().use { it.readText() })
    val file = context.filesDir.resolve("imported.json")
    return if (file.exists()) bundled + parse(file.readText()) else bundled
}

internal fun parse(json: String): List<Question> {
    val all = JSONArray(json)
    return List(all.length()) { i ->
        val q = all.getJSONArray(i)
        val o = q.getJSONArray(3)
        Question(q.getString(0), q.getString(1), q.getString(2), List(o.length()) { o.getString(it) }, q.getInt(4).also { require(it in 0 until o.length()) }, q.getString(5), q.optString(6, "dpp"), q.optString(7, ""))
    }
}

private fun prefs(c: Context) = c.getSharedPreferences("neetos", Context.MODE_PRIVATE)
private fun mistakes(c: Context): Set<String> = prefs(c).getStringSet("mistakes", emptySet()).orEmpty()

private fun record(c: Context, q: Question, correct: Boolean) {
    val p = prefs(c)
    val wrong = mistakes(c).toMutableSet()
    if (correct) wrong.remove(q.text) else wrong.add(q.text)
    p.edit()
        .putInt("att:${q.subject}", p.getInt("att:${q.subject}", 0) + 1)
        .putInt("cor:${q.subject}", p.getInt("cor:${q.subject}", 0) + if (correct) 1 else 0)
        .putStringSet("mistakes", wrong)
        .putInt("chapter_att:${q.subject}:${q.chapter}", p.getInt("chapter_att:${q.subject}:${q.chapter}", 0) + 1)
        .putInt("chapter_cor:${q.subject}:${q.chapter}", p.getInt("chapter_cor:${q.subject}:${q.chapter}", 0) + if (correct) 1 else 0)
        .putStringSet("study_days", p.getStringSet("study_days", emptySet()).orEmpty() + java.time.LocalDate.now().toString())
        .apply()
}

@Composable
internal fun Tile(title: String, detail: String, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().background(Surface, RoundedCornerShape(16.dp)).clickable(onClick = onClick).padding(16.dp)) {
        Text(title, color = AppInk, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text(detail, color = Muted, fontSize = 12.sp)
    }
}

@Composable
internal fun Page(content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit) {
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
}

private fun askDoubt(c: Context, q: Question) {
    val text = "Ye NEET sawaal Indian teacher ki tarah casual Hinglish mein step by step samjhao:\n${q.text}\n${q.options.joinToString(" | ")}\nAnswer: ${q.options[q.answer]}"
    val send = android.content.Intent(android.content.Intent.ACTION_SEND).setType("text/plain").putExtra(android.content.Intent.EXTRA_TEXT, text)
    c.startActivity(android.content.Intent.createChooser(send, "Ask doubt"))
}

@Composable
internal fun Quiz(questions: List<Question>, timeLimitSeconds: Int? = null, deferAnswers: Boolean = false, onFinish: () -> Unit = {}, onExit: () -> Unit) {
    val context = LocalContext.current
    var index by remember { mutableIntStateOf(0) }
    var picked by remember { mutableIntStateOf(-1) }
    var checked by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    val missed = remember { mutableStateListOf<Question>() }
    val selectedAnswers = remember(questions) { mutableStateListOf<Int>().apply { repeat(questions.size) { add(-1) } } }
    var correctCount by remember { mutableIntStateOf(0) }
    var remaining by remember { mutableIntStateOf(timeLimitSeconds ?: -1) }
    LaunchedEffect(timeLimitSeconds) {
        if (timeLimitSeconds != null) {
            while (remaining > 0) { delay(1000); remaining-- }
            if (remaining == 0) index = questions.size
        }
    }
    BackHandler(onBack = onExit)
    if (index >= questions.size) {
        val finalMissed = if (deferAnswers) questions.filterIndexed { i, q -> selectedAnswers[i] >= 0 && selectedAnswers[i] != q.answer } else missed.toList()
        val finalCorrect = if (deferAnswers) questions.indices.count { selectedAnswers[it] == questions[it].answer } else correctCount
        val unanswered = if (deferAnswers) selectedAnswers.count { it < 0 } else 0
        val finalScore = if (deferAnswers) questions.indices.sumOf { i -> when (selectedAnswers[i]) { -1 -> 0; questions[i].answer -> 4; else -> -1.toInt() }.toInt() } else score
        LaunchedEffect(Unit) {
            if (deferAnswers) questions.forEachIndexed { i, q -> if (selectedAnswers[i] >= 0) record(context, q, selectedAnswers[i] == q.answer) }
            onFinish()
        }
        Page {
            item { ScreenHeading("Score: $finalScore / ${questions.size * 4}", "Correct $finalCorrect · Wrong ${finalMissed.size} · Unattempted $unanswered") }
            item { InfoCard("Weak chapters", finalMissed.groupingBy { it.chapter }.eachCount().entries.sortedByDescending { it.value }.joinToString("\n") { "${it.key}: ${it.value}" }.ifEmpty { "No incorrect answers. Review unattempted questions separately." }) }
            if (deferAnswers && unanswered > 0) item { InfoCard("Unattempted questions", "$unanswered question(s) were left blank. They receive 0 marks, not −1.") }
            items(finalMissed.size) { i ->
                val m = finalMissed[i]
                InfoCard(m.text, "Sahi jawab: ${m.options[m.answer]}\n${m.why}")
                TextButton(onClick = { askDoubt(context, m) }) { Text("Ask doubt") }
            }
            item { Button(onClick = onExit, modifier = Modifier.fillMaxWidth()) { Text("Done") } }
        }
        return
    }
    val q = questions[index]
    val palette = LocalAppPalette.current
    val letters = listOf("A", "B", "C", "D")
    val progress = (index + 1).toFloat() / questions.size.coerceAtLeast(1).toFloat()
    Page {
        // Play Store-grade Quiz HUD: progress + timer + score badge
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Q${index + 1} / ${questions.size}",
                        color = palette.ink,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (timeLimitSeconds != null) {
                            val mins = (remaining.coerceAtLeast(0) / 60).toString().padStart(2, '0')
                            val secs = (remaining.coerceAtLeast(0) % 60).toString().padStart(2, '0')
                            Text(
                                "$mins:$secs",
                                color = palette.onAccent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier
                                    .background(palette.yellow, RoundedCornerShape(50))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            "Score $score",
                            color = palette.onAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier
                                .background(palette.lavender, RoundedCornerShape(50))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50)),
                    color = palette.pink,
                    trackColor = palette.surfaceSoft
                )
            }
        }
        // Question card with subject chip
        item {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(palette.surface, RoundedCornerShape(24.dp))
                    .border(1.dp, palette.border, RoundedCornerShape(24.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "${q.subject} · ${q.chapter}",
                    color = palette.onAccent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier
                        .background(palette.surfaceSoft, RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
                Text(
                    q.text,
                    color = palette.ink,
                    fontSize = 17.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        // Lettered option tiles (A / B / C / D)
        items(q.options.size) { i ->
            val isCorrectOpt = checked && i == q.answer
            val isWrongPick = checked && i == picked && i != q.answer
            val isSelected = !checked && picked == i
            val bgColor = when {
                isCorrectOpt -> if (palette.isDark) Color(0xFF1F4432) else Color(0xFFD9F5E5)
                isWrongPick -> if (palette.isDark) Color(0xFF4A2128) else Color(0xFFFFE0E5)
                isSelected -> palette.surfaceSoft
                else -> palette.surface
            }
            val borderColor = when {
                isCorrectOpt -> Color(0xFF2E9E66)
                isWrongPick -> Color(0xFFD84C63)
                isSelected -> if (palette.isDark) palette.lavender else palette.ink
                else -> palette.border
            }
            val textColor = when {
                isCorrectOpt -> if (palette.isDark) Color(0xFFD9F5E5) else Color(0xFF163D2A)
                isWrongPick -> if (palette.isDark) Color(0xFFFFE0E5) else Color(0xFF5A1D27)
                else -> palette.ink
            }
            val badgeBg = when {
                isCorrectOpt -> Color(0xFF2E9E66)
                isWrongPick -> Color(0xFFD84C63)
                isSelected -> if (palette.isDark) palette.lavender else palette.ink
                else -> palette.surfaceSoft
            }
            val badgeText = when {
                isCorrectOpt -> Color.White
                isWrongPick -> Color.White
                isSelected -> if (palette.isDark) palette.onAccent else Color.White
                else -> palette.ink
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .pressBounce(0.98f)
                    .background(bgColor, RoundedCornerShape(18.dp))
                    .border(if (isSelected || isCorrectOpt || isWrongPick) 1.6.dp else 1.dp, borderColor, RoundedCornerShape(18.dp))
                    .clickable(enabled = !checked) { picked = i }
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    Modifier.size(30.dp).background(badgeBg, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (isCorrectOpt) "✓" else if (isWrongPick) "✕" else letters.getOrElse(i) { "${i + 1}" },
                        color = badgeText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Text(q.options[i], color = textColor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            }
        }
        // Structured explanation card
        if (checked) item {
            val ok = picked == q.answer
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(if (ok) palette.mint else palette.pink, RoundedCornerShape(20.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    if (ok) "CORRECT  ·  +4 MARKS" else "REVIEW  ·  −1 MARK",
                    color = palette.onAccent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp
                )
                Text(q.why, color = palette.onAccent, fontSize = 13.sp, lineHeight = 19.sp, fontWeight = FontWeight.Medium)
                TextButton(
                    onClick = { askDoubt(context, q) },
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("Ask JARVIS about this →", color = palette.onAccent, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
        // Clean bottom actions
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                if (!checked) {
                    OutlinedButton(
                        onClick = {
                            if (deferAnswers) selectedAnswers[index] = -1 else missed.add(q)
                            index++; picked = -1; checked = false
                        },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.height(48.dp)
                    ) { Text("Skip", fontWeight = FontWeight.Bold) }
                }
                Button(
                    enabled = picked >= 0,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (palette.isDark) palette.lavender else palette.ink,
                        contentColor = if (palette.isDark) palette.onAccent else Color.White
                    ),
                    onClick = {
                        if (deferAnswers) {
                            selectedAnswers[index] = picked
                            index++; picked = -1; checked = false
                        } else if (!checked) {
                            val correct = picked == q.answer
                            score += if (correct) 4 else -1
                            record(context, q, correct)
                            if (correct) correctCount++ else missed.add(q)
                            checked = true
                        } else {
                            index++; picked = -1; checked = false
                        }
                    }
                ) {
                    Text(
                        if (deferAnswers) "Save & Next →" else if (checked) "Next question →" else "Check answer",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

private data class StudyChapter(val subject: String, val title: String, val topics: List<String>)

private fun loadStudyChapters(context: Context): List<StudyChapter> {
    val books = JSONArray(context.assets.open("books.json").bufferedReader().use { it.readText() })
    val topicMap = org.json.JSONObject(context.assets.open("dpp_topics.json").bufferedReader().use { it.readText() })
    return List(books.length()) { i ->
        val row = books.getJSONArray(i)
        val subject = row.getString(0)
        val title = row.getString(1)
        val stored = topicMap.optJSONArray(title)
        val topics = if (stored != null) List(stored.length()) { stored.getString(it) } else emptyList()
        StudyChapter(subject, title, topics)
    }
}

@Composable
fun StudyScreen() {
    val context = LocalContext.current
    val bank = remember { loadQuestions(context) }
    val catalog = remember { loadStudyChapters(context) }
    val done = rememberTicks("syllabus:")
    var subject by remember { mutableStateOf<String?>(null) }
    var quiz by remember { mutableStateOf<List<Question>?>(null) }
    var books by remember { mutableStateOf(false) }
    if (books) { BooksScreen { books = false }; return }
    quiz?.let { Quiz(it) { quiz = null }; return }
    val open = subject
    if (open == null) {
        Page {
            item { ScreenHeading("Study", "Complete chapter catalogue · ${catalog.size} chapters · ${bank.size} offline questions") }
            item { Tile("Mixed NEET Practice", "30 random questions · +4 / −1 · from the available offline bank") { quiz = bank.shuffled().take(minOf(30, bank.size)) } }
            item { Tile("Books & Notes", "Open all chapter notes, examples and revision tools") { books = true } }
            items(listOf("Biology", "Physics", "Chemistry")) { name ->
                val chapters = catalog.filter { it.subject.equals(name, true) }
                Tile(name, "${chapters.count { done["$name/${it.title}"] }} / ${chapters.size} chapters completed · ${chapters.size} chapters in library") { subject = name }
            }
        }
        return
    }
    BackHandler { subject = null }
    val chapters = catalog.filter { it.subject.equals(open, true) }
    Page {
        item { TextButton(onClick = { subject = null }) { Text("‹ All subjects") } }
        item { ScreenHeading(open, "${chapters.size} chapters · topic catalogue · offline question availability shown separately") }
        items(chapters) { entry ->
            val chapter = entry.title
            val chapterQuestions = bank.filter { it.subject.equals(open, true) && it.chapter.equals(chapter, true) }
            val topicGroups = chapterQuestions.filter { it.topic.isNotBlank() }.groupBy { it.topic }.toSortedMap()
            Column(Modifier.fillMaxWidth().background(Surface, RoundedCornerShape(14.dp)).padding(10.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Checkbox(checked = done["$open/$chapter"], onCheckedChange = { done["$open/$chapter"] = it })
                    Text(chapter, color = AppInk, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    if (chapterQuestions.isNotEmpty()) TextButton(onClick = { quiz = chapterQuestions }) { Text("DPP (${chapterQuestions.size})") }
                }
                Text("${entry.topics.size} listed study topics · ${chapterQuestions.size} questions currently available", color = Muted, fontSize = 10.sp, modifier = Modifier.padding(start = 12.dp))
                entry.topics.forEach { topic ->
                    val qs = topicGroups[topic].orEmpty()
                    Row(Modifier.fillMaxWidth().background(Surface2, RoundedCornerShape(9.dp)).padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Text(topic, color = Muted, fontSize = 10.sp, modifier = Modifier.weight(1f))
                        if (qs.isNotEmpty()) TextButton(onClick = { quiz = qs }) { Text("Practice (${qs.size})") }
                        else Text("Coming soon", color = Muted, fontSize = 9.sp)
                    }
                }
                if (chapterQuestions.isEmpty()) Text("Question bank for this chapter is not included yet. Topic names are shown from the notes catalogue; no placeholder questions are counted as completed DPPs.", color = Muted, fontSize = 10.sp, modifier = Modifier.padding(start = 12.dp, bottom = 5.dp))
            }
        }
    }
}

@Composable
fun StatsScreen() {
    val context = LocalContext.current
    Page {
        item { ScreenHeading("Analytics", "All attempts saved on this phone") }
        items(syllabus.map { it.first }.distinct()) { s ->
            val total = prefs(context).getInt("att:$s", 0)
            val right = prefs(context).getInt("cor:$s", 0)
            InfoCard(s, if (total == 0) "No attempts yet" else "${right * 100 / total}% accuracy · $right of $total correct")
        }
    }
}
