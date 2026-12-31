package com.rishi.neetos

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.History
import android.speech.RecognizerIntent
import java.util.Locale
import android.media.MediaPlayer
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.filled.Add
import java.io.ByteArrayOutputStream
import androidx.core.content.FileProvider
import androidx.compose.ui.graphics.Brush
import java.io.File
import org.json.JSONArray
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private data class Msg(val fromUser: Boolean, val text: String, val error: Boolean = false)
private data class SavedChat(val id: Long, val title: String, val messages: List<Msg>)

// Screen ke bahar rakha hai, taaki tab badalne par chat na mite
private val chat = mutableStateListOf<Msg>()
private var busy by mutableStateOf(false)
private val mode = "Auto"


private val AiFont = FontFamily(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL))
private val chatScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

private fun ask(base: String, token: String, body: JSONObject): String {
    val conn = URL("${base.trim().trimEnd('/')}/chat").openConnection() as HttpURLConnection
    try {
        conn.requestMethod = "POST"
        conn.connectTimeout = 20000
        conn.readTimeout = 60000
        conn.doOutput = true
        conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
        if (token.isNotEmpty()) conn.setRequestProperty("X-App-Token", token)
        conn.outputStream.use { it.write(body.toString().toByteArray()) }
        val ok = conn.responseCode in 200..299
        val raw = (if (ok) conn.inputStream else conn.errorStream)?.bufferedReader()?.use { it.readText() }.orEmpty()
        check(ok) {
            val detail = runCatching { JSONObject(raw).getString("error") }.getOrDefault("request failed")
            "Server ${conn.responseCode}: $detail"
        }
        return JSONObject(raw).optString("reply", "Server se empty reply mila.")
    } finally {
        conn.disconnect()
    }
}

private fun fetchVoice(base: String, token: String, text: String, dir: File): File {
    val conn = URL("${base.trim().trimEnd('/')}/speech").openConnection() as HttpURLConnection
    try {
        conn.requestMethod = "POST"
        conn.connectTimeout = 20000
        conn.readTimeout = 90000
        conn.doOutput = true
        conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
        if (token.isNotEmpty()) conn.setRequestProperty("X-App-Token", token)
        conn.outputStream.use { it.write(JSONObject().put("text", text.take(4500)).toString().toByteArray()) }
        check(conn.responseCode in 200..299) { conn.errorStream?.bufferedReader()?.readText() ?: "Voice unavailable" }
        return File.createTempFile("jarvis-voice", ".mp3", dir).apply { writeBytes(conn.inputStream.use { it.readBytes() }) }
    } finally {
        conn.disconnect()
    }
}

private fun checkHealth(base: String): String {
    val conn = URL("${base.trim().trimEnd('/')}/health").openConnection() as HttpURLConnection
    try {
        conn.connectTimeout = 10000
        conn.readTimeout = 10000
        val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
        return if (json.optBoolean("chatConfigured")) "Backend online, Gemini key set hai" else "Online hai, par Gemini key set nahi"
    } finally {
        conn.disconnect()
    }
}

// Photo ko chhota karke base64 JPEG banata hai
private fun encodePhoto(context: android.content.Context, uri: Uri): String {
    val bitmap = if (Build.VERSION.SDK_INT >= 28) {
        ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri)) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val big = maxOf(info.size.width, info.size.height)
            if (big > 1280) decoder.setTargetSize(info.size.width * 1280 / big, info.size.height * 1280 / big)
        }
    } else {
        context.contentResolver.openInputStream(uri)!!.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = 4 })!!
        }
    }
    val out = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.JPEG, 80, out)
    return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
}

@Composable
internal fun AiTutorScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("neetos_ai", android.content.Context.MODE_PRIVATE) }
    var endpoint by remember { mutableStateOf(prefs.getString("endpoint", "") ?: "") }
    var prompt by remember { mutableStateOf("") }
    val secrets = remember { context.getSharedPreferences("neetos_secret", android.content.Context.MODE_PRIVATE) }
    var token by remember { mutableStateOf(secrets.getString("token", "") ?: "") }
    var roast by remember { mutableStateOf(roastLevel(context)) }
    var settings by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    var savedChats by remember { mutableStateOf<List<SavedChat>>(emptyList()) }
    var status by remember { mutableStateOf("") }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    val scope = rememberCoroutineScope()
    val list = rememberLazyListState()
    // App band hone ke baad bhi chat bachi rahe
    remember {
        val stored = JSONArray(prefs.getString("chat_sessions", "[]"))
        val restored = mutableListOf<SavedChat>()
        for (i in 0 until stored.length()) {
            val item = stored.optJSONObject(i) ?: continue
            val messages = mutableListOf<Msg>()
            val rows = item.optJSONArray("messages") ?: JSONArray()
            for (j in 0 until rows.length()) rows.optJSONObject(j)?.let { row ->
                messages.add(Msg(row.optBoolean("u"), row.optString("t")))
            }
            restored.add(SavedChat(item.optLong("id", System.currentTimeMillis() + i), item.optString("title", "New chat"), messages))
        }
        savedChats = restored
        if (chat.isEmpty()) {
            val active = JSONArray(prefs.getString("chat", "[]"))
            for (i in 0 until active.length()) active.getJSONObject(i).let { chat.add(Msg(it.getBoolean("u"), it.getString("t"))) }
        }
        true
    }
    fun persistChats() {
        val out = JSONArray()
        savedChats.take(40).forEach { session ->
            val rows = JSONArray()
            session.messages.takeLast(60).forEach { rows.put(JSONObject().put("u", it.fromUser).put("t", it.text)) }
            out.put(JSONObject().put("id", session.id).put("title", session.title).put("messages", rows))
        }
        prefs.edit().putString("chat_sessions", out.toString()).apply()
    }
    fun archiveCurrentChat() {
        val messages = chat.filter { !it.error }.toList()
        if (messages.isNotEmpty()) {
            val title = messages.firstOrNull { it.fromUser }?.text?.take(42)?.ifBlank { "New chat" } ?: "New chat"
            savedChats = listOf(SavedChat(System.currentTimeMillis(), title, messages)) + savedChats.filterNot { it.messages == messages }
            persistChats()
        }
    }
    LaunchedEffect(chat.size) {
        val out = JSONArray()
        chat.filter { !it.error }.takeLast(60).forEach { out.put(JSONObject().put("u", it.fromUser).put("t", it.text)) }
        prefs.edit().putString("chat", out.toString()).apply()
    }
    DisposableEffect(Unit) { onDispose { player?.release() } }
    var photo by remember { mutableStateOf<String?>(null) }
    val pickPhoto = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) try { photo = encodePhoto(context, uri) } catch (e: Exception) { status = "Photo nahi khuli: ${e.message}" }
    }
    val voiceInput = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) prompt = listOf(prompt, spoken).filter { it.isNotBlank() }.joinToString(" ")
        }
    }
    // JARVIS has its own visual identity; the Notes/Books experience remains separate.
    val palette = LocalAppPalette.current
    val ink = palette.ink
    val panel = palette.surface
    val cyan = palette.ink
    val brand = Brush.linearGradient(listOf(AppInk, AppLavender))

    LaunchedEffect(chat.size, busy) {
        if (chat.isNotEmpty()) list.animateScrollToItem(if (busy) chat.size else chat.size - 1)
    }

    var attach by remember { mutableStateOf(false) }
    val cameraUri = remember {
        FileProvider.getUriForFile(context, context.packageName + ".files", File(context.cacheDir, "camera.jpg"))
    }
    val takePhoto = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        if (saved) try { photo = encodePhoto(context, cameraUri) } catch (e: Exception) { status = "Photo nahi khuli: ${e.message}" }
    }

    fun send() {
        val image = photo
        val q = prompt.trim().ifEmpty { if (image != null) "Is photo mein kya hai? Samjhao." else "" }
        if (q.isEmpty() || busy) return
        if (endpoint.isBlank()) { settings = true; return }
        val history = JSONArray()
        chat.filter { !it.error }.chunked(2).filter { it.size == 2 && it[0].fromUser }.takeLast(12).forEach {
            history.put(JSONObject().put("user", it[0].text).put("assistant", it[1].text))
        }
        val body = JSONObject().put("message", q).put("mode", mode).put("subject", "sawaal ke hisaab se")
            .put("humour", roast != "Off").put("humourLevel", roast).put("history", history)
        // Only what the student reported through reminder buttons, plus real weather when available
        val state = reminderState(context)
        val facts = JSONObject().put("done", state.done).put("target", state.target)
            .put("notStudying", state.notStudying).put("snoozes", state.snoozes).put("unanswered", state.unanswered)
        state.weather?.let { facts.put("weather", it) }
        body.put("context", facts)
        // Pause roasting reminders for a day after a distressed message
        if (looksDistressed(q)) reminderPrefs(context).edit().putLong("calm_until", System.currentTimeMillis() + 24 * 60 * 60 * 1000L).apply()
        if (image != null) body.put("image", image)
        photo = null
        chat.add(Msg(true, q))
        prompt = ""
        status = ""
        busy = true
        val url = endpoint
        val key = token
        chatScope.launch {
            try {
                chat.add(Msg(false, withContext(Dispatchers.IO) { ask(url, key, body) }))
            } catch (e: Exception) {
                chat.removeLastOrNull()
                prompt = q
                photo = image
                status = "Connection nahi hua: ${e.message}"
            } finally {
                busy = false
            }
        }
    }

    fun speak(text: String) {
        player?.let { it.release(); player = null; status = ""; return }
        status = "Voice ban rahi hai..."
        scope.launch {
            try {
                val file = withContext(Dispatchers.IO) { fetchVoice(endpoint, token, text, context.cacheDir) }
                player?.release()
                player = MediaPlayer().apply {
                    setDataSource(file.absolutePath)
                    setOnCompletionListener { it.release(); player = null; status = "" }
                    prepare()
                    start()
                }
                status = "Bol raha hoon (dobara dabao to band)"
            } catch (e: Exception) {
                status = "Voice setup pending: ${e.message}"
            }
        }
    }

    val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current
    Column(Modifier.fillMaxSize().background(palette.bg)) {
        // Minimal ChatGPT/Gemini-style top bar
        Row(
            Modifier
                .fillMaxWidth()
                .background(palette.bg)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(36.dp)
                    .background(if (palette.isDark) palette.lavender else palette.ink, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "J",
                    color = if (palette.isDark) palette.onAccent else Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                Text("JARVIS", color = palette.ink, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.2.sp)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Box(
                        Modifier
                            .size(6.dp)
                            .background(if (busy) palette.yellow else Color(0xFF34C759), CircleShape)
                    )
                    Text(
                        if (busy) "Thinking..." else "Online · AI Companion",
                        color = palette.muted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(
                    onClick = { showHistory = true },
                    enabled = !busy,
                    modifier = Modifier.size(38.dp)
                ) { Icon(Icons.Default.History, "Chat history", tint = palette.muted, modifier = Modifier.size(20.dp)) }
                IconButton(
                    onClick = { archiveCurrentChat(); chat.clear(); prompt = ""; photo = null },
                    enabled = !busy,
                    modifier = Modifier.size(38.dp)
                ) { Icon(Icons.Default.Edit, "New chat", tint = palette.muted, modifier = Modifier.size(19.dp)) }
                IconButton(
                    onClick = { roast = roastLevel(context); settings = true },
                    modifier = Modifier.size(38.dp)
                ) { Icon(Icons.Default.Settings, "Settings", tint = palette.muted, modifier = Modifier.size(19.dp)) }
            }
        }
        HorizontalDivider(color = palette.border, thickness = 0.6.dp)

        if (chat.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 28.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        Modifier
                            .size(64.dp)
                            .background(palette.lavender, RoundedCornerShape(20.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("J", color = palette.onAccent, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Aaj kya sochein, Rishi?",
                        color = palette.ink,
                        fontSize = 25.sp,
                        lineHeight = 30.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Text(
                        "Ask a doubt, plan a chapter, or just talk.",
                        color = palette.muted,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                Modifier.weight(1f).fillMaxWidth(),
                state = list,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                items(chat) { m ->
                    if (m.fromUser) {
                        // Right-aligned soft pill user bubble (ChatGPT / Gemini style)
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                            SelectionContainer {
                                Text(
                                    m.text,
                                    color = palette.ink,
                                    fontSize = 15.sp,
                                    lineHeight = 22.sp,
                                    fontWeight = FontWeight.Medium,
                                    fontFamily = AiFont,
                                    modifier = Modifier
                                        .widthIn(max = 290.dp)
                                        .background(palette.surfaceSoft, RoundedCornerShape(22.dp, 6.dp, 22.dp, 22.dp))
                                        .padding(horizontal = 16.dp, vertical = 11.dp)
                                )
                            }
                        }
                    } else {
                        // Clean full-width editorial AI response (no heavy card box)
                        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(
                                    Modifier
                                        .size(22.dp)
                                        .background(palette.lavender, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("J", color = palette.onAccent, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                                }
                                Text("JARVIS", color = palette.ink, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            SelectionContainer {
                                Text(
                                    m.text,
                                    color = if (m.error) Color(0xFFE05263) else palette.ink,
                                    fontSize = 15.sp,
                                    lineHeight = 23.sp,
                                    fontWeight = FontWeight.Medium,
                                    fontFamily = AiFont,
                                    modifier = Modifier
                                        .padding(end = 22.dp)
                                        .background(palette.surface, RoundedCornerShape(6.dp, 20.dp, 20.dp, 20.dp))
                                        .border(1.dp, palette.border, RoundedCornerShape(6.dp, 20.dp, 20.dp, 20.dp))
                                        .padding(horizontal = 15.dp, vertical = 12.dp)
                                )
                            }
                            Row(
                                Modifier.padding(start = 24.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                IconButton(
                                    onClick = { speak(m.text) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.VolumeUp, "Speak", tint = palette.muted, modifier = Modifier.size(16.dp))
                                }
                                IconButton(
                                    onClick = {
                                        clipboard.setText(androidx.compose.ui.text.AnnotatedString(m.text))
                                        status = "Copied"
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.ContentCopy, "Copy", tint = palette.muted, modifier = Modifier.size(15.dp))
                                }
                            }
                        }
                    }
                }
                if (busy) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(start = 2.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp,
                                color = palette.lavender
                            )
                            Text("Thinking...", color = palette.muted, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }

        if (status.isNotEmpty()) {
            Text(
                status,
                color = palette.muted,
                fontSize = 11.sp,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp)
            )
        }
        if (photo != null) {
            Row(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                AssistChip(
                    onClick = { photo = null },
                    label = { Text("Photo attached  ✕", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
            }
        }

        // Floating pill composer (ChatGPT / Gemini mobile style)
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .background(palette.surface, RoundedCornerShape(28.dp))
                .border(1.dp, palette.border, RoundedCornerShape(28.dp))
                .padding(start = 6.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Box {
                IconButton(onClick = { attach = true }, modifier = Modifier.size(42.dp)) {
                    Icon(Icons.Default.Add, "Attach photo", tint = palette.muted, modifier = Modifier.size(21.dp))
                }
                DropdownMenu(expanded = attach, onDismissRequest = { attach = false }) {
                    DropdownMenuItem(text = { Text("Take photo") }, onClick = {
                        attach = false
                        try { takePhoto.launch(cameraUri) } catch (e: Exception) { status = "Camera nahi khula: ${e.message}" }
                    })
                    DropdownMenuItem(text = { Text("Choose from gallery") }, onClick = { attach = false; pickPhoto.launch("image/*") })
                }
            }
            TextField(
                value = prompt,
                onValueChange = { prompt = it },
                placeholder = { Text("Message JARVIS...", color = palette.muted, fontSize = 14.sp) },
                modifier = Modifier.weight(1f),
                maxLines = 5,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { send() }),
                colors = TextFieldDefaults.colors(
                    focusedTextColor = palette.ink,
                    unfocusedTextColor = palette.ink,
                    cursorColor = if (palette.isDark) palette.lavender else palette.ink,
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )
            IconButton(
                onClick = {
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Bolo Rishi, JARVIS sun raha hai")
                    }
                    try { voiceInput.launch(intent) } catch (_: Exception) { status = "Voice typing is device par available nahi hai" }
                },
                modifier = Modifier.size(42.dp)
            ) {
                Icon(Icons.Default.Mic, "Voice input", tint = palette.muted, modifier = Modifier.size(20.dp))
            }
            val canSend = !busy && (prompt.isNotBlank() || photo != null)
            IconButton(
                onClick = { send() },
                enabled = canSend,
                modifier = Modifier
                    .size(40.dp)
                    .padding(bottom = 1.dp)
                    .background(
                        if (canSend) (if (palette.isDark) palette.lavender else palette.ink) else palette.surfaceSoft,
                        CircleShape
                    )
            ) {
                Icon(
                    Icons.Default.ArrowUpward,
                    "Send",
                    tint = if (canSend) (if (palette.isDark) palette.onAccent else Color.White) else palette.muted,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }

    if (settings) AlertDialog(
        onDismissRequest = { settings = false },
        title = { Text("JARVIS settings") },
        text = {
            Column {
                OutlinedTextField(value = endpoint, onValueChange = { endpoint = it }, placeholder = { Text("https://your-server.example") }, singleLine = true)
                OutlinedTextField(value = token, onValueChange = { token = it }, label = { Text("Access token (optional)") }, singleLine = true,
                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation())
                Spacer(Modifier.height(8.dp))
                Text("Roast intensity", fontSize = 12.sp)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    roastLevels.forEach { level ->
                        FilterChip(selected = roast == level, onClick = { roast = level; prefs.edit().putString("roast", level).apply() }, label = { Text(level) })
                    }
                }
                var health by remember { mutableStateOf("") }
                TextButton(onClick = {
                    health = "Check ho raha hai..."
                    scope.launch {
                        health = try { withContext(Dispatchers.IO) { checkHealth(endpoint) } }
                        catch (e: Exception) { "Check failed: ${e.message}" }
                    }
                }) { Text("Test connection") }
                Text(health, fontSize = 12.sp)
            }
        },
        confirmButton = {
            TextButton(onClick = { prefs.edit().putString("endpoint", endpoint.trim()).apply(); secrets.edit().putString("token", token.trim()).apply(); settings = false }) { Text("Save") }
        }
    )
}
