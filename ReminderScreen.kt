package com.rishi.neetos

import android.Manifest
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import java.util.Locale

internal val roastLevels = listOf("Off", "Light", "Medium", "Funny", "Extra Dark")

private fun saveCoarseLocation(context: Context, onResult: (String) -> Unit) {
    if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) return
    val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    if (!manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) { onResult("Location band hai. Phone mein Location on karo."); return }
    try {
        LocationManagerCompat.getCurrentLocation(manager, LocationManager.NETWORK_PROVIDER, null as android.os.CancellationSignal?,
            ContextCompat.getMainExecutor(context)) { location ->
            if (location == null) onResult("Location nahi mili. Thodi der baad try karo.")
            else {
                // One decimal place is roughly 11 km: enough for weather
                reminderPrefs(context).edit().putBoolean("weather_on", true)
                    .putString("lat", String.format(Locale.US, "%.1f", location.latitude))
                    .putString("lon", String.format(Locale.US, "%.1f", location.longitude))
                    .putLong("weather_at", 0).apply()
                onResult("Weather reminders on")
            }
        }
    } catch (_: SecurityException) {
        onResult("Location permission nahi hai")
    }
}

@Composable
private fun Toggle(title: String, detail: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title)
            Text(detail, color = Muted, fontSize = 11.sp)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
internal fun ReminderScreen(onExit: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { todayPrefs(context) }
    val ai = remember { context.getSharedPreferences("neetos_ai", Context.MODE_PRIVATE) }
    var version by remember { mutableIntStateOf(0) }
    var status by remember { mutableStateOf("") }

    // Re-read permissions when the user comes back from system settings
    @Suppress("DEPRECATION")
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) { ReminderScheduler.sync(context); version++ }
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }

    fun change(sync: Boolean = true, edit: android.content.SharedPreferences.Editor.() -> Unit) {
        prefs.edit().apply(edit).apply()
        if (sync) ReminderScheduler.sync(context)
        version++
    }

    var wanted by remember { mutableStateOf("") }
    val askNotifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted && wanted.isNotEmpty()) change { putBoolean(wanted, true) }
        else status = "Notification permission ke bina reminder nahi dikhega. App settings se allow karo."
    }
    val askLocation = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) saveCoarseLocation(context) { status = it; version++ }
        else status = "Location nahi di, to ordinary messages aayenge."
    }

    fun enable(key: String, on: Boolean) {
        if (!on) {
            change { putBoolean(key, false) }
            if (key == "alarm_on") stopAlarm(context)
        } else if (NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            change { putBoolean(key, true) }
        } else if (Build.VERSION.SDK_INT >= 33) {
            wanted = key
            askNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else status = "Phone settings mein RISHI NOTES ke notifications on karo."
    }

    // Read everything here (keyed on version) so the list items recompose after changes
    val v = version
    val notificationsOn = v >= 0 && NotificationManagerCompat.from(context).areNotificationsEnabled()
    val exact = ReminderScheduler.canExact(context)
    val hourlyOn = prefs.getBoolean("hourly_on", false)
    val romantic = prefs.getBoolean("romantic", false)
    val weatherOn = prefs.getBoolean("weather_on", false)
    val reported = "Done ${prefs.getInt("done", 0)} · Snooze ${prefs.getInt("snoozed", 0)} · Not studying ${prefs.getInt("skipped", 0)}"
    val time = alarmTime(prefs)
    val alarmOn = prefs.getBoolean("alarm_on", false)
    val roast = ai.getString("roast", "Extra Dark")
    val target = prefs.getInt("target", 3)

    Page {
        item { TextButton(onClick = onExit) { Text("‹ Study tools") } }
        item { ScreenHeading("Alarm & JARVIS reminders", "Phone par hi chalte hain · server ki zaroorat nahi") }
        if (!notificationsOn) {
            item { InfoCard("Notifications are off", "Alarm ya reminder on karte waqt permission allow karo.") }
        }
        item { Toggle("Morning alarm", String.format(Locale.US, "Roz %02d:%02d", time.hour, time.minute), alarmOn) { enable("alarm_on", it) } }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    TimePickerDialog(context, { _, h, m -> change { putInt("hour", h); putInt("minute", m) } }, time.hour, time.minute, false).show()
                }) { Text("Change time") }
                OutlinedButton(onClick = { stopAlarm(context) }) { Text("Stop ringing") }
            }
        }
        item { Toggle("Hourly reminders", "Har ghante, 8 AM se 11 PM tak (alarm ke baad)", hourlyOn) { enable("hourly_on", it) } }
        if (!exact) item {
            InfoCard("Exact alarm permission off", "Iske bina alarm aur reminders late ho sakte hain, aur alarm sirf notification sound se bajega.")
            Button(onClick = {
                if (Build.VERSION.SDK_INT >= 31) context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}")))
            }) { Text("Allow exact alarms") }
        }
        item { SectionTitle("ROAST INTENSITY · chat aur reminders") }
        item {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                roastLevels.forEach { level ->
                    FilterChip(selected = roast == level, onClick = { ai.edit().putString("roast", level).apply(); version++ }, label = { Text(level) })
                }
            }
        }
        item { Text("Extra Dark chat mein friendly gaali allow karta hai. Notifications mein gaali kabhi nahi.", color = Muted, fontSize = 11.sp) }
        item { Toggle("Affectionate reminders ❤️", "Pyaar bhare study nudges (optional)", romantic) { on -> change(false) { putBoolean("romantic", on) } } }
        item {
            Toggle("Weather humour", "Approximate location Open-Meteo ko jaati hai", weatherOn) { on ->
                if (!on) change(false) { putBoolean("weather_on", false); remove("lat"); remove("lon"); remove("weather") }
                else if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED)
                    saveCoarseLocation(context) { status = it; version++ }
                else askLocation.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
            }
        }
        item { SectionTitle("DAILY TARGET · study blocks marked Done") }
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { change(false) { putInt("target", (target - 1).coerceAtLeast(1)) } }) { Text("−") }
                Text("$target blocks")
                OutlinedButton(onClick = { change(false) { putInt("target", (target + 1).coerceAtMost(12)) } }) { Text("+") }
            }
        }
        item { InfoCard("Aaj tumne bataya", "$reported\nNotification ko expand karke buttons dabao.") }
        item { OutlinedButton(onClick = { postReminder(context); status = "Test reminder bheja (permission on ho to dikhega)" }) { Text("Send test reminder") } }
        if (status.isNotEmpty()) item { Text(status, fontSize = 12.sp) }
    }
}
