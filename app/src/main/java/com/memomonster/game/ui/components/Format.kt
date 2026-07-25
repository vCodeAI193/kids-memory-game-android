package com.memomonster.game.ui.components

/** Formatiert Sekunden als m:ss (z. B. 75 → "1:15"). */
fun formatTime(totalSeconds: Int): String {
    val m = totalSeconds / 60
    val s = totalSeconds % 60
    return "%d:%02d".format(m, s)
}
