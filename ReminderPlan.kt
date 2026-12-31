package com.rishi.neetos

import java.time.LocalDateTime
import java.time.LocalTime
import kotlin.random.Random

// Pure scheduling and message-selection rules (no Android imports, so they are unit-testable)

internal const val FIRST_REMINDER_HOUR = 8
internal const val LAST_REMINDER_HOUR = 23

internal fun nextAlarmAt(now: LocalDateTime, time: LocalTime): LocalDateTime {
    val today = now.toLocalDate().atTime(time)
    return if (today.isAfter(now)) today else today.plusDays(1)
}

/** Next whole-hour slot in 8:00..23:00. With the alarm on, slots start after the alarm time. */
internal fun nextHourlyAt(now: LocalDateTime, alarm: LocalTime?): LocalDateTime {
    // An alarm at 23:00 or later cannot be "before" any slot, so it does not limit them
    val after = alarm?.takeIf { it.hour < LAST_REMINDER_HOUR }
    var day = now.toLocalDate()
    while (true) {
        for (hour in FIRST_REMINDER_HOUR..LAST_REMINDER_HOUR) {
            val slot = day.atTime(hour, 0)
            if (slot.isAfter(now) && (after == null || slot.toLocalTime().isAfter(after))) return slot
        }
        day = day.plusDays(1)
    }
}

private val distressWords = listOf(
    "suicide", "kill myself", "mar jaana", "mar jana", "marne ka", "jeene ka mann", "jeena nahi", "self harm",
    "depressed", "i am in depression", "anxiety", "panic ho", "panic attack", "stressed", "stress ho", "bahut stress", "mood off", "ro raha", "ro rahi",
    "rona aa", "akela", "i give up", "hopeless", "feeling low"
)

internal fun looksDistressed(message: String): Boolean {
    val text = message.lowercase()
    return distressWords.any { it in text }
}

internal data class ReminderState(
    val roast: String = "Extra Dark",
    val romantic: Boolean = false,
    val calm: Boolean = false,
    val done: Int = 0,
    val target: Int = 3,
    val notStudying: Int = 0,
    val snoozes: Int = 0,
    val unanswered: Int = 0,
    val studying: Boolean = false,
    val weather: String? = null // "rain", "hot", "cold"; null when unknown or stale
)

internal fun pickCategory(state: ReminderState, slotHour: Int, lastCategory: String?, random: Random): String {
    if (state.calm) return "support"
    if (state.target in 1..state.done) return "praise"
    if (state.studying) return "studying"
    if (state.weather != null && slotHour % 4 == 0) return state.weather
    val roast = when (state.roast) { "Light" -> "light"; "Medium" -> "medium"; "Funny" -> "funny"; "Extra Dark" -> "dark"; else -> null }
    val strict = state.roast == "Medium" || state.roast == "Extra Dark"
    val pool = mutableListOf("neet", "motivation", "target", "funny")
    if (roast != null) pool += roast
    if (state.romantic) pool += "romantic"
    if (strict) pool += "angry"
    // Explicit reports of avoiding study make roasting more likely, at the chosen intensity only
    if (roast != null && (state.notStudying >= 1 || state.snoozes >= 3 || state.unanswered >= 3)) {
        repeat(4) { pool += roast }
        if (strict) { pool += "savage"; pool += "savage"; pool += "angry" }
    }
    val choices = pool.filter { it != lastCategory }
    return choices[random.nextInt(choices.size)]
}

/** Returns an index into [messages] that is not in [recent] when possible. */
internal fun pickMessage(category: String, messages: List<String>, recent: List<String>, random: Random): Int {
    val fresh = messages.indices.filter { "$category:$it" !in recent }
    if (fresh.isNotEmpty()) return fresh[random.nextInt(fresh.size)]
    // All used recently: take the one used longest ago
    return messages.indices.minBy { recent.lastIndexOf("$category:$it") }
}
