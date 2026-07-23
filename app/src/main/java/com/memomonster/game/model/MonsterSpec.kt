package com.memomonster.game.model

/** Anzahl der Farben in der Monster-Palette (muss zu MonsterColors passen). */
const val MONSTER_COLOR_COUNT = 10

/**
 * Aussehen eines Monsters, unabhängig von einer Monster-ID.
 * Grundlage für die Monster-Werkstatt (eigenes Monster) und für die
 * prozedurale Ableitung der 16 Standard-Monster.
 */
data class MonsterSpec(
    val colorIndex: Int,
    val bodyShape: Int,
    val variant: Int,
    val eyeCount: Int,
) {
    companion object {
        /** Leitet das Aussehen eines Standard-Monsters aus seiner ID ab. */
        fun fromId(monsterId: Int) = MonsterSpec(
            colorIndex = monsterId % MONSTER_COLOR_COUNT,
            bodyShape = monsterId % 3,
            variant = monsterId % 5,
            eyeCount = if (monsterId % 3 == 0) 3 else 2,
        )
    }
}
