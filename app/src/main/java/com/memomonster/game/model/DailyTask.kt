package com.memomonster.game.model

/** Anzahl der sammelbaren Sticker (eine Sticker-Sorte je Tagesaufgabe). */
const val STICKER_COUNT = 12

/**
 * Aufgabe des Tages: „Finde heute [targetCount]× dieses Monster."
 * Rein aus dem Kalendertag abgeleitet, damit sie ohne Persistenz überall
 * gleich aussieht und sich nicht durch Neustarts erschleichen lässt.
 *
 * @param monsterId gesuchtes Monster
 * @param targetCount wie oft es gefunden werden soll (2–4)
 * @param stickerId Sticker, den der Abschluss einbringt
 */
data class DailyTask(
    val monsterId: Int,
    val targetCount: Int,
    val stickerId: Int,
)

/**
 * Leitet die Tagesaufgabe deterministisch aus dem Kalendertag ab
 * ([epochDay] = Tage seit 1970-01-01).
 */
fun dailyTaskFor(epochDay: Long, totalMonsters: Int): DailyTask {
    val safeTotal = totalMonsters.coerceAtLeast(1)
    // Der Faktor 7 ist zu 16 teilerfremd, also kommt jedes Monster gleich oft
    // an die Reihe. Die Anzahl läuft mit einer anderen Periode (3), damit sich
    // Monster und Anzahl nicht im Gleichschritt wiederholen.
    val monsterId = (epochDay * 7).mod(safeTotal.toLong()).toInt()
    val targetCount = 2 + (epochDay + 1).mod(3L).toInt()
    val stickerId = epochDay.mod(STICKER_COUNT.toLong()).toInt()
    return DailyTask(monsterId = monsterId, targetCount = targetCount, stickerId = stickerId)
}

/**
 * Fortschritt der Tagesaufgabe nach einem gefundenen Paar. Zählt nur, wenn das
 * gefundene Monster das gesuchte ist, und läuft nie über das Ziel hinaus.
 */
fun dailyProgressAfterMatch(task: DailyTask, foundMonsterId: Int, progress: Int): Int =
    if (foundMonsterId == task.monsterId) {
        (progress + 1).coerceAtMost(task.targetCount)
    } else {
        progress
    }

/** Ist die Tagesaufgabe mit diesem Fortschritt erfüllt? */
fun isDailyTaskDone(task: DailyTask, progress: Int): Boolean = progress >= task.targetCount

/**
 * Spieltage-Serie: Wird am selben Tag weitergespielt, bleibt die Serie stehen;
 * am Folgetag wächst sie; nach einer Lücke beginnt sie neu bei 1.
 * [lastPlayedDay] < 0 bedeutet „noch nie gespielt".
 */
fun updateDayStreak(lastPlayedDay: Long, today: Long, streak: Int): Int = when {
    lastPlayedDay < 0 -> 1
    today == lastPlayedDay -> streak.coerceAtLeast(1)
    today == lastPlayedDay + 1 -> streak.coerceAtLeast(0) + 1
    else -> 1
}
