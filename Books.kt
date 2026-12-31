package com.rishi.neetos

import androidx.activity.compose.BackHandler
import android.content.Intent
import androidx.core.content.FileProvider
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.foundation.border
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import java.time.LocalDate
import java.io.File

@Composable
internal fun BooksScreen(onExit: () -> Unit) {
    val context = LocalContext.current
    val file = remember { context.filesDir.resolve("books.json") }
    var json by remember { mutableStateOf(if (file.exists()) file.readText() else context.assets.open("books.json").bufferedReader().use { it.readText() }) }
    var open by remember { mutableIntStateOf(-1) }
    var lab by remember { mutableStateOf(false) }
    var diagrams by remember { mutableStateOf(false) }
    var diagramsFor by remember { mutableStateOf<String?>(null) }
    val withDiagrams = remember { chaptersWithDiagrams(context) }
    var message by remember { mutableStateOf("${JSONArray(json).length()} note sections available") }
    val prefs = remember { context.getSharedPreferences("neetos_notes_marks", android.content.Context.MODE_PRIVATE) }
    var markColor by remember { mutableStateOf("#FFF59D") }
    var eraseMode by remember { mutableStateOf(false) }
    var marksVersion by remember { mutableIntStateOf(0) }
    val markColors = listOf("#FFF59D" to "Yellow", "#B9F6CA" to "Green", "#F8BBD0" to "Pink", "#B3E5FC" to "Blue")
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) try {
            val text = context.contentResolver.openInputStream(uri)!!.bufferedReader().use { it.readText() }
            val a = JSONArray(text)
            repeat(a.length()) { a.getJSONArray(it).getJSONArray(2); a.getJSONArray(it).getString(3) }
            file.writeText(text); json = text; open = -1; message = "Notes imported successfully"
        } catch (_: Exception) { message = "Invalid notes file. Existing notes were kept." }
    }
    val all = remember(json) { JSONArray(json).let { a -> List(a.length()) { a.getJSONArray(it) } } }
    BackHandler { when { diagrams -> diagrams = false; lab -> lab = false; open >= 0 -> open = -1; else -> onExit() } }
    if (lab) {
        RecallLab(all) { lab = false }
        return
    }
    if (diagrams) {
        DiagramLibrary(diagramsFor) { diagrams = false }
        return
    }
    val b = all.getOrNull(open)
    Page {
        if (b == null) {
            item { ScreenHeading("RISHI NOTES", "Your notes · NCERT first, then detailed Hinglish explanation") }
            item {
                Tile("Open NEET Master Short Notes 📚", "Class 11 + 12 · Biology, Physics & Chemistry · concise concepts, formulas, examples and NEET traps") {
                    try {
                        val target = File(context.cacheDir, "NEET_Master_Notes_Class11_12_All_Subjects.pdf")
                        context.assets.open("NEET_Master_Notes_Class11_12_All_Subjects.pdf").use { input -> target.outputStream().use { output -> input.copyTo(output) } }
                        val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", target)
                        val intent = Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/pdf").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NO_HISTORY)
                        context.startActivity(Intent.createChooser(intent, "Open NEET Master Notes"))
                    } catch (_: Exception) { message = "PDF viewer not available. The notes PDF is included in the app package." }
                }
            }
            item {
                Column(Modifier.fillMaxWidth().background(Color(0xFFF8FAFF), RoundedCornerShape(14.dp)).border(1.dp, AppBorder, RoundedCornerShape(14.dp)).padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("OFFICIAL NCERT SOURCE", color = AppInk, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("Textbook concepts ko apni official NCERT book se cross-check karo. Is app ke concept notes paraphrased hain; verified page/line citations abhi available nahi hain.", color = Color(0xFF526174), fontSize = 11.sp, lineHeight = 16.sp)
                    TextButton(onClick = {
                        try {
                            context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://ncert.nic.in/textbook.php")))
                        } catch (_: Exception) { message = "NCERT website open nahi hui. Browser mein ncert.nic.in/textbook.php kholo." }
                    }) { Text("Open official NCERT textbooks ↗", color = AppInk, fontWeight = FontWeight.SemiBold) }
                }
            }
            item {
                Column(Modifier.fillMaxWidth().background(AppSurfaceSoft, RoundedCornerShape(14.dp)).padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("POINT HIGHLIGHTER", color = AppInk, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        markColors.forEach { (hex, label) ->
                            val c = Color(android.graphics.Color.parseColor(hex))
                            TextButton(onClick = { markColor = hex }) { Text(if (markColor == hex) "✓ $label" else label, color = AppInk, modifier = Modifier.background(c, RoundedCornerShape(8.dp)).padding(horizontal = 7.dp, vertical = 4.dp)) }
                        }
                    }
                    Text("Selected colour applies when you tap a note point. Tap it again to remove the highlight.", color = Color(0xFF667085), fontSize = 10.sp)
                }
            }
            item { InfoCard("Funny Memory Notes 😂", "Padhai ko yaadgaar banao: concept ko simple Hinglish mein samjho, daily-life example se connect karo, phir apna funny memory hook banao. Scientific facts aur NEET exceptions ko hamesha priority do.") }
            item { Tile("Diagram & Explanation 🔬", "Biology · Physics · Chemistry · labelled diagrams · Hinglish explanation · Label Test") { diagramsFor = null; diagrams = true } }
            item { Tile("Funny Recall Lab 🎮", "Flashcards · rapid recall · spaced revision tracker") { lab = true } }
            item { Tile("Import updated notes", message) { picker.launch("*/*") } }
            items(all.size) { i -> Tile(all[i].getString(1), "${all[i].getString(0)} · ${all[i].getJSONArray(2).length()} topic notes") { open = i } }
        } else {
            item { TextButton(onClick = { open = -1 }) { Text("‹ All Study Material") } }
            item { ScreenHeading(b.getString(1), "Key concepts · explanation · example · NEET traps") }
            val chapterKey = "${b.getString(0)}|${b.getString(1)}"
            if (chapterKey in withDiagrams) item { Tile("Diagram dekho 🔬", "${b.getString(1)} ke labelled diagrams") { diagramsFor = chapterKey; diagrams = true } }
            item {
                Column(Modifier.fillMaxWidth().background(AppSurfaceSoft, RoundedCornerShape(14.dp)).padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("HIGHLIGHT TOOL", color = Color(0xFF17243A), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        markColors.forEach { (hex, label) ->
                            TextButton(onClick = { markColor = hex; eraseMode = false }) { Text(if (markColor == hex && !eraseMode) "✓ $label" else label, color = AppInk, modifier = Modifier.background(Color(android.graphics.Color.parseColor(hex)), RoundedCornerShape(7.dp)).padding(5.dp), fontSize = 10.sp) }
                        }
                        TextButton(onClick = { eraseMode = true }) { Text(if (eraseMode) "✓ Eraser" else "Eraser", color = AppInk) }
                    }
                    Text("Tap any topic card to highlight it. Select Eraser, then tap a marked card to clear it. Marks save automatically.", color = Color(0xFF667085), fontSize = 10.sp)
                }
            }
            val points = b.getJSONArray(2)
            items(points.length(), key = { i -> "${b.getString(0)}:${b.getString(1)}:$i" }) { i ->
                val raw = points.getString(i)
                val slide = remember(open, i) { mutableIntStateOf(0) }
                val lines = raw.lines()
                val key = lines.firstOrNull { it.startsWith("KEY LINE:") }?.removePrefix("KEY LINE:")?.trim().orEmpty()
                val explanation = lines.firstOrNull { it.startsWith("EXPLANATION:") }?.removePrefix("EXPLANATION:")?.trim().orEmpty()
                val example = lines.firstOrNull { it.startsWith("EXAMPLE:") }?.removePrefix("EXAMPLE:")?.trim().orEmpty()
                val trap = lines.firstOrNull { it.startsWith("NEET TRAP:") }?.removePrefix("NEET TRAP:")?.trim().orEmpty()
                val markKey = "${b.getString(0)}:${b.getString(1)}:$i"
                val savedMark = remember(marksVersion, markKey) { prefs.getString(markKey, null) }
                val detail = buildString {
                    append(explanation.ifBlank { if (key.isBlank()) raw else "" })
                }
                Column(
                    Modifier.fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(16.dp))
                        .border(1.dp, AppBorder, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Text("${(i + 1).toString().padStart(2, '0')}", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp,
                            modifier = Modifier.background(AppInk, RoundedCornerShape(8.dp)).padding(horizontal = 9.dp, vertical = 6.dp))
                        Spacer(Modifier.width(9.dp))
                        Text(if (key.isBlank()) "Concept ${i + 1}" else key, color = Color(0xFF17243A), fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                        if (savedMark != null) Text("MARKED", color = Color(0xFF28734A), fontWeight = FontWeight.Bold, fontSize = 9.sp)
                        TextButton(onClick = {
                            if (eraseMode) prefs.edit().remove(markKey).apply()
                            else prefs.edit().putString(markKey, markColor).apply()
                            marksVersion++
                        }, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)) {
                            Text(if (eraseMode) "Erase" else if (savedMark != null) "Change mark" else "Highlight", fontSize = 10.sp)
                        }
                    }
                    Row(Modifier.fillMaxWidth().background(AppSurfaceSoft, RoundedCornerShape(10.dp)).padding(4.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        TextButton(onClick = { slide.intValue = 0 }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(vertical = 4.dp)) {
                            Text(if (slide.intValue == 0) "● NCERT CONCEPT" else "1 · NCERT", color = AppInk, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        TextButton(onClick = { slide.intValue = 1 }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(vertical = 4.dp)) {
                            Text(if (slide.intValue == 1) "● RISHI NOTES" else "2 · EXPLAIN", color = AppInk, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (slide.intValue == 0) {
                        Column(Modifier.fillMaxWidth().background(Color(0xFFFFFEFA), RoundedCornerShape(12.dp)).border(1.dp, Color(0xFFE9E2D2), RoundedCornerShape(12.dp)).padding(13.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            Text("SLIDE 1  /  NCERT CONNECTION", color = Color(0xFF9A6B18), fontWeight = FontWeight.ExtraBold, fontSize = 10.sp, letterSpacing = 0.8.sp)
                            Text("Read the textbook concept", color = Color(0xFF1F3558), fontWeight = FontWeight.Bold, fontSize = 16.sp, fontFamily = NotesHand)
                            Box(Modifier.fillMaxWidth().height(2.dp).background(Color(0xFFE8C86C)))
                            Text(key.ifBlank { raw.lines().firstOrNull { it.isNotBlank() && !it.startsWith("EXPLANATION:") && !it.startsWith("EXAMPLE:") && !it.startsWith("NEET TRAP:") }?.removePrefix("KEY LINE:")?.trim().orEmpty() }, color = Color(0xFF202B3B), fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 23.sp, fontFamily = NotesHand,
                                modifier = Modifier.fillMaxWidth().background(savedMark?.let { Color(android.graphics.Color.parseColor(it)) } ?: Color(0xFFFFF59D), RoundedCornerShape(6.dp)).padding(5.dp))
                            Box(Modifier.fillMaxWidth().background(Color(0xFFFFF1B8), RoundedCornerShape(7.dp)).padding(9.dp)) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("★ SHORT REVISION NOTES", color = Color(0xFF6F5112), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    explanation.split(". ").filter { it.isNotBlank() }.forEach { Text("• ${it.trim().removeSuffix(".")}", color = Color(0xFF3D3320), fontSize = 13.sp, lineHeight = 19.sp) }
                                }
                            }
                            Text("PARAPHRASED REVISION NOTE, not textbook text. Verified NCERT page reference: not yet available. Match it with your official NCERT book.", color = Color(0xFF667085), fontSize = 10.sp, lineHeight = 15.sp)
                        }
                    } else {
                        // Keep slide text readable even if a parent screen applies a white/dark-theme content colour.
                        CompositionLocalProvider(LocalContentColor provides Color(0xFF202B3B)) {
                        Column(Modifier.fillMaxWidth().background(Color(0xFFF8FAFF), RoundedCornerShape(12.dp)).border(1.dp, AppBorder, RoundedCornerShape(12.dp)).padding(13.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("SLIDE 2  /  RISHI NOTES EXPLANATION", color = AppInk, fontWeight = FontWeight.ExtraBold, fontSize = 10.sp, letterSpacing = 0.6.sp)
                            Text("Samjho step-by-step ✍️", color = Color(0xFF172F55), fontWeight = FontWeight.Bold, fontSize = 17.sp, fontFamily = NotesHand)
                            Box(Modifier.fillMaxWidth().height(2.dp).background(Color(0xFF3D70B2)))
                            Text(detail.trim(), color = Color(0xFF202B3B), fontSize = 14.sp, lineHeight = 22.sp, fontFamily = NotesHand)
                            if (example.isNotBlank()) {
                                Column(Modifier.fillMaxWidth().background(Color(0xFFEAF6EE), RoundedCornerShape(9.dp)).padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("REAL-LIFE EXAMPLE", color = Color(0xFF28734A), fontWeight = FontWeight.ExtraBold, fontSize = 10.sp)
                                    Text(example, color = Color(0xFF203B2D), fontSize = 13.sp, lineHeight = 20.sp, fontFamily = NotesHand)
                                }
                            }
                            Column(Modifier.fillMaxWidth().background(Color(0xFFFFF0F0), RoundedCornerShape(9.dp)).padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("NEET ALERT  ⚠", color = Color(0xFFB33C3C), fontWeight = FontWeight.ExtraBold, fontSize = 10.sp)
                                Text(trap.ifBlank { "Is concept ko NCERT ke examples aur exceptions ke saath revise karo." }, color = Color(0xFF542929), fontSize = 13.sp, lineHeight = 20.sp, fontFamily = NotesHand)
                            }
                            val words = keywords(key.ifBlank { explanation })
                            if (words.isNotEmpty()) Text("KEY WORDS  •  ${words.joinToString(" · ")}", color = AppInk, fontSize = 12.sp, lineHeight = 18.sp)
                            Text("MEMORY HOOK  •  ${funnyHook(b.getString(1))}", color = Color(0xFF8A5A13), fontWeight = FontWeight.Bold, fontSize = 12.sp, lineHeight = 18.sp)
                        }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { slide.intValue = 0 }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(4.dp)) { Text("← NCERT", fontSize = 11.sp) }
                        Button(onClick = { slide.intValue = 1 }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(4.dp), colors = ButtonDefaults.buttonColors(containerColor = AppInk)) { Text("Rishi Notes →", fontSize = 11.sp) }
                    }
                    Text(if (savedMark != null) "Highlighted · use Change mark or Erase" else "Use Highlight to mark this concept · selected colour: ${markColor.removePrefix("#")}", color = Color(0xFF7A8493), fontSize = 9.sp)
                }
            }
            item { InfoCard("Chapter example", b.getString(3)) }
            item { Tile("Open Funny Recall Lab", "Flashcards and quick recall for the notes bank") { lab = true } }
        }
    }
}

@Composable
private fun RecallLab(all: List<JSONArray>, onExit: () -> Unit) {
    val context = LocalContext.current
    val cards = remember(all) {
        buildList {
            all.forEach { chapter ->
                val points = chapter.getJSONArray(2)
                for (i in 0 until points.length()) add(RecallCard(chapter.getString(0), chapter.getString(1), i + 1, points.getString(i)))
            }
        }
    }
    var index by remember { mutableIntStateOf(0) }
    var revealed by remember { mutableStateOf(false) }
    val current = cards.getOrNull(index)
    val prefs = context.getSharedPreferences("neetos", android.content.Context.MODE_PRIVATE)
    val due = listOf(1, 3, 7, 15, 30)
    Page {
        item { TextButton(onClick = onExit) { Text("‹ Study Material") } }
        item { ScreenHeading("Funny Recall Lab 😂", "${cards.size} recall cards · tap reveal, then explain in your own words") }
        item { InfoCard("How to play", "1) Concept ko dekho. 2) Notes hide karke khud explain karo. 3) Reveal karke compare karo. 4) Apni funny analogy banao—lekin fact ko distort mat karo.") }
        item { InfoCard("Revision ladder 🔁", "Review tracker: 1, 3, 7, 15 and 30 days. Tick a stage after revising. This is an in-app checklist; it does not send push notifications.") }
        if (current != null) {
            item { Text("CARD ${index + 1} / ${cards.size} · ${current.subject} · ${current.chapter}", color = AppInk, fontWeight = FontWeight.Bold, fontSize = 11.sp) }
            item {
                Column(Modifier.fillMaxWidth().padding(2.dp).clickable { revealed = !revealed }.then(Modifier), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    InfoCard("Recall prompt · Topic ${current.topic}", current.front)
                    if (revealed) InfoCard("Reveal & check", current.back) else InfoCard("Answer hidden 🙈", "Pehle khud recall karo, phir yahan tap karke reveal karo.")
                    Button(onClick = { revealed = !revealed }, modifier = Modifier.fillMaxWidth()) { Text(if (revealed) "Hide answer" else "Reveal answer") }
                }
            }
            item { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { index = (index - 1).coerceAtLeast(0); revealed = false }, modifier = Modifier.weight(1f), enabled = index > 0) { Text("Previous") }
                Button(onClick = { index = (index + 1).coerceAtMost(cards.lastIndex); revealed = false }, modifier = Modifier.weight(1f), enabled = index < cards.lastIndex) { Text("Next card") }
            } }
            item { Text("Funny hook idea: ${funnyHook(current.chapter)}", color = AppInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
            item { Text("Revision checklist", color = AppInk, fontWeight = FontWeight.Bold) }
            items(due) { day ->
                val key = "rev:${current.subject}:${current.chapter}:${current.topic}:$day"
                var checked by remember(key) { mutableStateOf(prefs.getBoolean(key, false)) }
                Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Day $day revision", color = AppInk, modifier = Modifier.weight(1f))
                    Checkbox(checked = checked, onCheckedChange = { checked = it; prefs.edit().putBoolean(key, it).apply() })
                }
            }
        } else item { InfoCard("No cards available", "Add topic notes to the Study Material bank first.") }
    }
}

private data class RecallCard(val subject: String, val chapter: String, val topic: Int, val raw: String) {
    val front: String get() = raw.lines().firstOrNull { it.startsWith("KEY LINE:") }?.removePrefix("KEY LINE:")?.trim().orEmpty().ifBlank { raw.take(240) }
    val back: String get() = raw
}

private val commonWords = setOf("about", "after", "also", "because", "before", "between", "called", "their", "there", "these", "which", "while", "where", "when", "with", "from", "into", "that", "this", "only", "other", "through", "during", "such", "show", "shows", "each", "have")

private fun keywords(text: String): List<String> = text.split(Regex("[^A-Za-z0-9\\-]+"))
    .filter { it.length > 4 && it.lowercase() !in commonWords }.distinctBy { it.lowercase() }.take(6)

private fun funnyHook(chapter: String): String = when {
    chapter.contains("Living World", true) -> "Crystal bhi badhta hai par chai nahi peeta — growth akeli life ka certificate nahi!"
    chapter.contains("Classification", true) -> "Ye biological group chat hai — jo same rules follow kare wahi ek kingdom mein!"
    chapter.contains("Plant Kingdom", true) -> "Algae se Angiosperm tak: paani se land par shift hone ka full evolution glow-up!"
    chapter.contains("Animal Kingdom", true) -> "Backbone mili toh VIP entry (Chordates), warna non-chordate lobby mein line lagao!"
    chapter.contains("Morphology", true) -> "Flower ka breakup fix hai: Ovary banega Fruit, Ovule banega Seed!"
    chapter.contains("Anatomy", true) -> "Xylem = paani ki UP pipeline, Phloem = khana ki Zomato delivery!"
    chapter.contains("Photosynthesis", true) -> "Plant ka solar-powered kitchen — dhoop aayi, chef mode ON!"
    chapter.contains("Respiration", true) -> "Glucose tod kar ATP kamane ki full EMI scheme — 1 glucose, bada payout!"
    chapter.contains("Cell", true) -> "Cell mini-city hai: Mitochondria bijli ghar, Ribosome protein factory!"
    chapter.contains("Circulation", true) -> "Heart 24×7 bina holiday ka pump hai — Left Ventricle sabse heavy bodybuilder!"
    chapter.contains("Excretory", true) -> "Nephron body ka strict security guard hai — kaam ki cheezein rakh lo, waste bahar!"
    chapter.contains("Neural", true) -> "Myelin sheath neuron ka WhatsApp fast-forward button hai — impulse jump karke jata hai!"
    chapter.contains("Reproduction", true) -> "Pollination matchmaker hai, fertilisation actual wedding!"
    chapter.contains("Genetics", true) -> "Mendel ke pea plants ne prove kiya: traits mummy-papa se lottery nahi, proper rules se aate hain!"
    chapter.contains("Biotech", true) -> "Restriction enzymes molecular scissors hain, Ligase unka Fevicol!"
    chapter.contains("Ecology", true) -> "Energy har trophic level par 90% tax dekar sirf 10% aage jati hai — sarkari speed!"
    chapter.contains("Mole", true) -> "Mole chemist ka mega-dozen hai — 12 ki jagah seedha 6.022 × 10²³!"
    chapter.contains("Redox", true) -> "OIL RIG: Oxidation Is Loss of e⁻, Reduction Is Gain — electron ka udhaar!"
    chapter.contains("Periodic", true) -> "Left se Right atomic size dieting par chala jata hai — chhota aur strong!"
    chapter.contains("Bonding", true) -> "Ionic bond mein full transfer, Covalent mein dosti wali sharing!"
    chapter.contains("Equilibrium", true) -> "Treadmill par daudne jaisa scene: dono speed equal, par kaam nonstop chalta hai!"
    chapter.contains("Thermodynamics", true) -> "Energy strict accountant hai — kuch free nahi milta, bas form change hoti hai!"
    chapter.contains("Electrochemistry", true) -> "Salt bridge circuit ka peacekeeper hai — bina uske battery chup ho jati hai!"
    chapter.contains("Hydrocarbons", true) -> "Markovnikov simple rule: jo already ameer (zyada H wala) hai, H usi ke paas jata hai!"
    chapter.contains("Aldehydes", true) -> "α-H hai toh Aldol party, α-H nahi toh Cannizzaro solo dance!"
    chapter.contains("Units", true) -> "Unit bhool gaye toh +4 ki jagah exam mein emotional damage milega!"
    chapter.contains("Kinematics", true) -> "v-t graph ka slope acceleration, area displacement — ek graph, do superpower!"
    chapter.contains("Motion", true) -> "Position badli toh motion, warna object bas Instagram pose de raha hai!"
    chapter.contains("Gravitation", true) -> "Escape velocity (11.2 km/s) mil gayi toh Earth se permanent bye-bye!"
    chapter.contains("Optics", true) -> "Sign convention galat ki toh real image virtual ban jayegi — dhyaan se!"
    chapter.contains("Current", true) -> "V = IR teen doston ka triangle hai — ek ghatta hai toh dusra balance karta hai!"
    chapter.contains("Electronic", true) -> "Forward bias = green signal, Reverse bias = barricade!"
    else -> "Is chapter ke concept ko ek funny daily-life scene se jodo — fact 100% accurate rakho!"
}

// Saaf, seedhi student jaisi likhawat (cursive nahi)
private val NotesHand = FontFamily(android.graphics.Typeface.create("casual", android.graphics.Typeface.NORMAL))
