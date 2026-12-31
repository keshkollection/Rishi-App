package com.rishi.neetos

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.util.Locale

private val Bg = AppBg
internal val Surface = AppSurface
internal val Surface2 = AppSurfaceSoft
private val Purple = AppInk
private val Cyan = AppInk
internal val Muted = AppMuted

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ReminderScheduler.sync(this)
        migrateMistakes(this)
        setContent { NeetOsApp() }
    }
}

internal class Ticks(private val prefs: SharedPreferences, private val prefix: String) {
    private val state = mutableStateMapOf<String, Boolean>().also { map ->
        prefs.all.forEach { (key, value) -> if (key.startsWith(prefix)) map[key.removePrefix(prefix)] = value == true }
    }
    operator fun get(key: String): Boolean = state[key] == true
    operator fun set(key: String, value: Boolean) {
        state[key] = value
        prefs.edit().putBoolean(prefix + key, value).apply()
    }
}

@Composable
internal fun rememberTicks(prefix: String): Ticks {
    val context = LocalContext.current
    return remember(prefix) { Ticks(context.getSharedPreferences("neetos", Context.MODE_PRIVATE), prefix) }
}

private data class Tab(val label: String, val icon: ImageVector)
private val tabs = listOf(
    Tab("Routine", Icons.Default.CalendarMonth),
    Tab("Home", Icons.Default.Home),
    Tab("Study", Icons.Default.MenuBook),
    Tab("Plan", Icons.Default.Bolt),
    Tab("Tools", Icons.Default.Build),
    Tab("JARVIS", Icons.Default.SmartToy)
)

@Composable
private fun NeetOsApp() {
    val context = LocalContext.current
    val themePrefs = remember { context.getSharedPreferences("neetos_theme", Context.MODE_PRIVATE) }
    var darkMode by remember { mutableStateOf(themePrefs.getBoolean("dark", false)) }
    val palette = if (darkMode) DarkPalette else LightPalette
    var selected by remember { mutableIntStateOf(1) }
    var showProfile by remember { mutableStateOf(false) }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? android.app.Activity)?.window ?: return@SideEffect
            window.statusBarColor = palette.bg.toArgb()
            window.navigationBarColor = palette.bg.toArgb()
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkMode
            controller.isAppearanceLightNavigationBars = !darkMode
        }
    }

    CompositionLocalProvider(LocalAppPalette provides palette) {
        MaterialTheme(colorScheme = colorSchemeFor(palette), typography = RishiTypography) {
            Scaffold(
                containerColor = palette.bg,
                bottomBar = {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .shadow(12.dp, RoundedCornerShape(36.dp), clip = false)
                                .clip(RoundedCornerShape(36.dp))
                                .background(palette.navBg)
                                .padding(horizontal = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            tabs.forEachIndexed { index, tab ->
                                if (index == 0) return@forEachIndexed
                                val isSelected = selected == index || (index == 1 && selected == 0)
                                val pillColor by animateColorAsState(
                                    targetValue = if (isSelected) palette.lavender else Color.Transparent,
                                    animationSpec = tween(220),
                                    label = "navPill"
                                )
                                val iconTint by animateColorAsState(
                                    targetValue = if (isSelected) palette.onAccent else palette.navInactive,
                                    animationSpec = tween(220),
                                    label = "navTint"
                                )
                                Box(
                                    Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(pillColor)
                                        .clickable { selected = index },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.label,
                                        tint = iconTint,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            ) { padding ->
                Column(Modifier.fillMaxSize().padding(padding).background(palette.bg)) {
                    if (selected != 5 && selected != 1) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    "RISHI NOTES",
                                    color = palette.ink,
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    "LEARN • UNDERSTAND • REMEMBER",
                                    color = palette.muted,
                                    fontSize = 8.sp,
                                    letterSpacing = 0.6.sp
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(
                                    Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(palette.surface)
                                        .border(1.dp, palette.border, CircleShape)
                                        .clickable {
                                            darkMode = !darkMode
                                            themePrefs.edit().putBoolean("dark", darkMode).apply()
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        if (darkMode) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                        contentDescription = "Toggle theme",
                                        tint = palette.ink,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                Box(
                                    Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(palette.surface)
                                        .border(1.dp, palette.border, CircleShape)
                                        .clickable { showProfile = !showProfile },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Person, null, tint = palette.ink, modifier = Modifier.size(19.dp))
                                }
                            }
                        }
                    }
                    if (showProfile && selected != 5) {
                        Box(Modifier.padding(horizontal = 18.dp, vertical = 4.dp)) {
                            InfoCard(
                                "Profile & cloud account",
                                "Data is saved only on this phone. Cloud sign-in is not available yet."
                            )
                        }
                    }
                    BackHandler(enabled = selected == 0) { selected = 1 }
                    Crossfade(
                        targetState = selected,
                        animationSpec = tween(durationMillis = 200),
                        label = "tabCrossfade"
                    ) { tab ->
                        when (tab) {
                            1 -> HomeScreen(
                                darkMode = darkMode,
                                onToggleTheme = {
                                    darkMode = !darkMode
                                    themePrefs.edit().putBoolean("dark", darkMode).apply()
                                },
                                onPractice = { selected = 3 },
                                onRoutine = { selected = 0 },
                                onSyllabus = { selected = 2 },
                                onTools = { selected = 4 }
                            )
                            0 -> RoutineScreen()
                            2 -> StudyScreen()
                            3 -> PlanScreen()
                            4 -> ToolsScreen()
                            else -> AiTutorScreen()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(
    darkMode: Boolean,
    onToggleTheme: () -> Unit,
    onPractice: () -> Unit,
    onRoutine: () -> Unit,
    onSyllabus: () -> Unit,
    onTools: () -> Unit
) {
    val palette = LocalAppPalette.current
    val context = LocalContext.current
    var showAlerts by remember { mutableStateOf(false) }

    val daysSet = remember {
        context.getSharedPreferences("neetos_extra", Context.MODE_PRIVATE)
            .getStringSet("days", emptySet()) ?: emptySet()
    }
    val streak = remember(daysSet) {
        var day = LocalDate.now()
        if (day.toString() !in daysSet) day = day.minusDays(1)
        var count = 0
        while (day.toString() in daysSet) { count++; day = day.minusDays(1) }
        count
    }

    if (showAlerts) {
        AlertDialog(
            onDismissRequest = { showAlerts = false },
            containerColor = palette.surface,
            shape = RoundedCornerShape(24.dp),
            title = { Text("Study Updates", fontWeight = FontWeight.ExtraBold, color = palette.ink) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Current streak: $streak day${if (streak == 1) "" else "s"}", color = palette.ink, fontWeight = FontWeight.Bold)
                    Text("Manage study reminders, alarms, and daily targets inside Tools.", color = palette.muted, fontSize = 13.sp)
                }
            },
            confirmButton = {
                Button(
                    onClick = { showAlerts = false; onTools() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (palette.isDark) palette.lavender else palette.ink,
                        contentColor = if (palette.isDark) palette.onAccent else Color.White
                    ),
                    shape = RoundedCornerShape(50)
                ) { Text("Open Tools") }
            },
            dismissButton = {
                TextButton(onClick = { showAlerts = false }) { Text("Close", color = palette.muted) }
            }
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(44.dp).background(palette.lavender, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("R", color = palette.onAccent, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        Text("Hey, Rishi", color = palette.ink, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                        Text("NEET aspirant", fontSize = 12.sp, color = palette.muted)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(palette.surface)
                                .border(1.dp, palette.border, CircleShape)
                                .clickable(onClick = onToggleTheme),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (darkMode) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                contentDescription = "Toggle dark mode",
                                tint = palette.ink,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Box(
                            Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(palette.surface)
                                .border(1.dp, palette.border, CircleShape)
                                .clickable { showAlerts = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = "Reminders & streak",
                                tint = palette.ink,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "Ready to",
                    color = palette.ink,
                    fontSize = 31.sp,
                    lineHeight = 35.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "padhai",
                        color = palette.onAccent,
                        fontSize = 31.sp,
                        lineHeight = 35.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier
                            .background(palette.lavender, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 2.dp)
                    )
                    Text(
                        " today?",
                        color = palette.ink,
                        fontSize = 31.sp,
                        lineHeight = 35.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
        item {
            Row(
                Modifier
                    .fillMaxWidth()
                    .pressBounce(0.97f)
                    .clip(RoundedCornerShape(26.dp))
                    .background(palette.pink)
                    .clickable(onClick = onPractice)
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "NEET\npractice set",
                        color = palette.onAccent,
                        fontSize = 22.sp,
                        lineHeight = 26.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        "30 questions, +4 / −1",
                        color = Color(0xFF2D2433),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(6.dp))
                    Button(
                        onClick = onPractice,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.onAccent, contentColor = Color.White),
                        modifier = Modifier.height(38.dp)
                    ) {
                        Text("Start →", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.width(12.dp))
                TargetBullseye(modifier = Modifier.size(74.dp), tint = palette.onAccent)
            }
        }
        item {
            val tried = context.getSharedPreferences("neetos", Context.MODE_PRIVATE)
                .let { p -> syllabus.map { it.first }.distinct().sumOf { p.getInt("att:$it", 0) } }
            val ticks = rememberTicks("routine:${LocalDate.now()}:")
            val done = (0..8).count { ticks["$it"] }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ActivityStatCard(
                    value = "$tried",
                    label = "Questions tried",
                    icon = Icons.Default.MenuBook,
                    containerColor = palette.lavender,
                    modifier = Modifier.weight(1f),
                    onClick = onSyllabus
                )
                ActivityStatCard(
                    value = "$done/9",
                    label = "Routine done",
                    icon = Icons.Outlined.Schedule,
                    containerColor = palette.yellow,
                    modifier = Modifier.weight(1f),
                    onClick = onRoutine
                )
            }
        }
        item { WeekChart() }
        item {
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(palette.surface, RoundedCornerShape(24.dp))
                    .border(1.dp, palette.border, RoundedCornerShape(24.dp))
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("TODAY'S FOCUS", color = palette.muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Text(
                            "VIEW PLAN",
                            modifier = Modifier.clickable(onClick = onRoutine),
                            color = palette.ink,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Text("Week ${thisWeek().title}", color = palette.ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                    Text(thisWeek().text, color = palette.muted, fontSize = 12.sp)
                }
            }
        }
        item { ExtrasPanel() }
        item { SectionTitle("QUICK OVERVIEW") }
        item {
            val doneBlocks = todayPrefs(context).getInt("done", 0)
            val targetBlocks = reminderPrefs(context).getInt("target", 3)
            val attempted = context.getSharedPreferences("neetos", Context.MODE_PRIVATE)
                .let { p -> syllabus.map { it.first }.distinct().sumOf { p.getInt("att:$it", 0) } }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricCard("Daily target", "$doneBlocks / $targetBlocks", "blocks done · set in Tools", Modifier.weight(1f), palette.ink)
                MetricCard("Questions", "$attempted", "attempted", Modifier.weight(1f), palette.ink)
            }
        }
        item { SectionTitle("YOUR NEXT TASKS") }
        items(
            listOf(
                "Biology · 7:00–9:00",
                "Lecture · 10:00–1:00",
                "Revision + DPP · 2:30–4:30",
                "Next chapter · 6:00–8:30",
                "Practice + recall · 9:30–11:00"
            )
        ) { TaskRow(it) }
    }
}

@Composable
private fun subjectColor(name: String): Color {
    val palette = LocalAppPalette.current
    return when (name) {
        "Biology" -> palette.mint
        "Physics" -> palette.lavender
        "Chemistry", "Extra practice" -> palette.sky
        "Break", "Lunch + rest", "Dinner + break" -> palette.yellow
        else -> palette.surface
    }
}

@Composable
private fun ActivityStatCard(
    value: String,
    label: String,
    icon: ImageVector,
    containerColor: Color,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val palette = LocalAppPalette.current
    Column(
        modifier
            .pressBounce(0.95f)
            .clip(RoundedCornerShape(24.dp))
            .background(containerColor)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(38.dp).background(Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = palette.onAccent, modifier = Modifier.size(19.dp))
            }
            Box(
                Modifier.size(34.dp).background(palette.onAccent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.NorthEast, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, color = Color(0xFF2B2838), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(value, color = palette.onAccent, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
internal fun WeekChart() {
    val palette = LocalAppPalette.current
    val prefs = LocalContext.current.getSharedPreferences("neetos", Context.MODE_PRIVATE)
    val days = (6 downTo 0).map { LocalDate.now().minusDays(it.toLong()) }
    val today = LocalDate.now()
    Column(
        Modifier
            .fillMaxWidth()
            .background(palette.surface, RoundedCornerShape(24.dp))
            .border(1.dp, palette.border, RoundedCornerShape(24.dp))
            .padding(18.dp)
    ) {
        val weekTotal = days.sumOf { d -> (0..8).count { prefs.getBoolean("routine:$d:$it", false) } }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Last 7 days", color = palette.ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
            Text(
                "$weekTotal/63 blocks",
                color = palette.onAccent,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .background(palette.lavender, RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
        Spacer(Modifier.height(14.dp))
        Row(
            Modifier.fillMaxWidth().height(92.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            days.forEach { d ->
                val n = (0..8).count { prefs.getBoolean("routine:$d:$it", false) }
                val isToday = d == today
                val targetHeight = (10 + n * 7).coerceAtMost(66).dp
                val barHeight by animateDpAsState(
                    targetValue = targetHeight,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
                    label = "barHeight"
                )
                val dayLabel = d.dayOfWeek.name.take(3).lowercase(Locale.ENGLISH)
                    .replaceFirstChar { it.uppercase(Locale.ENGLISH) }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        Modifier
                            .width(24.dp)
                            .height(barHeight)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isToday) palette.pink else palette.surfaceSoft)
                            .then(
                                if (isToday) Modifier.border(1.8.dp, palette.ink, RoundedCornerShape(10.dp))
                                else Modifier
                            )
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        dayLabel,
                        color = if (isToday) palette.ink else palette.muted,
                        fontSize = 10.sp,
                        fontWeight = if (isToday) FontWeight.ExtraBold else FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun RoutineScreen() {
    val palette = LocalAppPalette.current
    val rows = listOf(
        Triple("7:00 – 9:00 AM", "Biology", "Lecture + NCERT line-by-line + topic DPP"),
        Triple("9:00 – 10:00 AM", "Break", "Breakfast + short rest"),
        Triple("10:00 AM – 1:00 PM", "Lecture block", "Scheduled chapter lecture + active notes"),
        Triple("1:00 – 2:30 PM", "Lunch + rest", "Food and recovery break"),
        Triple("2:30 – 4:30 PM", "Revision + DPP", "Revise lecture topic, solve topic-wise DPP and PYQs"),
        Triple("4:30 – 6:00 PM", "Break", "Refresh and reset"),
        Triple("6:00 – 8:30 PM", "Next chapter", "New chapter lecture/NCERT + topic-wise practice"),
        Triple("8:30 – 9:30 PM", "Dinner + break", "Dinner and short rest"),
        Triple("9:30 – 11:00 PM", "Extra practice", "Chemistry MCQs, pending DPP, mistake notebook and recall")
    )
    val completed = rememberTicks("routine:${LocalDate.now()}:")
    val done = rows.indices.count { completed["$it"] }
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { ScreenHeading("My Routine", "Your daily study plan · tap a task when completed") }
        item {
            Column(Modifier.fillMaxWidth().background(palette.navBg, RoundedCornerShape(24.dp)).padding(18.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Today's progress", color = palette.lavender, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("$done of ${rows.size} done", color = palette.lavender, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                Text("${done * 100 / rows.size}%", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                LinearProgressIndicator(
                    progress = { done.toFloat() / rows.size },
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp).height(7.dp).clip(RoundedCornerShape(4.dp)),
                    color = palette.pink,
                    trackColor = Color(0xFF2E2B3A)
                )
            }
        }
        items(rows.size) { i ->
            val (time, subject, detail) = rows[i]
            val cardColor = subjectColor(subject)
            val isNeutralSurface = cardColor == palette.surface
            val textColor = if (isNeutralSurface) palette.ink else palette.onAccent
            val subTextColor = if (isNeutralSurface) palette.muted else Color(0xFF343140)
            Row(
                Modifier
                    .fillMaxWidth()
                    .pressBounce(0.98f)
                    .background(cardColor, RoundedCornerShape(22.dp))
                    .then(if (isNeutralSurface) Modifier.border(1.dp, palette.border, RoundedCornerShape(22.dp)) else Modifier)
                    .clickable { completed["$i"] = !completed["$i"] }
                    .padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(time, color = textColor.copy(alpha = 0.7f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(subject, color = textColor, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                    Text(detail, color = subTextColor, fontSize = 12.sp)
                }
                Checkbox(
                    checked = completed["$i"],
                    onCheckedChange = { completed["$i"] = it },
                    colors = CheckboxDefaults.colors(checkedColor = textColor, checkmarkColor = if (isNeutralSurface && palette.isDark) palette.onAccent else Color.White)
                )
            }
        }
        item {
            InfoCard(
                "Routine editor",
                "Your latest study timing is loaded. Completion tracking is saved on this phone; editable time slots and cloud sync are still pending."
            )
        }
    }
}

@Composable internal fun ScreenHeading(title: String, subtitle: String) {
    val palette = LocalAppPalette.current
    Column(Modifier.padding(bottom = 4.dp)) {
        Text(title, color = palette.ink, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
        Text(subtitle, color = palette.muted, fontSize = 12.sp)
    }
}

@Composable internal fun SectionTitle(title: String) {
    val palette = LocalAppPalette.current
    Text(title, color = palette.muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
}

@Composable private fun TaskRow(text: String) {
    val palette = LocalAppPalette.current
    Row(
        Modifier
            .fillMaxWidth()
            .background(palette.surface, RoundedCornerShape(18.dp))
            .border(1.dp, palette.border, RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.RadioButtonUnchecked, null, tint = palette.ink, modifier = Modifier.size(17.dp))
        Spacer(Modifier.width(10.dp))
        Text(text, color = palette.ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable private fun MetricCard(label: String, value: String, detail: String, modifier: Modifier, accent: Color) {
    val palette = LocalAppPalette.current
    Column(
        modifier
            .background(palette.surface, RoundedCornerShape(22.dp))
            .border(1.dp, palette.border, RoundedCornerShape(22.dp))
            .padding(14.dp)
    ) {
        Text(label, color = palette.muted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        Text(value, color = accent, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        Text(detail, color = palette.muted, fontSize = 9.sp)
    }
}

@Composable internal fun InfoCard(title: String, detail: String) {
    val palette = LocalAppPalette.current
    Column(
        Modifier
            .fillMaxWidth()
            .background(palette.surfaceSoft, RoundedCornerShape(20.dp))
            .padding(14.dp)
    ) {
        Text(title, color = palette.ink, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
        Spacer(Modifier.height(4.dp))
        Text(detail, color = palette.muted, fontSize = 11.sp, lineHeight = 16.sp)
    }
}

internal val syllabus = listOf(
    "Physics" to listOf("Units & Dimensions", "Dual Nature", "Atoms", "Kinematics", "Laws of Motion", "Work, Energy and Power", "Rotational Motion", "Gravitation", "Properties of Solids and Liquids", "Thermodynamics (Physics)", "Kinetic Theory of Gases", "Oscillations and Waves", "Electrostatics", "Current Electricity", "Magnetic Effects of Current and Magnetism", "Electromagnetic Induction and AC", "Electromagnetic Waves", "Optics", "Electronic Devices", "Experimental Skills", "Motion in a Straight Line", "Motion in a Plane", "Solids", "Fluids", "Thermal Properties", "Moving Charges", "Magnetism & Matter", "Ray Optics", "Wave Optics"),
    "Chemistry" to listOf("Mole Concept", "Redox Reactions", "Periodic Table", "Chemical Bonding", "Atomic Structure", "Chemical Thermodynamics", "Solutions", "Equilibrium", "Electrochemistry", "Chemical Kinetics", "p-Block Elements", "d- and f-Block Elements", "Coordination Compounds", "Purification and Characterisation of Organic Compounds", "Some Basic Principles of Organic Chemistry", "Hydrocarbons", "Organic Compounds Containing Halogens", "Organic Compounds Containing Oxygen", "Organic Compounds Containing Nitrogen", "Biomolecules (Chemistry)", "Principles Related to Practical Chemistry", "Chemical Equilibrium", "Ionic Equilibrium", "Organic Reaction Mechanism (GOC)", "Alcohols and Phenols", "Aldehydes and Ketones", "Carboxylic Acids", "Amines"),
    "Biology" to listOf("The Living World", "Biological Classification", "Plant Kingdom", "Animal Kingdom", "Structural Organisation in Animals and Plants", "Cell Structure and Function", "Plant Physiology", "Human Physiology", "Reproduction", "Genetics and Evolution", "Biology and Human Welfare", "Biotechnology and Its Applications", "Ecology and Environment", "Morphology of Flowering Plants", "Anatomy of Flowering Plants", "Cell Cycle and Cell Division", "Photosynthesis", "Respiration in Plants", "Plant Growth and Development", "Breathing and Exchange of Gases", "Body Fluids and Circulation", "Excretory Products and Their Elimination", "Locomotion and Movement", "Neural Control and Coordination", "Chemical Coordination and Integration", "Human Reproduction", "Reproductive Health", "Molecular Basis of Inheritance", "Evolution", "Microbes in Human Welfare", "Biotechnology: Principles and Processes", "Organisms and Populations", "Ecosystem", "Biodiversity and Conservation")
)
