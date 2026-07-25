package com.memomonster.game.ui.theme

import androidx.compose.ui.graphics.Color

// Kräftige, kinderfreundliche Farben
val MonsterRed = Color(0xFFF44336)
val MonsterBlue = Color(0xFF2196F3)
val MonsterYellow = Color(0xFFFFC107)
val MonsterGreen = Color(0xFF4CAF50)
val MonsterOrange = Color(0xFFFF7043)
val MonsterPurple = Color(0xFF7C4DFF)
val MonsterPink = Color(0xFFEC407A)
val MonsterTeal = Color(0xFF26C6DA)
val MonsterLime = Color(0xFF9CCC65)
val MonsterBrown = Color(0xFF8D6E63)

// Palette der Monsterfarben (für die zehn möglichen Monster)
val MonsterColors = listOf(
    MonsterRed,
    MonsterBlue,
    MonsterYellow,
    MonsterGreen,
    MonsterOrange,
    MonsterPurple,
    MonsterPink,
    MonsterTeal,
    MonsterLime,
    MonsterBrown,
)

// Semantische Akzente (statt magischer MonsterColors-Indizes im UI-Code)
val AccentAction = MonsterGreen   // Play, Speichern, Weiter, positive Aktionen
val AccentNav = MonsterPurple     // Home, Zurück, Titel, Navigation
val AccentPause = MonsterOrange   // Pause, Werkstatt-Zugang

// UI-Grundfarben
val CreamBackground = Color(0xFFFFF8E7)
val CardBackColor = Color(0xFF7C4DFF)
val CardBackAccent = Color(0xFF9575FF)
val CardFaceColor = Color(0xFFFFFFFF)
val TextDark = Color(0xFF3E2723)
val MatchGlow = Color(0xFFFFF176)
