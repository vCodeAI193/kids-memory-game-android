package com.memomonster.game.model

/**
 * Bestwert eines Schwierigkeitsgrades. [bestMoves] == 0 bedeutet: noch kein Ergebnis.
 */
data class Highscore(
    val bestMoves: Int = 0,
    val bestSeconds: Int = 0,
    val bestStars: Int = 0,
) {
    val hasResult: Boolean get() = bestMoves > 0
}
