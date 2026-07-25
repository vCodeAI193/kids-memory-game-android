package com.memomonster.game.model

/**
 * Eine einzelne Spielkarte.
 *
 * @param id eindeutige Karten-ID innerhalb einer Partie
 * @param monsterId ID des dargestellten Monsters (zwei Karten mit gleicher monsterId bilden ein Paar)
 * @param isFaceUp ob die Karte gerade aufgedeckt ist
 * @param isMatched ob die Karte bereits ihrem Paar zugeordnet wurde
 * @param faceVariant Welche der beiden Darstellungen eines Paares diese Karte
 *   zeigt (0 oder 1). Beim Monster-Deck sehen beide Karten gleich aus; beim
 *   Zahlen-Deck zeigt Variante 0 die Ziffer und Variante 1 die Punktemenge,
 *   beim Formen-Deck Variante 0 die gefüllte und Variante 1 die Umrissform.
 */
data class Card(
    val id: Int,
    val monsterId: Int,
    val isFaceUp: Boolean = false,
    val isMatched: Boolean = false,
    val faceVariant: Int = 0,
)
