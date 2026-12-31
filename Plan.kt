package com.rishi.neetos

import androidx.compose.foundation.background
import androidx.compose.ui.unit.sp
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.time.DayOfWeek
import java.time.LocalDate

private data class Entry(val date: LocalDate, val subject: String, val chapter: String, val topic: String) {
    val key get() = "$date|$subject|$chapter|$topic"
}

private class Run(val questions: List<Question>, val doneKey: String?, val timed: Boolean = false)

@Composable
fun PlanScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("neetos", Context.MODE_PRIVATE) }
    var refresh by remember { mutableIntStateOf(0) }
    val bank = remember(refresh) { loadQuestions(context) }
    val log = remember(refresh) {
        prefs.getStringSet("log", emptySet()).orEmpty().map {
            val p = it.split("|", limit = 4)
            Entry(LocalDate.parse(p[0]), p[1], p[2], p[3])
        }.sortedBy { it.date }
    }
    var run by remember { mutableStateOf<Run?>(null) }
    run?.let { r ->
        Quiz(r.questions, timeLimitSeconds = if (r.timed) 90 * 60 else null, deferAnswers = r.timed, onFinish = { r.doneKey?.let { prefs.edit().putBoolean(it, true).apply() } }) { run = null; refresh++ }
        return
    }

    var subject by remember { mutableStateOf("Biology") }
    var chapter by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf("") }
    var menu by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) message = try {
            val text = context.contentResolver.openInputStream(uri)!!.bufferedReader().use { it.readText() }
            val parsed = parse(text)
            require(parsed.isNotEmpty()) { "No questions found" }
            require(parsed.all { it.options.size == 4 && it.answer in 0..3 && it.text.isNotBlank() && it.why.isNotBlank() }) {
                "Every imported MCQ must have 4 options, a valid answer and an explanation"
            }
            context.filesDir.resolve("imported.json").writeText(text)
            refresh++
            "${parsed.size} validated questions imported"
        } catch (e: Exception) {
            "Import failed: check the file format"
        }
    }

    val today = LocalDate.now()
    fun of(e: Entry) = bank.filter { it.subject == e.subject && it.chapter == e.chapter && (it.topic.isBlank() || it.topic == e.topic) }.ifEmpty { bank.filter { it.subject == e.subject && it.chapter == e.chapter } }
    val week = log.filter { it.date > today.minusDays(7) }
    val mock = if (today.monthValue in 3..4) bank else week.flatMap { of(it) }.distinct()

    Page {
        item {
            androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                androidx.compose.material3.Text("Study ", fontSize = 30.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold)
                androidx.compose.material3.Text("plan", fontSize = 30.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold,
                    modifier = androidx.compose.ui.Modifier.background(AppLavender, androidx.compose.foundation.shape.RoundedCornerShape(10.dp)).padding(horizontal = 8.dp))
            }
        }
        item { WeekChart() }
        item { InfoCard("This week: ${thisWeek().title}", thisWeek().text) }
        item { InfoCard("Offline question bank", "${bank.size} total MCQs · ${bank.count { it.type == "dpp" }} DPP · ${bank.count { it.type == "neet" }} NEET-style · ${bank.count { it.type == "pyq" }} verified PYQs. No question is labelled as a verified PYQ without a traceable exam source.") }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionTitle("ADD WHAT YOU STUDY TODAY")
                Box {
                    OutlinedButton(onClick = { menu = "subject" }, modifier = Modifier.fillMaxWidth()) { Text(subject) }
                    DropdownMenu(expanded = menu == "subject", onDismissRequest = { menu = "" }) {
                        syllabus.map { it.first }.distinct().forEach { name -> DropdownMenuItem(text = { Text(name) }, onClick = { subject = name; chapter = ""; menu = "" }) }
                    }
                }
                Box {
                    OutlinedButton(onClick = { menu = "chapter" }, modifier = Modifier.fillMaxWidth()) { Text(chapter.ifEmpty { "Choose chapter" }) }
                    DropdownMenu(expanded = menu == "chapter", onDismissRequest = { menu = "" }) {
                        syllabus.first { it.first == subject }.second.forEach { name -> DropdownMenuItem(text = { Text(name) }, onClick = { chapter = name; menu = "" }) }
                    }
                }
                OutlinedTextField(value = topic, onValueChange = { topic = it }, label = { Text("Topic name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Button(enabled = chapter.isNotEmpty() && topic.isNotBlank(), modifier = Modifier.fillMaxWidth(), onClick = {
                    val all = prefs.getStringSet("log", emptySet()).orEmpty() + Entry(today, subject, chapter, topic.trim()).key
                    prefs.edit().putStringSet("log", all).apply()
                    topic = ""
                    refresh++
                }) { Text("Add topic") }
            }
        }

        item { SectionTitle("1. TODAY'S DPP") }
        val todays = log.filter { it.date == today }
        if (todays.isEmpty()) item { InfoCard("No topic added today", "Add a topic to get its DPP.") }
        todays.forEach { e ->
            val set = of(e).filter { it.type == "dpp" }
            item { Tile(e.topic, "${e.chapter} · ${set.size} chapter questions") { if (set.isNotEmpty()) run = Run(set, null) } }
        }

        item { SectionTitle("2. NEXT-DAY NEET-STYLE REVISION") }
        val due = log.filter { it.date < today && !prefs.getBoolean("rev:${it.key}", false) }
        if (due.isEmpty()) item { InfoCard("Nothing due", "Today's topics appear here tomorrow.") }
        due.forEach { e ->
            val set = of(e).filter { it.type != "dpp" }
            item { Tile(e.topic, "${e.chapter} · ${set.count { it.type == "pyq" }} verified PYQ, ${set.count { it.type == "neet" }} NEET-style") { if (set.isNotEmpty()) run = Run(set.shuffled(), "rev:${e.key}") } }
        }

        item { SectionTitle("1–7 JAN DAILY CHAPTER PLAN") }
        val weekOne = listOf(
            Triple("1 Jan", "The Living World", "Units & Dimensions · Mole Concept"),
            Triple("2 Jan", "Biological Classification", "Dual Nature · Redox Reactions"),
            Triple("3 Jan", "Biological Classification", "Atoms · Periodic Table"),
            Triple("4 Jan", "Plant Kingdom", "Electrostatics revision · Chemical Bonding"),
            Triple("5 Jan", "Plant Kingdom", "Capacitance · Coordination Compounds"),
            Triple("6 Jan", "Biology full revision", "Physics + Chemistry mixed topic DPP and mistake notebook")
        )
        weekOne.forEach { (day, bio, pc) ->
            item {
                Tile(day, "7–9 AM Biology: $bio\n10 AM–1 PM Physics/lecture: $pc\n2:30–4:30 PM: topic revision + DPP\n6–8:30 PM: next chapter\n9:30–11 PM: Chemistry/extra practice") {
                    val chapters = when (day) {
                        "1 Jan" -> setOf("The Living World", "Units & Dimensions", "Mole Concept")
                        "2 Jan" -> setOf("Biological Classification", "Dual Nature", "Redox Reactions")
                        "3 Jan" -> setOf("Biological Classification", "Atoms", "Periodic Table")
                        "4 Jan" -> setOf("Plant Kingdom", "Electrostatics", "Chemical Bonding")
                        "5 Jan" -> setOf("Plant Kingdom", "Capacitance", "Coordination Compounds")
                        else -> setOf("The Living World", "Biological Classification", "Plant Kingdom", "Units & Dimensions", "Dual Nature", "Atoms", "Electrostatics", "Capacitance", "Mole Concept", "Redox Reactions", "Periodic Table", "Chemical Bonding", "Coordination Compounds")
                    }
                    val daily = bank.filter { it.chapter in chapters && it.type == "dpp" }
                    if (daily.isNotEmpty()) run = Run(daily.shuffled(), null)
                }
            }
        }
        item { InfoCard("Daily routine", "7–9 AM Biology · 10 AM–1 PM lecture · 2:30–4:30 PM revision + DPP · 6–8:30 PM next chapter · 9:30–11 PM extra practice. Breaks and meals are kept between blocks.") }

        item { SectionTitle("7 JAN COMBINED MOCK") }
        item {
            val mockChapters = setOf(
                "Physics|Units & Dimensions", "Physics|Dual Nature", "Physics|Atoms", "Physics|Electrostatics", "Physics|Capacitance",
                "Chemistry|Mole Concept", "Chemistry|Redox Reactions", "Chemistry|Periodic Table", "Chemistry|Chemical Bonding", "Chemistry|Coordination Compounds",
                "Biology|The Living World", "Biology|Biological Classification", "Biology|Plant Kingdom"
            )
            val eligible = bank.filter { "${it.subject}|${it.chapter}" in mockChapters }
            val timedMock = listOf("Physics", "Chemistry", "Biology").flatMap { s -> eligible.filter { it.subject == s }.shuffled().take(15) }
            Tile("Start 7 January Mock", "45 questions · 15 per subject · 180 marks · 90-minute timer · +4/−1") {
                if (timedMock.size == 45) run = Run(timedMock, null, timed = true)
            }
        }

        item { SectionTitle("WEEKLY MOCK") }
        val ended = weeks.indices.filter { i ->
            val end = weeks.getOrNull(i + 1)?.start?.minusDays(1) ?: weeks[i].start.plusDays(8)
            today >= end && !prefs.getBoolean("mock:${weeks[i].start}", false)
        }
        if (ended.isEmpty()) item { InfoCard("Not due yet", "Opens on the last day of each week.") }
        ended.forEach { i ->
            val w = weeks[i]
            val set = bank.filter { w.text.contains(it.chapter.removePrefix("The ")) }
            item { Tile("Mock: ${w.title}", "${set.size} questions · analysis at the end") { if (set.isNotEmpty()) run = Run(set.shuffled().take(180), "mock:${w.start}") } }
        }

        item { SectionTitle("3. SUNDAY MOCK") }
        item {
            if (today.dayOfWeek != DayOfWeek.SUNDAY) InfoCard("Opens on Sunday", "${week.size} topics from the last 7 days so far.")
            else Tile("Weekly mock", "${mock.size} questions · analysis at the end") { if (mock.isNotEmpty()) run = Run(mock.shuffled().take(180), null) }
        }

        item { SectionTitle("COMING WEEKS") }
        items(weeks.filter { it.start > thisWeek().start }) { InfoCard(it.title, it.text) }

        item { SectionTitle("MORE") }
        val wrong = bank.filter { it.text in prefs.getStringSet("mistakes", emptySet()).orEmpty() }
        item { Tile("Mistake Notebook", "${wrong.size} to retry") { if (wrong.isNotEmpty()) run = Run(wrong, null) } }
        item { Tile("Import questions (JSON)", message.ifEmpty { "Add your own DPP, PYQ and NEET-style questions" }) { picker.launch("*/*") } }
    }
}
