package com.memomonster.game

import com.memomonster.game.model.ACCESSORY_CROWN
import com.memomonster.game.model.ACCESSORY_GLASSES
import com.memomonster.game.model.ACCESSORY_HAT
import com.memomonster.game.model.ACCESSORY_NONE
import com.memomonster.game.model.STICKER_COUNT
import com.memomonster.game.model.accessoryForFinds
import com.memomonster.game.model.dailyProgressAfterMatch
import com.memomonster.game.model.dailyTaskFor
import com.memomonster.game.model.isDailyTaskDone
import com.memomonster.game.model.updateDayStreak
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tests rund ums Sammeln: Tagesaufgabe, Sticker, Spieltage-Serie und die
 * Accessoires, die Monster durch häufiges Finden verdienen.
 */
class CollectionProgressTest {

    private val totalMonsters = 16

    // --- Tagesaufgabe ---------------------------------------------------------

    @Test
    fun `tagesaufgabe ist am selben tag immer gleich`() {
        val a = dailyTaskFor(20000L, totalMonsters)
        val b = dailyTaskFor(20000L, totalMonsters)
        assertEquals(a, b)
    }

    @Test
    fun `tagesaufgabe bleibt in gueltigen grenzen`() {
        (0L..400L).forEach { day ->
            val task = dailyTaskFor(day, totalMonsters)
            assertTrue("Monster ${task.monsterId}", task.monsterId in 0 until totalMonsters)
            assertTrue("Ziel ${task.targetCount}", task.targetCount in 2..4)
            assertTrue("Sticker ${task.stickerId}", task.stickerId in 0 until STICKER_COUNT)
        }
    }

    @Test
    fun `tagesaufgabe wechselt von tag zu tag`() {
        val tasks = (0L..13L).map { dailyTaskFor(it, totalMonsters) }
        // Über zwei Wochen wechseln sowohl Monster als auch geforderte Anzahl.
        assertTrue(tasks.map { it.monsterId }.distinct().size > 1)
        assertEquals(
            "die Anzahl muss alle drei Stufen nutzen",
            setOf(2, 3, 4),
            tasks.map { it.targetCount }.toSet(),
        )
        assertTrue(tasks.map { it.stickerId }.distinct().size > 1)
    }

    @Test
    fun `jedes monster kommt als tagesaufgabe an die reihe`() {
        // Innerhalb von 16 Tagen soll jedes Monster einmal gefragt sein.
        val monsters = (0L until totalMonsters.toLong()).map { dailyTaskFor(it, totalMonsters).monsterId }
        assertEquals((0 until totalMonsters).toSet(), monsters.toSet())
    }

    @Test
    fun `fortschritt zaehlt nur das gesuchte monster und laeuft nicht ueber`() {
        val task = dailyTaskFor(5L, totalMonsters)
        val fremd = (task.monsterId + 1) % totalMonsters

        assertEquals(0, dailyProgressAfterMatch(task, fremd, progress = 0))
        assertEquals(1, dailyProgressAfterMatch(task, task.monsterId, progress = 0))
        assertEquals(
            task.targetCount,
            dailyProgressAfterMatch(task, task.monsterId, progress = task.targetCount),
        )
    }

    @Test
    fun `aufgabe gilt genau ab dem ziel als geschafft`() {
        val task = dailyTaskFor(9L, totalMonsters)
        assertFalse(isDailyTaskDone(task, task.targetCount - 1))
        assertTrue(isDailyTaskDone(task, task.targetCount))
        assertTrue(isDailyTaskDone(task, task.targetCount + 3))
    }

    // --- Spieltage-Serie ------------------------------------------------------

    @Test
    fun `erste partie startet die serie`() {
        assertEquals(1, updateDayStreak(lastPlayedDay = -1L, today = 19000L, streak = 0))
    }

    @Test
    fun `mehrfach am selben tag zaehlt einmal`() {
        assertEquals(3, updateDayStreak(lastPlayedDay = 19000L, today = 19000L, streak = 3))
        // Auch ein leerer Zähler wird am Spieltag mindestens zu 1.
        assertEquals(1, updateDayStreak(lastPlayedDay = 19000L, today = 19000L, streak = 0))
    }

    @Test
    fun `folgetag verlaengert die serie`() {
        assertEquals(4, updateDayStreak(lastPlayedDay = 19000L, today = 19001L, streak = 3))
    }

    @Test
    fun `nach einer luecke beginnt die serie neu`() {
        assertEquals(1, updateDayStreak(lastPlayedDay = 19000L, today = 19002L, streak = 9))
        assertEquals(1, updateDayStreak(lastPlayedDay = 19000L, today = 19100L, streak = 9))
    }

    // --- Accessoires ----------------------------------------------------------

    @Test
    fun `accessoires kommen an den richtigen schwellen`() {
        assertEquals(ACCESSORY_NONE, accessoryForFinds(0))
        assertEquals(ACCESSORY_NONE, accessoryForFinds(4))
        assertEquals(ACCESSORY_GLASSES, accessoryForFinds(5))
        assertEquals(ACCESSORY_GLASSES, accessoryForFinds(14))
        assertEquals(ACCESSORY_HAT, accessoryForFinds(15))
        assertEquals(ACCESSORY_HAT, accessoryForFinds(29))
        assertEquals(ACCESSORY_CROWN, accessoryForFinds(30))
        assertEquals(ACCESSORY_CROWN, accessoryForFinds(999))
    }

    @Test
    fun `accessoires gehen nie wieder verloren`() {
        // Eigenschaftstest: mehr Funde dürfen nie ein kleineres Accessoire ergeben.
        var previous = ACCESSORY_NONE
        (0..60).forEach { finds ->
            val current = accessoryForFinds(finds)
            assertTrue("$finds Funde: $current nach $previous", current >= previous)
            previous = current
        }
    }
}
