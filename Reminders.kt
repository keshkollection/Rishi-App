package com.rishi.neetos

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Build
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

internal const val ACTION_ALARM = "com.rishi.neetos.ALARM"
internal const val ACTION_ALARM_SNOOZE = "com.rishi.neetos.ALARM_SNOOZE"
internal const val ACTION_HOURLY = "com.rishi.neetos.HOURLY"
internal const val ACTION_SNOOZED = "com.rishi.neetos.SNOOZED"

internal fun reminderPrefs(context: Context): SharedPreferences =
    context.getSharedPreferences("neetos_reminders", Context.MODE_PRIVATE)

internal fun roastLevel(context: Context): String =
    context.getSharedPreferences("neetos_ai", Context.MODE_PRIVATE).getString("roast", "Extra Dark") ?: "Extra Dark"

internal fun alarmTime(p: SharedPreferences): LocalTime = LocalTime.of(p.getInt("hour", 7), p.getInt("minute", 0))

/** Counters reported by the student through notification buttons; they reset every day. */
internal fun todayPrefs(context: Context): SharedPreferences {
    val p = reminderPrefs(context)
    val today = LocalDate.now().toString()
    if (p.getString("day", "") != today) {
        p.edit().putString("day", today).putInt("done", 0).putInt("skipped", 0).putInt("snoozed", 0)
            .putInt("unanswered", 0).putLong("studying_until", 0).apply()
    }
    return p
}

internal fun freshWeather(p: SharedPreferences): String? {
    if (!p.getBoolean("weather_on", false)) return null
    if (System.currentTimeMillis() - p.getLong("weather_at", 0) > 2 * 60 * 60 * 1000L) return null
    return p.getString("weather", "")?.takeIf { it.isNotEmpty() }
}

internal fun reminderState(context: Context): ReminderState {
    val p = todayPrefs(context)
    val now = System.currentTimeMillis()
    return ReminderState(
        roast = roastLevel(context), romantic = p.getBoolean("romantic", false),
        calm = now < p.getLong("calm_until", 0), done = p.getInt("done", 0), target = p.getInt("target", 3),
        notStudying = p.getInt("skipped", 0), snoozes = p.getInt("snoozed", 0), unanswered = p.getInt("unanswered", 0),
        studying = now < p.getLong("studying_until", 0), weather = freshWeather(p)
    )
}

/** Blocking network call; run off the main thread. Uses the coarse location saved from the settings screen. */
internal fun refreshWeather(context: Context) {
    val p = reminderPrefs(context)
    if (!p.getBoolean("weather_on", false) || !p.contains("lat")) return
    if (System.currentTimeMillis() - p.getLong("weather_at", 0) < 90 * 60 * 1000L) return
    try {
        val url = "https://api.open-meteo.com/v1/forecast?latitude=${p.getString("lat", "")}" +
            "&longitude=${p.getString("lon", "")}&current=temperature_2m,weather_code"
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = 3000
        conn.readTimeout = 3000
        try {
            val current = JSONObject(conn.inputStream.bufferedReader().use { it.readText() }).getJSONObject("current")
            val code = current.getInt("weather_code")
            val temp = current.getDouble("temperature_2m")
            val condition = when {
                code in 51..67 || code in 80..82 || code in 95..99 -> "rain"
                temp >= 35 -> "hot"
                temp <= 12 -> "cold"
                else -> ""
            }
            p.edit().putString("weather", condition).putLong("weather_at", System.currentTimeMillis()).apply()
        } finally {
            conn.disconnect()
        }
    } catch (_: Exception) {
        // No network or bad response: fall back to ordinary messages
    }
}

internal object ReminderScheduler {
    private fun manager(c: Context) = c.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun canExact(c: Context): Boolean = Build.VERSION.SDK_INT < 31 || manager(c).canScheduleExactAlarms()

    private fun operation(c: Context, action: String): PendingIntent = PendingIntent.getBroadcast(
        c, 0, Intent(c, ReminderReceiver::class.java).setAction(action),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    private fun operationAt(c: Context, action: String, at: Long): PendingIntent = PendingIntent.getBroadcast(
        c, 0, Intent(c, ReminderReceiver::class.java).setAction(action).putExtra("at", at),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    private fun millis(time: LocalDateTime) = time.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    private fun set(c: Context, action: String, at: Long, alarmClock: Boolean = false) {
        val am = manager(c)
        val op = operationAt(c, action, at)
        try {
            if (canExact(c)) {
                if (alarmClock) {
                    val show = PendingIntent.getActivity(c, 0, Intent(c, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
                    am.setAlarmClock(AlarmManager.AlarmClockInfo(at, show), op)
                } else am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, op)
                return
            }
        } catch (_: SecurityException) {
            // Permission revoked between the check and the call
        }
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, op)
    }

    // Each action has exactly one PendingIntent, so setting it again replaces it (no duplicates)
    fun scheduleAlarm(c: Context) {
        val p = reminderPrefs(c)
        manager(c).cancel(operation(c, ACTION_ALARM))
        if (p.getBoolean("alarm_on", false)) set(c, ACTION_ALARM, millis(nextAlarmAt(LocalDateTime.now(), alarmTime(p))), alarmClock = true)
        else manager(c).cancel(operation(c, ACTION_ALARM_SNOOZE))
    }

    fun scheduleHourly(c: Context) {
        val p = reminderPrefs(c)
        manager(c).cancel(operation(c, ACTION_HOURLY))
        if (p.getBoolean("hourly_on", false)) {
            val alarm = if (p.getBoolean("alarm_on", false)) alarmTime(p) else null
            set(c, ACTION_HOURLY, millis(nextHourlyAt(LocalDateTime.now(), alarm)))
        } else manager(c).cancel(operation(c, ACTION_SNOOZED))
    }

    fun sync(c: Context) {
        scheduleAlarm(c)
        scheduleHourly(c)
    }

    fun snooze(c: Context, action: String, minutes: Int) {
        set(c, action, System.currentTimeMillis() + minutes * 60_000L, alarmClock = action == ACTION_ALARM_SNOOZE)
    }
}
