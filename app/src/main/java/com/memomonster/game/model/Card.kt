package com.memomonster.game.model

/**
 * Eine einzelne Spielkarte.
 *
 * @param id eindeutige Karten-ID innerhalb einer Partie
 * @param monsterId ID des dargestellten Monsters (zwei Karten mit gleicher monsterId bilden ein Paar)
 * @param isFaceUp ob die Karte gerade aufgedeckt ist
 * @param isMatched ob die Karte bereits ihrem Paar zugeordnet wurde
 */
data class Card(
    val id: Int,
    val monsterId: Int,
    val isFaceUp: Boolean = false,
    val isMatched: Boolean = false,
)
