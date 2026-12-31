package com.rishi.neetos

import java.time.LocalDateTime
import java.time.LocalTime
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderPlanTest {
    private fun at(day: Int, h: Int, m: Int = 0) = LocalDateTime.of(2027, 1, day, h, m)
    private val seven = LocalTime.of(7, 0)

    @Test fun alarmRingsOncePerDay() {
        assertEquals(at(1, 7), nextAlarmAt(at(1, 6, 59), seven))
        assertEquals(at(2, 7), nextAlarmAt(at(1, 7), seven))
    }

    @Test fun hourlyRunsFromEightToElevenPm() {
        var now = at(1, 7)
        val slots = mutableListOf<Int>()
        while (true) {
            now = nextHourlyAt(now, seven)
            if (now.dayOfMonth != 1) break
            slots += now.hour
        }
        assertEquals((8..23).toList(), slots)
        assertEquals(at(2, 8), now)
    }

    @Test fun hourlyStartsAfterALateAlarm() {
        assertEquals(at(1, 10), nextHourlyAt(at(1, 7), LocalTime.of(9, 30)))
        assertEquals(at(1, 8), nextHourlyAt(at(1, 7), LocalTime.of(23, 30)))
    }

    @Test fun calmAndTargetOverrideRoasting() {
        val random = Random(1)
        assertEquals("support", pickCategory(ReminderState(calm = true, notStudying = 9), 9, null, random))
        assertEquals("praise", pickCategory(ReminderState(done = 3, target = 3), 9, null, random))
    }

    @Test fun roastOffNeverRoasts() {
        val random = Random(2)
        repeat(300) {
            val category = pickCategory(ReminderState(roast = "Off", notStudying = 5), 9, null, random)
            assertFalse(category in listOf("light", "medium", "dark", "funny_roast", "savage", "angry", "romantic"))
        }
    }

    @Test fun messagesDoNotRepeatWhileFreshOnesRemain() {
        val messages = reminderMessages.getValue("neet")
        val recent = mutableListOf<String>()
        repeat(messages.size) { recent += "neet:" + pickMessage("neet", messages, recent, Random(it)) }
        assertEquals(messages.size, recent.toSet().size)
        assertEquals(recent.first(), "neet:" + pickMessage("neet", messages, recent, Random(0)))
    }

    @Test fun everyCategoryHasMessages() {
        listOf("neet", "motivation", "target", "funny", "light", "medium", "dark", "savage", "angry", "romantic",
            "praise", "studying", "support", "rain", "hot", "cold").forEach { assertTrue(reminderMessages.getValue(it).size >= 4) }
    }

    @Test fun distressIsDetected() {
        assertTrue(looksDistressed("Aaj bahut stress ho raha hai"))
        assertFalse(looksDistressed("Explain stress and strain"))
        assertFalse(looksDistressed("Depression in freezing point"))
        assertFalse(looksDistressed("What is a panicle?"))
    }
}
