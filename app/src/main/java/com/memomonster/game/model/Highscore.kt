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

    /**
     * Ist ein Ergebnis besser als dieser Bestwert? Besser heißt: erster Eintrag,
     * weniger Züge, oder gleich viele Züge in kürzerer Zeit.
     */
    fun isImprovedBy(moves: Int, seconds: Int): Boolean =
        !hasResult || moves < bestMoves || (moves == bestMoves && seconds < bestSeconds)
}
