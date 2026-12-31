package com.rishi.neetos

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.random.Random

private const val CHANNEL_REMINDER = "jarvis_reminders"
private const val CHANNEL_ALARM = "morning_alarm"
private const val CHANNEL_ALARM_FALLBACK = "morning_alarm_sound"
private const val ID_REMINDER = 41
private const val ID_ALARM = 42
private const val ID_MISSED = 43

private const val ACTION_STUDYING = "com.rishi.neetos.STUDYING"
private const val ACTION_DONE = "com.rishi.neetos.DONE"
private const val ACTION_SNOOZE = "com.rishi.neetos.SNOOZE"
private const val ACTION_NOT_STUDYING = "com.rishi.neetos.NOT_STUDYING"
private const val ACTION_STOP_ALARM = "com.rishi.neetos.STOP_ALARM"

private fun alarmSound() = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

private val alarmAudio: AudioAttributes get() = AudioAttributes.Builder()
    .setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()

internal fun createReminderChannels(c: Context) {
    val manager = c.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    manager.createNotificationChannel(NotificationChannel(CHANNEL_REMINDER, "Hourly JARVIS reminders", NotificationManager.IMPORTANCE_HIGH))
    // The service plays the sound itself, so this channel is silent
    manager.createNotificationChannel(NotificationChannel(CHANNEL_ALARM, "Morning alarm", NotificationManager.IMPORTANCE_HIGH).apply { setSound(null, null) })
    manager.createNotificationChannel(NotificationChannel(CHANNEL_ALARM_FALLBACK, "Morning alarm (fallback)", NotificationManager.IMPORTANCE_HIGH).apply {
        setSound(alarmSound(), alarmAudio)
        enableVibration(true)
    })
}

private fun openApp(c: Context): PendingIntent =
    PendingIntent.getActivity(c, 0, Intent(c, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)

private fun notify(c: Context, id: Int, notification: Notification) {
    if (!NotificationManagerCompat.from(c).areNotificationsEnabled()) return
    try {
        NotificationManagerCompat.from(c).notify(id, notification)
    } catch (_: SecurityException) {
        // Notification permission revoked
    }
}

internal fun postReminder(c: Context) {
    if (!NotificationManagerCompat.from(c).areNotificationsEnabled()) return
    createReminderChannels(c)
    val p = todayPrefs(c)
    if (p.getBoolean("pending", false)) p.edit().putInt("unanswered", p.getInt("unanswered", 0) + 1).apply()
    val state = reminderState(c)
    val recent = p.getString("recent", "").orEmpty().split(",").filter { it.isNotEmpty() }
    val category = pickCategory(state, LocalDateTime.now().hour, recent.lastOrNull()?.substringBefore(":"), Random.Default)
    val messages = reminderMessages.getValue(category)
    val index = pickMessage(category, messages, recent, Random.Default)
    p.edit().putString("recent", (recent + "$category:$index").takeLast(80).joinToString(",")).putBoolean("pending", true).apply()

    fun action(action: String, code: Int) = PendingIntent.getBroadcast(
        c, code, Intent(c, ReminderReceiver::class.java).setAction(action),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    // Android shows at most three standard actions, so the four buttons use an expanded custom view
    val expanded = RemoteViews(c.packageName, R.layout.notification_reminder).apply {
        setTextViewText(R.id.message, messages[index])
        setOnClickPendingIntent(R.id.studying, action(ACTION_STUDYING, 1))
        setOnClickPendingIntent(R.id.done, action(ACTION_DONE, 2))
        setOnClickPendingIntent(R.id.snooze, action(ACTION_SNOOZE, 3))
        setOnClickPendingIntent(R.id.not_studying, action(ACTION_NOT_STUDYING, 4))
    }
    notify(c, ID_REMINDER, NotificationCompat.Builder(c, CHANNEL_REMINDER)
        .setSmallIcon(R.drawable.ic_notification)
        .setContentTitle("JARVIS")
        .setContentText(messages[index])
        .setStyle(NotificationCompat.DecoratedCustomViewStyle())
        .setCustomBigContentView(expanded)
        .setContentIntent(openApp(c))
        .setAutoCancel(true)
        .build())
}

/** Records what the student explicitly tapped. */
private fun recordResponse(c: Context, action: String) {
    val p = todayPrefs(c)
    val edit = p.edit().putBoolean("pending", false).putInt("unanswered", 0)
    when (action) {
        ACTION_STUDYING -> edit.putLong("studying_until", System.currentTimeMillis() + 90 * 60_000L)
        ACTION_DONE -> edit.putInt("done", p.getInt("done", 0) + 1).putLong("studying_until", 0)
        ACTION_SNOOZE -> edit.putInt("snoozed", p.getInt("snoozed", 0) + 1)
        ACTION_NOT_STUDYING -> edit.putInt("skipped", p.getInt("skipped", 0) + 1).putLong("studying_until", 0)
    }
    edit.apply()
    NotificationManagerCompat.from(c).cancel(ID_REMINDER)
    if (action == ACTION_SNOOZE) ReminderScheduler.snooze(c, ACTION_SNOOZED, 10)
}

private fun alarmNotification(c: Context, channel: String, stop: PendingIntent, snooze: PendingIntent): NotificationCompat.Builder =
    NotificationCompat.Builder(c, channel)
        .setSmallIcon(R.drawable.ic_notification)
        .setContentTitle("Good morning, future doctor")
        .setContentText("Uth jao. Aaj ka pehla block wait kar raha hai.")
        .setCategory(NotificationCompat.CATEGORY_ALARM)
        .setPriority(NotificationCompat.PRIORITY_MAX)
        .setContentIntent(openApp(c))
        .addAction(0, "Stop", stop)
        .addAction(0, "Snooze 9 min", snooze)

private fun ringAlarm(c: Context) {
    createReminderChannels(c)
    if (ReminderScheduler.canExact(c)) {
        try {
            ContextCompat.startForegroundService(c, Intent(c, AlarmService::class.java))
            return
        } catch (_: Exception) {
            // Foreground start refused: use the notification fallback
        }
    }
    fun action(action: String, code: Int) = PendingIntent.getBroadcast(
        c, code, Intent(c, ReminderReceiver::class.java).setAction(action),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    val notification = alarmNotification(c, CHANNEL_ALARM_FALLBACK, action(ACTION_STOP_ALARM, 5), action(ACTION_ALARM_SNOOZE_REQUEST, 6))
        .setTimeoutAfter(3 * 60_000L)
        .build()
    notification.flags = notification.flags or Notification.FLAG_INSISTENT
    notify(c, ID_ALARM, notification)
}

private const val ACTION_ALARM_SNOOZE_REQUEST = "com.rishi.neetos.ALARM_SNOOZE_REQUEST"

internal fun stopAlarm(c: Context) {
    c.stopService(Intent(c, AlarmService::class.java))
    NotificationManagerCompat.from(c).cancel(ID_ALARM)
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val p = reminderPrefs(context)
        // Skip deliveries that arrive very late (for example after Doze with inexact alarms)
        val stale = System.currentTimeMillis() - intent.getLongExtra("at", System.currentTimeMillis()) > 45 * 60_000L
        when (action) {
            ACTION_ALARM -> {
                val key = "${LocalDate.now()} ${alarmTime(p)}"
                if (p.getBoolean("alarm_on", false) && !stale && p.getString("last_alarm", "") != key) {
                    p.edit().putString("last_alarm", key).apply()
                    ringAlarm(context)
                }
                ReminderScheduler.scheduleAlarm(context)
            }
            ACTION_ALARM_SNOOZE -> if (p.getBoolean("alarm_on", false)) ringAlarm(context)
            ACTION_HOURLY, ACTION_SNOOZED -> {
                if (action == ACTION_HOURLY) ReminderScheduler.scheduleHourly(context)
                val slot = "${LocalDate.now()} ${LocalDateTime.now().hour}"
                val duplicate = action == ACTION_HOURLY && p.getString("last_slot", "") == slot
                if (!p.getBoolean("hourly_on", false) || stale || duplicate) return
                if (action == ACTION_HOURLY) p.edit().putString("last_slot", slot).apply()
                val pending = goAsync()
                Thread {
                    try {
                        refreshWeather(context)
                        postReminder(context)
                    } finally {
                        pending.finish()
                    }
                }.start()
            }
            ACTION_STUDYING, ACTION_DONE, ACTION_SNOOZE, ACTION_NOT_STUDYING -> recordResponse(context, action)
            ACTION_STOP_ALARM -> stopAlarm(context)
            ACTION_ALARM_SNOOZE_REQUEST -> {
                stopAlarm(context)
                ReminderScheduler.snooze(context, ACTION_ALARM_SNOOZE, 9)
            }
            Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED, Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED, "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED" ->
                ReminderScheduler.sync(context)
        }
    }
}

class AlarmService : Service() {
    private var player: MediaPlayer? = null
    private val handler = Handler(Looper.getMainLooper())

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP_ALARM -> { stopSelf(); return START_NOT_STICKY }
            ACTION_ALARM_SNOOZE_REQUEST -> {
                ReminderScheduler.snooze(this, ACTION_ALARM_SNOOZE, 9)
                stopSelf()
                return START_NOT_STICKY
            }
        }
        fun action(action: String, code: Int) = PendingIntent.getService(
            this, code, Intent(this, AlarmService::class.java).setAction(action),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        createReminderChannels(this)
        val notification = alarmNotification(this, CHANNEL_ALARM, action(ACTION_STOP_ALARM, 7), action(ACTION_ALARM_SNOOZE_REQUEST, 8))
            .setOngoing(true).build()
        val type = if (Build.VERSION.SDK_INT >= 34) ServiceInfo.FOREGROUND_SERVICE_TYPE_SYSTEM_EXEMPTED else 0
        try {
            ServiceCompat.startForeground(this, ID_ALARM, notification, type)
        } catch (_: Exception) {
            notify(this, ID_ALARM, notification)
            stopSelf()
            return START_NOT_STICKY
        }
        player?.release()
        player = try {
            MediaPlayer().apply {
                setAudioAttributes(alarmAudio)
                setDataSource(this@AlarmService, alarmSound())
                setWakeMode(this@AlarmService, PowerManager.PARTIAL_WAKE_LOCK)
                isLooping = true
                prepare()
                start()
            }
        } catch (_: Exception) {
            null
        }
        handler.removeCallbacksAndMessages(null)
        handler.postDelayed({
            notify(this, ID_MISSED, NotificationCompat.Builder(this, CHANNEL_REMINDER)
                .setSmallIcon(R.drawable.ic_notification).setContentTitle("Morning alarm missed")
                .setContentText("Alarm 3 minute baj ke band ho gaya.").setContentIntent(openApp(this)).setAutoCancel(true).build())
            stopSelf()
        }, 3 * 60_000L)
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        player?.release()
        player = null
        super.onDestroy()
    }
}
