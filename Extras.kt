package com.rishi.neetos

import androidx.compose.ui.unit.sp
import android.app.DatePickerDialog
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import org.json.JSONArray
import org.json.JSONObject

private val STORES = listOf("neetos", "neetos_ai", "neetos_notes_marks", "neetos_extra")

// Reminder settings are backed up; location, alarm bookkeeping and the access token are not
private val REMINDER_KEYS = setOf("alarm_on", "hourly_on", "hour", "minute", "target", "romantic")

private fun backupText(context: Context): String {
    val root = JSONObject()
    (STORES + "neetos_reminders").forEach { name ->
        val store = JSONObject()
        context.getSharedPreferences(name, Context.MODE_PRIVATE).all
            .filterKeys { name != "neetos_reminders" || it in REMINDER_KEYS }.forEach { (key, value) ->
            val type = when (value) { is Boolean -> "b"; is Int -> "i"; is Long -> "l"; is Float -> "f"; is Set<*> -> "set"; else -> "s" }
            store.put(key, JSONObject().put("t", type).put("v", if (value is Set<*>) JSONArray(value.toList()) else value))
        }
        root.put(name, store)
    }
    return root.toString()
}

private fun restoreText(context: Context, text: String) {
    val root = JSONObject(text)
    (STORES + "neetos_reminders").filter { root.has(it) }.forEach { name ->
        val store = root.getJSONObject(name)
        val edit = context.getSharedPreferences(name, Context.MODE_PRIVATE).edit()
        store.keys().asSequence().filter { name != "neetos_reminders" || it in REMINDER_KEYS }.forEach { key ->
            val item = store.getJSONObject(key)
            when (item.getString("t")) {
                "b" -> edit.putBoolean(key, item.getBoolean("v"))
                "i" -> edit.putInt(key, item.getInt("v"))
                "l" -> edit.putLong(key, item.getLong("v"))
                "f" -> edit.putFloat(key, item.getDouble("v").toFloat())
                "set" -> item.getJSONArray("v").let { a -> edit.putStringSet(key, (0 until a.length()).map { a.getString(it) }.toSet()) }
                else -> edit.putString(key, item.getString("v"))
            }
        }
        edit.apply()
    }
    // Old backups hold the old question wording; reminder settings need rescheduling
    migrateMistakes(context)
    ReminderScheduler.sync(context)
}

// Aaj ya kal tak lagataar padhe gaye din
private fun streakOf(days: Set<String>): Int {
    var day = LocalDate.now()
    if (day.toString() !in days) day = day.minusDays(1)
    var count = 0
    while (day.toString() in days) { count++; day = day.minusDays(1) }
    return count
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun PastelCard(title: String, sub: String, color: androidx.compose.ui.graphics.Color, ink: androidx.compose.ui.graphics.Color = AppInk, onClick: () -> Unit) {
    androidx.compose.material3.Surface(onClick = onClick, modifier = Modifier.fillMaxWidth(), color = color, contentColor = ink, shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            Text(sub, fontSize = 12.sp)
        }
    }
}

@Composable
internal fun ExtrasPanel() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("neetos_extra", Context.MODE_PRIVATE) }
    var exam by remember { mutableStateOf(prefs.getString("exam", "") ?: "") }
    var days by remember { mutableStateOf(prefs.getStringSet("days", emptySet())!!.toSet()) }
    var mistakes by remember { mutableStateOf(JSONArray(prefs.getString("mistakes", "[]"))) }
    var chapter by remember { mutableStateOf("") }
    var question by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("") }
    var showBook by remember { mutableStateOf(false) }
    var showAddMistake by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    var lastBackup by remember { mutableStateOf(prefs.getString("last_backup", "") ?: "") }
    val list = (0 until mistakes.length()).map { mistakes.getJSONObject(it) }

    fun saveMistakes(items: List<JSONObject>) {
        mistakes = JSONArray(items)
        prefs.edit().putString("mistakes", mistakes.toString()).apply()
    }

    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) status = try {
            context.contentResolver.openOutputStream(uri)!!.use { it.write(backupText(context).toByteArray()) }
            lastBackup = LocalDate.now().toString()
            prefs.edit().putString("last_backup", lastBackup).apply()
            "Backup save ho gaya"
        } catch (e: Exception) { "Backup fail: ${e.message}" }
    }
    val import = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) status = try {
            restoreText(context, context.contentResolver.openInputStream(uri)!!.bufferedReader().use { it.readText() })
            "Restore ho gaya. App band karke dobara kholo."
        } catch (e: Exception) { "Restore fail: ${e.message}" }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        val left = if (exam.isEmpty()) null else ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.parse(exam))
        PastelCard("NEET countdown", if (left == null) "Exam date set karne ke liye tap karo" else "$left din bache hain", AppInk, androidx.compose.ui.graphics.Color.White) {
            val now = LocalDate.now()
            DatePickerDialog(context, { _, y, m, d ->
                exam = LocalDate.of(y, m + 1, d).toString()
                prefs.edit().putString("exam", exam).apply()
            }, now.year, now.monthValue - 1, now.dayOfMonth).show()
        }
        val today = LocalDate.now().toString()
        PastelCard("Study streak: ${streakOf(days)} din", if (today in days) "Aaj ho gaya" else "Aaj padh liya? Tap karo", AppYellow) {
            days = days + today
            prefs.edit().putStringSet("days", days).apply()
        }
        val weak = list.groupingBy { it.getString("c") }.eachCount().entries.sortedByDescending { it.value }.take(5)
        PastelCard("Galtiyan revise karo", if (weak.isEmpty()) "Neeche Galti notebook mein pehli galti likho" else weak.joinToString("\n") { "${it.key}: ${it.value} galti" }, AppPink) { showBook = true }

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Text("Galti notebook (${list.size})", fontWeight = FontWeight.ExtraBold)
            TextButton(onClick = { showAddMistake = !showAddMistake }) {
                Text(if (showAddMistake) "Close" else "+ Add mistake", fontWeight = FontWeight.Bold)
            }
        }
        androidx.compose.animation.AnimatedVisibility(visible = showAddMistake) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(chapter, { chapter = it }, Modifier.fillMaxWidth(), label = { Text("Chapter") }, singleLine = true)
                OutlinedTextField(question, { question = it }, Modifier.fillMaxWidth(), label = { Text("Galat sawaal") })
                OutlinedTextField(answer, { answer = it }, Modifier.fillMaxWidth(), label = { Text("Sahi jawab / wajah") })
                Button(enabled = chapter.isNotBlank() && question.isNotBlank(), onClick = {
                    saveMistakes(list + JSONObject().put("c", chapter.trim()).put("q", question.trim()).put("a", answer.trim()))
                    question = ""
                    answer = ""
                    showAddMistake = false
                }) { Text("Galti save karo") }
            }
        }
        TextButton(onClick = { showBook = !showBook }) { Text(if (showBook) "Chhupao" else "Saari galtiyan (${list.size})") }
        if (showBook) list.forEachIndexed { index, item ->
            var reveal by remember(item.toString()) { mutableStateOf(false) }
            InfoCard(item.getString("c"), item.getString("q") + if (reveal) "\n\nJawab: ${item.getString("a")}" else "")
            Row {
                TextButton(onClick = { reveal = !reveal }) { Text("Jawab") }
                TextButton(onClick = { saveMistakes(list.filterIndexed { i, _ -> i != index }) }) { Text("Ab aa gaya (hatao)") }
            }
        }

        val backupAge = if (lastBackup.isEmpty()) null else ChronoUnit.DAYS.between(LocalDate.parse(lastBackup), LocalDate.now())
        InfoCard("Progress backup", when {
            backupAge == null -> "Abhi tak backup nahi liya. File ko Drive ya phone ke bahar save karo."
            backupAge >= 7 -> "Last backup $backupAge din pehle. Naya backup le lo."
            else -> "Last backup $lastBackup"
        })
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = { export.launch("rishi-notes-backup.json") }) { Text("Backup") }
            OutlinedButton(onClick = { import.launch(arrayOf("*/*")) }) { Text("Restore") }
        }
        if (status.isNotEmpty()) Text(status)
    }
}
